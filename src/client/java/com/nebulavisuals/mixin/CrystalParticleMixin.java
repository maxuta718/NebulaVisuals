package com.nebulavisuals.mixin;

import com.nebulavisuals.config.VisualSettings;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ParticleManager.class)
public abstract class CrystalParticleMixin {

    @Shadow
    protected World world;

    @Inject(
            method = "addParticle(Lnet/minecraft/particle/ParticleEffect;DDDDDD)Lnet/minecraft/client/particle/Particle;",
            at = @At("HEAD"),
            cancellable = true
    )
    private void nebulavisuals$hideCrystalExplosionParticles(
            ParticleEffect parameters,
            double x, double y, double z,
            double velocityX, double velocityY, double velocityZ,
            CallbackInfoReturnable<Particle> cir
    ) {
        if (!VisualSettings.noCrystalParticlesEnabled || this.world == null) {
            return;
        }

        var type = parameters.getType();
        if (type != ParticleTypes.EXPLOSION && type != ParticleTypes.EXPLOSION_EMITTER) {
            return;
        }

        Box searchBox = new Box(x - 10.0, y - 10.0, z - 10.0, x + 10.0, y + 10.0, z + 10.0);
        boolean nearCrystal = !this.world.getEntitiesByClass(
                EndCrystalEntity.class,
                searchBox,
                entity -> true
        ).isEmpty();

        if (nearCrystal) {
            cir.setReturnValue(null);
            cir.cancel();
        }
    }
}
