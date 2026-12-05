package ru.layoutswitcher.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.layoutswitcher.KeySwitchConfig;
import ru.layoutswitcher.WindowsLayoutManager;

@Mixin(targets = "net.minecraft.client.gui.screens.ChatScreen")
public abstract class ChatScreenMixin {
    @Inject(method = "<init>(Ljava/lang/String;Z)V", at = @At("TAIL"), remap = false)
    private void keyswitch$selectSystemLayout(String text, boolean draft, CallbackInfo ci) {
        if (!KeySwitchConfig.isEnabled()) return;
        String target = text != null && text.startsWith("/")
                ? KeySwitchConfig.getCommandLayout()
                : KeySwitchConfig.getChatLayout();
        WindowsLayoutManager.switchTo(target);
    }
}
