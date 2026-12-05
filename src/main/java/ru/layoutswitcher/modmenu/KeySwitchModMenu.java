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

    private static final int BG_TOP = 0xFF041B38;
    private static final int BG_BOTTOM = 0xFF073F68;
    private static final int PANEL = 0xF5082C4B;
    private static final int PANEL_LIGHT = 0xFF104B70;
    private static final int PANEL_HOVER = 0xFF176B91;
    private static final int WHITE = 0xFFF2FAFF;
    private static final int MUTED = 0xFFB4DDF2;
    private static final int CYAN = 0xFF65F0FF;
    private static final int BLUE = 0xFF42A5FF;
    private static final int PURPLE = 0xFF36D4E8;
    private static final int BORDER = 0xFF269CCB;

    private static Text txt(String value) {
        return Text.literal(value);
    }

    private static String languageName(String id) {
        LayoutDictionary.Layout layout = LayoutDictionary.get(id);
        return layout == null ? id : layout.name();
    }

    // Supersampled scanline coverage gives rounded edges smooth alpha transitions.
    // The GUI is still rendered at native resolution, but edge pixels receive fractional
    // coverage instead of hard, stair-stepped clipping.
    private static int covered(int color, float coverage) {
        int alpha = (color >>> 24) & 0xFF;
        int smoothAlpha = Math.max(0, Math.min(255, Math.round(alpha * coverage)));
        return (smoothAlpha << 24) | (color & 0x00FFFFFF);
    }

    private static void rounded(DrawContext context, int x, int y, int width, int height,
                                int radius, int color) {
        if (width <= 0 || height <= 0) return;
        int r = Math.max(1, Math.min(radius, Math.min(width, height) / 2));
        final int samples = 8;

        for (int row = 0; row < height; row++) {
            float insetTotal = 0.0F;
            for (int sample = 0; sample < samples; sample++) {
                float sampleY = row + (sample + 0.5F) / samples;
                float inset = 0.0F;
                if (sampleY < r) {
                    float dy = r - sampleY;
                    inset = r - (float) Math.sqrt(Math.max(0.0F, r * r - dy * dy));
                } else if (sampleY > height - r) {
                    float dy = sampleY - (height - r);
                    inset = r - (float) Math.sqrt(Math.max(0.0F, r * r - dy * dy));
                }
                insetTotal += inset;
            }

            float left = x + insetTotal / samples;
            float right = x + width - insetTotal / samples;
            int firstPixel = (int) Math.floor(left);
            int endPixel = (int) Math.ceil(right);
            if (endPixel <= firstPixel) continue;

            if (endPixel - firstPixel == 1) {
                context.fill(firstPixel, y + row, endPixel, y + row + 1,
                        covered(color, Math.max(0.0F, right - left)));
                continue;
            }

            float leftCoverage = firstPixel + 1.0F - left;
            float rightCoverage = right - (endPixel - 1.0F);

            context.fill(firstPixel, y + row, firstPixel + 1, y + row + 1,
                    covered(color, leftCoverage));
            if (endPixel - firstPixel > 2) {
                context.fill(firstPixel + 1, y + row, endPixel - 1, y + row + 1, color);
            }
            context.fill(endPixel - 1, y + row, endPixel, y + row + 1,
                    covered(color, rightCoverage));
        }
    }
    private static void background(DrawContext context, int width, int height) {
        context.fillGradient(0, 0, width, height, BG_TOP, BG_BOTTOM);
        long time = Util.getMeasuringTimeMs();
        int drift = (int) ((time / 42L) % (width + 360)) - 180;
        rounded(context, drift - 180, 34, 360, height - 68, 150, 0x123BAFFF);
        rounded(context, width - 190, height / 3, 240, 240, 110, 0x1028D8E8);
        context.fillGradient(0, 0, width, 3, 0xFF36CFFF, 0xFF55E6FF);
        context.fill(0, height - 1, width, height, 0x553BA8D8);
    }

    private static void panel(DrawContext context, int x, int y, int width, int height) {
        rounded(context, x - 7, y + 9, width + 14, height + 10, 34, 0x44000000);
        rounded(context, x - 1, y - 1, width + 2, height + 2, 32, BORDER);
        rounded(context, x, y, width, height, 30, PANEL);
        rounded(context, x + 22, y + 2, width - 44, 3, 2, 0xFF65E6FF);
        rounded(context, x + 18, y + 56, width - 36, 1, 1, 0x443B9AC5);
    }

    private static void card(DrawContext context, int x, int y, int width, int height,
                             boolean hovered, int accent) {
        rounded(context, x, y + 3, width, height, 23, 0x33000000);
        rounded(context, x, y, width, height, 22, hovered ? PANEL_HOVER : PANEL_LIGHT);
        rounded(context, x + 10, y + 8, 4, height - 16, 2, accent);
        rounded(context, x + 26, y + 1, width - 52, 1, 1, 0x5565DFFF);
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
            rounded(context, pillX, pillY, pillW, 25, 13, enabled ? 0xFF12617B : 0xFF34536A);
            rounded(context, pillX + 2, pillY + 2, pillW - 4, 21, 11, enabled ? 0xFF167F9C : 0xFF42647B);
            centered(context, textRenderer, enabled ? "ON" : "OFF", pillX + pillW / 2, pillY + 8, WHITE);
            rounded(context, pillX + (enabled ? 56 : 8), pillY + 7, 13, 13, 7, enabled ? CYAN : 0xFFC1D9E7);

            int commandY = rowY + 66;
            boolean commandHover = inside(mouseX, mouseY, left, commandY, rowW, 54);
            card(context, left, commandY, rowW, 54, commandHover, BLUE);
            rounded(context, left + 13, commandY + 9, 38, 36, 18, 0xFF1678A8);
            centered(context, textRenderer, "/", left + 30, commandY + 21, WHITE);
            context.drawTextWithShadow(textRenderer, "COMMAND KEY", left + 58, commandY + 10, MUTED);
            context.drawTextWithShadow(textRenderer, languageName(KeySwitchConfig.getCommandLanguage()),
                    left + 58, commandY + 27, WHITE);
            context.drawTextWithShadow(textRenderer, "›", right - 22, commandY + 17, CYAN);

            int chatY = commandY + 62;
            boolean chatHover = inside(mouseX, mouseY, left, chatY, rowW, 54);
            card(context, left, chatY, rowW, 54, chatHover, PURPLE);
            rounded(context, left + 13, chatY + 9, 38, 36, 18, 0xFF1285A4);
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
