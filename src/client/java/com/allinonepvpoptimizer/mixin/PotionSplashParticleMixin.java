package com.allinonepvpoptimizer.mixin;

import com.allinonepvpoptimizer.AllInOnePvPOptimizerClient;
import net.minecraft.client.world.WorldEventHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/** Lowers only the client potion splash swirl count in WorldEventHandler's potion event branch. */
@Mixin(WorldEventHandler.class)
public abstract class PotionSplashParticleMixin {
    @ModifyConstant(
            method = "processWorldEvent(ILnet/minecraft/util/math/BlockPos;I)V",
            constant = @Constant(intValue = 100),
            require = 1)
    private int allinonepvpoptimizer$reducePotionSplashSwirlCount(int vanillaCount) {
        return AllInOnePvPOptimizerClient.isPotOptimizerEnabled() ? 32 : vanillaCount;
    }
}
