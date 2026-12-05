package ru.layoutswitcher;

import net.fabricmc.loader.api.FabricLoader;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import java.util.Set;

public final class KeySwitchConfig {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("keyswitch.properties");
    private static final Set<String> UI_LANGUAGES = Set.of("en", "ru", "es", "fr", "de", "it", "pt_br", "pl", "uk", "tr", "nl", "cs");
    private static volatile boolean enabled = true;
    private static volatile String chatLayout = "00000419";
    private static volatile String commandLayout = "00000409";
    private static volatile String uiLanguage = "en";
    private static volatile String shortcut = "SHIFT+ALT";

    static { load(); }
    private KeySwitchConfig() {}

    public static boolean isEnabled() { return enabled; }
    public static void setEnabled(boolean value) { enabled = value; save(); }
    public static String getChatLayout() { return chatLayout; }
    public static String getCommandLayout() { return commandLayout; }
    public static String getUiLanguage() { return uiLanguage; }
    public static String getShortcut() { return shortcut; }
    public static void setChatLayout(String id) { if (isAvailable(id)) { chatLayout = id; save(); } }
    public static void setCommandLayout(String id) { if (isAvailable(id)) { commandLayout = id; save(); } }
    public static void setUiLanguage(String value) { if (UI_LANGUAGES.contains(value)) { uiLanguage = value; save(); } }
    public static void cycleShortcut() {
        shortcut = switch (shortcut) {
            case "SHIFT+ALT" -> "CTRL+SHIFT";
            case "CTRL+SHIFT" -> "CTRL+ALT";
            default -> "SHIFT+ALT";
        };
        save();
    }
    private static boolean isAvailable(String id) {
        return WindowsLayoutManager.getLayouts().stream().anyMatch(layout -> layout.id().equalsIgnoreCase(id));
    }

    private static void load() {
        if (!Files.exists(FILE)) return;
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(FILE)) {
            p.load(in);
            enabled = Boolean.parseBoolean(p.getProperty("enabled", "true"));
            chatLayout = p.getProperty("chatLayout", "00000419").toUpperCase();
            commandLayout = p.getProperty("commandLayout", "00000409").toUpperCase();
            String ui = p.getProperty("uiLanguage", "en");
            if (UI_LANGUAGES.contains(ui)) uiLanguage = ui;
            String key = p.getProperty("shortcut", "SHIFT+ALT");
            if (Set.of("SHIFT+ALT", "CTRL+SHIFT", "CTRL+ALT").contains(key)) shortcut = key;
        } catch (IOException e) {
            System.err.println("[KeySwitch] Could not load config: " + e.getMessage());
        }
    }

    private static synchronized void save() {
        Properties p = new Properties();
        p.setProperty("enabled", Boolean.toString(enabled));
        p.setProperty("chatLayout", chatLayout);
        p.setProperty("commandLayout", commandLayout);
        p.setProperty("uiLanguage", uiLanguage);
        p.setProperty("shortcut", shortcut);
        try {
            Files.createDirectories(FILE.getParent());
            try (OutputStream out = Files.newOutputStream(FILE)) { p.store(out, "KeySwitch configuration"); }
        } catch (IOException e) {
            System.err.println("[KeySwitch] Could not save config: " + e.getMessage());
        }
    }
}
