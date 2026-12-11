package seunggabi.windowtabs;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.startup.ProjectActivity;
import com.intellij.openapi.util.SystemInfo;
import com.intellij.openapi.wm.WindowManager;
import kotlin.Unit;
import kotlin.coroutines.Continuation;

import javax.swing.JFrame;
import javax.swing.Timer;

/** Each opened project window joins the stack (not on macOS, which has real window tabs). */
public final class Join implements ProjectActivity {
  @Override public Object execute(Project p, Continuation<? super Unit> c) {
    if (SystemInfo.isMac) return Unit.INSTANCE;
    Toggle.load();
    ApplicationManager.getApplication().invokeLater(() -> join(p, 0));
    return Unit.INSTANCE;
  }

  /** The frame can be missing right after the project opens; asks again every 250 ms, for up to 10 s. */
  private static void join(Project p, int tries) {
    if (p.isDisposed()) return;
    JFrame f = WindowManager.getInstance().getFrame(p);
    if (f != null) {
      Stack.join(f, p);
    } else if (tries < 40) {
      Timer t = new Timer(250, e -> join(p, tries + 1));
      t.setRepeats(false);
      t.start();
    }
  }
}
