package seunggabi.windowtabs;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;

/** Two plain windows stacked by Sync, to try moving, resizing, minimizing and maximizing without the IDE. */
public final class StackDemo {
  public static void main(String[] args) {
    SwingUtilities.invokeLater(() -> {
      List<JFrame> frames = new ArrayList<>();
      for (String name : new String[]{"Window Tabs demo A", "Window Tabs demo B"}) {
        JFrame f = new JFrame(name);
        JLabel l = new JLabel(name, SwingConstants.CENTER);
        l.setFont(l.getFont().deriveFont(Font.BOLD, 28f));
        f.add(l);
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        f.setBounds(200 + frames.size() * 160, 150 + frames.size() * 120, 640, 420);
        frames.add(f);
        Sync.attach(f, () -> frames);
        f.setVisible(true);
      }
      Sync.copy(frames.get(1), frames.get(0)); // A joins B, like a project opened after another
    });
  }
}
