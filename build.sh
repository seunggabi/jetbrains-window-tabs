#!/bin/bash
# Usage: ./build.sh [test|demo|install|release]
#   (none)   compile against an installed IntelliJ (2025.3+), write dist/window-tabs-<version>.jar
#   test     also run the checks in test/ (LabelTest; SyncCheck and DragCheck open real windows, DragCheck moves the mouse)
#   demo     two plain windows stacked by the plugin's sync code, to try by hand
#   install  copy the jar into the IDE plugins folder (Windows; restart the IDE)
#   release  tag v<version> and publish a GitHub release with the jar
set -euo pipefail
cd "$(dirname "$0")"
case "$(uname -s)" in
  MINGW*|MSYS*|CYGWIN*) WIN=1; SEP=";"; EXE=".exe"; IDE="${IDE:-$LOCALAPPDATA/Programs/IntelliJ IDEA}" ;;
  *) WIN=0; SEP=":"; EXE=""; IDE="${IDE:-$HOME/ide}" ;;
esac
JAVAC="${JAVAC:-$IDE/jbr/bin/javac$EXE}"
JAVA="$(dirname "$JAVAC")/java$EXE"
VERSION=$(sed -n 's:.*<version>\(.*\)</version>.*:\1:p' resources/META-INF/plugin.xml)
rm -rf out && mkdir -p out/classes out/test dist
"$JAVAC" --release 21 -nowarn -encoding UTF-8 -cp "$IDE/lib/*" -d out/classes src/seunggabi/windowtabs/*.java
cp -R resources/. out/classes/
JAR="dist/window-tabs-$VERSION.jar"
rm -f "$JAR"
if command -v jar >/dev/null; then (cd out/classes && jar cf "../../$JAR" .)
else (cd out/classes && python -c "import shutil; shutil.make_archive('../plugin', 'zip', '.')") && mv out/plugin.zip "$JAR"; fi # the JBR has no jar tool
echo "built: $JAR"
tests() { "$JAVAC" --release 21 -nowarn -encoding UTF-8 -cp out/classes -d out/test test/seunggabi/windowtabs/*.java; }
case "${1:-}" in
  test)
    tests
    for c in LabelTest SyncCheck DragCheck; do "$JAVA" -cp "out/classes${SEP}out/test" "seunggabi.windowtabs.$c"; done ;;
  demo)
    tests && "$JAVA" -cp "out/classes${SEP}out/test" seunggabi.windowtabs.StackDemo ;;
  install)
    DIR="$APPDATA/JetBrains/IntelliJIdea2026.3/plugins"
    mkdir -p "$DIR" && cp "$JAR" "$DIR/" && echo "installed: $DIR/$(basename "$JAR") (restart the IDE)" ;;
  release)
    git diff --quiet && git diff --cached --quiet || { echo "commit first"; exit 1; }
    git rev-parse -q --verify "refs/tags/v$VERSION" >/dev/null || git tag "v$VERSION"
    git push origin HEAD "v$VERSION"
    gh release create "v$VERSION" "$JAR" --title "v$VERSION" --latest \
      --notes "$(sed -n 's:.*<change-notes><!\[CDATA\[\(.*\)\]\]></change-notes>.*:\1:p' resources/META-INF/plugin.xml | sed 's:<br>:\n:g' | head -1)" ;;
esac
