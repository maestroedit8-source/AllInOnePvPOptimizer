package com.allinonepvpoptimizer.mixin;

import com.allinonepvpoptimizer.AllInOnePvPOptimizerClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
    @Inject(method = "updateCrosshairTarget", at = @At("TAIL"), require = 1)
    private void allinonepvpoptimizer$applyCrystalPrediction(float tickProgress, CallbackInfo callback) {
        AllInOnePvPOptimizerClient.applyPredictedTarget(MinecraftClient.getInstance(), tickProgress);
    }

    @Inject(method = "tiltViewWhenHurt", at = @At("HEAD"), cancellable = true, require = 1)
    private void allinonepvpoptimizer$disableHurtTilt(MatrixStack matrices, float tickProgress, CallbackInfo callback) {
        if (AllInOnePvPOptimizerClient.isNoHurtCamEnabled()) {
            callback.cancel();
        }
    }
}
