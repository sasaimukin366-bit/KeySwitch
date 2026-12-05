package ru.layoutswitcher.modmenu;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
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
        context.fill(18, 18, 42, 19, 0x665B7485);
        context.fill(18, 18, 19, 42, 0x665B7485);
        context.fill(width - 42, height - 19, width - 18, height - 18, 0x665B7485);
        context.fill(width - 19, height - 42, width - 18, height - 18, 0x665B7485);
    }

    private static void panel(DrawContext context, int x, int y, int width, int height) {
        context.fill(x - 5, y + 6, x + width + 5, y + height + 6, 0x55000000);
        context.fill(x - 1, y - 1, x + width + 1, y + height + 1, BORDER);
        context.fill(x, y, x + width, y + height, PANEL);
        context.fill(x + 1, y + 1, x + width - 1, y + 3, BLUE);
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
            panelW = Math.min(500, width - 32);
            panelH = 310;
            panelX = (width - panelW) / 2;
            panelY = (height - panelH) / 2;
        }

        @Override
        public void render(DrawContext context, int mouseX, int mouseY, float delta) {
            background(context, width, height);
            panel(context, panelX, panelY, panelW, panelH);

            int left = panelX + 24;
            int right = panelX + panelW - 24;
            context.fill(left, panelY + 16, left + 34, panelY + 50, 0xFF28577A);
            context.fill(left + 4, panelY + 20, left + 30, panelY + 46, 0xFF347DAA);
            centered(context, textRenderer, "K", left + 17, panelY + 27, WHITE);
            context.drawTextWithShadow(textRenderer, "KEYSWITCH", left + 45, panelY + 19, WHITE);
            context.drawTextWithShadow(textRenderer, "SMART INPUT LAYOUTS", left + 45, panelY + 34, MUTED);
            boolean enabled = KeySwitchConfig.isEnabled();
            int stateW = 67;
            int stateX = right - stateW;
            context.fill(stateX, panelY + 22, right, panelY + 43, enabled ? 0xFF245C68 : 0xFF4A5261);
            context.fill(stateX + 5, panelY + 29, stateX + 11, panelY + 35, enabled ? CYAN : MUTED);
            centered(context, textRenderer, enabled ? "ACTIVE" : "PAUSED", stateX + 42, panelY + 29, WHITE);
            context.fill(left, panelY + 60, right, panelY + 61, 0x665B8BAE);
            context.drawTextWithShadow(textRenderer, "YOUR INPUT", left, panelY + 72, BLUE);
            context.drawTextWithShadow(textRenderer, "Configure each key independently", right - 174, panelY + 72, MUTED);

            int rowY = panelY + 94;
            int rowW = panelW - 48;
            boolean toggleHover = inside(mouseX, mouseY, left, rowY, rowW, 54);
            card(context, left, rowY, rowW, 54, toggleHover, enabled ? CYAN : 0xFF75869A);
            context.fill(left + 14, rowY + 12, left + 42, rowY + 40, 0xFF29485C);
            centered(context, textRenderer, "Ⅱ", left + 28, rowY + 21, CYAN);
            context.drawTextWithShadow(textRenderer, "Automatic switching", left + 53, rowY + 10, WHITE);
            context.drawTextWithShadow(textRenderer, "Enable or temporarily pause layout changes", left + 53, rowY + 29, MUTED);
            int pillW = 72;
            int pillX = right - pillW - 10;
            int pillY = rowY + 15;
            context.fill(pillX, pillY, pillX + pillW, pillY + 25, enabled ? 0xFF176D83 : 0xFF46566A);
            context.fill(pillX + (enabled ? 51 : 5), pillY + 5, pillX + (enabled ? 66 : 20), pillY + 20, enabled ? 0xFFB7F5F0 : 0xFFCFD6DF);
            centered(context, textRenderer, enabled ? "ON" : "OFF", pillX + 28, pillY + 8, WHITE);

            int commandY = rowY + 66;
            boolean commandHover = inside(mouseX, mouseY, left, commandY, rowW, 54);
            card(context, left, commandY, rowW, 54, commandHover, BLUE);
            context.fill(left + 13, commandY + 9, left + 51, commandY + 45, 0xFF285C83);
            context.fill(left + 16, commandY + 12, left + 48, commandY + 42, 0xFF347DAA);
            centered(context, textRenderer, "/", left + 32, commandY + 21, WHITE);
            context.drawTextWithShadow(textRenderer, "COMMAND KEY", left + 62, commandY + 9, BLUE);
            context.drawTextWithShadow(textRenderer, languageName(KeySwitchConfig.getCommandLanguage()), left + 62, commandY + 27, WHITE);
            context.drawTextWithShadow(textRenderer, "›", right - 21, commandY + 17, CYAN);

            int chatY = commandY + 62;
            boolean chatHover = inside(mouseX, mouseY, left, chatY, rowW, 54);
            card(context, left, chatY, rowW, 54, chatHover, PURPLE);
            context.fill(left + 13, chatY + 9, left + 51, chatY + 45, 0xFF4C427C);
            context.fill(left + 16, chatY + 12, left + 48, chatY + 42, 0xFF685AA8);
            centered(context, textRenderer, "T", left + 32, chatY + 21, WHITE);
            context.drawTextWithShadow(textRenderer, "CHAT KEY", left + 62, chatY + 9, PURPLE);
            context.drawTextWithShadow(textRenderer, languageName(KeySwitchConfig.getChatLanguage()), left + 62, chatY + 27, WHITE);
            context.drawTextWithShadow(textRenderer, "›", right - 21, chatY + 17, CYAN);

            centered(context, textRenderer, "SELECT A KEY TO CHANGE ITS LANGUAGE", width / 2, panelY + panelH - 24, MUTED);
            super.render(context, mouseX, mouseY, delta);
        }

        @Override
        public boolean mouseClicked(Click click, boolean doubled) {
            double mouseX = click.x();
            double mouseY = click.y();
            if (click.button() == 0) {
                int left = panelX + 24;
                int rowW = panelW - 48;
                int rowY = panelY + 94;
                if (inside(mouseX, mouseY, left, rowY, rowW, 54)) {
                    KeySwitchConfig.setEnabled(!KeySwitchConfig.isEnabled());
                    return true;
                }
                if (inside(mouseX, mouseY, left, rowY + 66, rowW, 54)) {
                    client.setScreen(new LanguagePickerScreen(this, true));
                    return true;
                }
                if (inside(mouseX, mouseY, left, rowY + 128, rowW, 54)) {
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
        private static final int ROWS = 7;
        private final Screen parent;
        private final boolean command;
        private final List<LayoutDictionary.Layout> filtered = new ArrayList<>();
        private TextFieldWidget search;
        private int offset;
        private int panelX, panelY, panelW, panelH;

        LanguagePickerScreen(Screen parent, boolean command) {
            super(txt("Select language"));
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
                    panelW - 44, 26, txt("Search")));
            search.setPlaceholder(txt("Search by language name..."));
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
                if (query.isEmpty()
                        || layout.name().toLowerCase(Locale.ROOT).contains(query)
                        || layout.id().toLowerCase(Locale.ROOT).contains(query)) {
                    filtered.add(layout);
                }
            }
            offset = Math.min(offset, Math.max(0, filtered.size() - ROWS));
        }

        @Override
        public void render(DrawContext context, int mouseX, int mouseY, float delta) {
            background(context, width, height);
            panel(context, panelX, panelY, panelW, panelH);
            context.fill(panelX + 22, panelY + 17, panelX + 25, panelY + 48, command ? BLUE : PURPLE);
            centered(context, textRenderer, command ? "COMMAND LANGUAGE" : "CHAT LANGUAGE",
                    width / 2, panelY + 19, WHITE);
            centered(context, textRenderer, "Choose the layout for this key",
                    width / 2, panelY + 40, MUTED);
            context.drawTextWithShadow(textRenderer, "SEARCH LANGUAGES", panelX + 23, panelY + 64, AMBER);
            super.render(context, mouseX, mouseY, delta);

            int listX = panelX + 22;
            int listY = panelY + 112;
            int rowW = panelW - 44;
            String selected = command ? KeySwitchConfig.getCommandLanguage() : KeySwitchConfig.getChatLanguage();
            for (int i = 0; i < ROWS; i++) {
                int index = offset + i;
                if (index >= filtered.size()) break;
                LayoutDictionary.Layout layout = filtered.get(index);
                int y = listY + i * 36;
                boolean hovered = inside(mouseX, mouseY, listX, y, rowW, 31);
                boolean active = layout.id().equals(selected);
                card(context, listX, y, rowW, 31, hovered || active, active ? AMBER : BLUE);
                context.drawTextWithShadow(textRenderer, layout.name(), listX + 13, y + 10, WHITE);
                context.drawTextWithShadow(textRenderer, layout.id().toUpperCase(Locale.ROOT),
                        listX + rowW - 66, y + 10, MUTED);
                if (active) context.drawTextWithShadow(textRenderer, "✓", listX + rowW - 20, y + 9, AMBER);
            }

            int footerY = panelY + panelH - 43;
            String count = filtered.isEmpty() ? "No matching languages"
                    : (offset + 1) + "–" + Math.min(offset + ROWS, filtered.size()) + " of " + filtered.size();
            context.drawTextWithShadow(textRenderer, count, panelX + 23, footerY + 8, MUTED);
            int backX = panelX + panelW - 105;
            context.fill(backX, footerY, backX + 82, footerY + 27,
                    inside(mouseX, mouseY, backX, footerY, 82, 27) ? 0xFF347DAA : 0xFF285C83);
            context.fill(backX, footerY, backX + 82, footerY + 2, CYAN);
            centered(context, textRenderer, "BACK", backX + 41, footerY + 9, WHITE);
        }

        @Override
        public boolean mouseClicked(Click click, boolean doubled) {
            double mouseX = click.x();
            double mouseY = click.y();
            if (click.button() == 0) {
                int listX = panelX + 22;
                int listY = panelY + 112;
                int rowW = panelW - 44;
                for (int i = 0; i < ROWS; i++) {
                    int index = offset + i;
                    if (index >= filtered.size()) break;
                    int y = listY + i * 36;
                    if (inside(mouseX, mouseY, listX, y, rowW, 31)) {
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
}        @Override
        public void render(DrawContext context, int mouseX, int mouseY, float delta) {
            background(context, width, height);
            panel(context, panelX, panelY, panelW, panelH);

            int left = panelX + 24;
            int right = panelX + panelW - 24;
            boolean enabled = KeySwitchConfig.isEnabled();

            // Brand header
            context.fill(left, panelY + 17, left + 36, panelY + 53, 0xFF303A40);
            context.fill(left + 5, panelY + 22, left + 31, panelY + 48, 0xFF485B67);
            centered(context, textRenderer, "K", left + 18, panelY + 29, WHITE);
            context.drawTextWithShadow(textRenderer, "KEYSWITCH", left + 49, panelY + 20, WHITE);
            context.drawTextWithShadow(textRenderer, "INPUT LAYOUT MANAGER", left + 49, panelY + 36, MUTED);

            int stateW = 76;
            int stateX = right - stateW;
            context.fill(stateX, panelY + 24, right, panelY + 45, enabled ? 0xFF29483F : 0xFF41474A);
            context.fill(stateX + 7, panelY + 31, stateX + 13, panelY + 37, enabled ? CYAN : MUTED);
            centered(context, textRenderer, enabled ? "ENABLED" : "DISABLED", stateX + 48, panelY + 30, WHITE);

            context.fill(left, panelY + 65, right, panelY + 66, 0x665B6265);
            context.drawTextWithShadow(textRenderer, "PREFERENCES", left, panelY + 77, AMBER);
            context.drawTextWithShadow(textRenderer, "Set a separate layout for each shortcut", right - 207, panelY + 77, MUTED);

            // One compact global toggle
            int rowY = panelY + 99;
            int rowW = panelW - 48;
            boolean toggleHover = inside(mouseX, mouseY, left, rowY, rowW, 47);
            card(context, left, rowY, rowW, 47, toggleHover, enabled ? CYAN : 0xFF737D80);
            context.fill(left + 13, rowY + 10, left + 40, rowY + 37, 0xFF3B4649);
            centered(context, textRenderer, "II", left + 26, rowY + 17, WHITE);
            context.drawTextWithShadow(textRenderer, "Automatic switching", left + 51, rowY + 9, WHITE);
            context.drawTextWithShadow(textRenderer, "Pause or resume layout changes", left + 51, rowY + 26, MUTED);
            int pillX = right - 72;
            context.fill(pillX, rowY + 12, pillX + 61, rowY + 35, enabled ? 0xFF36594D : 0xFF454C50);
            centered(context, textRenderer, enabled ? "ON" : "OFF", pillX + 30, rowY + 19, WHITE);

            // Two balanced shortcut tiles instead of three identical full-width rows
            int gap = 12;
            int tileW = (rowW - gap) / 2;
            int tileY = rowY + 60;
            int tileH = 75;
            boolean commandHover = inside(mouseX, mouseY, left, tileY, tileW, tileH);
            card(context, left, tileY, tileW, tileH, commandHover, BLUE);
            context.fill(left + 12, tileY + 12, left + 42, tileY + 42, 0xFF3A4B57);
            centered(context, textRenderer, "/", left + 27, tileY + 19, WHITE);
            context.drawTextWithShadow(textRenderer, "COMMAND KEY", left + 51, tileY + 13, BLUE);
            context.drawTextWithShadow(textRenderer, languageName(KeySwitchConfig.getCommandLanguage()),
                    left + 51, tileY + 31, WHITE);
            context.drawTextWithShadow(textRenderer, "EDIT  >", left + 13, tileY + 54, MUTED);

            int chatX = left + tileW + gap;
            boolean chatHover = inside(mouseX, mouseY, chatX, tileY, tileW, tileH);
            card(context, chatX, tileY, tileW, tileH, chatHover, PURPLE);
            context.fill(chatX + 12, tileY + 12, chatX + 42, tileY + 42, 0xFF51434D);
            centered(context, textRenderer, "T", chatX + 27, tileY + 19, WHITE);
            context.drawTextWithShadow(textRenderer, "CHAT KEY", chatX + 51, tileY + 13, PURPLE);
            context.drawTextWithShadow(textRenderer, languageName(KeySwitchConfig.getChatLanguage()),
                    chatX + 51, tileY + 31, WHITE);
            context.drawTextWithShadow(textRenderer, "EDIT  >", chatX + 13, tileY + 54, MUTED);

            centered(context, textRenderer, "CHOOSE A SHORTCUT TO CHANGE ITS LANGUAGE",
                    width / 2, panelY + panelH - 20, MUTED);
            super.render(context, mouseX, mouseY, delta);
        }
        @Override
        public boolean mouseClicked(Click click, boolean doubled) {
            double mouseX = click.x();
            double mouseY = click.y();
            if (click.button() == 0) {
                int left = panelX + 24;
                int rowW = panelW - 48;
                int rowY = panelY + 99;
                int tileW = (rowW - 12) / 2;
                int tileY = rowY + 60;
                if (inside(mouseX, mouseY, left, rowY, rowW, 47)) {
                    KeySwitchConfig.setEnabled(!KeySwitchConfig.isEnabled());
                    return true;
                }
                if (inside(mouseX, mouseY, left, tileY, tileW, 75)) {
                    client.setScreen(new LanguagePickerScreen(this, true));
                    return true;
                }
                if (inside(mouseX, mouseY, left + tileW + 12, tileY, tileW, 75)) {
                    client.setScreen(new LanguagePickerScreen(this, false));
                    return true;
                }
            }
            return super.mouseClicked(click, doubled);
        }

