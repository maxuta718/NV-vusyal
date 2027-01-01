package dev.nebulavisuals.client.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class NebulaClickGuiScreen extends Screen {
    private static final String[] CATEGORIES = {"Visuals", "Utils", "World", "Cosmetics"};
    private static final Map<String, List<ModuleEntry>> MODULES = new LinkedHashMap<>();

    private String selectedCategory = "Visuals";

    static {
        MODULES.put("Visuals", List.of(
                new ModuleEntry("ESP", false),
                new ModuleEntry("Jump Circle", true),
                new ModuleEntry("Trails", true),
                new ModuleEntry("Hud", true),
                new ModuleEntry("Keystrokes", true),
                new ModuleEntry("Arrows", false),
                new ModuleEntry("Item ESP", false),
                new ModuleEntry("Item Physics", false),
                new ModuleEntry("Particles", true),
                new ModuleEntry("Shield", true)
        ));
        MODULES.put("Utils", List.of(
                new ModuleEntry("FPS Boost", true),
                new ModuleEntry("Ping Overlay", true)
        ));
        MODULES.put("World", List.of(
                new ModuleEntry("Fullbright", false),
                new ModuleEntry("Time Changer", false)
        ));
        MODULES.put("Cosmetics", List.of(
                new ModuleEntry("Watermark", true),
                new ModuleEntry("Cape", false)
        ));
    }

    public NebulaClickGuiScreen() {
        super(Text.literal("NebulaVisuals"));
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // Затемнение фона
        context.fill(0, 0, this.width, this.height, 0x88090B10);

        int panelW = Math.min(680, this.width - 32);
        int panelH = Math.min(390, this.height - 32);
        int x = (this.width - panelW) / 2;
        int y = (this.height - panelH) / 2;

        int sidebarW = 155;

        // Основное окно
        fillRounded(context, x, y, panelW, panelH, 0xE612141A);
        // Левый сайдбар
        fillRounded(context, x, y, sidebarW, panelH, 0xF20D0F14);

        // Категории слева
        int catY = y + 18;
        for (String category : CATEGORIES) {
            boolean active = category.equals(selectedCategory);
            int rowH = 28;
            if (active) {
                fillRounded(context, x + 10, catY, sidebarW - 20, rowH, 0xFF232733);
            }
            int textColor = active ? 0xFFFFFFFF : 0xFF9AA3B2;
            context.drawTextWithShadow(this.textRenderer, category, x + 22, catY + 10, textColor);
            catY += rowH + 6;
        }

        // Профиль внизу сайдбара
        int profY = y + panelH - 54;
        fillRounded(context, x + 10, profY, sidebarW - 20, 42, 0xFF171A22);
        context.drawTextWithShadow(this.textRenderer, "max_xnos", x + 20, profY + 8, 0xFFFFFFFF);
        context.drawTextWithShadow(this.textRenderer, "NebulaVisuals", x + 20, profY + 22, 0xFF8B6CFF);

        // Сетка модулей (2 колонки)
        List<ModuleEntry> list = MODULES.getOrDefault(selectedCategory, List.of());
        int gridX = x + sidebarW + 18;
        int gridY = y + 18;
        int gapX = 12;
        int gapY = 10;
        int cardW = (panelW - sidebarW - 36 - gapX) / 2;
        int cardH = 34;

        for (int i = 0; i < list.size(); i++) {
            ModuleEntry mod = list.get(i);
            int col = i % 2;
            int row = i / 2;
            int cx = gridX + col * (cardW + gapX);
            int cy = gridY + row * (cardH + gapY);

            boolean hovered = mouseX >= cx && mouseX <= cx + cardW && mouseY >= cy && mouseY <= cy + cardH;
            int bg = mod.enabled ? (hovered ? 0xFF242834 : 0xFF1B1E27) : (hovered ? 0xFF191C23 : 0xFF14161C);
            int fg = mod.enabled ? 0xFFE8ECF5 : 0xFF6E7685;

            fillRounded(context, cx, cy, cardW, cardH, bg);
            context.drawTextWithShadow(this.textRenderer, mod.name, cx + 12, cy + 13, fg);

            // Индикатор-точка справа
            int dotColor = mod.enabled ? 0xFF8B6CFF : 0xFF474D59;
            context.fill(cx + cardW - 18, cy + 13, cx + cardW - 10, cy + 21, dotColor);
        }

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int panelW = Math.min(680, this.width - 32);
        int panelH = Math.min(390, this.height - 32);
        int x = (this.width - panelW) / 2;
        int y = (this.height - panelH) / 2;
        int sidebarW = 155;

        // Клик по категории
        int catY = y + 18;
        for (String category : CATEGORIES) {
            int rowH = 28;
            if (mouseX >= x + 10 && mouseX <= x + sidebarW - 10 && mouseY >= catY && mouseY <= catY + rowH) {
                selectedCategory = category;
                return true;
            }
            catY += rowH + 6;
        }

        // Клик по карточке модуля
        List<ModuleEntry> list = MODULES.getOrDefault(selectedCategory, List.of());
        int gridX = x + sidebarW + 18;
        int gridY = y + 18;
        int gapX = 12;
        int gapY = 10;
        int cardW = (panelW - sidebarW - 36 - gapX) / 2;
        int cardH = 34;

        for (int i = 0; i < list.size(); i++) {
            ModuleEntry mod = list.get(i);
            int col = i % 2;
            int row = i / 2;
            int cx = gridX + col * (cardW + gapX);
            int cy = gridY + row * (cardH + gapY);

            if (mouseX >= cx && mouseX <= cx + cardW && mouseY >= cy && mouseY <= cy + cardH) {
                if (button == 0) {
                    mod.enabled = !mod.enabled;
                    return true;
                }
            }
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    private static void fillRounded(DrawContext context, int x, int y, int w, int h, int color) {
        if (w < 8 || h < 8) {
            context.fill(x, y, x + w, y + h, color);
            return;
        }
        context.fill(x + 3, y, x + w - 3, y + h, color);
        context.fill(x, y + 3, x + 3, y + h - 3, color);
        context.fill(x + w - 3, y + 3, x + w, y + h - 3, color);
        context.fill(x + 1, y + 1, x + 3, y + 3, color);
        context.fill(x + w - 3, y + 1, x + w - 1, y + 3, color);
        context.fill(x + 1, y + h - 3, x + 3, y + h - 1, color);
        context.fill(x + w - 3, y + h - 3, x + w - 1, y + h - 1, color);
    }

    private static final class ModuleEntry {
        final String name;
        boolean enabled;

        ModuleEntry(String name, boolean enabled) {
            this.name = name;
            this.enabled = enabled;
        }
    }
}