# 日志文件功能演示

## 快速开始

### 1. 启用日志记录功能

在IntelliJ IDEA中：
1. 打开任意项目
2. 菜单栏选择：`Tools` → `Grep Console` → `Toggle Console Log File Recording`
3. 看到通知提示功能已启用

### 2. 产生一些控制台输出

运行以下任意操作来产生控制台输出：
- 编译项目：`Build` → `Rebuild Project`
- 运行测试：`Run` → `Run All Tests`
- 执行Gradle任务：`./gradlew build`
- 运行任何main方法

### 3. 查看生成的日志文件

导航到项目根目录，应该看到：
```
project-root/
├── logs/
│   └── console.log
└── ...
```

### 4. 查看日志内容

打开 `logs/console.log`，应该看到类似内容：
```
[2024-07-28 14:30:25.123] [STDOUT] > Task :compileJava
[2024-07-28 14:30:25.456] [STDOUT] > Task :processResources NO-SOURCE
[2024-07-28 14:30:25.789] [STDOUT] > Task :classes
[2024-07-28 14:30:26.012] [STDOUT] > Task :jar
[2024-07-28 14:30:26.234] [STDOUT] BUILD SUCCESSFUL in 2s
[2024-07-28 14:30:26.456] [ERROR] Some error message if any
```

### 5. 为AI编码工具准备日志

现在你的控制台日志已经保存在本地文件中，可以：
- 将日志文件内容复制给AI工具分析
- 使用AI工具读取日志文件路径
- 设置AI工具监控logs目录的文件变化

## 常见用法示例

### 调试Go远程开发
```bash
# 在GoLand中连接远程服务器进行调试
# 所有的调试输出都会被自动记录到logs/console.log
# AI工具可以实时分析这些日志来帮助调试
```

### 构建失败分析
```bash
# 执行构建任务
./gradlew build

# 检查logs/console.log获取详细的错误信息
# 可以将此文件内容提供给AI进行错误分析
```

### 测试结果记录
```bash
# 运行测试套件
./gradlew test

# 所有测试输出和结果都会被记录
# 便于后续分析测试失败原因
```

## 高级配置

如果需要自定义配置，可以通过代码修改：

```java
// 获取插件状态
PluginState state = GrepConsoleApplicationComponent.getInstance().getState();
LogFileSettings settings = state.getLogFileSettings();

// 自定义配置
settings.setEnabled(true);
settings.setLogFilePath("custom/path/debug.log");
settings.setMaxFileSize(20 * 1024 * 1024); // 20MB
settings.setMaxFiles(10);
settings.setAppendTimestamp(true);
```

## 故障排除

### 日志文件未生成
- 确认功能已启用（菜单中看到"enabled"提示）
- 检查项目根目录是否有写入权限
- 查看IntelliJ IDEA的错误日志

### 日志内容不完整
- 确认控制台确实有输出
- 检查是否有磁盘空间
- 重启IDE后重新尝试

### 性能问题
- 如果遇到性能问题，可以临时禁用功能
- 考虑调整文件轮转设置
- 监控磁盘空间使用情况

## 与AI工具集成建议

### 1. 实时监控模式
设置AI工具监控 `logs/console.log` 文件变化：
```bash
tail -f logs/console.log | ai-tool-cli
```

### 2. 批量分析模式
将完整的日志文件提供给AI工具：
```bash
ai-tool analyze logs/console.log
```

### 3. 错误专项分析
过滤错误信息给AI分析：
```bash
grep "\[ERROR\]" logs/console.log | ai-tool-cli
```

这样就完成了控制台日志的本地持久化，为AI编码工具提供了丰富的上下文信息！