package ru.layoutswitcher;

/**
 * Transfers the physical GLFW key code from ChatScreen.keyPressed to the
 * following TextFieldWidget.charTyped callback. This is entirely client-side
 * and does not query or change the operating-system keyboard layout.
 */
public final class KeySwitchInputState {
    private static volatile int lastKey = -1;
    private static volatile boolean command;

    private KeySwitchInputState() {}

    public static void setLastKey(int key) {
        lastKey = key;
    }

    public static int consumeLastKey() {
        int key = lastKey;
        lastKey = -1;
        return key;
    }

    public static void setCommand(boolean value) {
        command = value;
    }

    public static boolean isCommand() {
        return command;
    }
}
