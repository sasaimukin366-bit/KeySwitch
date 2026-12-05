package ru.layoutswitcher.modmenu;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import ru.layoutswitcher.KeySwitchConfig;
import ru.layoutswitcher.WindowsLayoutManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class KeySwitchModMenu implements ModMenuApi {
    private static String tr(String en, String ru) {
        return "ru".equals(KeySwitchConfig.getUiLanguage()) ? ru : en;
    }

    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return MainScreen::new;
    }

    // Minecraft moved screen management from Minecraft to Gui in 26.2.
    // Reflection keeps one source compatible with both 26.1.x and 26.2+.
    private static void setMinecraftScreen(net.minecraft.client.Minecraft minecraft, Screen screen) {
        try {
            java.lang.reflect.Field guiField;
            try {
                guiField = minecraft.getClass().getField("gui");
            } catch (NoSuchFieldException ignored) {
                guiField = minecraft.getClass().getDeclaredField("gui");
                guiField.setAccessible(true);
            }
            Object gui = guiField.get(minecraft);
            gui.getClass().getMethod("setScreen", Screen.class).invoke(gui, screen);
            return;
        } catch (ReflectiveOperationException ignored) {
            // Minecraft 26.1.x exposes setScreen directly on Minecraft.
        }
        try {
            minecraft.getClass().getMethod("setScreen", Screen.class).invoke(minecraft, screen);
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Could not change Minecraft screen", exception);
        }
    }

    private static final class MainScreen extends Screen {
        private final Screen parent;

        MainScreen(Screen parent) {
            super(Component.literal("KeySwitch"));
            this.parent = parent;
        }

        @Override
        protected void init() {
            int w = Math.min(310, width - 32);
            int x = (width - w) / 2;
            int y = Math.max(25, height / 2 - 68);
            addRenderableWidget(Button.builder(enabledText(), b -> {
                KeySwitchConfig.setEnabled(!KeySwitchConfig.isEnabled());
                b.setMessage(enabledText());
            }).bounds(x, y, w, 20).build());
            addRenderableWidget(Button.builder(layoutText(false), b -> setMinecraftScreen(minecraft, new Picker(this, false)))
                    .bounds(x, y + 25, w, 20).build());
            addRenderableWidget(Button.builder(layoutText(true), b -> setMinecraftScreen(minecraft, new Picker(this, true)))
                    .bounds(x, y + 50, w, 20).build());
            addRenderableWidget(Button.builder(uiText(), b -> {
                KeySwitchConfig.setUiLanguage("ru".equals(KeySwitchConfig.getUiLanguage()) ? "en" : "ru");
                setMinecraftScreen(minecraft, new MainScreen(parent));
            }).bounds(x, y + 75, w, 20).build());
            addRenderableWidget(Button.builder(Component.translatable("gui.done"), b -> onClose())
                    .bounds(x, y + 105, w, 20).build());
        }

        private Component enabledText() {
            return Component.literal(tr("Enabled", "Включено") + ": "
                    + (KeySwitchConfig.isEnabled() ? tr("ON", "Да") : tr("OFF", "Нет")));
        }

        private Component layoutText(boolean command) {
            String id = command ? KeySwitchConfig.getCommandLayout() : KeySwitchConfig.getChatLayout();
            String name = WindowsLayoutManager.getLayouts().stream()
                    .filter(l -> l.id().equalsIgnoreCase(id))
                    .map(WindowsLayoutManager.Layout::name).findFirst().orElse(id);
            return Component.literal(tr(command ? "Layout for /: " : "Layout for T: ",
                    command ? "Раскладка для /: " : "Раскладка для T: ") + name);
        }

        private Component uiText() {
            return Component.literal(tr("Mod language: English", "Язык мода: Русский"));
        }

        @Override
        public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
            super.extractRenderState(graphics, mouseX, mouseY, delta);
            graphics.centeredText(font, title, width / 2, Math.max(10, height / 2 - 96), 0xFFFFFFFF);
        }

        @Override
        public void onClose() {
            if (minecraft != null) setMinecraftScreen(minecraft, parent);
        }
    }

    private static final class Picker extends Screen {
        private final Screen parent;
        private final boolean command;
        private final List<WindowsLayoutManager.Layout> filtered = new ArrayList<>();
        private final List<Button> rowButtons = new ArrayList<>();
        private EditBox search;
        private int offset;
        private int rows = 7;

        Picker(Screen parent, boolean command) {
            super(Component.literal(tr("Select Windows layout", "Выбор раскладки Windows")));
            this.parent = parent;
            this.command = command;
        }

        @Override
        protected void init() {
            int w = Math.min(340, width - 32);
            int x = (width - w) / 2;
            int y = Math.max(24, height / 2 - 125);
            rows = Math.max(1, Math.min(7, (height - y - 100) / 22));
            search = addRenderableWidget(new EditBox(font, x, y, w, 20, Component.literal("Search")));
            search.setHint(Component.literal(tr("Search layouts...", "Поиск раскладок...")));
            search.setResponder(value -> {
                offset = 0;
                rebuildRows();
            });
            addRenderableWidget(Button.builder(
                    Component.literal(tr("Refresh Windows layouts", "Обновить раскладки Windows")), b -> {
                        WindowsLayoutManager.refresh();
                        offset = 0;
                        rebuildRows();
                    }).bounds(x, y + 24, w, 20).build());
            addRenderableWidget(Button.builder(Component.literal(tr("Back", "Назад")), b -> onClose())
                    .bounds(x, height - 27, w, 20).build());
            rebuildRows();
        }

        private void rebuildRows() {
            if (search == null) return;
            for (Button button : rowButtons) removeWidget(button);
            rowButtons.clear();
            String query = search.getValue().toLowerCase(Locale.ROOT).trim();
            filtered.clear();
            for (WindowsLayoutManager.Layout layout : WindowsLayoutManager.getLayouts()) {
                if (query.isEmpty()
                        || layout.name().toLowerCase(Locale.ROOT).contains(query)
                        || layout.id().toLowerCase(Locale.ROOT).contains(query)) {
                    filtered.add(layout);
                }
            }
            offset = Math.min(offset, Math.max(0, filtered.size() - rows));
            String selected = command ? KeySwitchConfig.getCommandLayout() : KeySwitchConfig.getChatLayout();
            int y = search.getY() + 49;
            for (int i = 0; i < rows && offset + i < filtered.size(); i++) {
                WindowsLayoutManager.Layout layout = filtered.get(offset + i);
                int rowY = y + i * 22;
                Button button = addRenderableWidget(Button.builder(Component.literal(
                        (layout.id().equalsIgnoreCase(selected) ? "» " : "")
                                + layout.name() + "  [" + layout.id() + "]"), b -> {
                    if (command) KeySwitchConfig.setCommandLayout(layout.id());
                    else KeySwitchConfig.setChatLayout(layout.id());
                    onClose();
                }).bounds(search.getX(), rowY, search.getWidth(), 20).build());
                rowButtons.add(button);
            }
        }

        @Override
        public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
            if (search != null && verticalAmount != 0
                    && mouseX >= search.getX() && mouseX <= search.getX() + search.getWidth()) {
                offset = Math.max(0, Math.min(Math.max(0, filtered.size() - rows),
                        offset + (verticalAmount < 0 ? 1 : -1)));
                rebuildRows();
                return true;
            }
            return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
        }

        @Override
        public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
            super.extractRenderState(graphics, mouseX, mouseY, delta);
            graphics.centeredText(font, tr(command ? "Layout for /" : "Layout for T",
                    command ? "Раскладка для /" : "Раскладка для T"),
                    width / 2, Math.max(8, search.getY() - 17), 0xFFFFFFFF);
            if (filtered.isEmpty()) {
                graphics.centeredText(font, tr("No Windows layouts found", "Раскладки Windows не найдены"),
                        width / 2, search.getY() + 80, 0xFFAAAAAA);
            }
        }

        @Override
        public void onClose() {
            if (minecraft != null) setMinecraftScreen(minecraft, parent);
        }
    }
}
