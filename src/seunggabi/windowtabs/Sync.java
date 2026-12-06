package seunggabi.windowtabs;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import java.awt.Frame;
import java.awt.Rectangle;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.WindowEvent;
import java.awt.event.WindowStateListener;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Keeps a set of windows at the same place, size and state, so they sit on top of each other like tabs of one window.
 * Only the window the user handles leads; the others follow. Plain AWT, no IDE classes (see StackDemo). EDT only.
 */
final class Sync {
  /** States this class asked a window for; the window's own event for it is then ignored. */
  private static final Map<Frame, Integer> pending = new HashMap<>();

  private Sync() {}

  /** Listens to the window; frames() gives every window of the stack (including this one). */
  static void attach(JFrame f, Supplier<Collection<JFrame>> frames) {
    f.addComponentListener(new ComponentAdapter() {
      @Override public void componentMoved(ComponentEvent e) { follow(f, frames.get()); }
      @Override public void componentResized(ComponentEvent e) { follow(f, frames.get()); }
    });
    f.addWindowStateListener((WindowStateListener) e -> state(e, frames.get()));
  }

  static void forget(Frame f) {
    pending.remove(f);
  }

  // Bounds: only from the active, normal (not maximized or minimized) window, to the other normal windows
  static void follow(JFrame src, Collection<JFrame> frames) {
    if (!src.isActive() || !src.isShowing() || src.getExtendedState() != Frame.NORMAL) return;
    Rectangle b = src.getBounds();
    for (JFrame f : frames) {
      if (f != src && f.isDisplayable() && f.getExtendedState() == Frame.NORMAL && !b.equals(f.getBounds())) f.setBounds(b);
    }
  }

  // State: minimizing, maximizing or restoring the active window, or restoring any window from the taskbar,
  // does the same to the others. Other state changes (a background window Windows restored its own way) are ignored.
  static void state(WindowEvent e, Collection<JFrame> frames) {
    JFrame src = (JFrame) e.getWindow();
    int s = e.getNewState();
    Integer asked = pending.remove(src);
    if (asked != null && asked == s) return;
    boolean fromTaskbar = (e.getOldState() & Frame.ICONIFIED) != 0 && (s & Frame.ICONIFIED) == 0;
    if (!src.isActive() && !fromTaskbar) return;
    for (JFrame f : frames) {
      if (f == src || !f.isDisplayable() || f.getExtendedState() == s) continue;
      if (s == Frame.NORMAL) f.setBounds(src.getBounds());
      pending.put(f, s);
      f.setExtendedState(s);
    }
    // Windows activates a window it maximizes or restores, so the one the user handled is put back in front
    if ((s & Frame.ICONIFIED) == 0) SwingUtilities.invokeLater(src::toFront);
  }

  /** Puts a window at the place, size and state of another (minimized is not copied). */
  static void copy(JFrame from, JFrame to) {
    int s = from.getExtendedState() & ~Frame.ICONIFIED;
    if (to.getExtendedState() != Frame.NORMAL) {
      pending.put(to, Frame.NORMAL);
      to.setExtendedState(Frame.NORMAL);
    }
    to.setBounds(from.getBounds());
    if (s != Frame.NORMAL) {
      pending.put(to, s);
      to.setExtendedState(s);
    }
  }
}
