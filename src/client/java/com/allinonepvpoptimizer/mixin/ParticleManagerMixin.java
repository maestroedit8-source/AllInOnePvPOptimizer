package com.allinonepvpoptimizer.mixin;

import com.allinonepvpoptimizer.AllInOnePvPOptimizerClient;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.client.particle.Particle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ParticleManager.class)
public abstract class ParticleManagerMixin {
    @Inject(method = "addParticle", at = @At("HEAD"), cancellable = true, require = 1)
    private void allinonepvpoptimizer$reduceTotemParticles(
            ParticleEffect effect,
            double x, double y, double z,
            double velocityX, double velocityY, double velocityZ,
            CallbackInfoReturnable<Particle> callback) {
        var type = effect.getType();
        boolean suppress = AllInOnePvPOptimizerClient.shouldReduceTotemParticles()
                        && type == ParticleTypes.TOTEM_OF_UNDYING
                || AllInOnePvPOptimizerClient.isModuleEnabled("suppressCritParticles")
                        && type == ParticleTypes.CRIT
                || AllInOnePvPOptimizerClient.isModuleEnabled("suppressEnchantedHitParticles")
                        && type == ParticleTypes.ENCHANTED_HIT
                || AllInOnePvPOptimizerClient.isModuleEnabled("suppressExplosionSmoke")
                        && (type == ParticleTypes.EXPLOSION || type == ParticleTypes.EXPLOSION_EMITTER
                        || type == ParticleTypes.POOF || type == ParticleTypes.SMOKE
                        || type == ParticleTypes.LARGE_SMOKE || type == ParticleTypes.WHITE_SMOKE);
        if (suppress) {
            callback.setReturnValue(null);
        }
    }
}
