// 简单测试LogFileSettings类
import krasa.grepconsole.model.LogFileSettings;

public class SimpleTest {
    public static void main(String[] args) {
        System.out.println("=== 测试LogFileSettings ===");
        
        LogFileSettings settings = new LogFileSettings();
        System.out.println("默认启用状态: " + settings.isEnabled());
        System.out.println("默认路径: " + settings.getLogFilePath());
        System.out.println("默认最大文件大小: " + settings.getMaxFileSize());
        
        if (settings.isEnabled()) {
            System.out.println("✅ LogFileSettings默认启用成功");
        } else {
            System.out.println("❌ LogFileSettings没有默认启用");
        }
        
        System.out.println("\n=== 测试完成 ===");
    }
}