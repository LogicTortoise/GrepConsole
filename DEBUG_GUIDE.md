# 紧急调试指南

## 立即验证步骤

### 1. 确认插件版本
在GoLand中：
- `Preferences` → `Plugins` → 找到 "Grep Console"
- 版本必须是 **13.3.0-IJ2023.3**
- 如果不是，说明安装的是错误版本

### 2. 检查是否有我们的新类
在插件详情页面，如果有以下任一项，说明是我们的版本：
- 菜单中有 "Toggle Console Log File Recording"
- 或者 Find Action (Cmd+Shift+A) 能搜索到这个功能

### 3. 立即测试方法
```bash
# 在任意Go项目根目录执行
ls -la logs/
```
如果没有logs文件夹，功能确实没有工作。

### 4. 查看GoLand错误日志
```bash
# 查看GoLand日志
tail -f ~/Library/Logs/JetBrains/GoLand*/idea.log | grep -i "logfile\|grepconsole"
```

## 可能的问题

### 问题1: 安装的是官方版本
**解决**: 必须完全卸载后重新安装我们的版本

### 问题2: 代码没有被执行
**原因**: MainInputFilter 可能没有被正确初始化
**解决**: 需要检查 MyConsoleInputFilterProvider

### 问题3: 项目路径问题
**原因**: project.getBasePath() 返回null
**解决**: 需要添加错误处理

### 问题4: 权限问题
**原因**: 无法创建logs目录
**解决**: 检查项目目录权限

## 紧急解决方案

如果上述都不工作，我们可以：

### 方案A: 简化实现
移除所有条件判断，强制写入到固定路径

### 方案B: 添加调试输出
在代码中添加 System.out.println 来验证代码是否被执行

### 方案C: 手动测试
创建一个测试方法直接调用我们的功能

## 下一步行动

请告诉我：
1. 插件版本号是否正确 (13.3.0-IJ2023.3)
2. Find Action 中是否能找到 "Toggle Console Log File Recording"
3. 项目根目录是否存在，是否有写入权限
4. GoLand日志中是否有任何错误信息

基于这些信息，我会提供精确的解决方案。