package krasa.grepconsole.logfile;

import com.intellij.execution.ui.ConsoleViewContentType;
import com.intellij.openapi.diagnostic.Logger;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFile;
import krasa.grepconsole.model.LogFileSettings;

import java.io.*;
import java.nio.file.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Handles writing console output to log files with tail-like functionality
 */
public class LogFileWriter {
    private static final Logger LOG = Logger.getInstance(LogFileWriter.class);
    private static final ConcurrentHashMap<String, LogFileWriter> instances = new ConcurrentHashMap<>();
    private static final SimpleDateFormat TIMESTAMP_FORMAT = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
    
    private final Project project;
    private final LogFileSettings settings;
    private final ReentrantLock writeLock = new ReentrantLock();
    private PrintWriter writer;
    private Path currentLogFile;
    private volatile boolean initialized = false;
    
    private LogFileWriter(Project project, LogFileSettings settings) {
        this.project = project;
        this.settings = settings;
    }
    
    public static LogFileWriter getInstance(Project project, LogFileSettings settings) {
        String key = project.getBasePath() + "_" + settings.getLogFilePath();
        return instances.computeIfAbsent(key, k -> new LogFileWriter(project, settings));
    }
    
    public void writeConsoleOutput(String text, ConsoleViewContentType contentType) {
        // Always write if text is valid (enabled by default)
        if (text == null || text.isEmpty()) {
            return;
        }
        
        writeLock.lock();
        try {
            if (!initialized) {
                initializeWriter();
            }
            
            if (writer != null) {
                writeWithTimestamp(text, contentType);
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
        if (project.getBasePath() == null) {
            LOG.warn("Project base path is null, cannot initialize log file writer");
            return;
        }
        
        Path projectPath = Paths.get(project.getBasePath());
        currentLogFile = projectPath.resolve(settings.getLogFilePath());
        
        // Create parent directories if they don't exist
        Files.createDirectories(currentLogFile.getParent());
        
        // Create or append to the log file
        writer = new PrintWriter(new OutputStreamWriter(
            new FileOutputStream(currentLogFile.toFile(), true), 
            settings.getEncoding()
        ));
        
        initialized = true;
        LOG.info("Console log file writer initialized: " + currentLogFile);
    }
    
    private void writeWithTimestamp(String text, ConsoleViewContentType contentType) {
        if (settings.isAppendTimestamp()) {
            String timestamp = TIMESTAMP_FORMAT.format(new Date());
            String contentTypeInfo = getContentTypeInfo(contentType);
            writer.printf("[%s] %s %s%n", timestamp, contentTypeInfo, text.trim());
        } else {
            writer.print(text);
        }
    }
    
    private String getContentTypeInfo(ConsoleViewContentType contentType) {
        if (contentType == ConsoleViewContentType.ERROR_OUTPUT) {
            return "[ERROR]";
        } else if (contentType == ConsoleViewContentType.SYSTEM_OUTPUT) {
            return "[SYSTEM]";
        } else if (contentType == ConsoleViewContentType.USER_INPUT) {
            return "[INPUT]";
        } else {
            return "[STDOUT]";
        }
    }
    
    private boolean shouldRotate() {
        if (!settings.isAutoRotate()) {
            return false;
        }
        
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
        
        // Rotate existing files
        for (int i = settings.getMaxFiles() - 1; i > 0; i--) {
            Path oldFile = getRotatedFileName(i);
            Path newFile = getRotatedFileName(i + 1);
            
            if (Files.exists(oldFile)) {
                if (Files.exists(newFile)) {
                    Files.delete(newFile);
                }
                Files.move(oldFile, newFile);
            }
        }
        
        // Move current file to .1
        Path rotatedFile = getRotatedFileName(1);
        if (Files.exists(rotatedFile)) {
            Files.delete(rotatedFile);
        }
        Files.move(currentLogFile, rotatedFile);
        
        // Reinitialize writer with new file
        writer = new PrintWriter(new OutputStreamWriter(
            new FileOutputStream(currentLogFile.toFile(), false), 
            settings.getEncoding()
        ));
        
        LOG.info("Log file rotated: " + currentLogFile);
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
    
    public static void closeAll() {
        instances.values().forEach(LogFileWriter::close);
        instances.clear();
    }
}