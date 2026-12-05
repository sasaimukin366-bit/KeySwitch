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
    private static final int WM_INPUTLANGCHANGEREQUEST = 0x0050;
    private static final int KLF_ACTIVATE = 0x00000001;

    public record Layout(String id, String name) {
        @Override public String toString() { return name; }
    }

    private interface User32 extends StdCallLibrary {
        User32 INSTANCE = Native.load("user32", User32.class, W32APIOptions.DEFAULT_OPTIONS);
        Pointer GetForegroundWindow();
        int GetWindowThreadProcessId(Pointer window, IntByReference processId);
        Pointer GetKeyboardLayout(int threadId);
        Pointer LoadKeyboardLayoutW(String layoutId, int flags);
        boolean SendMessageTimeoutW(Pointer window, int message, Pointer wParam, Pointer lParam,
                                    int flags, int timeout, com.sun.jna.ptr.PointerByReference result);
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
     * Activates the exact HKL returned by LoadKeyboardLayoutW on the foreground
     * window's thread. Uses a synchronous input-language request so the target
     * window processes the requested HKL before we verify it. Never cycles layouts.
     */
    public static void switchTo(String targetId) {
        if (!isWindows() || targetId == null || targetId.isBlank()) return;
        String normalizedId = targetId.trim().toUpperCase();
        CompletableFuture.runAsync(() -> {
            try {
                Pointer targetHkl = User32.INSTANCE.LoadKeyboardLayoutW(normalizedId, KLF_ACTIVATE);
                if (targetHkl == null || Pointer.nativeValue(targetHkl) == 0) {
                    System.err.println("[KeySwitch] Windows could not load keyboard layout: " + normalizedId);
                    return;
                }

                for (int attempt = 1; attempt <= 3; attempt++) {
                    Pointer window = User32.INSTANCE.GetForegroundWindow();
                    if (window == null) {
                        System.err.println("[KeySwitch] No foreground window; cannot change input layout.");
                        return;
                    }

                    int threadId = User32.INSTANCE.GetWindowThreadProcessId(window, new IntByReference());
                    if (threadId == 0) {
                        System.err.println("[KeySwitch] Could not identify the foreground window thread.");
                        return;
                    }

                    if (sameHkl(User32.INSTANCE.GetKeyboardLayout(threadId), targetHkl)) return;

                    com.sun.jna.ptr.PointerByReference messageResult = new com.sun.jna.ptr.PointerByReference();
                    boolean delivered = User32.INSTANCE.SendMessageTimeoutW(
                            window, WM_INPUTLANGCHANGEREQUEST, null, targetHkl,
                            0x0002, 1500, messageResult);
                    if (!delivered) {
                        System.err.println("[KeySwitch] Windows did not process the requested input-layout change: " + normalizedId);
                        return;
                    }

                    for (int poll = 0; poll < 10; poll++) {
                        Thread.sleep(100);
                        if (sameHkl(User32.INSTANCE.GetKeyboardLayout(threadId), targetHkl)) return;
                    }
                }

                Pointer window = User32.INSTANCE.GetForegroundWindow();
                int threadId = window == null ? 0
                        : User32.INSTANCE.GetWindowThreadProcessId(window, new IntByReference());
                Pointer actual = threadId == 0 ? null : User32.INSTANCE.GetKeyboardLayout(threadId);
                System.err.println("[KeySwitch] Requested HKL " + formatHkl(targetHkl)
                        + " for KLID " + normalizedId + ", but foreground thread still has " + formatHkl(actual));
            } catch (Exception exception) {
                System.err.println("[KeySwitch] Direct layout switch failed: " + exception.getMessage());
            }
        });
    }

    private static boolean sameHkl(Pointer first, Pointer second) {
        return first != null && second != null
                && Pointer.nativeValue(first) == Pointer.nativeValue(second);
    }

    private static String formatHkl(Pointer hkl) {
        return hkl == null ? "unknown" : String.format("%016X", Pointer.nativeValue(hkl));
    }

    private static boolean isWindows() {
        return System.getProperty("os.name", "").toLowerCase().contains("win");
    }
}
