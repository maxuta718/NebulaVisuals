package com.nebulavisuals.mixin;

import com.nebulavisuals.config.VisualSettings;
import com.nebulavisuals.friend.FriendManager;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexRendering;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(EntityRenderer.class)
public abstract class EntityHitboxMixin<T extends Entity, S> {

    @Redirect(
            method = "renderHitboxes(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/entity/state/EntityHitboxes;Lnet/minecraft/client/render/VertexConsumer;F)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/render/VertexRendering;drawBox(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumer;DDDDDDFFFF)V"
            ),
            require = 0
    )
    private static void nebulavisuals$colorFriendHitbox(
            MatrixStack matrices,
            VertexConsumer vertexConsumer,
            double minX, double minY, double minZ,
            double maxX, double maxY, double maxZ,
            float red, float green, float blue, float alpha
    ) {
        if (VisualSettings.friendHitboxesEnabled) {
            int color = FriendManager.getFriendHitboxColor();
            float r = ((color >> 16) & 0xFF) / 255.0f;
            float g = ((color >> 8) & 0xFF) / 255.0f;
            float b = (color & 0xFF) / 255.0f;
            VertexRendering.drawBox(matrices, vertexConsumer, minX, minY, minZ, maxX, maxY, maxZ, r, g, b, alpha);
            return;
        }
        VertexRendering.drawBox(matrices, vertexConsumer, minX, minY, minZ, maxX, maxY, maxZ, red, green, blue, alpha);
    }
}
