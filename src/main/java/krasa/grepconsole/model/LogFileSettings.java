package krasa.grepconsole.model;

/**
 * Settings for console log file recording functionality
 * @author Generated
 */
public class LogFileSettings extends DomainObject {
    
    private boolean enabled = true;
    private String logFilePath = "logs/console.log";
    private boolean autoRotate = true;
    private long maxFileSize = 10 * 1024 * 1024; // 10MB
    private int maxFiles = 5;
    private String encoding = "UTF-8";
    private boolean appendTimestamp = true;
    
    public boolean isEnabled() {
        return enabled;
    }
    
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
    
    public String getLogFilePath() {
        return logFilePath;
    }
    
    public void setLogFilePath(String logFilePath) {
        this.logFilePath = logFilePath;
    }
    
    public boolean isAutoRotate() {
        return autoRotate;
    }
    
    public void setAutoRotate(boolean autoRotate) {
        this.autoRotate = autoRotate;
    }
    
    public long getMaxFileSize() {
        return maxFileSize;
    }
    
    public void setMaxFileSize(long maxFileSize) {
        this.maxFileSize = maxFileSize;
    }
    
    public int getMaxFiles() {
        return maxFiles;
    }
    
    public void setMaxFiles(int maxFiles) {
        this.maxFiles = maxFiles;
    }
    
    public String getEncoding() {
        return encoding;
    }
    
    public void setEncoding(String encoding) {
        this.encoding = encoding;
    }
    
    public boolean isAppendTimestamp() {
        return appendTimestamp;
    }
    
    public void setAppendTimestamp(boolean appendTimestamp) {
        this.appendTimestamp = appendTimestamp;
    }
}