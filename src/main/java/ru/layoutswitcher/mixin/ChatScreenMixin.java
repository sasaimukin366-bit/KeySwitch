package ru.layoutswitcher.mixin;

import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.input.KeyInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.layoutswitcher.KeySwitchInputState;

@Mixin(ChatScreen.class)
public abstract class ChatScreenMixin {
    @Unique
    private boolean keyswitch$command = false;

    @Inject(method = "<init>(Ljava/lang/String;Z)V", at = @At("TAIL"))
    private void keyswitch$detectChatType(String text, boolean draft, CallbackInfo ci) {
        keyswitch$command = text != null && text.startsWith("/");
        KeySwitchInputState.setCommand(keyswitch$command);
    }

    @Inject(
        method = "keyPressed(Lnet/minecraft/client/input/KeyInput;)Z",
        at = @At("HEAD")
    )
    private void keyswitch$capturePhysicalKey(KeyInput input, CallbackInfoReturnable<Boolean> cir) {
        KeySwitchInputState.setLastKey(input.key());
    }
}
