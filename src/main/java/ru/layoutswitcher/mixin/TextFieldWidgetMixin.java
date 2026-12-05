package ru.layoutswitcher.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.input.CharInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import ru.layoutswitcher.KeySwitchConfig;
import ru.layoutswitcher.KeySwitchInputState;
import ru.layoutswitcher.LayoutDictionary;

@Mixin(TextFieldWidget.class)
public abstract class TextFieldWidgetMixin {
    @ModifyVariable(
        method = "charTyped(Lnet/minecraft/client/input/CharInput;)Z",
        at = @At("HEAD"),
        argsOnly = true,
        ordinal = 0
    )
    private CharInput keyswitch$translateTypedCharacter(CharInput input) {
        if (!(MinecraftClient.getInstance().currentScreen instanceof ChatScreen)) {
            return input;
        }

        int keyCode = KeySwitchInputState.consumeLastKey();
        if (!KeySwitchConfig.isEnabled() || keyCode < 0) {
            return input;
        }

        int codepoint = input.codepoint();
        if (!Character.isBmpCodePoint(codepoint)) {
            return input;
        }

        String language = KeySwitchInputState.isCommand()
            ? KeySwitchConfig.getCommandLanguage()
            : KeySwitchConfig.getChatLanguage();

        char original = (char) codepoint;
        char translated = LayoutDictionary.translate(language, keyCode, original);
        if (translated == original) {
            return input;
        }

        return new CharInput(translated, input.modifiers());
    }
}
