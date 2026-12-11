package seunggabi.windowtabs;

import com.intellij.ide.util.PropertiesComponent;
import com.intellij.openapi.actionSystem.ActionUpdateThread;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.project.DumbAwareToggleAction;
import com.intellij.openapi.util.SystemInfo;

/** Window → Stack Project Windows: keep every project window at the same place and size (on by default). */
public final class Toggle extends DumbAwareToggleAction {
  private static final String KEY = "windowtabs.stack";

  static void load() {
    Sync.on = PropertiesComponent.getInstance().getBoolean(KEY, true);
  }

  @Override public boolean isSelected(AnActionEvent e) {
    return Sync.on;
  }

  @Override public void setSelected(AnActionEvent e, boolean state) {
    Sync.on = state;
    PropertiesComponent.getInstance().setValue(KEY, state, true);
    if (state) Stack.restack(); // windows moved while it was off: line them up again behind the current one
  }

  @Override public void update(AnActionEvent e) {
    super.update(e);
    e.getPresentation().setEnabledAndVisible(!SystemInfo.isMac);
  }

  @Override public ActionUpdateThread getActionUpdateThread() {
    return ActionUpdateThread.BGT;
  }
}
