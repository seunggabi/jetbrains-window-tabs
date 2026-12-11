package seunggabi.windowtabs;

import com.intellij.openapi.actionSystem.ActionUpdateThread;
import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.actionSystem.Presentation;
import com.intellij.openapi.actionSystem.ex.CustomComponentAction;
import com.intellij.openapi.project.DumbAware;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.util.SystemInfo;
import com.intellij.ui.components.JBLabel;
import com.intellij.util.ui.JBUI;

import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Window;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Main toolbar strip with one tab per project window; clicking a tab shows that window in place of this one. */
public final class TabStrip extends AnAction implements CustomComponentAction, DumbAware {
  @Override public ActionUpdateThread getActionUpdateThread() {
    return ActionUpdateThread.EDT;
  }

  @Override public void update(AnActionEvent e) {
    e.getPresentation().setEnabledAndVisible(!SystemInfo.isMac && e.isFromActionToolbar());
  }

  @Override public void actionPerformed(AnActionEvent e) {}

  @Override public JComponent createCustomComponent(Presentation presentation, String place) {
    return new Strip();
  }

  @Override public void updateCustomComponent(JComponent component, Presentation presentation) {
    ((Strip) component).refresh();
  }

  static final class Strip extends JPanel {
    private final Timer timer = new Timer(1000, e -> refresh()); // titles change without toolbar updates (⏳ → ✓)
    private List<String> shown = List.of();

    Strip() {
      super(new FlowLayout(FlowLayout.LEFT, JBUI.scale(2), 0));
      setOpaque(false);
    }

    @Override public void addNotify() {
      super.addNotify();
      timer.start();
      refresh();
    }

    @Override public void removeNotify() {
      timer.stop();
      super.removeNotify();
    }

    void refresh() {
      Window own = SwingUtilities.getWindowAncestor(this);
      // a window moved out of the stack is a window of its own: no tabs
      List<Map.Entry<JFrame, Project>> tabs = own instanceof JFrame f && Stack.isDetached(f) ? List.of() : Stack.tabs();
      List<String> next = new ArrayList<>();
      for (Map.Entry<JFrame, Project> t : tabs) {
        next.add((t.getKey() == own ? "*" : "") + Label.of(t.getValue().getName(), t.getKey().getTitle()));
      }
      if (next.equals(shown)) return;
      shown = next;
      removeAll();
      if (tabs.size() > 1) {
        for (int i = 0; i < tabs.size(); i++) add(tab(i + 1, tabs.get(i).getKey(), next.get(i), own));
      }
      revalidate();
      repaint();
    }

    private JComponent tab(int n, JFrame target, String text, Window own) {
      boolean current = target == own;
      JBLabel l = new JBLabel(n + "  " + (current ? text.substring(1) : text));
      l.setBorder(JBUI.Borders.empty(3, 8));
      l.setOpaque(current);
      if (current) {
        l.setBackground(JBUI.CurrentTheme.ActionButton.pressedBackground());
      } else {
        l.setForeground(JBUI.CurrentTheme.Label.disabledForeground());
        l.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
      }
      l.addMouseListener(new MouseAdapter() {
        @Override public void mouseClicked(MouseEvent e) {
          if (SwingUtilities.isLeftMouseButton(e) && !current) Stack.show(target, own instanceof JFrame f ? f : null);
        }

        @Override public void mousePressed(MouseEvent e) { popup(e); }

        @Override public void mouseReleased(MouseEvent e) {
          popup(e);
          // on release rather than click, so a middle-click that moves a pixel still closes
          if (SwingUtilities.isMiddleMouseButton(e) && l.contains(e.getPoint())) Stack.close(target);
        }

        private void popup(MouseEvent e) {
          if (!e.isPopupTrigger()) return;
          JPopupMenu m = new JPopupMenu();
          JMenuItem out = new JMenuItem("Move Tab to New Window");
          out.addActionListener(a -> Stack.detach(target));
          JMenuItem close = new JMenuItem("Close Tab");
          close.addActionListener(a -> Stack.close(target));
          m.add(out);
          m.add(close);
          m.show(e.getComponent(), e.getX(), e.getY());
        }
      });
      return l;
    }
  }
}
