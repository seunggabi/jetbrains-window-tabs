package seunggabi.windowtabs;

import com.intellij.openapi.actionSystem.ActionUpdateThread;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.project.DumbAwareAction;
import com.intellij.openapi.util.SystemInfo;
import com.intellij.openapi.wm.WindowManager;

import javax.swing.JFrame;

/** The Window menu commands of macOS window tabs, for the stacked project windows. */
final class TabActions {
  private TabActions() {}

  private abstract static class Base extends DumbAwareAction {
    @Override public void actionPerformed(AnActionEvent e) {
      JFrame f = frame(e);
      if (f != null) run(f);
    }

    abstract void run(JFrame f);

    /** Whether the command does something for this window. */
    boolean enabled(JFrame f) {
      return !Stack.isDetached(f) && Stack.tabs().size() > 1;
    }

    @Override public void update(AnActionEvent e) {
      JFrame f = frame(e);
      e.getPresentation().setVisible(!SystemInfo.isMac);
      e.getPresentation().setEnabled(!SystemInfo.isMac && f != null && enabled(f));
    }

    @Override public ActionUpdateThread getActionUpdateThread() {
      return ActionUpdateThread.EDT;
    }

    private static JFrame frame(AnActionEvent e) {
      return e.getProject() == null ? null : WindowManager.getInstance().getFrame(e.getProject());
    }
  }

  public static final class Next extends Base {
    @Override void run(JFrame f) { Stack.step(f, 1); }
  }

  public static final class Previous extends Base {
    @Override void run(JFrame f) { Stack.step(f, -1); }
  }

  public static final class MoveToNewWindow extends Base {
    @Override void run(JFrame f) { Stack.detach(f); }
  }

  public static final class MergeAll extends Base {
    @Override void run(JFrame f) { Stack.mergeAll(); }

    @Override boolean enabled(JFrame f) { return Stack.anyDetached(); }
  }
}
