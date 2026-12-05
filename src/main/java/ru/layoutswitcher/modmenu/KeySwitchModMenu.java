package ru.layoutswitcher.modmenu;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import ru.layoutswitcher.KeySwitchConfig;
import ru.layoutswitcher.WindowsLayoutManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class KeySwitchModMenu implements ModMenuApi {
    private static String tr(String en, String ru) {
        return "ru".equals(KeySwitchConfig.getUiLanguage()) ? ru : en;
    }

    @Override public ConfigScreenFactory<?> getModConfigScreenFactory() { return MainScreen::new; }

    private static final class MainScreen extends Screen {
        private final Screen parent;
        MainScreen(Screen parent) { super(Text.literal("KeySwitch")); this.parent = parent; }

        @Override protected void init() {
            int w = Math.min(310, width - 32), x = (width - w) / 2, y = Math.max(25, height / 2 - 80);
            addDrawableChild(ButtonWidget.builder(enabledText(), b -> {
                KeySwitchConfig.setEnabled(!KeySwitchConfig.isEnabled());
                b.setMessage(enabledText());
            }).dimensions(x, y, w, 20).build());
            addDrawableChild(ButtonWidget.builder(layoutText(false), b -> client.setScreen(new Picker(this, false)))
                    .dimensions(x, y + 25, w, 20).build());
            addDrawableChild(ButtonWidget.builder(layoutText(true), b -> client.setScreen(new Picker(this, true)))
                    .dimensions(x, y + 50, w, 20).build());
            addDrawableChild(ButtonWidget.builder(shortcutText(), b -> {
                KeySwitchConfig.cycleShortcut();
                b.setMessage(shortcutText());
            }).dimensions(x, y + 75, w, 20).build());
            addDrawableChild(ButtonWidget.builder(uiText(), b -> {
                KeySwitchConfig.setUiLanguage("ru".equals(KeySwitchConfig.getUiLanguage()) ? "en" : "ru");
                client.setScreen(new MainScreen(parent));
            }).dimensions(x, y + 100, w, 20).build());
            addDrawableChild(ButtonWidget.builder(Text.translatable("gui.done"), b -> close())
                    .dimensions(x, y + 130, w, 20).build());
        }

        private Text enabledText() { return Text.literal(tr("Enabled", "Включено") + ": " + (KeySwitchConfig.isEnabled() ? tr("ON", "Да") : tr("OFF", "Нет"))); }
        private Text layoutText(boolean command) {
            String id = command ? KeySwitchConfig.getCommandLayout() : KeySwitchConfig.getChatLayout();
            String name = WindowsLayoutManager.getLayouts().stream().filter(l -> l.id().equalsIgnoreCase(id))
                    .map(WindowsLayoutManager.Layout::name).findFirst().orElse(id);
            return Text.literal(tr(command ? "Layout for /: " : "Layout for T: ", command ? "Раскладка для /: " : "Раскладка для T: ") + name);
        }
        private Text shortcutText() {
            String key = KeySwitchConfig.getShortcut().replace('+', ' ');
            return Text.literal(tr("Switch shortcut: ", "Сочетание переключения: ") + key);
        }
        private Text uiText() { return Text.literal(tr("Mod language: English", "Язык мода: Русский")); }
        @Override public void render(net.minecraft.client.gui.DrawContext c, int mx, int my, float d) {
            renderBackground(c, mx, my, d); super.render(c, mx, my, d);
            c.drawCenteredTextWithShadow(textRenderer, title, width / 2, Math.max(10, height / 2 - 108), 0xFFFFFF);
        }
        @Override public void close() { if (client != null) client.setScreen(parent); }
    }

    private static final class Picker extends Screen {
        private final Screen parent;
        private final boolean command;
        private final List<WindowsLayoutManager.Layout> filtered = new ArrayList<>();
        private final List<ButtonWidget> rowsButtons = new ArrayList<>();
        private TextFieldWidget search;
        private int offset, rows = 7;

        Picker(Screen parent, boolean command) {
            super(Text.literal(tr("Select Windows layout", "Выбор раскладки Windows")));
            this.parent = parent; this.command = command;
        }

        @Override protected void init() {
            int w = Math.min(340, width - 32), x = (width - w) / 2, y = Math.max(24, height / 2 - 125);
            rows = Math.max(1, Math.min(7, (height - y - 100) / 22));
            search = addDrawableChild(new TextFieldWidget(textRenderer, x, y, w, 20, Text.literal("Search")));
            search.setPlaceholder(Text.literal(tr("Search layouts...", "Поиск раскладок...")));
            search.setChangedListener(v -> { offset = 0; rebuild(); });
            addDrawableChild(ButtonWidget.builder(Text.literal(tr("Refresh Windows layouts", "Обновить раскладки Windows")), b -> {
                WindowsLayoutManager.refresh(); offset = 0; rebuild();
            }).dimensions(x, y + 24, w, 20).build());
            addDrawableChild(ButtonWidget.builder(Text.literal(tr("Back", "Назад")), b -> close())
                    .dimensions(x, height - 27, w, 20).build());
            rebuild();
        }

        private void rebuild() {
            if (search == null) return;
            for (ButtonWidget b : rowsButtons) remove(b);
            rowsButtons.clear();
            String q = search.getText().toLowerCase(Locale.ROOT).trim();
            filtered.clear();
            for (WindowsLayoutManager.Layout l : WindowsLayoutManager.getLayouts()) {
                if (q.isEmpty() || l.name().toLowerCase(Locale.ROOT).contains(q) || l.id().toLowerCase(Locale.ROOT).contains(q))
                    filtered.add(l);
            }
            offset = Math.min(offset, Math.max(0, filtered.size() - rows));
            String selected = command ? KeySwitchConfig.getCommandLayout() : KeySwitchConfig.getChatLayout();
            int y = search.getY() + 49;
            for (int i = 0; i < rows && offset + i < filtered.size(); i++) {
                WindowsLayoutManager.Layout layout = filtered.get(offset + i);
                int rowY = y + i * 22;
                ButtonWidget b = addDrawableChild(ButtonWidget.builder(Text.literal(
                        (layout.id().equalsIgnoreCase(selected) ? "» " : "") + layout.name() + "  [" + layout.id() + "]"), button -> {
                    if (command) KeySwitchConfig.setCommandLayout(layout.id());
                    else KeySwitchConfig.setChatLayout(layout.id());
                    close();
                }).dimensions(search.getX(), rowY, search.getWidth(), 20).build());
                rowsButtons.add(b);
            }
        }

        @Override public boolean mouseScrolled(double mx, double my, double ha, double va) {
            if (search != null && va != 0 && mx >= search.getX() && mx <= search.getX() + search.getWidth()) {
                offset = Math.max(0, Math.min(Math.max(0, filtered.size() - rows), offset + (va < 0 ? 1 : -1)));
                rebuild(); return true;
            }
            return super.mouseScrolled(mx, my, ha, va);
        }
        @Override public void render(net.minecraft.client.gui.DrawContext c, int mx, int my, float d) {
            renderBackground(c, mx, my, d); super.render(c, mx, my, d);
            c.drawCenteredTextWithShadow(textRenderer, tr(command ? "Layout for /" : "Layout for T",
                    command ? "Раскладка для /" : "Раскладка для T"), width / 2, Math.max(8, search.getY() - 17), 0xFFFFFF);
            if (filtered.isEmpty()) c.drawCenteredTextWithShadow(textRenderer,
                    tr("No Windows layouts found", "Раскладки Windows не найдены"), width / 2, search.getY() + 80, 0xAAAAAA);
        }
        @Override public void close() { if (client != null) client.setScreen(parent); }
    }
}
