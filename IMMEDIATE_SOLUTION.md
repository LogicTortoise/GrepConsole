# 立即解决方案

## 当前状态
- ✅ 插件已成功构建并包含所有新功能
- ✅ LogFileWriter, LogFileSettings, ToggleLogFileAction 类都已编译
- ✅ plugin.xml 中菜单配置正确
- ❌ UI中没有显示菜单项

## 可能的原因
1. **缓存问题** - GoLand可能缓存了旧版本
2. **版本混淆** - 可能同时安装了官方版本和我们的版本
3. **菜单组权限** - ToolsMenu 组可能有权限限制

## 立即解决步骤

### 步骤1：强制清除缓存
```bash
# 关闭GoLand
# 删除插件缓存（可选，谨慎操作）
rm -rf ~/Library/Caches/JetBrains/GoLand*/plugins-sandbox/
rm -rf ~/Library/Application\ Support/JetBrains/GoLand*/plugins/GrepConsole*
```

### 步骤2：完全重新安装
1. 确保GoLand完全关闭
2. 手动删除任何已安装的GrepConsole插件
3. 重启GoLand
4. 安装我们构建的版本
5. 再次重启

### 步骤3：验证安装
安装后验证：
```
Preferences → Plugins → "Grep Console" → 版本应显示 "13.3.0-IJ2023.3"
```

### 步骤4：查找功能
优先顺序查找：
1. `Tools` 菜单直接查找 "Toggle Console Log File Recording"
2. `Find Action` (Cmd+Shift+A) 搜索该功能
3. `Tools` → `Grep Console` 子菜单查找

## 备选解决方案

如果菜单仍然不出现，我们可以：

### 方案A：添加快捷键
为功能添加键盘快捷键，不依赖菜单

### 方案B：通过代码直接启用
在控制台运行代码片段直接启用功能

### 方案C：修改为自动启用
修改代码使日志记录功能默认启用，无需手动切换

## 下一步行动

请先尝试完整的重新安装步骤。如果还是不行，告诉我：

1. 插件版本号是否正确（13.3.0-IJ2023.3）
2. Find Action 中是否能找到我们的功能
3. Tools菜单中的完整内容截图

这样我可以提供更精确的解决方案。

## 快速测试方法

最快验证方法：
1. 打开任意Go项目
2. 在项目根目录手动创建 `logs` 文件夹
3. 运行任何产生控制台输出的命令
4. 如果功能正常工作，应该会在 `logs/console.log` 中看到输出

如果文件没有被创建，说明功能确实没有被激活。