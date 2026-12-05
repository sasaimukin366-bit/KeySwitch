package ru.layoutswitcher.mixin;

import net.minecraft.client.gui.screen.ChatScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.layoutswitcher.KeySwitchConfig;
import ru.layoutswitcher.WindowsLayoutManager;

@Mixin(ChatScreen.class)
public abstract class ChatScreenMixin {
    @Inject(method = "<init>(Ljava/lang/String;Z)V", at = @At("TAIL"))
    private void keyswitch$selectSystemLayout(String text, boolean draft, CallbackInfo ci) {
        if (!KeySwitchConfig.isEnabled()) return;
        String target = text != null && text.startsWith("/")
                ? KeySwitchConfig.getCommandLayout()
                : KeySwitchConfig.getChatLayout();
        WindowsLayoutManager.switchTo(target, KeySwitchConfig.getShortcut());
    }
}
