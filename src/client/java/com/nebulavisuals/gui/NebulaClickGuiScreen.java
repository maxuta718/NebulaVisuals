package com.nebulavisuals.gui;

import com.nebulavisuals.config.VisualSettings;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class NebulaClickGuiScreen extends Screen {

    private enum Category {
        COMBAT("Combat"),
        HUD("HUD"),
        WORLD("World"),
        COSMETICS("Cosmetics");

        final String label;

        Category(String label) {
            this.label = label;
        }
    }

    private Category selectedCategory = Category.COMBAT;

    public NebulaClickGuiScreen() {
        super(Text.translatable("screen.nebulavisuals.clickgui"));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        int panelWidth = 210;
        int panelHeight = 250;
        int x = this.width - panelWidth - 16;
        int y = 36;

        // Тёмный полупрозрачный фон панели справа
        context.fill(x, y, x + panelWidth, y + panelHeight, 0xCC1B1826);
        context.drawBorder(x, y, panelWidth, panelHeight, 0xFF7C4DFF);

        // Заголовок
        context.drawCenteredTextWithShadow(this.textRenderer, "NebulaVisuals", x + panelWidth / 2, y + 8, 0xFFFFFFFF);

        // Вкладки категорий
        int tabWidth = (panelWidth - 16) / 4;
        int tabY = y + 24;
        for (int i = 0; i < Category.values().length; i++) {
            Category cat = Category.values()[i];
            int tabX = x + 8 + i * tabWidth;
            boolean active = cat == selectedCategory;
            context.fill(tabX, tabY, tabX + tabWidth - 2, tabY + 14, active ? 0xFF7C4DFF : 0x662E2842);
            context.drawCenteredTextWithShadow(this.textRenderer, cat.label, tabX + (tabWidth - 2) / 2, tabY + 3, 0xFFFFFFFF);
        }

        // Отображение модулей выбранной вкладки
        int itemY = tabY + 24;
        if (selectedCategory == Category.COMBAT) {
            itemY = drawToggleRow(context, x + 10, itemY, panelWidth - 20, "Friend Hitboxes", VisualSettings.friendHitboxesEnabled);
            itemY = drawToggleRow(context, x + 10, itemY, panelWidth - 20, "No Crystal Particles", VisualSettings.noCrystalParticlesEnabled);
            drawToggleRow(context, x + 10, itemY, panelWidth - 20, "TargetHUD", VisualSettings.targetHudEnabled);
        } else if (selectedCategory == Category.HUD) {
            itemY = drawToggleRow(context, x + 10, itemY, panelWidth - 20, "Keystrokes", VisualSettings.keystrokesEnabled);
            drawToggleRow(context, x + 10, itemY, panelWidth - 20, "Potion Effects", VisualSettings.potionEffectsEnabled);
        } else if (selectedCategory == Category.WORLD) {
            drawToggleRow(context, x + 10, itemY, panelWidth - 20, "HitColor", VisualSettings.hitColorEnabled);
        } else if (selectedCategory == Category.COSMETICS) {
            drawToggleRow(context, x + 10, itemY, panelWidth - 20, "JumpCircles", VisualSettings.jumpCirclesEnabled);
        }

        super.render(context, mouseX, mouseY, delta);
    }

    private int drawToggleRow(DrawContext context, int x, int y, int width, String name, boolean enabled) {
        int rowHeight = 20;
        context.fill(x, y, x + width, y + rowHeight, 0x662A243B);
        context.drawTextWithShadow(this.textRenderer, name, x + 6, y + 6, 0xFFFFFFFF);

        int pillW = 24;
        int pillH = 12;
        int pillX = x + width - pillW - 6;
        int pillY = y + 4;
        context.fill(pillX, pillY, pillX + pillW, pillY + pillH, enabled ? 0xFF9B5CFF : 0xFF4A4458);
        int knobX = enabled ? (pillX + pillW - pillH + 2) : (pillX + 2);
        context.fill(knobX, pillY + 2, knobX + pillH - 4, pillY + pillH - 2, 0xFFFFFFFF);

        return y + rowHeight + 6;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            int panelWidth = 210;
            int x = this.width - panelWidth - 16;
            int y = 36;
            int tabWidth = (panelWidth - 16) / 4;
            int tabY = y + 24;

            // Клик по вкладкам
            for (int i = 0; i < Category.values().length; i++) {
                int tabX = x + 8 + i * tabWidth;
                if (mouseX >= tabX && mouseX <= tabX + tabWidth - 2 && mouseY >= tabY && mouseY <= tabY + 14) {
                    selectedCategory = Category.values()[i];
                    return true;
                }
            }

            // Клик по переключателям модулей
            int itemY = tabY + 24;
            int rowX = x + 10;
            int rowW = panelWidth - 20;
            int rowH = 20;

            if (selectedCategory == Category.COMBAT) {
                if (isInside(mouseX, mouseY, rowX, itemY, rowW, rowH)) {
                    VisualSettings.friendHitboxesEnabled = !VisualSettings.friendHitboxesEnabled;
                    return true;
                }
                itemY += rowH + 6;
                if (isInside(mouseX, mouseY, rowX, itemY, rowW, rowH)) {
                    VisualSettings.noCrystalParticlesEnabled = !VisualSettings.noCrystalParticlesEnabled;
                    return true;
                }
                itemY += rowH + 6;
                if (isInside(mouseX, mouseY, rowX, itemY, rowW, rowH)) {
                    VisualSettings.targetHudEnabled = !VisualSettings.targetHudEnabled;
                    return true;
                }
            } else if (selectedCategory == Category.HUD) {
                if (isInside(mouseX, mouseY, rowX, itemY, rowW, rowH)) {
                    VisualSettings.keystrokesEnabled = !VisualSettings.keystrokesEnabled;
                    return true;
                }
                itemY += rowH + 6;
                if (isInside(mouseX, mouseY, rowX, itemY, rowW, rowH)) {
                    VisualSettings.potionEffectsEnabled = !VisualSettings.potionEffectsEnabled;
                    return true;
                }
            } else if (selectedCategory == Category.WORLD) {
                if (isInside(mouseX, mouseY, rowX, itemY, rowW, rowH)) {
                    VisualSettings.hitColorEnabled = !VisualSettings.hitColorEnabled;
                    return true;
                }
            } else if (selectedCategory == Category.COSMETICS) {
                if (isInside(mouseX, mouseY, rowX, itemY, rowW, rowH)) {
                    VisualSettings.jumpCirclesEnabled = !VisualSettings.jumpCirclesEnabled;
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private boolean isInside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }

    @Override
    public boolean renderBackground() {
        return false;
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
