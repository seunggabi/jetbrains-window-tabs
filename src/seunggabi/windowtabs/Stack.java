package seunggabi.windowtabs;

import com.intellij.ide.impl.ProjectUtil;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.project.Project;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

/** The project windows of the stack and their tab order. EDT only. */
final class Stack {
  /** Agent Tabs' default release pattern: release branches go last, as in its Ctrl+Alt+1…9 order. */
  private static final Pattern RELEASE = Pattern.compile("^release([/-].*)?$");
  private static final Map<JFrame, Project> frames = new LinkedHashMap<>();
  /** Branch per project, read from disk on a pooled thread, never on the EDT. */
  private static final Map<Project, String> branches = new ConcurrentHashMap<>();
  private static long branchesRead;

  private Stack() {}

  /** Adds a project window, or a window reused for another project; a new one takes the place of the current one. */
  static void join(JFrame f, Project p) {
    boolean added = !frames.containsKey(f);
    JFrame lead = added ? leader() : null;
    frames.put(f, p);
    if (!added) return;
    Sync.attach(f, frames::keySet);
    f.addWindowListener(new WindowAdapter() {
      @Override public void windowClosed(WindowEvent e) {
        Project gone = frames.remove(f);
        if (gone != null) branches.remove(gone);
        Sync.forget(f);
      }
    });
    if (lead != null) Sync.copy(lead, f);
  }

  /** Open project windows in tab order: by name, release branches last (the order of Agent Tabs). */
  static List<Map.Entry<JFrame, Project>> tabs() {
    refreshBranches();
    List<Map.Entry<JFrame, Project>> active = new ArrayList<>(), release = new ArrayList<>();
    for (Map.Entry<JFrame, Project> e : frames.entrySet()) {
      if (!e.getKey().isDisplayable() || e.getValue().isDisposed()) continue;
      (RELEASE.matcher(branches.getOrDefault(e.getValue(), "")).find() ? release : active).add(e);
    }
    Comparator<Map.Entry<JFrame, Project>> byName = Comparator.comparing(e -> e.getValue().getName(), String.CASE_INSENSITIVE_ORDER);
    active.sort(byName);
    release.sort(byName);
    active.addAll(release);
    return active;
  }

  /** Shows the tab: the window first takes the place of the current one, then comes to the front. */
  static void show(JFrame target, JFrame from) {
    Project p = frames.get(target);
    if (p == null || p.isDisposed()) return;
    if (from != null && from != target) Sync.copy(from, target);
    ProjectUtil.focusProjectWindow(p, true);
    target.toFront();
  }

  /** Puts every other window at the place, size and state of the current one, which stays in front. */
  static void restack() {
    JFrame lead = leader();
    if (lead == null) return;
    for (JFrame f : frames.keySet()) {
      if (f != lead && f.isDisplayable()) Sync.copy(lead, f);
    }
    SwingUtilities.invokeLater(lead::toFront);
  }

  private static JFrame leader() {
    JFrame last = null;
    for (JFrame f : frames.keySet()) {
      if (f.isActive()) return f;
      if (f.isShowing()) last = f;
    }
    return last;
  }

  /** Re-reads the branches every 5 s in the background; tabs() uses what was read last. */
  private static void refreshBranches() {
    long now = System.currentTimeMillis();
    if (now - branchesRead < 5000) return;
    branchesRead = now;
    List<Project> open = new ArrayList<>(frames.values());
    ApplicationManager.getApplication().executeOnPooledThread(() -> {
      for (Project p : open) {
        if (!p.isDisposed()) branches.put(p, branch(p));
      }
    });
  }

  // Branch from .git/HEAD ("" when detached, not a git folder, or a worktree whose .git is a file)
  static String branch(Project p) {
    String base = p.getBasePath();
    if (base == null) return "";
    try {
      String head = Files.readString(Path.of(base, ".git", "HEAD")).trim();
      return head.startsWith("ref: refs/heads/") ? head.substring(16) : "";
    } catch (Exception e) {
      return "";
    }
  }
}
