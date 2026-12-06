package seunggabi.windowtabs;

/** Tab text: the project name, plus the agent state and branch when Agent Tabs put them at the end of the window title. */
final class Label {
  private Label() {}

  /** "agent-kakao – README.md — ✓ main" → "agent-kakao  ✓ main"; titles without " — " give just the name. */
  static String of(String project, String title) {
    if (title == null) return project;
    int i = title.lastIndexOf(" — ");
    if (i < 0) return project;
    String tail = title.substring(i + 3).trim();
    return tail.isEmpty() || tail.equals(project) ? project : project + "  " + tail;
  }
}
