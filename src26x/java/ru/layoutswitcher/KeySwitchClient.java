package ru.layoutswitcher;

import net.fabricmc.api.ClientModInitializer;

public final class KeySwitchClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        WindowsLayoutManager.refresh();
    }
}
