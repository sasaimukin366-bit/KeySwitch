# KeySwitch — Minecraft 1.21.11

Client-side Fabric mod for Windows. It switches the active Windows keyboard layout when Minecraft chat or command input is opened. It does not translate or rewrite typed characters.

## Settings

- **Layout for T** — the Windows keyboard layout selected for normal chat.
- **Layout for /** — the Windows keyboard layout selected for command chat.
- **Switch shortcut** — defaults to **Shift + Alt** (Shift is pressed first); the setting cycles through supported shortcut combinations.
- **Mod language** — English or Russian.
- **Refresh Windows layouts** — re-reads the layouts configured in the current Windows user profile. Use this after adding or removing a keyboard layout in Windows.

The layout picker searches the installed layout names and Windows layout IDs. Settings are saved in `config/keyswitch.properties`.

## Windows implementation

KeySwitch reads the ordered keyboard layout entries from the current user's Windows keyboard-layout registry settings. It checks the active layout of the foreground window using the Windows User32 API and sends the selected shortcut until the requested layout is active.

The mod requires Windows. On other operating systems the Windows layout list is unavailable and automatic switching is disabled.

## Build

Requires Java 21 and Gradle. Run `gradle build` from this directory. Fabric Loom is resolved from the repositories declared in `settings.gradle`.

## Windows build

Run `build.bat` from the project root. It requires a full JDK 21, downloads Gradle 9.7.1, and verifies the official archive SHA-256 before extraction. JAR files are written to `build/libs`.
