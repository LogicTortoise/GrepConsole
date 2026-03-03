package krasa.grepconsole.logfile;

import com.intellij.execution.ui.ConsoleViewContentType;
import com.intellij.openapi.diagnostic.Logger;
import krasa.grepconsole.model.LogFileSettings;

import java.io.*;
import java.nio.file.*;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Handles writing console output to log files with rotation and cleanup.
 * <p>
 * Fixes over original implementation:
 * - No Project reference held (prevents memory leak on project close)
 * - Thread-safe DateTimeFormatter instead of SimpleDateFormat
 * - Respects enabled flag from settings
 * - Handles multi-line text (each line gets timestamp prefix)
 * - Search-friendly format: no brackets around content type (uses "STDOUT:" instead of "[STDOUT]")
 * - Time-based cleanup of old rotated files
 * - Per-instance removal from cache on close
 */
public class LogFileWriter {
    private static final Logger LOG = Logger.getInstance(LogFileWriter.class);
    private static final ConcurrentHashMap<String, LogFileWriter> instances = new ConcurrentHashMap<>();
    private static final DateTimeFormatter TIMESTAMP_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");

    private final String basePath;
    private final LogFileSettings settings;
    private final String instanceKey;
    private final ReentrantLock writeLock = new ReentrantLock();
    private PrintWriter writer;
    private Path currentLogFile;
    private volatile boolean initialized = false;

    private LogFileWriter(String basePath, LogFileSettings settings, String instanceKey) {
        this.basePath = basePath;
        this.settings = settings;
        this.instanceKey = instanceKey;
    }

    public static LogFileWriter getInstance(String basePath, LogFileSettings settings) {
        if (basePath == null) {
            return null;
        }
        String key = basePath + "_" + settings.getLogFilePath();
        return instances.computeIfAbsent(key, k -> new LogFileWriter(basePath, settings, k));
    }

    public void writeConsoleOutput(String text, ConsoleViewContentType contentType) {
        if (!settings.isEnabled()) {
            return;
        }
        if (text == null || text.isEmpty()) {
            return;
        }

        writeLock.lock();
        try {
            if (!initialized) {
                initializeWriter();
                cleanupOldFiles();
            }

            if (writer != null) {
                writeLines(text, contentType);
                writer.flush();

                if (settings.isAutoRotate() && shouldRotate()) {
                    rotateLogFile();
                }
            }
        } catch (Exception e) {
            LOG.warn("Failed to write to console log file", e);
        } finally {
            writeLock.unlock();
        }
    }

    private void initializeWriter() throws IOException {
        Path projectPath = Paths.get(basePath);
        currentLogFile = projectPath.resolve(settings.getLogFilePath());

        Files.createDirectories(currentLogFile.getParent());

        writer = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(currentLogFile.toFile(), true),
                settings.getEncoding()
        ));

        initialized = true;
        LOG.info("Console log file writer initialized: " + currentLogFile);
    }

    private void writeLines(String text, ConsoleViewContentType contentType) {
        if (settings.isAppendTimestamp()) {
            String timestamp = LocalDateTime.now().format(TIMESTAMP_FORMAT);
            String typeTag = getContentTypeTag(contentType);
            // Handle multi-line: prefix each line with timestamp and type
            String[] lines = text.split("\n", -1);
            for (int i = 0; i < lines.length; i++) {
                String line = lines[i];
                // Skip trailing empty line from split (the text often ends with \n)
                if (i == lines.length - 1 && line.isEmpty()) {
                    break;
                }
                writer.println(timestamp + " " + typeTag + " " + line);
            }
        } else {
            writer.print(text);
        }
    }

    private String getContentTypeTag(ConsoleViewContentType contentType) {
        if (contentType == ConsoleViewContentType.ERROR_OUTPUT) {
            return "ERROR:";
        } else if (contentType == ConsoleViewContentType.SYSTEM_OUTPUT) {
            return "SYSTEM:";
        } else if (contentType == ConsoleViewContentType.USER_INPUT) {
            return "INPUT:";
        } else {
            return "STDOUT:";
        }
    }

    private boolean shouldRotate() {
        try {
            return Files.size(currentLogFile) > settings.getMaxFileSize();
        } catch (IOException e) {
            LOG.warn("Failed to check log file size", e);
            return false;
        }
    }

    private void rotateLogFile() throws IOException {
        if (writer != null) {
            writer.close();
        }

        // Delete the oldest file if it exists
        Path oldest = getRotatedFileName(settings.getMaxFiles());
        if (Files.exists(oldest)) {
            Files.delete(oldest);
        }

        // Shift existing rotated files
        for (int i = settings.getMaxFiles() - 1; i > 0; i--) {
            Path oldFile = getRotatedFileName(i);
            Path newFile = getRotatedFileName(i + 1);
            if (Files.exists(oldFile)) {
                Files.move(oldFile, newFile, StandardCopyOption.REPLACE_EXISTING);
            }
        }

        // Move current file to .1
        Path rotatedFile = getRotatedFileName(1);
        Files.move(currentLogFile, rotatedFile, StandardCopyOption.REPLACE_EXISTING);

        // Reinitialize writer with new file
        writer = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(currentLogFile.toFile(), false),
                settings.getEncoding()
        ));

        LOG.info("Log file rotated: " + currentLogFile);
    }

    /**
     * Clean up rotated log files older than maxAgeDays.
     */
    private void cleanupOldFiles() {
        int maxAgeDays = settings.getMaxAgeDays();
        if (maxAgeDays <= 0 || currentLogFile == null) {
            return;
        }

        try {
            Instant cutoff = Instant.now().minus(maxAgeDays, ChronoUnit.DAYS);
            for (int i = 1; i <= settings.getMaxFiles(); i++) {
                Path rotated = getRotatedFileName(i);
                if (Files.exists(rotated)) {
                    Instant lastModified = Files.getLastModifiedTime(rotated).toInstant();
                    if (lastModified.isBefore(cutoff)) {
                        Files.delete(rotated);
                        LOG.info("Cleaned up old log file: " + rotated);
                    }
                }
            }
            // Also check the main log file
            if (Files.exists(currentLogFile)) {
                Instant lastModified = Files.getLastModifiedTime(currentLogFile).toInstant();
                if (lastModified.isBefore(cutoff)) {
                    // Truncate instead of delete since we're about to write to it
                    new FileOutputStream(currentLogFile.toFile()).close();
                    LOG.info("Truncated stale main log file: " + currentLogFile);
                }
            }
        } catch (IOException e) {
            LOG.warn("Failed to clean up old log files", e);
        }
    }

    private Path getRotatedFileName(int index) {
        String fileName = currentLogFile.getFileName().toString();
        return currentLogFile.getParent().resolve(fileName + "." + index);
    }

    public void close() {
        writeLock.lock();
        try {
            if (writer != null) {
                writer.close();
                writer = null;
            }
            initialized = false;
        } finally {
            writeLock.unlock();
        }
    }

    /**
     * Close and remove a specific instance from the cache.
     * Call this when a project is closed to prevent memory leaks.
     */
    public void closeAndRemove() {
        close();
        instances.remove(instanceKey);
    }

    /**
     * Close and remove all instances for a given project base path.
     */
    public static void closeForProject(String basePath) {
        if (basePath == null) {
            return;
        }
        instances.entrySet().removeIf(entry -> {
            if (entry.getKey().startsWith(basePath + "_")) {
                entry.getValue().close();
                return true;
            }
            return false;
        });
    }

    public static void closeAll() {
        instances.values().forEach(LogFileWriter::close);
        instances.clear();
    }
}
