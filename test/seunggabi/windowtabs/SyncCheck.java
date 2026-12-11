package seunggabi.windowtabs;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import java.awt.Frame;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;

/** Real windows on screen: moves, resizes, maximizes, minimizes and restores one, and checks the other follows. */
public final class SyncCheck {
  private static final List<JFrame> frames = new ArrayList<>();

  public static void main(String[] args) throws Exception {
    JFrame a = frame("A", 200, 150), b = frame("B", 520, 380);
    on(() -> Sync.copy(a, b));
    expect("join copies bounds", () -> b.getBounds().equals(a.getBounds()));

    activate(a);
    on(() -> a.setLocation(300, 220));
    expect("move follows", () -> b.getLocation().equals(new java.awt.Point(300, 220)));
    on(() -> a.setSize(800, 500));
    expect("resize follows", () -> b.getSize().equals(new java.awt.Dimension(800, 500)));

    on(() -> a.setExtendedState(Frame.MAXIMIZED_BOTH));
    expect("maximize follows", () -> b.getExtendedState() == Frame.MAXIMIZED_BOTH);
    expect("maximized leader stays in front", a::isActive);
    on(() -> a.setExtendedState(Frame.NORMAL));
    expect("restore follows", () -> b.getExtendedState() == Frame.NORMAL);

    on(() -> a.setExtendedState(Frame.ICONIFIED));
    expect("minimize follows", () -> b.getExtendedState() == Frame.ICONIFIED);
    on(() -> b.setExtendedState(Frame.NORMAL)); // like clicking B on the taskbar
    expect("taskbar restore brings the other back", () -> a.getExtendedState() == Frame.NORMAL && b.getExtendedState() == Frame.NORMAL);
    expect("restored window in front", b::isActive);

    activate(a);
    Rectangle before = a.getBounds();
    on(() -> b.setLocation(10, 10)); // a background window moved by something else must not lead
    Thread.sleep(500);
    expect("background move ignored", () -> a.getBounds().equals(before));

    // Move Tab to New Window: a window out of the stack moves on its own and leads nothing
    on(() -> frames.remove(a));
    activate(a);
    Rectangle bBefore = b.getBounds();
    on(() -> a.setLocation(120, 90));
    on(() -> a.setExtendedState(Frame.MAXIMIZED_BOTH));
    Thread.sleep(500);
    expect("moved-out window leads nothing", () -> b.getBounds().equals(bBefore) && b.getExtendedState() == Frame.NORMAL);
    on(() -> frames.add(0, a));

    System.out.println("SyncCheck OK");
    System.exit(0);
  }

  private static JFrame frame(String name, int x, int y) throws Exception {
    JFrame[] out = new JFrame[1];
    SwingUtilities.invokeAndWait(() -> {
      JFrame f = new JFrame("Window Tabs check " + name);
      f.setBounds(x, y, 500, 320);
      frames.add(f);
      Sync.attach(f, () -> frames);
      f.setVisible(true);
      out[0] = f;
    });
    return out[0];
  }

  private static void activate(JFrame f) throws Exception {
    on(() -> { f.toFront(); f.requestFocus(); });
    expect(f.getTitle() + " active", f::isActive);
  }

  private static void on(Runnable r) throws Exception {
    SwingUtilities.invokeAndWait(r);
  }

  private static void expect(String what, BooleanSupplier ok) throws Exception {
    for (int i = 0; i < 40; i++) {
      boolean[] r = new boolean[1];
      SwingUtilities.invokeAndWait(() -> r[0] = ok.getAsBoolean());
      if (r[0]) { System.out.println("ok   " + what); return; }
      Thread.sleep(100);
    }
    System.out.println("FAIL " + what + "  a=" + frames.get(0).getBounds() + "/" + frames.get(0).getExtendedState()
        + " b=" + frames.get(1).getBounds() + "/" + frames.get(1).getExtendedState());
    System.exit(1);
  }
}
