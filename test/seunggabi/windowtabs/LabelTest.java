package seunggabi.windowtabs;

public final class LabelTest {
  public static void main(String[] args) {
    check(Label.of("agent-kakao", "agent-kakao – README.md — ✓ main"), "agent-kakao  ✓ main");
    check(Label.of("api", "api – Foo.java — ⏳ feature/x"), "api  ⏳ feature/x");
    check(Label.of("api", "api – Foo.java"), "api");
    check(Label.of("api", null), "api");
    check(Label.of("api", "api — "), "api");
    System.out.println("LabelTest OK");
  }

  private static void check(String got, String want) {
    if (!got.equals(want)) throw new AssertionError("got [" + got + "] want [" + want + "]");
  }
}
