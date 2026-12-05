package ru.layoutswitcher.modmenu;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.util.Identifier;
import net.minecraft.text.Text;
import net.minecraft.util.Util;
import ru.layoutswitcher.KeySwitchConfig;
import ru.layoutswitcher.LayoutDictionary;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class KeySwitchModMenu implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return KeySwitchMainScreen::new;
    }

    // Restrained graphite palette: blue is an accent, not a surface color.
    private static final int BG_TOP = 0xFF111315;
    private static final int BG_BOTTOM = 0xFF191D20;
    private static final int PANEL = 0xFF202529;
    private static final int PANEL_LIGHT = 0xFF292F33;
    private static final int PANEL_HOVER = 0xFF343C41;
    private static final int WHITE = 0xFFF2F0EA;
    private static final int MUTED = 0xFFA5AAA9;
    private static final int CYAN = 0xFF83B9A8;
    private static final int BLUE = 0xFF79A9D2;
    private static final int PURPLE = 0xFFC09AB5;
    private static final int BORDER = 0xFF454D51;
    private static final int AMBER = 0xFFD4A878;
    private static final Identifier PANEL_TEXTURE = Identifier.of("keyswitch", "textures/gui/panel_tile.png");
    private static final Identifier CORNER_TEXTURE = Identifier.of("keyswitch", "textures/gui/corner_accent.png");
    private static String tr(String en, String ru) { return "ru".equals(KeySwitchConfig.getUiLanguage()) ? ru : en; }

    private static Text txt(String value) {
        return Text.literal(value);
    }

    private static String languageName(String id) {
        LayoutDictionary.Layout layout = LayoutDictionary.get(id);
        return layout == null ? id : layout.name();
    }

    // Flat, low-cost geometry: crisp square corners and no per-pixel effects.
    private static void rounded(DrawContext context, int x, int y, int width, int height,
                                int radius, int color) {
        if (width > 0 && height > 0) context.fill(x, y, x + width, y + height, color);
    }

    private static void background(DrawContext context, int width, int height) {
        context.fillGradient(0, 0, width, height, BG_TOP, BG_BOTTOM);
        context.fill(0, 0, width, 2, 0xFF343B3E);
        // Small, quiet corner marks give the screen a finished frame without flooding it with color.
        context.fill(18, 18, 42, 19, 0x88D4A878);
        context.fill(18, 18, 19, 42, 0x8883B9A8);
        context.fill(width - 42, height - 19, width - 18, height - 18, 0x88C09AB5);
        context.fill(width - 19, height - 42, width - 18, height - 18, 0x8879A9D2);
    }

    private static void panel(DrawContext context, int x, int y, int width, int height) {
        context.fill(x - 5, y + 6, x + width + 5, y + height + 6, 0x55000000);
        context.fill(x - 1, y - 1, x + width + 1, y + height + 1, BORDER);
        context.fill(x, y, x + width, y + height, PANEL);
        context.drawTexture(RenderPipelines.GUI_TEXTURED, PANEL_TEXTURE, x, y, 0, 0, width, height, 64, 64);
        context.fill(x, y, x + width, y + height, 0xAA202529);
        int innerWidth = width - 2;
        context.fill(x + 1, y + 1, x + 1 + innerWidth / 3, y + 3, AMBER);
        context.fill(x + 1 + innerWidth / 3, y + 1, x + 1 + innerWidth * 2 / 3, y + 3, CYAN);
        context.fill(x + 1 + innerWidth * 2 / 3, y + 1, x + width - 1, y + 3, PURPLE);
        context.fill(x + 20, y + 59, x + width - 20, y + 60, 0x665B6265);
    }

    private static void card(DrawContext context, int x, int y, int width, int height,
                             boolean hovered, int accent) {
        context.fill(x, y + 3, x + width, y + height + 3, 0x44000000);
        context.fill(x, y, x + width, y + height, hovered ? PANEL_HOVER : PANEL_LIGHT);
        context.fill(x, y, x + 3, y + height, accent);
        context.fill(x + 3, y, x + width - 1, y + 1, 0x446F7B82);
        context.fill(x + width - 1, y + 1, x + width, y + height - 1, 0x334A555B);
    }

    private static boolean inside(double mx, double my, int x, int y, int width, int height) {
        return mx >= x && mx < x + width && my >= y && my < y + height;
    }

    private static void centered(DrawContext context, net.minecraft.client.font.TextRenderer renderer,
                                 String value, int centerX, int y, int color) {
        context.drawCenteredTextWithShadow(renderer, value, centerX, y, color);
    }

    private static final class KeySwitchMainScreen extends Screen {
        private final Screen parent;
        private int panelX, panelY, panelW, panelH;

        KeySwitchMainScreen(Screen parent) {
            super(txt("KeySwitch"));
            this.parent = parent;
        }

        @Override
        protected void init() {
            panelW = Math.min(520, width - 32);
            panelH = Math.min(390, height - 24);
            panelX = (width - panelW) / 2;
            panelY = (height - panelH) / 2;
        }

        @Override
        public void render(DrawContext context, int mouseX, int mouseY, float delta) {
            background(context, width, height);
            panel(context, panelX, panelY, panelW, panelH);
            int left = panelX + 24;
            int right = panelX + panelW - 24;
            boolean enabled = KeySwitchConfig.isEnabled();

            context.fill(left, panelY + 15, left + 44, panelY + 59, 0xFF30383C);
            context.fill(left + 4, panelY + 19, left + 40, panelY + 55, 0xFF171B1E);
            context.fill(left + 4, panelY + 19, left + 16, panelY + 22, AMBER);
            context.fill(left + 16, panelY + 19, left + 28, panelY + 22, CYAN);
            context.fill(left + 28, panelY + 19, left + 40, panelY + 22, PURPLE);
            context.fill(left + 4, panelY + 22, left + 7, panelY + 55, BLUE);
            context.drawTexture(RenderPipelines.GUI_TEXTURED, CORNER_TEXTURE, left + 4, panelY + 19, 0, 0, 36, 36, 64, 64);
            centered(context, textRenderer, "K", left + 23, panelY + 29, WHITE);
            context.drawTextWithShadow(textRenderer, "KeySwitch", left + 57, panelY + 18, WHITE);
            context.drawTextWithShadow(textRenderer, tr("LAYOUT SWITCHER", "ПЕРЕКЛЮЧЕНИЕ РАСКЛАДКИ"), left + 58, panelY + 39, MUTED);

            int stateW = 76;
            int stateX = right - stateW;
            context.fill(stateX, panelY + 24, right, panelY + 45, enabled ? 0xFF29483F : 0xFF41474A);
            context.fill(stateX + 7, panelY + 31, stateX + 13, panelY + 37, enabled ? CYAN : MUTED);
            centered(context, textRenderer, enabled ? tr("ENABLED", "ВКЛЮЧЕНО") : tr("DISABLED", "ВЫКЛЮЧЕНО"), stateX + 48, panelY + 30, WHITE);

            context.fill(left, panelY + 70, right, panelY + 71, 0x665B6265);
            context.drawTextWithShadow(textRenderer, tr("GENERAL SETTINGS", "ОСНОВНЫЕ НАСТРОЙКИ"), left, panelY + 82, AMBER);
            context.drawTextWithShadow(textRenderer, tr("Four settings. Independent layouts.", "Четыре настройки. Независимые раскладки."), right - 210, panelY + 82, MUTED);

            int rowY = panelY + 105;
            int rowW = panelW - 48;
            boolean toggleHover = inside(mouseX, mouseY, left, rowY, rowW, 47);
            card(context, left, rowY, rowW, 47, toggleHover, enabled ? CYAN : 0xFF737D80);
            context.fill(left + 13, rowY + 10, left + 40, rowY + 37, 0xFF3B4649);
            centered(context, textRenderer, "II", left + 26, rowY + 17, WHITE);
            context.drawTextWithShadow(textRenderer, tr("Enable / Disable", "Включение мода"), left + 51, rowY + 9, WHITE);
            context.drawTextWithShadow(textRenderer, tr("Turn KeySwitch on or off", "Включить или отключить KeySwitch"), left + 51, rowY + 26, MUTED);
            int pillX = right - 72;
            context.fill(pillX, rowY + 12, pillX + 61, rowY + 35, enabled ? 0xFF36594D : 0xFF454C50);
            centered(context, textRenderer, enabled ? tr("ON", "ВКЛ") : tr("OFF", "ВЫКЛ"), pillX + 30, rowY + 19, WHITE);

            int uiY = rowY + 54;
            boolean uiHover = inside(mouseX, mouseY, left, uiY, rowW, 40);
            card(context, left, uiY, rowW, 40, uiHover, PURPLE);
            context.fill(left + 12, uiY + 7, left + 39, uiY + 33, 0xFF493B46);
            centered(context, textRenderer, "文", left + 25, uiY + 14, WHITE);
            context.drawTextWithShadow(textRenderer, tr("MOD LANGUAGE", "ЯЗЫК МОДА"), left + 51, uiY + 6, PURPLE);
            context.drawTextWithShadow(textRenderer, tr("Language used in this menu", "Язык интерфейса KeySwitch"), left + 51, uiY + 22, MUTED);
            String uiName = "ru".equals(KeySwitchConfig.getUiLanguage()) ? "Русский" : "English";
            centered(context, textRenderer, uiName + "  v", right - 68, uiY + 14, WHITE);

            int gap = 12;
            int tileW = (rowW - gap) / 2;
            int tileY = rowY + 108;
            int tileH = 86;
            boolean commandHover = inside(mouseX, mouseY, left, tileY, tileW, tileH);
            card(context, left, tileY, tileW, tileH, commandHover, BLUE);
            context.fill(left + 12, tileY + 12, left + 46, tileY + 46, 0xFF35434A);
            context.fill(left + 12, tileY + 12, left + 46, tileY + 14, BLUE);
            centered(context, textRenderer, "/", left + 29, tileY + 21, WHITE);
            context.drawTextWithShadow(textRenderer, tr("LANGUAGE FOR /", "РАСКЛАДКА ДЛЯ /"), left + 58, tileY + 15, BLUE);
            context.drawTextWithShadow(textRenderer, languageName(KeySwitchConfig.getCommandLanguage()), left + 58, tileY + 34, WHITE);
            context.drawTextWithShadow(textRenderer, tr("SELECT LANGUAGE  >", "ВЫБРАТЬ ЯЗЫК  >"), left + 13, tileY + 65, MUTED);

            int chatX = left + tileW + gap;
            boolean chatHover = inside(mouseX, mouseY, chatX, tileY, tileW, tileH);
            card(context, chatX, tileY, tileW, tileH, chatHover, PURPLE);
            context.fill(chatX + 12, tileY + 12, chatX + 46, tileY + 46, 0xFF493B46);
            context.fill(chatX + 12, tileY + 12, chatX + 46, tileY + 14, PURPLE);
            centered(context, textRenderer, "T", chatX + 29, tileY + 21, WHITE);
            context.drawTextWithShadow(textRenderer, tr("LANGUAGE FOR T", "РАСКЛАДКА ДЛЯ T"), chatX + 58, tileY + 15, PURPLE);
            context.drawTextWithShadow(textRenderer, languageName(KeySwitchConfig.getChatLanguage()), chatX + 58, tileY + 34, WHITE);
            context.drawTextWithShadow(textRenderer, tr("SELECT LANGUAGE  >", "ВЫБРАТЬ ЯЗЫК  >"), chatX + 13, tileY + 65, MUTED);

            context.fill(left, panelY + panelH - 34, right, panelY + panelH - 33, 0x665B6265);
            centered(context, textRenderer, tr("SELECT A KEY CARD TO CONFIGURE ITS LAYOUT", "ВЫБЕРИТЕ КАРТОЧКУ КЛАВИШИ ДЛЯ НАСТРОЙКИ"),
                    width / 2, panelY + panelH - 22, MUTED);
            super.render(context, mouseX, mouseY, delta);
        }

        @Override
        public boolean mouseClicked(Click click, boolean doubled) {
            double mouseX = click.x();
            double mouseY = click.y();
            if (click.button() == 0) {
                int left = panelX + 24;
                int rowW = panelW - 48;
                int rowY = panelY + 105;
                int tileW = (rowW - 12) / 2;
                int tileY = rowY + 108;
                if (inside(mouseX, mouseY, left, rowY, rowW, 47)) {
                    KeySwitchConfig.setEnabled(!KeySwitchConfig.isEnabled());
                    return true;
                }
                if (inside(mouseX, mouseY, left, rowY + 54, rowW, 40)) {
                    KeySwitchConfig.setUiLanguage("ru".equals(KeySwitchConfig.getUiLanguage()) ? "en" : "ru");
                    return true;
                }
                if (inside(mouseX, mouseY, left, tileY, tileW, 86)) {
                    client.setScreen(new LanguagePickerScreen(this, true));
                    return true;
                }
                if (inside(mouseX, mouseY, left + tileW + 12, tileY, tileW, 86)) {
                    client.setScreen(new LanguagePickerScreen(this, false));
                    return true;
                }
            }
            return super.mouseClicked(click, doubled);
        }

        @Override
        public void close() {
            if (client != null) client.setScreen(parent);
        }
    }

    private static final class LanguagePickerScreen extends Screen {
        private static final int ROWS = 6;
        private final Screen parent;
        private final boolean command;
        private final List<LayoutDictionary.Layout> filtered = new ArrayList<>();
        private TextFieldWidget search;
        private int offset;
        private boolean favoritesOnly;
        private int panelX, panelY, panelW, panelH;

        LanguagePickerScreen(Screen parent, boolean command) {
            super(txt(tr("Select language", "Выбор языка")));
            this.parent = parent;
            this.command = command;
        }

        @Override
        protected void init() {
            panelW = Math.min(460, width - 28);
            panelH = Math.min(440, height - 24);
            panelX = (width - panelW) / 2;
            panelY = (height - panelH) / 2;
            search = addDrawableChild(new TextFieldWidget(textRenderer, panelX + 22, panelY + 76,
                    panelW - 44, 26, txt(tr("Search", "Поиск"))));
            search.setPlaceholder(txt(tr("Search by language name...", "Поиск по названию языка...")));
            search.setChangedListener(value -> {
                offset = 0;
                filter();
            });
            filter();
        }

        private void filter() {
            filtered.clear();
            String query = search == null ? "" : search.getText().trim().toLowerCase(Locale.ROOT);
            for (LayoutDictionary.Layout layout : LayoutDictionary.all()) {
                boolean matchesQuery = query.isEmpty()
                        || layout.name().toLowerCase(Locale.ROOT).contains(query)
                        || layout.id().toLowerCase(Locale.ROOT).contains(query);
                if (matchesQuery && (!favoritesOnly || KeySwitchConfig.isFavorite(layout.id()))) {
                    filtered.add(layout);
                }
            }
            filtered.sort((a, b) -> Boolean.compare(
                    KeySwitchConfig.isFavorite(b.id()), KeySwitchConfig.isFavorite(a.id())));
            offset = Math.min(offset, Math.max(0, filtered.size() - ROWS));
        }

        @Override
        public void render(DrawContext context, int mouseX, int mouseY, float delta) {
            background(context, width, height);
            panel(context, panelX, panelY, panelW, panelH);
            context.fill(panelX + 22, panelY + 17, panelX + 25, panelY + 48, command ? BLUE : PURPLE);
            centered(context, textRenderer, command ? tr("LANGUAGE FOR /", "РАСКЛАДКА ДЛЯ /") : tr("LANGUAGE FOR T", "РАСКЛАДКА ДЛЯ T"),
                    width / 2, panelY + 19, WHITE);
            centered(context, textRenderer, tr("Choose the layout for this key", "Выберите раскладку для этой клавиши"),
                    width / 2, panelY + 40, MUTED);
            context.drawTextWithShadow(textRenderer, tr("SEARCH LANGUAGES", "ПОИСК ЯЗЫКОВ"), panelX + 23, panelY + 64, AMBER);
            super.render(context, mouseX, mouseY, delta);

            int filterX = panelX + 22;
            int filterY = panelY + 108;
            boolean filterHover = inside(mouseX, mouseY, filterX, filterY, 112, 22);
            context.fill(filterX, filterY, filterX + 112, filterY + 22,
                    favoritesOnly || filterHover ? 0xFF484039 : 0xFF30363A);
            context.fill(filterX, filterY, filterX + 2, filterY + 22, AMBER);
            centered(context, textRenderer, favoritesOnly ? tr("★ FAVORITES  ON", "★ ИЗБРАННОЕ  ВКЛ") : tr("☆ FAVORITES", "☆ ИЗБРАННОЕ"),
                    filterX + 58, filterY + 7, favoritesOnly ? AMBER : WHITE);
            context.drawTextWithShadow(textRenderer, KeySwitchConfig.favoriteCount() + " " + tr("saved", "сохранено"),
                    filterX + 122, filterY + 7, MUTED);

            int listX = panelX + 22;
            int listY = panelY + 139;
            int rowW = panelW - 44;
            String selected = command ? KeySwitchConfig.getCommandLanguage() : KeySwitchConfig.getChatLanguage();
            for (int i = 0; i < ROWS; i++) {
                int index = offset + i;
                if (index >= filtered.size()) break;
                LayoutDictionary.Layout layout = filtered.get(index);
                int y = listY + i * 36;
                boolean hovered = inside(mouseX, mouseY, listX, y, rowW, 31);
                boolean active = layout.id().equals(selected);
                boolean favorite = KeySwitchConfig.isFavorite(layout.id());
                card(context, listX, y, rowW, 31, hovered || active, active ? AMBER : (favorite ? CYAN : BORDER));
                if (active) {
                    context.fill(listX + 4, y + 4, listX + rowW - 4, y + 27, 0x334F4938);
                    context.fill(listX + 3, y + 4, listX + 5, y + 27, AMBER);
                }
                context.drawTextWithShadow(textRenderer, layout.name(), listX + 13, y + 10, active ? 0xFFFFE5B8 : WHITE);
                context.drawTextWithShadow(textRenderer, layout.id().toUpperCase(Locale.ROOT),
                        listX + rowW - 104, y + 10, MUTED);
                centered(context, textRenderer, favorite ? "★" : "☆",
                        listX + rowW - 37, y + 9, favorite ? AMBER : MUTED);
                if (active) context.drawTextWithShadow(textRenderer, "✓", listX + rowW - 17, y + 9, CYAN);
            }

            int footerY = panelY + panelH - 43;
            String count = filtered.isEmpty()
                    ? (favoritesOnly ? tr("No favorites yet — tap ☆ on a language", "Пока нет избранного — нажмите ☆ у языка") : tr("No matching languages", "Языки не найдены"))
                    : (offset + 1) + "–" + Math.min(offset + ROWS, filtered.size()) + " " + tr("of", "из") + " " + filtered.size();
            context.drawTextWithShadow(textRenderer, count, panelX + 23, footerY + 8, MUTED);
            int backX = panelX + panelW - 105;
            context.fill(backX, footerY, backX + 82, footerY + 27,
                    inside(mouseX, mouseY, backX, footerY, 82, 27) ? 0xFF49433A : 0xFF343A3D);
            context.fill(backX, footerY, backX + 82, footerY + 2, AMBER);
            centered(context, textRenderer, tr("BACK", "НАЗАД"), backX + 41, footerY + 9, WHITE);
        }

        @Override
        public boolean mouseClicked(Click click, boolean doubled) {
            double mouseX = click.x();
            double mouseY = click.y();
            if (click.button() == 0) {
                int listX = panelX + 22;
                int filterX = panelX + 22;
                int filterY = panelY + 108;
                if (inside(mouseX, mouseY, filterX, filterY, 112, 22)) {
                    favoritesOnly = !favoritesOnly;
                    offset = 0;
                    filter();
                    return true;
                }
                int listY = panelY + 139;
                int rowW = panelW - 44;
                for (int i = 0; i < ROWS; i++) {
                    int index = offset + i;
                    if (index >= filtered.size()) break;
                    int y = listY + i * 36;
                    if (inside(mouseX, mouseY, listX + rowW - 51, y, 22, 31)) {
                        KeySwitchConfig.toggleFavorite(filtered.get(index).id());
                        filter();
                        return true;
                    }
                    if (inside(mouseX, mouseY, listX, y, rowW - 52, 31)) {
                        String id = filtered.get(index).id();
                        if (command) KeySwitchConfig.setCommandLanguage(id);
                        else KeySwitchConfig.setChatLanguage(id);
                        client.setScreen(parent);
                        return true;
                    }
                }
                int backX = panelX + panelW - 105;
                int footerY = panelY + panelH - 43;
                if (inside(mouseX, mouseY, backX, footerY, 82, 27)) {
                    client.setScreen(parent);
                    return true;
                }
            }
            return super.mouseClicked(click, doubled);
        }

        @Override
        public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
            int old = offset;
            offset = Math.max(0, Math.min(offset - (int) Math.signum(verticalAmount) * 2,
                    Math.max(0, filtered.size() - ROWS)));
            return old != offset || super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
        }

        @Override
        public void close() {
            if (client != null) client.setScreen(parent);
        }
    }
}