package com.nebulavisuals.hud;

import com.nebulavisuals.config.VisualSettings;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.render.RenderTickCounter;

public class HudRenderer {

    public static void render(DrawContext context, RenderTickCounter tickCounter) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.player == null || client.world == null) {
            return;
        }
        if (client.options.hudHidden || client.currentScreen != null) {
            return;
        }

        TextRenderer textRenderer = client.textRenderer;
        renderTopBar(context, client, textRenderer);

        if (VisualSettings.keystrokesEnabled) {
            renderKeystrokes(context, client.options, textRenderer);
        }
    }

    private static void renderTopBar(DrawContext context, MinecraftClient client, TextRenderer textRenderer) {
        int fps = client.getCurrentFps();

        int ping = 0;
        if (client.getNetworkHandler() != null) {
            PlayerListEntry entry = client.getNetworkHandler().getPlayerListEntry(client.player.getUuid());
            if (entry != null) {
                ping = entry.getLatency();
            }
        }

        int x = client.player.getBlockX();
        int y = client.player.getBlockY();
        int z = client.player.getBlockZ();

        String infoText = "NebulaVisuals  |  " + fps + " FPS  |  " + ping + " ms  |  " + x + ", " + y + ", " + z;
        int padX = 8;
        int barX = 10;
        int barY = 10;
        int barW = textRenderer.getWidth(infoText) + padX * 2;
        int barH = 18;

        context.fill(barX, barY, barX + barW, barY + barH, 0xB8181424);
        context.drawBorder(barX, barY, barW, barH, 0xFF7C4DFF);
        context.drawTextWithShadow(textRenderer, infoText, barX + padX, barY + 5, 0xFFFFFFFF);
    }

    private static void renderKeystrokes(DrawContext context, GameOptions options, TextRenderer textRenderer) {
        int keySize = 22;
        int gap = 3;
        int baseX = 10;
        int baseY = 36;

        // W по центру верхнего ряда
        int wX = baseX + keySize + gap;
        drawKey(context, textRenderer, "W", options.forwardKey.isPressed(), wX, baseY, keySize, keySize);

        // A, S, D во втором ряду
        int row2Y = baseY + keySize + gap;
        drawKey(context, textRenderer, "A", options.leftKey.isPressed(), baseX, row2Y, keySize, keySize);
        drawKey(context, textRenderer, "S", options.backKey.isPressed(), baseX + keySize + gap, row2Y, keySize, keySize);
        drawKey(context, textRenderer, "D", options.rightKey.isPressed(), baseX + (keySize + gap) * 2, row2Y, keySize, keySize);

        // Пробел под нижним рядом
        int spaceY = row2Y + keySize + gap;
        int spaceW = keySize * 3 + gap * 2;
        int spaceH = 14;
        drawKey(context, textRenderer, "SPACE", options.jumpKey.isPressed(), baseX, spaceY, spaceW, spaceH);
    }

    private static void drawKey(
            DrawContext context,
            TextRenderer textRenderer,
            String label,
            boolean pressed,
            int x,
            int y,
            int w,
            int h
    ) {
        int bgColor = pressed ? 0xCC9B5CFF : 0x99181424;
        int borderColor = pressed ? 0xFFD1B3FF : 0xFF6538CC;
        int textColor = pressed ? 0xFFFFFFFF : 0xFFE2D9F3;

        context.fill(x, y, x + w, y + h, bgColor);
        context.drawBorder(x, y, w, h, borderColor);

        int textX = x + (w - textRenderer.getWidth(label)) / 2;
        int textY = y + (h - textRenderer.fontHeight) / 2 + 1;
        context.drawTextWithShadow(textRenderer, label, textX, textY, textColor);
    }
}
