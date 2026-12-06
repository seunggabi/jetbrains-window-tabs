package seunggabi.windowtabs;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import java.awt.Frame;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.Robot;
import java.awt.event.InputEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;

/**
 * Real mouse on real windows (moves the pointer for a few seconds): drags the title bar, drags the corner, double-clicks
 * the title bar to maximize and restore, and checks the other window follows while the one handled stays in front.
 */
public final class DragCheck {
  private static final List<JFrame> frames = new ArrayList<>();
  private static Robot robot;

  public static void main(String[] args) throws Exception {
    robot = new Robot();
    robot.setAutoDelay(15);
    JFrame b = frame("B", 260, 220), a = frame("A", 200, 160);
    on(() -> Sync.copy(a, b));
    activate(a);

    Point t = titleBar(a);
    drag(t, new Point(t.x + 180, t.y + 90));
    expect("drag moves A", () -> a.getX() > 300);
    expect("B follows the drag", () -> b.getBounds().equals(a.getBounds()));
    expect("A stays in front after drag", a::isActive);

    Rectangle r = onScreen(a);
    drag(new Point(r.x + r.width - 3, r.y + r.height - 3), new Point(r.x + r.width + 120, r.y + r.height + 80));
    expect("corner drag resizes A", () -> a.getWidth() > 560);
    expect("B follows the resize", () -> b.getBounds().equals(a.getBounds()));

    t = titleBar(a);
    doubleClick(t);
    expect("double-click maximizes A", () -> a.getExtendedState() == Frame.MAXIMIZED_BOTH);
    expect("B maximized too", () -> b.getExtendedState() == Frame.MAXIMIZED_BOTH);
    expect("A stays in front after maximize", a::isActive);

    t = titleBar(a);
    doubleClick(t);
    expect("double-click restores A", () -> a.getExtendedState() == Frame.NORMAL);
    expect("B restored too", () -> b.getExtendedState() == Frame.NORMAL && b.getBounds().equals(a.getBounds()));
    expect("A stays in front after restore", a::isActive);

    System.out.println("DragCheck OK");
    System.exit(0);
  }

  private static JFrame frame(String name, int x, int y) throws Exception {
    JFrame[] out = new JFrame[1];
    SwingUtilities.invokeAndWait(() -> {
      JFrame f = new JFrame("Window Tabs drag check " + name);
      f.setBounds(x, y, 500, 320);
      frames.add(f);
      Sync.attach(f, () -> frames);
      f.setVisible(true);
      out[0] = f;
    });
    return out[0];
  }

  private static Rectangle onScreen(JFrame f) throws Exception {
    Rectangle[] r = new Rectangle[1];
    SwingUtilities.invokeAndWait(() -> r[0] = new Rectangle(f.getLocationOnScreen(), f.getSize()));
    return r[0];
  }

  /** A point on the native title bar, left of the buttons. */
  private static Point titleBar(JFrame f) throws Exception {
    Rectangle r = onScreen(f);
    int top = f.getInsets().top;
    return new Point(r.x + r.width / 3, r.y + Math.max(8, top / 2));
  }

  private static void drag(Point from, Point to) {
    robot.mouseMove(from.x, from.y);
    robot.mousePress(InputEvent.BUTTON1_DOWN_MASK);
    for (int i = 1; i <= 20; i++) {
      robot.mouseMove(from.x + (to.x - from.x) * i / 20, from.y + (to.y - from.y) * i / 20);
    }
    robot.mouseRelease(InputEvent.BUTTON1_DOWN_MASK);
    robot.waitForIdle();
  }

  private static void doubleClick(Point p) {
    robot.mouseMove(p.x, p.y);
    for (int i = 0; i < 2; i++) {
      robot.mousePress(InputEvent.BUTTON1_DOWN_MASK);
      robot.mouseRelease(InputEvent.BUTTON1_DOWN_MASK);
    }
    robot.waitForIdle();
  }

  private static void activate(JFrame f) throws Exception {
    on(() -> { f.toFront(); f.requestFocus(); });
    expect(f.getTitle() + " active", f::isActive);
  }

  private static void on(Runnable r) throws Exception {
    SwingUtilities.invokeAndWait(r);
  }

  private static void expect(String what, BooleanSupplier ok) throws Exception {
    for (int i = 0; i < 30; i++) {
      boolean[] r = new boolean[1];
      SwingUtilities.invokeAndWait(() -> r[0] = ok.getAsBoolean());
      if (r[0]) { System.out.println("ok   " + what); return; }
      Thread.sleep(100);
    }
    System.out.println("FAIL " + what + "  a=" + frames.get(1).getBounds() + "/" + frames.get(1).getExtendedState()
        + " active=" + frames.get(1).isActive() + " b=" + frames.get(0).getBounds() + "/" + frames.get(0).getExtendedState());
    System.exit(1);
  }
}
