package com.nebulavisuals.hud;

import com.nebulavisuals.config.VisualSettings;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.util.math.MathHelper;

import java.util.ArrayList;
import java.util.List;

public final class PvpHudOverlay {

    private static final int BG_COLOR = 0xAA160D24;
    private static final int BORDER_COLOR = 0xFF9B5CFF;
    private static final int TEXT_PRIMARY = 0xFFFFFFFF;
    private static final int TEXT_SECONDARY = 0xFFD2B8FF;
    private static final int HP_BG = 0xFF2A1942;
    private static final int HP_FILL = 0xFFB56BFF;

    private PvpHudOverlay() {
    }

    public static void render(DrawContext context, RenderTickCounter tickCounter) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.player == null || client.world == null || client.options.hudHidden) {
            return;
        }

        TextRenderer textRenderer = client.textRenderer;

        if (VisualSettings.potionEffectsEnabled) {
            renderPotionEffects(context, client, textRenderer);
        }

        if (VisualSettings.targetHudEnabled && client.targetedEntity instanceof LivingEntity target) {
            renderTargetHud(context, textRenderer, target);
        }
    }

    private static void renderPotionEffects(DrawContext context, MinecraftClient client, TextRenderer textRenderer) {
        List<StatusEffectInstance> effects = new ArrayList<>(client.player.getStatusEffects());
        if (effects.isEmpty()) {
            return;
        }

        int x = 10;
        int y = 90;
        int lineHeight = 12;
        int boxWidth = 132;
        int boxHeight = effects.size() * lineHeight + 8;

        drawPanel(context, x, y, boxWidth, boxHeight);

        int currentY = y + 5;
        for (StatusEffectInstance effect : effects) {
            String name = effect.getEffectType().value().getName().getString();
            int amp = effect.getAmplifier();
            String label = amp > 0 ? name + " " + (amp + 1) : name;
            String time = formatDuration(effect.getDuration());

            context.drawTextWithShadow(textRenderer, label, x + 6, currentY, TEXT_PRIMARY);
            int timeWidth = textRenderer.getWidth(time);
            context.drawTextWithShadow(textRenderer, time, x + boxWidth - timeWidth - 6, currentY, TEXT_SECONDARY);

            currentY += lineHeight;
        }
    }

    private static void renderTargetHud(DrawContext context, TextRenderer textRenderer, LivingEntity target) {
        int screenWidth = context.getScaledWindowWidth();
        int screenHeight = context.getScaledWindowHeight();

        int boxWidth = 140;
        int boxHeight = 34;
        int x = screenWidth / 2 + 16;
        int y = screenHeight / 2 - boxHeight / 2;

        drawPanel(context, x, y, boxWidth, boxHeight);

        String targetName = target.getDisplayName().getString();
        float health = Math.max(0.0f, target.getHealth());
        float maxHealth = Math.max(1.0f, target.getMaxHealth());
        float ratio = MathHelper.clamp(health / maxHealth, 0.0f, 1.0f);

        String hpText = String.format("%.1f HP", health);
        context.drawTextWithShadow(textRenderer, targetName, x + 6, y + 6, TEXT_PRIMARY);
        int hpTextWidth = textRenderer.getWidth(hpText);
        context.drawTextWithShadow(textRenderer, hpText, x + boxWidth - hpTextWidth - 6, y + 6, TEXT_SECONDARY);

        int barX = x + 6;
        int barY = y + 20;
        int barW = boxWidth - 12;
        int barH = 7;

        context.fill(barX, barY, barX + barW, barY + barH, HP_BG);
        int fillW = Math.round(barW * ratio);
        if (fillW > 0) {
            context.fill(barX, barY, barX + fillW, barY + barH, HP_FILL);
        }
    }

    private static void drawPanel(DrawContext context, int x, int y, int width, int height) {
        context.fill(x, y, x + width, y + height, BG_COLOR);
        context.fill(x, y, x + width, y + 1, BORDER_COLOR);
        context.fill(x, y + height - 1, x + width, y + height, BORDER_COLOR);
        context.fill(x, y, x + 1, y + height, BORDER_COLOR);
        context.fill(x + width - 1, y, x + width, y + height, BORDER_COLOR);
    }

    private static String formatDuration(int ticks) {
        if (ticks < 0) {
            return "**:**";
        }
        int totalSeconds = ticks / 20;
        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;
        return String.format("%02d:%02d", minutes, seconds);
    }
}
