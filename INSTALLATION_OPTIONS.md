# GrepConsole 插件安装选项

由于当前环境缺少Java 17，无法直接构建插件。以下是几种安装方式：

## 选项1：安装Java后构建（推荐）

### 1. 安装Java 17
```bash
# macOS使用Homebrew
brew install openjdk@17

# 设置环境变量
echo 'export JAVA_HOME=$(/usr/libexec/java_home -v17)' >> ~/.zshrc
source ~/.zshrc
```

### 2. 构建插件
```bash
# 在项目根目录执行
./gradlew buildPlugin
```

### 3. 安装到GoLand
生成的插件位于：`build/distributions/GrepConsole-13.3.0-IJ2023.3.zip`

## 选项2：使用原版插件+手动修改

如果你急需使用，可以：

### 1. 先安装原版GrepConsole
- 在GoLand中：`Preferences` → `Plugins` → 搜索"Grep Console"
- 安装官方版本

### 2. 手动添加日志文件功能
由于插件是开源的，你可以：
- Fork原项目：https://github.com/krasa/GrepConsole
- 应用我们的修改
- 在GitHub Actions中构建

## 选项3：使用CI/CD构建

### 1. 创建GitHub仓库
```bash
# 创建新的GitHub仓库并推送代码
git init
git add .
git commit -m "Add log file recording feature"
git remote add origin YOUR_GITHUB_REPO
git push -u origin main
```

### 2. 使用GitHub Actions构建
创建 `.github/workflows/build.yml`:

```yaml
name: Build Plugin
on: [push]
jobs:
  build:
    runs-on: ubuntu-latest
    steps:
    - uses: actions/checkout@v3
    - uses: actions/setup-java@v3
      with:
        java-version: '17'
        distribution: 'temurin'
    - run: chmod +x gradlew
    - run: ./gradlew buildPlugin
    - uses: actions/upload-artifact@v3
      with:
        name: plugin
        path: build/distributions/*.zip
```

## 选项4：Docker构建

如果你有Docker，可以在容器中构建：

```bash
# 创建Dockerfile
cat > Dockerfile << 'EOF'
FROM openjdk:17-jdk-slim
WORKDIR /app
COPY . .
RUN chmod +x gradlew
RUN ./gradlew buildPlugin
EOF

# 构建
docker build -t grepconsole-builder .
docker run --rm -v $(pwd)/build:/app/build grepconsole-builder
```

## 最简单的方案：本地Java安装

推荐使用选项1，因为：
1. 只需要安装一次Java
2. 可以直接在本机构建
3. 便于后续修改和调试

安装Java 17后，执行：
```bash
./gradlew buildPlugin
```

生成的插件文件：`build/distributions/GrepConsole-13.3.0-IJ2023.3.zip`

## 安装到GoLand的统一步骤

无论使用哪种方式获得插件ZIP文件，安装步骤都相同：

1. 打开GoLand
2. `Preferences/Settings` → `Plugins`
3. 齿轮图标 → `Install Plugin from Disk...`
4. 选择ZIP文件
5. 重启GoLand

## 验证安装

安装后验证：
1. 菜单中应该有：`Tools` → `Grep Console` → `Toggle Console Log File Recording`
2. 启用后运行任何命令，检查项目根目录是否生成 `logs/console.log`

## 获取帮助

如果遇到问题：
1. 查看 `BUILD_AND_INSTALL.md` 详细构建指南
2. 检查GoLand的 `idea.log` 错误日志
3. 确认GoLand版本兼容性（需要2023.3+）

建议先尝试选项1（安装Java后构建），这是最直接可靠的方式。