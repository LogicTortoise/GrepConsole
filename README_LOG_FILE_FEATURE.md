# Console Log File Recording Feature

这是为GrepConsole插件新增的日志文件记录功能，可以将控制台输出以tail方式写入到本地日志文件中。

## 功能概述

- **自动记录控制台输出**：拦截所有经过控制台的日志并写入文件
- **Tail方式写入**：实时追加写入，类似 `tail -f` 命令
- **默认配置**：日志文件默认保存在项目根目录的 `logs/console.log`
- **时间戳支持**：每行日志自动添加时间戳和内容类型标识
- **文件轮转**：支持自动文件轮转，防止日志文件过大
- **线程安全**：支持多线程并发写入

## 使用方法

### 1. 启用/禁用日志记录

通过菜单 `Tools > Grep Console > Toggle Console Log File Recording` 来启用或禁用日志文件记录功能。

### 2. 配置选项

日志记录功能提供以下配置选项（当前通过代码配置，未来可扩展到UI）：

```java
LogFileSettings settings = new LogFileSettings();
settings.setEnabled(true);                    // 启用日志记录
settings.setLogFilePath("logs/console.log");  // 日志文件路径（相对于项目根目录）
settings.setAutoRotate(true);                 // 启用文件轮转
settings.setMaxFileSize(10 * 1024 * 1024);    // 最大文件大小：10MB
settings.setMaxFiles(5);                      // 最大文件数量：5个
settings.setEncoding("UTF-8");                // 文件编码
settings.setAppendTimestamp(true);            // 添加时间戳
```

### 3. 日志文件格式

启用时间戳时，日志文件格式如下：
```
[2024-07-28 14:30:25.123] [STDOUT] Building project...
[2024-07-28 14:30:25.456] [ERROR] Build failed: compilation error
[2024-07-28 14:30:25.789] [SYSTEM] Build process terminated
```

不启用时间戳时，直接记录原始控制台输出。

## 技术实现

### 架构设计

1. **LogFileSettings** - 日志文件配置类
2. **LogFileWriter** - 负责实际的文件写入操作，支持文件轮转
3. **MainInputFilter** - 在控制台输入过滤器中集成日志写入功能
4. **ToggleLogFileAction** - 提供用户界面操作

### 核心实现

日志记录功能集成在 `MainInputFilter.applyFilter()` 方法中：

```java
@Override
public List<Pair<String, ConsoleViewContentType>> applyFilter(String text, ConsoleViewContentType contentType) {
    // 写入日志文件（如果启用）
    if (logFileWriter != null && text != null && !text.isEmpty()) {
        logFileWriter.writeConsoleOutput(text, contentType);
    }
    
    // 继续原有的过滤逻辑...
}
```

### 文件轮转机制

当启用自动轮转时：
- 当前日志文件：`console.log`
- 轮转后文件：`console.log.1`, `console.log.2`, ..., `console.log.N`
- 超过最大文件数量时，自动删除最旧的文件

## 使用场景

这个功能特别适用于：

1. **远程调试**：将云服务器的调试输出保存到本地，供AI编码工具分析
2. **日志分析**：保存构建过程、测试结果等控制台输出用于后续分析
3. **问题排查**：持久化保存控制台输出，便于问题复现和调试
4. **CI/CD集成**：在持续集成环境中保存详细的构建日志

## 文件结构

新增的文件：
```
src/main/java/krasa/grepconsole/
├── logfile/
│   └── LogFileWriter.java          # 日志文件写入器
├── model/
│   └── LogFileSettings.java        # 日志文件配置
└── action/
    └── ToggleLogFileAction.java    # 切换日志记录动作
```

## 测试

包含单元测试验证配置类的默认值和设置功能：
```
src/test/java/krasa/grepconsole/
└── logfile/
    └── LogFileWriterTest.java       # 基础功能测试
```

## 注意事项

1. 日志文件路径相对于项目根目录
2. 需要确保有写入权限到指定目录
3. 大量日志输出可能影响性能，建议根据需要配置文件轮转
4. 插件关闭时会自动关闭所有日志文件写入器

## 扩展性

当前实现为基础版本，未来可以扩展：
- UI配置界面
- 更多日志格式选项
- 日志级别过滤
- 压缩轮转文件
- 网络日志传输