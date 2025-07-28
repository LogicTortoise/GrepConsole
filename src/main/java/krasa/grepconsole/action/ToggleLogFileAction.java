package krasa.grepconsole.action;

import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.project.Project;
import krasa.grepconsole.model.LogFileSettings;
import krasa.grepconsole.plugin.GrepConsoleApplicationComponent;
import krasa.grepconsole.utils.Notifier;

/**
 * Action to toggle console log file recording
 */
public class ToggleLogFileAction extends MyToggleAction {
    
    @Override
    public boolean isSelected(AnActionEvent e) {
        LogFileSettings settings = GrepConsoleApplicationComponent.getInstance().getState().getLogFileSettings();
        return settings.isEnabled();
    }
    
    @Override
    public void setSelected(AnActionEvent e, boolean state) {
        LogFileSettings settings = GrepConsoleApplicationComponent.getInstance().getState().getLogFileSettings();
        settings.setEnabled(state);
        
        Project project = e.getProject();
        if (project != null) {
            String message;
            if (state) {
                String logPath = project.getBasePath() + "/" + settings.getLogFilePath();
                message = "Console log file recording enabled. Logs will be written to: " + logPath;
            } else {
                message = "Console log file recording disabled.";
            }
            Notifier.notify_InputAndHighlight(project, message);
        }
    }
}