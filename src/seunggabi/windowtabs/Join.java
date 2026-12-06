package seunggabi.windowtabs;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.startup.ProjectActivity;
import com.intellij.openapi.util.SystemInfo;
import com.intellij.openapi.wm.WindowManager;
import kotlin.Unit;
import kotlin.coroutines.Continuation;

import javax.swing.JFrame;

/** Each opened project window joins the stack (not on macOS, which has real window tabs). */
public final class Join implements ProjectActivity {
  @Override public Object execute(Project p, Continuation<? super Unit> c) {
    if (SystemInfo.isMac) return Unit.INSTANCE;
    Toggle.load();
    ApplicationManager.getApplication().invokeLater(() -> {
      if (p.isDisposed()) return;
      JFrame f = WindowManager.getInstance().getFrame(p);
      if (f != null) Stack.join(f, p);
    });
    return Unit.INSTANCE;
  }
}
