package krasa.grepconsole.logfile;

import com.intellij.execution.ui.ConsoleViewContentType;
import krasa.grepconsole.model.LogFileSettings;
import org.junit.Test;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import static org.junit.Assert.*;

/**
 * Test for LogFileWriter functionality
 */
public class LogFileWriterTest {
    
    @Test
    public void testLogFileSettingsDefaults() {
        LogFileSettings settings = new LogFileSettings();
        
        // Test default values
        assertFalse("Log file recording should be disabled by default", settings.isEnabled());
        assertEquals("Default log file path", "logs/console.log", settings.getLogFilePath());
        assertTrue("Auto rotate should be enabled by default", settings.isAutoRotate());
        assertEquals("Default max file size", 10 * 1024 * 1024, settings.getMaxFileSize());
        assertEquals("Default max files", 5, settings.getMaxFiles());
        assertEquals("Default encoding", "UTF-8", settings.getEncoding());
        assertTrue("Timestamp should be appended by default", settings.isAppendTimestamp());
    }
    
    @Test
    public void testLogFileSettingsConfiguration() {
        LogFileSettings settings = new LogFileSettings();
        
        // Test setters
        settings.setEnabled(true);
        settings.setLogFilePath("custom/path/test.log");
        settings.setAutoRotate(false);
        settings.setMaxFileSize(5 * 1024 * 1024);
        settings.setMaxFiles(3);
        settings.setEncoding("ISO-8859-1");
        settings.setAppendTimestamp(false);
        
        // Test getters
        assertTrue("Log file recording should be enabled", settings.isEnabled());
        assertEquals("Custom log file path", "custom/path/test.log", settings.getLogFilePath());
        assertFalse("Auto rotate should be disabled", settings.isAutoRotate());
        assertEquals("Custom max file size", 5 * 1024 * 1024, settings.getMaxFileSize());
        assertEquals("Custom max files", 3, settings.getMaxFiles());
        assertEquals("Custom encoding", "ISO-8859-1", settings.getEncoding());
        assertFalse("Timestamp should not be appended", settings.isAppendTimestamp());
    }
    
    // Note: More comprehensive tests would require a mock Project
    // and would test actual file writing functionality
}