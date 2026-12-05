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

    public record Layout(String id, String name) {
        @Override public String toString() { return name; }
    }

    private interface User32 extends StdCallLibrary {
        User32 INSTANCE = Native.load("user32", User32.class, W32APIOptions.DEFAULT_OPTIONS);
        Pointer GetForegroundWindow();
        int GetWindowThreadProcessId(Pointer window, IntByReference processId);
        Pointer GetKeyboardLayout(int threadId);
        Pointer LoadKeyboardLayoutW(String layoutId, int flags);
        boolean PostMessageW(Pointer window, int message, Pointer wParam, Pointer lParam);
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
     * Requests the selected Windows input layout directly. No synthetic keyboard
     * shortcuts are sent, so the user's Windows hotkey configuration is irrelevant.
     */
    public static void switchTo(String targetId) {
        if (!isWindows() || targetId == null || targetId.isBlank()) return;
        String normalizedId = targetId.trim().toUpperCase();
        CompletableFuture.runAsync(() -> {
            try {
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

                if (normalizedId.equalsIgnoreCase(currentLayoutId(threadId))) return;

                // Load the installed layout to obtain its HKL, then ask the foreground
                // window to activate it using the documented Windows input-language message.
                Pointer hkl = User32.INSTANCE.LoadKeyboardLayoutW(normalizedId, 0);
                if (hkl == null || Pointer.nativeValue(hkl) == 0) {
                    System.err.println("[KeySwitch] Windows could not load keyboard layout: " + normalizedId);
                    return;
                }

                boolean posted = User32.INSTANCE.PostMessageW(
                        window, WM_INPUTLANGCHANGEREQUEST, null, hkl);
                if (!posted) {
                    System.err.println("[KeySwitch] Windows rejected the input-layout change request: " + normalizedId);
                    return;
                }

                Thread.sleep(250);
                String actualId = currentLayoutId(threadId);
                if (!normalizedId.equalsIgnoreCase(actualId)) {
                    System.err.println("[KeySwitch] Input layout change was not accepted. Requested "
                            + normalizedId + ", current layout is " + actualId);
                }
            } catch (Exception exception) {
                System.err.println("[KeySwitch] Direct layout switch failed: " + exception.getMessage());
            }
        });
    }

    private static String currentLayoutId(int threadId) {
        Pointer hkl = User32.INSTANCE.GetKeyboardLayout(threadId);
        if (hkl == null) return "";
        long value = Pointer.nativeValue(hkl) & 0xffffffffL;
        return String.format("%08X", value);
    }

    private static boolean isWindows() {
        return System.getProperty("os.name", "").toLowerCase().contains("win");
    }
}
