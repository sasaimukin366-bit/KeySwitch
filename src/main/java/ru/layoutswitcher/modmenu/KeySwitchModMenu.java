package ru.layoutswitcher.modmenu;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;
import ru.layoutswitcher.KeySwitchConfig;
import ru.layoutswitcher.LayoutDictionary;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class KeySwitchModMenu implements ModMenuApi {
    private static final String[] UI_LANGUAGES = {
            "en", "ru", "es", "fr", "de", "it", "pt_br", "pl", "uk", "tr", "nl", "cs"
    };
    private static final String[] UI_LANGUAGE_NAMES = {
            "English", "Русский", "Español", "Français", "Deutsch", "Italiano",
            "Português (Brasil)", "Polski", "Українська", "Türkçe", "Nederlands", "Čeština"
    };
    private static final String[] LABELS = {
            "Enable / Disable", "Mod language", "Language for /", "Language for T",
            "Select language", "Search languages...", "Favorites only", "Back",
            "Previous", "Next", "Enabled", "Disabled"
    };
    private static final String[][] TRANSLATIONS = {
            LABELS,
            {"Включить / выключить", "Язык мода", "Язык для /", "Язык для T", "Выбор языка",
                    "Поиск языков...", "Только избранное", "Назад", "Назад", "Далее", "Включено", "Выключено"},
            {"Activar / desactivar", "Idioma del mod", "Idioma para /", "Idioma para T", "Seleccionar idioma",
                    "Buscar idiomas...", "Solo favoritos", "Volver", "Anterior", "Siguiente", "Activado", "Desactivado"},
            {"Activer / désactiver", "Langue du mod", "Langue pour /", "Langue pour T", "Choisir la langue",
                    "Rechercher des langues...", "Favoris uniquement", "Retour", "Précédent", "Suivant", "Activé", "Désactivé"},
            {"Aktivieren / deaktivieren", "Mod-Sprache", "Sprache für /", "Sprache für T", "Sprache auswählen",
                    "Sprachen suchen...", "Nur Favoriten", "Zurück", "Zurück", "Weiter", "Aktiviert", "Deaktiviert"},
            {"Attiva / disattiva", "Lingua della mod", "Lingua per /", "Lingua per T", "Seleziona lingua",
                    "Cerca lingue...", "Solo preferiti", "Indietro", "Precedente", "Successivo", "Attivato", "Disattivato"},
            {"Ativar / desativar", "Idioma do mod", "Idioma para /", "Idioma para T", "Selecionar idioma",
                    "Pesquisar idiomas...", "Apenas favoritos", "Voltar", "Anterior", "Próximo", "Ativado", "Desativado"},
            {"Włącz / wyłącz", "Język moda", "Język dla /", "Język dla T", "Wybierz język",
                    "Szukaj języków...", "Tylko ulubione", "Wstecz", "Poprzednia", "Następna", "Włączony", "Wyłączony"},
            {"Увімкнути / вимкнути", "Мова моду", "Мова для /", "Мова для T", "Вибрати мову",
                    "Пошук мов...", "Лише обране", "Назад", "Попередня", "Наступна", "Увімкнено", "Вимкнено"},
            {"Aç / Kapat", "Mod dili", "/ için dil", "T için dil", "Dil seç",
                    "Dil ara...", "Yalnızca favoriler", "Geri", "Önceki", "Sonraki", "Açık", "Kapalı"},
            {"Inschakelen / uitschakelen", "Modtaal", "Taal voor /", "Taal voor T", "Taal kiezen",
                    "Talen zoeken...", "Alleen favorieten", "Terug", "Vorige", "Volgende", "Ingeschakeld", "Uitgeschakeld"},
            {"Zapnout / vypnout", "Jazyk modu", "Jazyk pro /", "Jazyk pro T", "Vybrat jazyk",
                    "Hledat jazyky...", "Pouze oblíbené", "Zpět", "Předchozí", "Další", "Zapnuto", "Vypnuto"}
    };

    private static String tr(String key) {
        String language = KeySwitchConfig.getUiLanguage();
        for (int i = 0; i < UI_LANGUAGES.length; i++) {
            if (UI_LANGUAGES[i].equals(language)) {
                for (int k = 0; k < LABELS.length; k++) {
                    if (LABELS[k].equals(key)) return TRANSLATIONS[i][k];
                }
            }
        }
        return key;
    }

    private static String languageName(String id) {
        LayoutDictionary.Layout layout = LayoutDictionary.get(id);
        return layout == null ? id : layout.name();
    }

    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return KeySwitchMainScreen::new;
    }

    private static final class KeySwitchMainScreen extends Screen {
        private final Screen parent;
        private ButtonWidget enabledButton;
        private ButtonWidget uiLanguageButton;

        KeySwitchMainScreen(Screen parent) {
            super(Text.literal("KeySwitch"));
            this.parent = parent;
        }

        @Override
        protected void init() {
            int buttonWidth = Math.min(300, width - 40);
            int x = (width - buttonWidth) / 2;
            int y = Math.max(35, height / 2 - 75);

            enabledButton = addDrawableChild(ButtonWidget.builder(enabledText(), button -> {
                KeySwitchConfig.setEnabled(!KeySwitchConfig.isEnabled());
                button.setMessage(enabledText());
            }).dimensions(x, y, buttonWidth, 20).build());

            addDrawableChild(ButtonWidget.builder(layoutText(true), button ->
                    client.setScreen(new LanguagePickerScreen(this, true)))
                    .dimensions(x, y + 26, buttonWidth, 20).build());

            addDrawableChild(ButtonWidget.builder(layoutText(false), button ->
                    client.setScreen(new LanguagePickerScreen(this, false)))
                    .dimensions(x, y + 52, buttonWidth, 20).build());

            uiLanguageButton = addDrawableChild(ButtonWidget.builder(uiLanguageText(), button -> {
                String current = KeySwitchConfig.getUiLanguage();
                int index = 0;
                for (int i = 0; i < UI_LANGUAGES.length; i++) {
                    if (UI_LANGUAGES[i].equals(current)) index = i;
                }
                KeySwitchConfig.setUiLanguage(UI_LANGUAGES[(index + 1) % UI_LANGUAGES.length]);
                client.setScreen(new KeySwitchMainScreen(parent));
            }).dimensions(x, y + 78, buttonWidth, 20).build());

            addDrawableChild(ButtonWidget.builder(Text.translatable("gui.done"), button -> close())
                    .dimensions(x, y + 112, buttonWidth, 20).build());
        }

        private Text enabledText() {
            return Text.literal(tr(KeySwitchConfig.isEnabled() ? "Enabled" : "Disabled")
                    + ": " + tr("Enable / Disable"));
        }

        private Text layoutText(boolean command) {
            String id = command ? KeySwitchConfig.getCommandLanguage() : KeySwitchConfig.getChatLanguage();
            return Text.literal(tr(command ? "Language for /" : "Language for T") + ": " + languageName(id));
        }

        private Text uiLanguageText() {
            int index = 0;
            for (int i = 0; i < UI_LANGUAGES.length; i++) {
                if (UI_LANGUAGES[i].equals(KeySwitchConfig.getUiLanguage())) index = i;
            }
            return Text.literal(tr("Mod language") + ": " + UI_LANGUAGE_NAMES[index]);
        }

        @Override
        public void render(net.minecraft.client.gui.DrawContext context, int mouseX, int mouseY, float delta) {
            renderBackground(context, mouseX, mouseY, delta);
            super.render(context, mouseX, mouseY, delta);
            context.drawCenteredTextWithShadow(textRenderer, title, width / 2, Math.max(12, height / 2 - 112), 0xFFFFFF);
        }

        @Override
        public void close() {
            if (client != null) client.setScreen(parent);
        }
    }

    private static final class LanguagePickerScreen extends Screen {
        private final Screen parent;
        private final boolean command;
        private final List<LayoutDictionary.Layout> filtered = new ArrayList<>();
        private final List<ButtonWidget> rowButtons = new ArrayList<>();
        private int rows = 8;
        private TextFieldWidget search;
        private ButtonWidget favoritesButton;
        private LanguageScrollSlider scrollSlider;
        private int offset;
        private boolean favoritesOnly;

        private final class LanguageScrollSlider extends SliderWidget {
            LanguageScrollSlider(int x, int y, int height) {
                super(x, y, 18, height, Text.empty(),
                        maxOffset() == 0 ? 0.0 : (double) offset / maxOffset());
            }

            @Override
            protected void updateMessage() {
                // No text label on the vertical slider.
            }

            @Override
            protected void applyValue() {
                int nextOffset = (int) Math.round(value * maxOffset());
                if (nextOffset != offset) {
                    offset = nextOffset;
                    rebuildRows();
                }
            }

            private void setFromMouse(double mouseY) {
                double trackHeight = Math.max(1, getHeight() - 8);
                value = Math.max(0.0, Math.min(1.0,
                        (mouseY - getY() - 4.0) / trackHeight));
                applyValue();
            }

            @Override
            protected void onClick(double mouseX, double mouseY) {
                setFromMouse(mouseY);
            }

            @Override
            protected void onDrag(double mouseX, double mouseY, double deltaX, double deltaY) {
                setFromMouse(mouseY);
            }

            @Override
            protected void renderWidget(net.minecraft.client.gui.DrawContext context,
                                         int mouseX, int mouseY, float delta) {
                int centerX = getX() + getWidth() / 2;
                int trackTop = getY() + 4;
                int trackBottom = getY() + getHeight() - 4;
                context.fill(centerX - 2, trackTop, centerX + 2, trackBottom, 0xFF555555);
                int thumbY = trackTop + (int) Math.round(
                        value * Math.max(0, trackBottom - trackTop - 8));
                int thumbColor = isHovered() ? 0xFFFFFFFF : 0xFFE0E0E0;
                context.fill(getX() + 2, thumbY, getX() + getWidth() - 2, thumbY + 8, 0xFF202020);
                context.fill(getX() + 3, thumbY + 1, getX() + getWidth() - 3, thumbY + 7, thumbColor);
            }

            void syncToOffset() {
                value = maxOffset() == 0 ? 0.0 : (double) offset / maxOffset();
            }
        }

        LanguagePickerScreen(Screen parent, boolean command) {
            super(Text.literal(tr("Select language")));
            this.parent = parent;
            this.command = command;
        }

        @Override
        protected void init() {
            int listWidth = Math.min(340, width - 32);
            int x = (width - listWidth) / 2;
            int contentWidth = listWidth - 26;
            int y = Math.max(26, height / 2 - 125);
            rows = Math.max(1, Math.min(8, (height - (y + 48) - 82) / 22));

            search = addDrawableChild(new TextFieldWidget(textRenderer, x, y, contentWidth, 20,
                    Text.literal(tr("Search languages..."))));
            search.setPlaceholder(Text.literal(tr("Search languages...")));
            search.setChangedListener(value -> {
                offset = 0;
                filter();
                rebuildRows();
            });

            favoritesButton = addDrawableChild(ButtonWidget.builder(favoritesText(), button -> {
                favoritesOnly = !favoritesOnly;
                offset = 0;
                filter();
                rebuildRows();
                button.setMessage(favoritesText());
            }).dimensions(x, y + 25, contentWidth, 20).build());

            filter();
            int sliderY = y + 48;
            int sliderHeight = rows * 22 - 2;
            scrollSlider = addDrawableChild(new LanguageScrollSlider(x + listWidth - 18, sliderY, sliderHeight));

            rebuildRows();

            addDrawableChild(ButtonWidget.builder(Text.literal(tr("Back")), button -> close())
                    .dimensions(x, height - 28, contentWidth, 20).build());
        }

        private Text favoritesText() {
            return Text.literal((favoritesOnly ? "★ " : "☆ ") + tr("Favorites only"));
        }

        private int maxOffset() {
            return Math.max(0, filtered.size() - rows);
        }

        private void filter() {
            filtered.clear();
            String query = search == null ? "" : search.getText().trim().toLowerCase(Locale.ROOT);
            for (LayoutDictionary.Layout layout : LayoutDictionary.all()) {
                boolean matches = query.isEmpty()
                        || layout.name().toLowerCase(Locale.ROOT).contains(query)
                        || layout.id().toLowerCase(Locale.ROOT).contains(query);
                if (matches && (!favoritesOnly || KeySwitchConfig.isFavorite(layout.id()))) filtered.add(layout);
            }
            filtered.sort((a, b) -> Boolean.compare(
                    KeySwitchConfig.isFavorite(b.id()), KeySwitchConfig.isFavorite(a.id())));
            offset = Math.min(offset, maxOffset());
        }

        private void rebuildRows() {
            if (search == null) return;
            filter();
            // Remove only language-row controls. Footer navigation and Back stay attached to the screen.
            for (ButtonWidget rowButton : rowButtons) remove(rowButton);
            rowButtons.clear();
            if (scrollSlider != null) scrollSlider.syncToOffset();
            int x = search.getX();
            int y = search.getY() + 48;
            int width = search.getWidth();
            String selected = command ? KeySwitchConfig.getCommandLanguage() : KeySwitchConfig.getChatLanguage();
            for (int i = 0; i < rows && offset + i < filtered.size(); i++) {
                LayoutDictionary.Layout layout = filtered.get(offset + i);
                int row = i;
                int rowY = y + i * 22;
                ButtonWidget languageButton = addDrawableChild(ButtonWidget.builder(Text.literal(
                        (layout.id().equals(selected) ? "» " : "") + layout.name()),
                        button -> {
                            if (command) KeySwitchConfig.setCommandLanguage(layout.id());
                            else KeySwitchConfig.setChatLanguage(layout.id());
                            close();
                        }).dimensions(x, rowY, width - 28, 20).build());
                rowButtons.add(languageButton);
                ButtonWidget favoriteButton = addDrawableChild(ButtonWidget.builder(Text.literal(KeySwitchConfig.isFavorite(layout.id()) ? "★" : "☆"),
                        button -> {
                            KeySwitchConfig.toggleFavorite(layout.id());
                            rebuildRows();
                        }).dimensions(x + width - 25, rowY, 25, 20).build());
                rowButtons.add(favoriteButton);
            }
        }

        @Override
        public void render(net.minecraft.client.gui.DrawContext context, int mouseX, int mouseY, float delta) {
            renderBackground(context, mouseX, mouseY, delta);
            super.render(context, mouseX, mouseY, delta);
            String key = tr(command ? "Language for /" : "Language for T");
            context.drawCenteredTextWithShadow(textRenderer, key, width / 2, Math.max(8, search.getY() - 18), 0xFFFFFF);
        }

        @Override
        public void close() {
            if (client != null) client.setScreen(parent);
        }
    }
}
