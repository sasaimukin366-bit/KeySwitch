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

    private static final int BG_TOP = 0xFF0A1020;
    private static final int BG_BOTTOM = 0xFF171329;
    private static final int PANEL = 0xF51A2236;
    private static final int PANEL_LIGHT = 0xFF222D45;
    private static final int PANEL_HOVER = 0xFF2B3855;
    private static final int WHITE = 0xFFF4F6FF;
    private static final int MUTED = 0xFF9BA8C4;
    private static final int CYAN = 0xFF56E0D0;
    private static final int BLUE = 0xFF6D8CFF;
    private static final int PURPLE = 0xFFB17CFF;
    private static final int BORDER = 0xFF354360;

    private static Text txt(String value) {
        return Text.literal(value);
    }

    private static String languageName(String id) {
        LayoutDictionary.Layout layout = LayoutDictionary.get(id);
        return layout == null ? id : layout.name();
    }

    private static void background(DrawContext context, int width, int height) {
        context.fillGradient(0, 0, width, height, BG_TOP, BG_BOTTOM);
        int drift = (int) ((Util.getMeasuringTimeMs() / 35L) % (width + 260)) - 130;
        context.fillGradient(drift - 130, 0, drift + 130, height, 0x183E86FF, 0x003E86FF);
        context.fill(0, 0, width, 2, 0xFF56E0D0);
        context.fill(0, height - 2, width, height, 0x663B4D7B);
    }

    private static void panel(DrawContext context, int x, int y, int width, int height) {
        context.fill(x - 5, y + 5, x + width + 5, y + height + 8, 0x55000000);
        context.fill(x - 1, y - 1, x + width + 1, y + height + 1, BORDER);
        context.fillGradient(x, y, x + width, y + height, PANEL, 0xF5121A2C);
        context.fill(x + 1, y + 1, x + width - 1, y + 3, 0xFF637CA8);
        context.fill(x + 18, y + 58, x + width - 18, y + 59, 0x443D557E);
    }

    private static void card(DrawContext context, int x, int y, int width, int height,
                             boolean hovered, int accent) {
        context.fill(x, y, x + width, y + height, hovered ? PANEL_HOVER : PANEL_LIGHT);
        context.fill(x, y, x + 3, y + height, accent);
        context.fill(x + 3, y, x + width, y + 1, 0x334D668D);
        context.fill(x + 3, y + height - 1, x + width, y + height, 0x55313D58);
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
            centered(context, textRenderer, "INPUT LAYOUT CONTROL", width / 2, panelY + 38, CYAN);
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
            context.fill(pillX, pillY, pillX + pillW, pillY + 25, enabled ? 0xFF164D4A : 0xFF3B4357);
            context.fill(pillX + 2, pillY + 2, pillX + pillW - 2, pillY + 23, enabled ? 0xFF1E766E : 0xFF515D75);
            centered(context, textRenderer, enabled ? "ON" : "OFF", pillX + pillW / 2, pillY + 8, WHITE);
            context.fill(pillX + (enabled ? 56 : 8), pillY + 8, pillX + (enabled ? 68 : 20), pillY + 20, enabled ? CYAN : 0xFFADB8CC);

            int commandY = rowY + 66;
            boolean commandHover = inside(mouseX, mouseY, left, commandY, rowW, 54);
            card(context, left, commandY, rowW, 54, commandHover, BLUE);
            context.fill(left + 15, commandY + 13, left + 45, commandY + 41, 0xFF354A79);
            centered(context, textRenderer, "/", left + 30, commandY + 21, WHITE);
            context.drawTextWithShadow(textRenderer, "COMMAND KEY", left + 58, commandY + 10, MUTED);
            context.drawTextWithShadow(textRenderer, languageName(KeySwitchConfig.getCommandLanguage()),
                    left + 58, commandY + 27, WHITE);
            context.drawTextWithShadow(textRenderer, "›", right - 22, commandY + 17, CYAN);

            int chatY = commandY + 62;
            boolean chatHover = inside(mouseX, mouseY, left, chatY, rowW, 54);
            card(context, left, chatY, rowW, 54, chatHover, PURPLE);
            context.fill(left + 15, chatY + 13, left + 45, chatY + 41, 0xFF4A3C70);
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
            context.drawTextWithShadow(textRenderer, "SEARCH LANGUAGES", panelX + 23, panelY + 64, CYAN);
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
                card(context, listX, y, rowW, 31, hovered || active, active ? CYAN : BLUE);
                context.drawTextWithShadow(textRenderer, layout.name(), listX + 13, y + 10, WHITE);
                context.drawTextWithShadow(textRenderer, layout.id().toUpperCase(Locale.ROOT),
                        listX + rowW - 66, y + 10, MUTED);
                if (active) context.drawTextWithShadow(textRenderer, "✓", listX + rowW - 20, y + 9, CYAN);
            }

            int footerY = panelY + panelH - 43;
            String count = filtered.isEmpty() ? "No matching languages"
                    : (offset + 1) + "–" + Math.min(offset + ROWS, filtered.size()) + " of " + filtered.size();
            context.drawTextWithShadow(textRenderer, count, panelX + 23, footerY + 8, MUTED);
            int backX = panelX + panelW - 105;
            context.fill(backX, footerY, backX + 82, footerY + 27, inside(mouseX, mouseY, backX, footerY, 82, 27)
                    ? 0xFF354A70 : 0xFF27334D);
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
