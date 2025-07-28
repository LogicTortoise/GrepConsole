package krasa.grepconsole.integration;

import com.intellij.execution.ui.ConsoleViewContentType;
import com.intellij.openapi.project.Project;
import com.intellij.testFramework.fixtures.BasePlatformTestCase;
import krasa.grepconsole.filter.MainInputFilter;
import krasa.grepconsole.logfile.LogFileWriter;
import krasa.grepconsole.model.LogFileSettings;
import krasa.grepconsole.model.Profile;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

/**
 * 集成测试：验证日志文件记录功能
 */
public class LogFileIntegrationTest extends BasePlatformTestCase {
    
    public void testLogFileSettingsDefaults() {
        LogFileSettings settings = new LogFileSettings();
        
        // 验证默认值
        assertTrue("日志记录应该默认启用", settings.isEnabled());
        assertEquals("默认日志路径", "logs/console.log", settings.getLogFilePath());
        assertTrue("自动轮转应该默认启用", settings.isAutoRotate());
        assertEquals("默认最大文件大小", 10 * 1024 * 1024, settings.getMaxFileSize());
    }
    
    public void testLogFileWriterCreation() throws Exception {
        // 创建临时项目目录
        File tempDir = createTempDirectory();
        
        try {
            LogFileSettings settings = new LogFileSettings();
            settings.setLogFilePath("test-logs/console.log");
            
            // 模拟项目
            Project mockProject = getProject();
            
            // 创建LogFileWriter实例
            LogFileWriter writer = LogFileWriter.getInstance(mockProject, settings);
            assertNotNull("LogFileWriter应该被成功创建", writer);
            
            // 测试写入功能
            String testText = "Test log message from integration test";
            writer.writeConsoleOutput(testText, ConsoleViewContentType.NORMAL_OUTPUT);
            
            // 验证文件是否被创建和写入
            // 注意：由于使用mock project，这里主要验证代码不会崩溃
            
        } finally {
            // 清理
            deleteDirectory(tempDir);
        }
    }
    
    public void testMainInputFilterIntegration() {
        // 创建MainInputFilter实例
        Profile profile = new Profile();
        MainInputFilter filter = new MainInputFilter(profile, List.of());
        
        // 初始化filter（模拟正常的插件加载过程）
        // 注意：在测试环境中，某些组件可能不可用
        
        // 测试applyFilter方法
        String testInput = "Test console output";
        var result = filter.applyFilter(testInput, ConsoleViewContentType.NORMAL_OUTPUT);
        
        // 验证过滤器没有崩溃
        assertNotNull("过滤器应该返回结果（即使是null）", result);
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