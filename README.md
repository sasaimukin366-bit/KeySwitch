# KeySwitch — Minecraft 1.21.11

Client-side Fabric mod for Windows. It switches the active Windows keyboard layout when Minecraft chat or command input is opened. It does not translate or rewrite typed characters.

## Settings

- **Layout for T** — the Windows keyboard layout selected for normal chat.
- **Layout for /** — the Windows keyboard layout selected for command chat.
- **Mod language** — English or Russian.
- **Refresh Windows layouts** — re-reads the layouts configured in the current Windows user profile. Use this after adding or removing a keyboard layout in Windows.

The layout picker searches the installed layout names and Windows layout IDs. Settings are saved in `config/keyswitch.properties`.

## Windows implementation

KeySwitch loads the selected installed keyboard layout through the Windows User32 API and posts a `WM_INPUTLANGCHANGEREQUEST` message to the foreground Minecraft window. It does not simulate key presses and does not depend on the keyboard-switching shortcut configured in Windows.

The mod requires Windows. On other operating systems the Windows layout list is unavailable and automatic switching is disabled.

## Build

Requires Java 21 and Gradle. Run `gradle build` from this directory. Fabric Loom is resolved from the repositories declared in `settings.gradle`.

## Windows build

Run `build.bat` from the project root. It requires a full JDK 21, downloads Gradle 9.7.1, and verifies the official archive SHA-256 before extraction. JAR files are written to `build/libs`.
