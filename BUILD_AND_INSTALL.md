# GrepConsole 插件构建和安装指南

## 前置要求

### 安装Java 17
由于当前系统缺少Java环境，需要先安装Java 17：

#### macOS 安装Java
```bash
# 使用Homebrew安装
brew install openjdk@17

# 设置环境变量
echo 'export JAVA_HOME=$(/usr/libexec/java_home -v17)' >> ~/.zshrc
echo 'export PATH="$JAVA_HOME/bin:$PATH"' >> ~/.zshrc
source ~/.zshrc
```

或者直接从Oracle官网下载：
- 访问 https://www.oracle.com/java/technologies/downloads/#java17
- 下载并安装适合macOS的Java 17 JDK

## 构建插件

### 1. 验证Java环境
```bash
java -version
# 应该显示Java 17.x.x版本信息
```

### 2. 构建插件JAR包
在项目根目录执行：
```bash
# 使用Gradle构建插件
./gradlew buildPlugin

# 如果上面命令失败，尝试：
./gradlew clean buildPlugin
```

### 3. 查找生成的插件包
构建成功后，插件JAR包位于：
```
build/distributions/GrepConsole-[version].zip
```

## 安装到GoLand

### 方法1：通过GoLand界面安装
1. 打开GoLand
2. 进入 `Preferences/Settings` (macOS: `Cmd+,`, Windows/Linux: `Ctrl+Alt+S`)
3. 选择 `Plugins`
4. 点击齿轮图标 ⚙️ → `Install Plugin from Disk...`
5. 选择构建生成的ZIP文件: `build/distributions/GrepConsole-[version].zip`
6. 点击 `OK` 安装
7. 重启GoLand

### 方法2：命令行安装（如果支持）
```bash
# 复制插件到GoLand插件目录（路径可能因版本而异）
cp build/distributions/GrepConsole-*.zip ~/Library/Application\ Support/JetBrains/GoLand*/plugins/
```

## 验证安装

### 1. 检查插件是否加载
1. 重启GoLand后，进入 `Preferences` → `Plugins`
2. 在已安装插件列表中应该看到 "Grep Console"
3. 确保插件已启用（复选框勾选）

### 2. 测试日志文件功能
1. 打开任意Go项目
2. 菜单栏选择：`Tools` → `Grep Console` → `Toggle Console Log File Recording`
3. 应该看到通知："Console log file recording enabled..."
4. 运行go build或go test等命令
5. 检查项目根目录是否生成了 `logs/console.log` 文件

## 故障排除

### 构建失败
如果构建过程中遇到问题：

1. **Java版本问题**
   ```bash
   # 确认Java版本
   java -version
   javac -version
   ```

2. **权限问题**
   ```bash
   # 给gradlew执行权限
   chmod +x gradlew
   ```

3. **依赖下载问题**
   ```bash
   # 清理并重新构建
   ./gradlew clean
   ./gradlew build --refresh-dependencies
   ```

4. **网络问题**
   如果在国内网络环境下载依赖较慢，可以配置镜像：
   ```bash
   # 编辑 ~/.gradle/gradle.properties
   echo "systemProp.https.proxyHost=mirrors.tencent.com" >> ~/.gradle/gradle.properties
   echo "systemProp.https.proxyPort=443" >> ~/.gradle/gradle.properties
   ```

### 安装失败
如果插件安装失败：

1. **检查GoLand版本兼容性**
   - 查看 `gradle.properties` 中的 `platformVersion`
   - 确保你的GoLand版本在支持范围内

2. **手动安装**
   - 解压ZIP文件到GoLand插件目录
   - 重启GoLand

3. **日志检查**
   - 查看GoLand的 `idea.log` 文件获取详细错误信息
   - macOS路径: `~/Library/Logs/JetBrains/GoLand*/idea.log`

## 使用说明

安装成功后，参考以下文档：
- `README_LOG_FILE_FEATURE.md` - 功能详细说明
- `demo_log_feature.md` - 快速使用演示
- `INTEGRATION_TEST.md` - 完整测试指南

## 快速验证

最简单的验证方式：
1. 在GoLand中打开任意Go项目
2. 菜单：Tools → Grep Console → Toggle Console Log File Recording
3. 在终端运行：`go version`
4. 检查项目根目录是否出现 `logs/console.log` 文件并包含输出内容

如果以上步骤都成功，说明插件安装和功能都正常工作！