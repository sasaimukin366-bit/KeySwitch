package ru.layoutswitcher;

import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.ptr.IntByReference;
import com.sun.jna.win32.StdCallLibrary;
import com.sun.jna.win32.W32APIOptions;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public final class WindowsLayoutManager {
    private static final int VK_MENU = 0x12;
    private static final int VK_SHIFT = 0x10;
    private static final int KEYEVENTF_KEYUP = 0x0002;
    private static final int MAX_SWITCH_ATTEMPTS = 16;
    private static final Object SWITCH_LOCK = new Object();

    public record Layout(String id, String name) {
        @Override public String toString() { return name; }
    }

    private interface User32 extends StdCallLibrary {
        User32 INSTANCE = Native.load("user32", User32.class, W32APIOptions.DEFAULT_OPTIONS);
        Pointer GetForegroundWindow();
        int GetWindowThreadProcessId(Pointer window, IntByReference processId);
        Pointer GetKeyboardLayout(int threadId);
        void keybd_event(byte virtualKey, byte scanCode, int flags, Pointer extraInfo);
    }

    private static volatile List<Layout> layouts = List.of();
    private WindowsLayoutManager() {}

    public static List<Layout> getLayouts() { return layouts; }

    public static synchronized List<Layout> refresh() {
        if (!isWindows()) { layouts = List.of(); return layouts; }
        String script = "Add-Type -TypeDefinition 'using System; using System.Text; using System.Runtime.InteropServices; public static class KeySwitchNative { [DllImport(\"shlwapi.dll\", CharSet=CharSet.Unicode)] public static extern int SHLoadIndirectString(string source, StringBuilder output, uint length, IntPtr reserved); }' -ErrorAction SilentlyContinue; " +
                "$p=Get-ItemProperty 'HKCU:\\Keyboard Layout\\Preload'; " +
                "$p.PSObject.Properties | Where-Object {$_.Name -match '^\\d+$'} | " +
                "Sort-Object {[int]$_.Name} | ForEach-Object { " +
                "$id=([string]$_.Value).ToUpper(); $k=Get-ItemProperty ('HKLM:\\SYSTEM\\CurrentControlSet\\Control\\Keyboard Layouts\\'+$id) -ErrorAction SilentlyContinue; " +
                "$n=[string]$k.'Layout Text'; " +
                "if($n -match '^@'){ $src=[Environment]::ExpandEnvironmentVariables($n); $buf=New-Object System.Text.StringBuilder 512; " +
                "try { if([KeySwitchNative]::SHLoadIndirectString($src,$buf,512,[IntPtr]::Zero) -eq 0 -and $buf.Length -gt 0){$n=$buf.ToString()} } catch {} }; " +
                "if(!$n -or $n -match '^0*[0-9A-Fa-f]{4,8}$'){ " +
                "try { $lcid=[Convert]::ToInt32($id.Substring(4),16); $n=[Globalization.CultureInfo]::GetCultureInfo($lcid).EnglishName } catch { $n=$id } }; " +
                "Write-Output ($id+'|'+$n) }";
        List<Layout> found = new ArrayList<>();
        try {
            Process process = new ProcessBuilder("powershell.exe", "-NoProfile", "-NonInteractive", "-Command", script)
                    .redirectErrorStream(true).start();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    int split = line.indexOf('|');
                    if (split > 0) found.add(new Layout(line.substring(0, split).trim().toUpperCase(), line.substring(split + 1).trim()));
                }
            }
            if (process.waitFor() == 0) {
                found.sort(Comparator.comparing(Layout::name, String.CASE_INSENSITIVE_ORDER));
                layouts = List.copyOf(found);
            }
        } catch (Exception exception) {
            System.err.println("[KeySwitch] Could not enumerate Windows keyboard layouts: " + exception.getMessage());
        }
        return layouts;
    }

    /**
     * Sends one Alt+Shift chord at a time to the foreground Minecraft window.
     * After every chord, checks that window thread's HKL and repeats until the
     * requested layout is active or the safety limit is reached.
     */
    public static void switchTo(String targetId) {
        if (!isWindows() || targetId == null || targetId.isBlank()) return;
        String normalizedId = targetId.trim().toUpperCase();
        int targetLangId = parseLanguageId(normalizedId);
        if (targetLangId < 0) {
            System.err.println("[KeySwitch] Invalid KLID: " + normalizedId);
            return;
        }

        CompletableFuture.runAsync(() -> {
            synchronized (SWITCH_LOCK) {
                try {
                    // Never load/activate a layout just to inspect the current one.
                    Pointer gameWindow = User32.INSTANCE.GetForegroundWindow();
                    if (gameWindow == null) {
                        System.err.println("[KeySwitch] No foreground window; cannot send Alt+Shift.");
                        return;
                    }

                    IntByReference processId = new IntByReference();
                    int threadId = User32.INSTANCE.GetWindowThreadProcessId(gameWindow, processId);
                    if (threadId == 0 || Integer.toUnsignedLong(processId.getValue()) != ProcessHandle.current().pid()) {
                        System.err.println("[KeySwitch] Foreground window does not belong to the Minecraft process; refusing to send Alt+Shift.");
                        return;
                    }

                    for (int attempt = 1; attempt <= MAX_SWITCH_ATTEMPTS; attempt++) {
                        if (sameLanguage(User32.INSTANCE.GetKeyboardLayout(threadId), targetLangId)) {
                            System.out.println("[KeySwitch] KLID " + normalizedId + " is already active; no shortcut sent.");
                            return;
                        }

                        Pointer foreground = User32.INSTANCE.GetForegroundWindow();
                        if (foreground == null || Pointer.nativeValue(foreground) != Pointer.nativeValue(gameWindow)) {
                            System.err.println("[KeySwitch] Minecraft lost foreground focus; stopping layout switch.");
                            return;
                        }

                        tapAltShift();

                        for (int poll = 0; poll < 5; poll++) {
                            // Check immediately; do not add an artificial delay between layout-switch attempts.
                            if (sameLanguage(User32.INSTANCE.GetKeyboardLayout(threadId), targetLangId)) {
                                System.out.println("[KeySwitch] Activated language " + String.format("%04X", targetLangId)
                                        + " after " + attempt + " Alt+Shift press(es).");
                                return;
                            }
                            Thread.sleep(1);
                        }
                    }

                    Pointer actual = User32.INSTANCE.GetKeyboardLayout(threadId);
                    System.err.println("[KeySwitch] Language " + String.format("%04X", targetLangId)
                            + " was not activated after " + MAX_SWITCH_ATTEMPTS + " Alt+Shift press(es)."
                            + " Current HKL: " + formatHkl(actual)
                            + ". Check the Windows input-language switching hotkey and installed layouts.");
                } catch (Exception exception) {
                    System.err.println("[KeySwitch] Alt+Shift layout switching failed: " + exception.getMessage());
                }
            }
        });
    }

    /**
     * Emits one complete Alt+Shift chord (press, press, release, release).
     * The finally block guarantees that neither modifier remains logically held.
     */
    private static void tapAltShift() {
        User32.INSTANCE.keybd_event((byte) VK_MENU, (byte) 0, 0, null);
        try {
            User32.INSTANCE.keybd_event((byte) VK_SHIFT, (byte) 0, 0, null);
            User32.INSTANCE.keybd_event((byte) VK_SHIFT, (byte) 0, KEYEVENTF_KEYUP, null);
        } finally {
            User32.INSTANCE.keybd_event((byte) VK_MENU, (byte) 0, KEYEVENTF_KEYUP, null);
        }
    }

    // KLID is eight hex digits: the last four digits are its LANGID.
    private static int parseLanguageId(String klid) {
        if (klid == null || !klid.matches("(?i)[0-9a-f]{8}")) return -1;
        return Integer.parseInt(klid.substring(4), 16);
    }

    private static boolean sameLanguage(Pointer currentHkl, int targetLangId) {
        return currentHkl != null
                && (Pointer.nativeValue(currentHkl) & 0xFFFFL) == (targetLangId & 0xFFFFL);
    }

    private static String formatHkl(Pointer hkl) {
        return hkl == null ? "unknown" : String.format("%016X", Pointer.nativeValue(hkl));
    }

    private static boolean isWindows() {
        return System.getProperty("os.name", "").toLowerCase().contains("win");
    }
}
