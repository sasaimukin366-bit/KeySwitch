package ru.layoutswitcher;

import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.platform.win32.WinDef;
import com.sun.jna.ptr.IntByReference;
import com.sun.jna.win32.StdCallLibrary;
import com.sun.jna.win32.W32APIOptions;

import java.awt.Robot;
import java.awt.event.KeyEvent;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public final class WindowsLayoutManager {
    public record Layout(String id, String name) {
        @Override public String toString() { return name + " (" + id + ")"; }
    }

    private interface User32 extends StdCallLibrary {
        User32 INSTANCE = Native.load("user32", User32.class, W32APIOptions.DEFAULT_OPTIONS);
        Pointer GetForegroundWindow();
        int GetWindowThreadProcessId(Pointer window, IntByReference processId);
        Pointer GetKeyboardLayout(int threadId);
    }

    private static volatile List<Layout> layouts = List.of();
    private WindowsLayoutManager() {}

    public static List<Layout> getLayouts() { return layouts; }

    public static synchronized List<Layout> refresh() {
        if (!isWindows()) { layouts = List.of(); return layouts; }
        String script = "$p=Get-ItemProperty 'HKCU:\\Keyboard Layout\\Preload'; " +
                "$p.PSObject.Properties | Where-Object {$_.Name -match '^\\d+$'} | " +
                "Sort-Object {[int]$_.Name} | ForEach-Object { " +
                "$id=[string]$_.Value; $k=Get-ItemProperty ('HKLM:\\SYSTEM\\CurrentControlSet\\Control\\Keyboard Layouts\\'+$id) -ErrorAction SilentlyContinue; " +
                "$n=[string]$k.'Layout Text'; if(!$n){$n=$id}; Write-Output ($id+'|'+$n) }";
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

    public static void switchTo(String targetId, String shortcut) {
        if (!isWindows() || targetId == null || targetId.isBlank()) return;
        CompletableFuture.runAsync(() -> {
            try {
                Robot robot = new Robot();
                robot.setAutoDelay(35);
                int max = Math.max(1, layouts.size());
                for (int i = 0; i < max; i++) {
                    if (targetId.equalsIgnoreCase(currentLayoutId())) return;
                    pressShortcut(robot, shortcut);
                    Thread.sleep(180);
                }
                if (!targetId.equalsIgnoreCase(currentLayoutId())) {
                    System.err.println("[KeySwitch] Target layout was not reached: " + targetId);
                }
            } catch (Exception exception) {
                System.err.println("[KeySwitch] Layout switch failed: " + exception.getMessage());
            }
        });
    }

    private static void pressShortcut(Robot robot, String shortcut) {
        int first = KeyEvent.VK_SHIFT;
        int second = KeyEvent.VK_ALT;
        if ("CTRL+SHIFT".equals(shortcut)) { first = KeyEvent.VK_CONTROL; second = KeyEvent.VK_SHIFT; }
        if ("CTRL+ALT".equals(shortcut)) { first = KeyEvent.VK_CONTROL; second = KeyEvent.VK_ALT; }
        robot.keyPress(first);
        robot.keyPress(second);
        robot.keyRelease(second);
        robot.keyRelease(first);
    }

    private static String currentLayoutId() {
        Pointer window = User32.INSTANCE.GetForegroundWindow();
        if (window == null) return "";
        int thread = User32.INSTANCE.GetWindowThreadProcessId(window, new IntByReference());
        if (thread == 0) return "";
        Pointer hkl = User32.INSTANCE.GetKeyboardLayout(thread);
        long value = Pointer.nativeValue(hkl) & 0xffffffffL;
        return String.format("%08X", value);
    }

    private static boolean isWindows() {
        return System.getProperty("os.name", "").toLowerCase().contains("win");
    }
}
