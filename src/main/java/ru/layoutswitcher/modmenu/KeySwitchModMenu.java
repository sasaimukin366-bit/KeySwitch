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

    private static final int BG_TOP = 0xFF171923;
    private static final int BG_BOTTOM = 0xFF202431;
    private static final int PANEL = 0xFF242A38;
    private static final int PANEL_LIGHT = 0xFF303849;
    private static final int PANEL_HOVER = 0xFF3A4559;
    private static final int WHITE = 0xFFF4F1EA;
    private static final int MUTED = 0xFFAAAEBB;
    private static final int CYAN = 0xFF55C7B4;
    private static final int BLUE = 0xFF6D8FE8;
    private static final int PURPLE = 0xFFB18AE0;
    private static final int BORDER = 0xFFB58B52;
    private static final int AMBER = 0xFFE0AE63;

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
        context.fill(0, 0, width, 3, AMBER);
        context.fill(0, height - 2, width, height, 0x553F9C91);
        // Restrained geometric corner accents; static to avoid frame-time animation work.
        context.fill(width - 5, 0, width, height, 0x183F9C91);
        context.fill(0, height - 5, width, height, 0x224D5A76);
    }

    private static void panel(DrawContext context, int x, int y, int width, int height) {
        context.fill(x - 5, y + 6, x + width + 5, y + height + 6, 0x55000000);
        context.fill(x - 1, y - 1, x + width + 1, y + height + 1, BORDER);
        context.fill(x, y, x + width, y + height, PANEL);
        context.fill(x + 1, y + 1, x + width - 1, y + 4, AMBER);
        context.fill(x + 18, y + 57, x + width - 18, y + 58, 0x665B667A);
    }

    private static void card(DrawContext context, int x, int y, int width, int height,
                             boolean hovered, int accent) {
        context.fill(x, y + 3, x + width, y + height + 3, 0x44000000);
        context.fill(x, y, x + width, y + height, hovered ? PANEL_HOVER : PANEL_LIGHT);
        context.fill(x, y, x + 4, y + height, accent);
        context.fill(x + 4, y, x + width, y + 1, 0x447F8CA5);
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
            panelW = Math.min(430, width - 32);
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
            centered(context, textRenderer, "KEYSWITCH", width / 2, panelY + 19, WHITE);
            centered(context, textRenderer, "INPUT LAYOUT CONTROL", width / 2, panelY + 38, AMBER);
            context.drawTextWithShadow(textRenderer, "PERSONALIZE YOUR INPUT", left, panelY + 72, MUTED);

            int rowY = panelY + 94;
            int rowW = panelW - 48;
            boolean enabled = KeySwitchConfig.isEnabled();
            boolean toggleHover = inside(mouseX, mouseY, left, rowY, rowW, 54);
            card(context, left, rowY, rowW, 54, toggleHover, enabled ? CYAN : 0xFF65718B);
            context.drawTextWithShadow(textRenderer, "Switching", left + 16, rowY + 11, WHITE);
            context.drawTextWithShadow(textRenderer, "Enable or pause automatic layout changes", left + 16, rowY + 29, MUTED);
            int pillW = 76;
            int pillX = right - pillW - 12;
            int pillY = rowY + 15;
            rounded(context, pillX, pillY, pillW, 25, 0, enabled ? 0xFF557E70 : 0xFF515A6B);
            rounded(context, pillX + 2, pillY + 2, pillW - 4, 21, 0, enabled ? 0xFF6D9C85 : 0xFF626D80);
            centered(context, textRenderer, enabled ? "ON" : "OFF", pillX + pillW / 2, pillY + 8, WHITE);
            rounded(context, pillX + (enabled ? 56 : 8), pillY + 7, 13, 13, 0, enabled ? 0xFFE7D6B6 : 0xFFD4D7DE);

            int commandY = rowY + 66;
            boolean commandHover = inside(mouseX, mouseY, left, commandY, rowW, 54);
            card(context, left, commandY, rowW, 54, commandHover, BLUE);
            rounded(context, left + 13, commandY + 9, 38, 36, 0, 0xFF586FA8);
            centered(context, textRenderer, "/", left + 30, commandY + 21, WHITE);
            context.drawTextWithShadow(textRenderer, "COMMAND KEY", left + 58, commandY + 10, MUTED);
            context.drawTextWithShadow(textRenderer, languageName(KeySwitchConfig.getCommandLanguage()),
                    left + 58, commandY + 27, WHITE);
            context.drawTextWithShadow(textRenderer, "›", right - 22, commandY + 17, CYAN);

            int chatY = commandY + 62;
            boolean chatHover = inside(mouseX, mouseY, left, chatY, rowW, 54);
            card(context, left, chatY, rowW, 54, chatHover, PURPLE);
            rounded(context, left + 13, chatY + 9, 38, 36, 0, 0xFF765F9D);
            centered(context, textRenderer, "T", left + 30, chatY + 21, WHITE);
            context.drawTextWithShadow(textRenderer, "CHAT KEY", left + 58, chatY + 10, MUTED);
            context.drawTextWithShadow(textRenderer, languageName(KeySwitchConfig.getChatLanguage()),
                    left + 58, chatY + 27, WHITE);
            context.drawTextWithShadow(textRenderer, "›", right - 22, chatY + 17, CYAN);

            centered(context, textRenderer, "Two independent layouts · one simple switch", width / 2,
                    panelY + panelH - 24, MUTED);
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
            rounded(context, backX, footerY, 82, 27, 14, inside(mouseX, mouseY, backX, footerY, 82, 27)
                    ? 0xFF236F98 : 0xFF174765);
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
}
