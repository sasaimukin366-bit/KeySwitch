package ru.layoutswitcher;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.List;

public final class KeySwitchConfig {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("keyswitch.properties");
    private static volatile boolean enabled = true;
    private static volatile String chatLanguage = "ru";
    private static volatile String commandLanguage = "us";
    private static volatile String uiLanguage = "en";
    private static final Set<String> favoriteLanguages = new LinkedHashSet<>();
    private static final Set<String> UI_LANGUAGES = Set.of("en", "ru", "es", "fr", "de", "it", "pt_br", "pl", "uk", "tr", "nl", "cs");

    static { load(); }
    private KeySwitchConfig() {}

    public static boolean isEnabled() { return enabled; }
    public static void setEnabled(boolean value) { enabled = value; save(); }
    public static String getChatLanguage() { return chatLanguage; }
    public static String getCommandLanguage() { return commandLanguage; }
    public static String getUiLanguage() { return uiLanguage; }
    public static void setUiLanguage(String value) {
        if (UI_LANGUAGES.contains(value)) { uiLanguage = value; save(); }
    }
    public static synchronized boolean isFavorite(String id) { return favoriteLanguages.contains(id); }
    public static synchronized void toggleFavorite(String id) {
        if (LayoutDictionary.get(id) == null) return;
        if (!favoriteLanguages.add(id)) favoriteLanguages.remove(id);
        save();
    }
    public static synchronized int favoriteCount() { return favoriteLanguages.size(); }
    public static void setChatLanguage(String value) {
        if (LayoutDictionary.get(value) != null) { chatLanguage = value; save(); }
    }
    public static void setCommandLanguage(String value) {
        if (LayoutDictionary.get(value) != null) { commandLanguage = value; save(); }
    }

    private static void load() {
        if (!Files.exists(FILE)) return;
        Properties properties = new Properties();
        try (InputStream input = Files.newInputStream(FILE)) {
            properties.load(input);
            enabled = Boolean.parseBoolean(properties.getProperty("enabled", "true"));
            String chat = properties.getProperty("chatLanguage", "ru");
            String command = properties.getProperty("commandLanguage", "us");
            String ui = properties.getProperty("uiLanguage", "en");
            if (UI_LANGUAGES.contains(ui)) uiLanguage = ui;
            // Migrate the former English ID to the XKB catalogue ID.
            if ("en".equals(command)) command = "us";
            if (LayoutDictionary.get(chat) != null) chatLanguage = chat;
            if (LayoutDictionary.get(command) != null) commandLanguage = command;
            String favorites = properties.getProperty("favoriteLanguages", "");
            for (String id : favorites.split(",")) {
                if (LayoutDictionary.get(id) != null) favoriteLanguages.add(id);
            }
        } catch (IOException ignored) { }
    }

    private static synchronized void save() {
        Properties properties = new Properties();
        properties.setProperty("enabled", Boolean.toString(enabled));
        properties.setProperty("chatLanguage", chatLanguage);
        properties.setProperty("commandLanguage", commandLanguage);
        properties.setProperty("uiLanguage", uiLanguage);
        synchronized (KeySwitchConfig.class) {
            properties.setProperty("favoriteLanguages", String.join(",", favoriteLanguages));
        }
        try {
            Files.createDirectories(FILE.getParent());
            try (OutputStream output = Files.newOutputStream(FILE)) {
                properties.store(output, "KeySwitch configuration");
            }
        } catch (IOException exception) {
            System.err.println("[KeySwitch] Could not save config file: " + FILE);
            exception.printStackTrace();
        }
    }
}
