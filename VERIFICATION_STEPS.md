# 验证GrepConsole插件是否为修改版本

## 步骤1：检查插件版本

1. 在GoLand中，进入 `Preferences` → `Plugins`
2. 找到 "Grep Console" 插件
3. 查看版本号，应该显示 **13.3.0-IJ2023.3**
4. 如果版本号不匹配，说明安装的是官方版本

## 步骤2：检查菜单位置

我们添加的菜单项应该在：
- **主路径**: `Tools` → `Grep Console` → `Toggle Console Log File Recording`
- **备选位置**: 可能在Tools菜单的其他位置

请检查以下位置：
1. `Tools` 主菜单下直接查找
2. `Tools` → `Grep Console` 子菜单
3. `View` → `Tool Windows` 附近

## 步骤3：手动验证功能代码

如果菜单项不存在，可能是plugin.xml配置问题。让我们手动检查：

### 检查编译后的plugin.xml
查看构建后的文件：`build/resources/main/META-INF/plugin.xml`

应该包含这行：
```xml
<action id="GrepConsole.ToggleLogFile" 
        class="krasa.grepconsole.action.ToggleLogFileAction"
        text="Toggle Console Log File Recording"
        description="Enable/disable console output recording to log file"
        icon="/krasa/grepconsole/icons/tail.svg">
    <add-to-group group-id="GrepConsole.ToolsMenu" anchor="last"/>
</action>
```

## 步骤4：重新安装修改版本

如果确认安装的不是我们的版本：

1. **卸载当前插件**:
   - `Preferences` → `Plugins`
   - 找到 "Grep Console"，点击齿轮图标 → `Uninstall`
   - 重启GoLand

2. **安装我们构建的版本**:
   - `Preferences` → `Plugins`
   - 齿轮图标 → `Install Plugin from Disk...`
   - 选择: `/Users/bytedance/program/golang/lark/src/code.byted.org/github/GrepConsole/build/distributions/GrepConsole-13.3.0-IJ2023.3.zip`
   - 重启GoLand

## 步骤5：验证功能是否工作

安装正确版本后：

1. **查找菜单项**: `Tools` → `Grep Console` → `Toggle Console Log File Recording`
2. **测试功能**:
   - 点击菜单项启用
   - 在终端运行: `go version`
   - 检查项目根目录是否出现 `logs/console.log` 文件
   - 文件内容应该包含刚才的命令输出

## 步骤6：备选验证方法

如果仍然找不到菜单，可以通过以下方式验证代码是否被加载：

1. **查看GoLand日志**:
   - `Help` → `Show Log in Finder/Explorer`
   - 查看 `idea.log` 文件，搜索 "LogFileWriter" 或 "ToggleLogFileAction"

2. **手动触发功能** (高级用户):
   - 打开 `Find Action` (Cmd+Shift+A / Ctrl+Shift+A)
   - 搜索 "Toggle Console Log File Recording"
   - 如果找到，说明功能已加载但菜单配置有问题

## 可能的问题和解决方案

### 问题1：版本不匹配
**解决**: 确保卸载官方版本，安装我们构建的版本

### 问题2：菜单组不存在
**原因**: GrepConsole.ToolsMenu 组可能不存在
**解决**: 修改 plugin.xml，将菜单添加到 Tools 主菜单

### 问题3：类找不到
**原因**: ToggleLogFileAction.java 没有被正确编译
**解决**: 重新构建插件，确保所有新文件都被包含

### 问题4：权限问题
**原因**: 插件没有正确的权限配置
**解决**: 检查 plugin.xml 中的权限设置

## 下一步行动

请按照以上步骤检查，并告诉我：
1. 当前安装的插件版本号
2. 是否能在 Find Action 中找到我们的功能
3. GoLand 日志中是否有相关错误信息

这样我可以帮你进一步诊断和解决问题。