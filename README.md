# Project Window Tabs

Project windows as tabs in JetBrains IDEs on **Windows and Linux**, like merged project window tabs on macOS.
Requested in [IJPL-43733](https://youtrack.jetbrains.com/issue/IJPL-43733) ("Projects as tabs" in Linux and Windows).

![Switching projects from the tab strip](docs/demo.gif)

- Every project window sits at the same place and size. Move, resize, maximize or minimize one and the others follow, so they behave like one window.
- A tab strip in the main toolbar lists the open projects, like `1 agent-kakao` `2 shop-api`. Click a tab to bring that project to the front in place.
- Tabs are ordered by name with release branches last. With [Agent Tabs](https://plugins.jetbrains.com/plugin/37068-agent-tabs) installed they also show the branch and its agent state (⏳ working, ❓ waiting for you, ✓ done), like `1 agent-kakao ✓ main`.
- Installing or removing the plugin needs an IDE restart.
- The macOS tab commands, in the **Window** menu:
  - **Show Next / Previous Project Tab** (Ctrl+Alt+Shift+] / [), in tab strip order.
  - **Move Tab to New Window** takes a project window out of the stack. It keeps its own place and size and shows no tabs. Right-click a tab for the same command.
  - **Merge All Project Windows** puts every window back into the stack.
  - Middle-click a tab, or right-click → *Close Tab*, to close that project.
- **Window → Stack Project Windows** turns the stacking off; the tab strip keeps working.
- On macOS the plugin does nothing: use the built-in *Window → Merge All Project Windows*.

## Limits

- Each project is still its own window. The taskbar shows one entry per project, and Alt+Tab lists each of them.
- Tabs cannot be dragged or reordered; the order is by name. To take one out, use *Move Tab to New Window*.
- A window that is snapped with Windows Snap is treated as a move: the others follow it.

## Install

[JetBrains Marketplace](https://plugins.jetbrains.com/plugin/37117-project-window-tabs) (public after JetBrains review), or download the jar from [Releases](https://github.com/seunggabi/jetbrains-window-tabs/releases/latest) and use *Settings → Plugins → ⚙ → Install Plugin from Disk*. IDE 2025.3 or later.

## Build

No Gradle: `build.sh` compiles with `javac` against an installed IntelliJ.

```bash
./build.sh           # dist/window-tabs-<version>.jar
./build.sh test      # label parser + real-window checks (DragCheck moves the mouse for a few seconds)
./build.sh demo      # two plain windows stacked by the same code, to try by hand
./build.sh install   # copy into the IDE plugins folder (Windows), then restart the IDE
```

CI builds against IntelliJ 2025.3 and makes a GitHub release when the version in `plugin.xml` is new.

## License

MIT
