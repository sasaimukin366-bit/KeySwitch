package ru.layoutswitcher.modmenu;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import ru.layoutswitcher.KeySwitchConfig;
import ru.layoutswitcher.LayoutDictionary;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class KeySwitchModMenu implements ModMenuApi {
    @Override public ConfigScreenFactory<?> getModConfigScreenFactory() { return KeySwitchConfigScreen::new; }

    private static final class KeySwitchConfigScreen extends Screen {
        private final Screen parent;
        private ButtonWidget toggleButton;
        private ButtonWidget chatLanguageButton;
        private ButtonWidget commandLanguageButton;
        private TextFieldWidget searchField;
        private final List<LayoutDictionary.Layout> languages = LayoutDictionary.all();
        private final List<LayoutDictionary.Layout> filteredLanguages = new ArrayList<>(languages);

        private KeySwitchConfigScreen(Screen parent) {
            super(Text.literal("KeySwitch"));
            this.parent = parent;
        }

        @Override protected void init() {
            int width = 300;
            int x = (this.width - width) / 2;
            int y = this.height / 2 - 70;
            toggleButton = addDrawableChild(ButtonWidget.builder(toggleText(), button -> {
                KeySwitchConfig.setEnabled(!KeySwitchConfig.isEnabled());
                button.setMessage(toggleText());
            }).dimensions(x, y, width, 20).build());
            searchField = addDrawableChild(new TextFieldWidget(this.textRenderer, x, y + 28, width, 20, Text.literal("Поиск раскладки")));
            searchField.setPlaceholder(Text.literal("Поиск языка или раскладки..."));
            searchField.setChangedListener(value -> refreshFilter());
            chatLanguageButton = addDrawableChild(ButtonWidget.builder(chatText(), button -> {
                KeySwitchConfig.setChatLanguage(next(KeySwitchConfig.getChatLanguage()));
                button.setMessage(chatText());
            }).dimensions(x, y + 56, width, 20).build());
            commandLanguageButton = addDrawableChild(ButtonWidget.builder(commandText(), button -> {
                KeySwitchConfig.setCommandLanguage(next(KeySwitchConfig.getCommandLanguage()));
                button.setMessage(commandText());
            }).dimensions(x, y + 84, width, 20).build());
        }

        private void refreshFilter() {
            String query = searchField.getText().trim().toLowerCase(Locale.ROOT);
            filteredLanguages.clear();
            for (LayoutDictionary.Layout layout : languages) {
                if (query.isEmpty() || layout.name().toLowerCase(Locale.ROOT).contains(query)
                        || layout.id().toLowerCase(Locale.ROOT).contains(query)) {
                    filteredLanguages.add(layout);
                }
            }
        }

        private String next(String current) {
            if (filteredLanguages.isEmpty()) return current;
            for (int i = 0; i < filteredLanguages.size(); i++) {
                if (filteredLanguages.get(i).id().equals(current)) return filteredLanguages.get((i + 1) % filteredLanguages.size()).id();
            }
            return filteredLanguages.get(0).id();
        }
        private static String name(String id) {
            LayoutDictionary.Layout layout = LayoutDictionary.get(id);
            return layout == null ? id : layout.name();
        }
        private static Text toggleText() { return Text.literal("KeySwitch: " + (KeySwitchConfig.isEnabled() ? "ВКЛ" : "ВЫКЛ")); }
        private static Text chatText() { return Text.literal("Язык при T: " + name(KeySwitchConfig.getChatLanguage())); }
        private static Text commandText() { return Text.literal("Язык при /: " + name(KeySwitchConfig.getCommandLanguage())); }
        @Override public void close() { if (this.client != null) this.client.setScreen(parent); }
    }
}
