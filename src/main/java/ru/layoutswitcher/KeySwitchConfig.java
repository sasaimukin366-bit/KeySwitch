package ru.layoutswitcher;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class KeySwitchConfig {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("keyswitch.properties");
    private static volatile boolean enabled = true;
    private static volatile String chatLanguage = "ru";
    private static volatile String commandLanguage = "us";

    static { load(); }
    private KeySwitchConfig() {}

    public static boolean isEnabled() { return enabled; }
    public static void setEnabled(boolean value) { enabled = value; save(); }
    public static String getChatLanguage() { return chatLanguage; }
    public static String getCommandLanguage() { return commandLanguage; }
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
            // Migrate the former English ID to the XKB catalogue ID.
            if ("en".equals(command)) command = "us";
            if (LayoutDictionary.get(chat) != null) chatLanguage = chat;
            if (LayoutDictionary.get(command) != null) commandLanguage = command;
        } catch (IOException ignored) { }
    }

    private static void save() {
        Properties properties = new Properties();
        properties.setProperty("enabled", Boolean.toString(enabled));
        properties.setProperty("chatLanguage", chatLanguage);
        properties.setProperty("commandLanguage", commandLanguage);
        try {
            Files.createDirectories(FILE.getParent());
            try (OutputStream output = Files.newOutputStream(FILE)) {
                properties.store(output, "KeySwitch configuration");
            }
        } catch (IOException ignored) { }
    }
}
