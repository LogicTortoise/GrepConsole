package krasa.grepconsole.integration;

import com.intellij.execution.ui.ConsoleViewContentType;
import com.intellij.testFramework.fixtures.BasePlatformTestCase;
import krasa.grepconsole.filter.MainInputFilter;
import krasa.grepconsole.logfile.LogFileWriter;
import krasa.grepconsole.model.LogFileSettings;
import krasa.grepconsole.model.Profile;

import java.io.File;
import java.nio.file.Files;
import java.util.List;

/**
 * Integration test for log file recording feature
 */
public class LogFileIntegrationTest extends BasePlatformTestCase {

    public void testLogFileSettingsDefaults() {
        LogFileSettings settings = new LogFileSettings();

        assertTrue("Log recording should be enabled by default", settings.isEnabled());
        assertEquals("Default log path", "logs/console.log", settings.getLogFilePath());
        assertTrue("Auto rotate should be enabled by default", settings.isAutoRotate());
        assertEquals("Default max file size", 10 * 1024 * 1024, settings.getMaxFileSize());
        assertEquals("Default max age days", 7, settings.getMaxAgeDays());
    }

    public void testLogFileWriterCreation() throws Exception {
        File tempDir = createTempDirectory();

        try {
            LogFileSettings settings = new LogFileSettings();
            settings.setLogFilePath("test-logs/console.log");

            LogFileWriter writer = LogFileWriter.getInstance(tempDir.getAbsolutePath(), settings);
            assertNotNull("LogFileWriter should be created successfully", writer);

            String testText = "Test log message from integration test";
            writer.writeConsoleOutput(testText, ConsoleViewContentType.NORMAL_OUTPUT);

            // Verify file was created
            File logFile = new File(tempDir, "test-logs/console.log");
            assertTrue("Log file should exist", logFile.exists());

            String content = Files.readString(logFile.toPath());
            assertTrue("Log content should contain test message", content.contains(testText));
            // Verify new format (no brackets around type)
            assertTrue("Log should use STDOUT: format", content.contains("STDOUT:"));

            writer.closeAndRemove();
        } finally {
            deleteDirectory(tempDir);
        }
    }

    public void testLogFileDisabledDoesNotWrite() throws Exception {
        File tempDir = createTempDirectory();

        try {
            LogFileSettings settings = new LogFileSettings();
            settings.setEnabled(false);
            settings.setLogFilePath("test-logs/disabled.log");

            LogFileWriter writer = LogFileWriter.getInstance(tempDir.getAbsolutePath(), settings);
            assertNotNull("LogFileWriter should be created", writer);

            writer.writeConsoleOutput("Should not be written", ConsoleViewContentType.NORMAL_OUTPUT);

            File logFile = new File(tempDir, "test-logs/disabled.log");
            assertFalse("Log file should not exist when disabled", logFile.exists());

            writer.closeAndRemove();
        } finally {
            deleteDirectory(tempDir);
        }
    }

    public void testMainInputFilterIntegration() {
        Profile profile = new Profile();
        MainInputFilter filter = new MainInputFilter(profile, List.of());

        String testInput = "Test console output";
        var result = filter.applyFilter(testInput, ConsoleViewContentType.NORMAL_OUTPUT);

        assertNotNull("Filter should return result", result);
    }

    private File createTempDirectory() throws Exception {
        return Files.createTempDirectory("grepconsole-test").toFile();
    }

    private void deleteDirectory(File dir) {
        if (dir.exists()) {
            File[] files = dir.listFiles();
            if (files != null) {
                for (File file : files) {
                    if (file.isDirectory()) {
                        deleteDirectory(file);
                    } else {
                        file.delete();
                    }
                }
            }
            dir.delete();
        }
    }
}
