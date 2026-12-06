#!/bin/bash
# Usage: ./build.sh [test|install] — compile against the installed IntelliJ (Windows), write dist/window-tabs-<version>.jar;
# test runs the self-checks in test/; install copies the jar into the IDE plugins dir (restart the IDE to load it)
set -euo pipefail
cd "$(dirname "$0")"
IDE="${IDE:-$LOCALAPPDATA/Programs/IntelliJ IDEA}"
JAVAC="$IDE/jbr/bin/javac.exe"
JAVA="$IDE/jbr/bin/java.exe"
CP="$IDE/lib/*"
VERSION=$(sed -n 's:.*<version>\(.*\)</version>.*:\1:p' resources/META-INF/plugin.xml)
rm -rf out && mkdir -p out/classes dist
"$JAVAC" --release 21 -nowarn -encoding UTF-8 -cp "$CP" -d out/classes src/seunggabi/windowtabs/*.java
cp -R resources/. out/classes/
OUT="dist/window-tabs-$VERSION.jar"
# the IDE's runtime has no jar tool; a plugin jar is a plain zip
rm -f "$OUT" && (cd out/classes && python -c "import shutil; shutil.make_archive('../plugin', 'zip', '.')") && mv out/plugin.zip "$OUT"
echo "built: $OUT"
case "${1:-}" in
  test)
    mkdir -p out/test
    "$JAVAC" --release 21 -nowarn -encoding UTF-8 -cp "out/classes" -d out/test test/seunggabi/windowtabs/*.java
    "$JAVA" -cp "out/classes;out/test" seunggabi.windowtabs.LabelTest
    "$JAVA" -cp "out/classes;out/test" seunggabi.windowtabs.SyncCheck ;; # opens two windows for a few seconds
  demo)
    mkdir -p out/test
    "$JAVAC" --release 21 -nowarn -encoding UTF-8 -cp "out/classes" -d out/test test/seunggabi/windowtabs/*.java
    "$JAVA" -cp "out/classes;out/test" seunggabi.windowtabs.StackDemo ;;
  install)
    DIR="$APPDATA/JetBrains/IntelliJIdea2026.3/plugins"
    mkdir -p "$DIR" && cp "$OUT" "$DIR/" && echo "installed: $DIR/$(basename "$OUT")" ;;
esac
