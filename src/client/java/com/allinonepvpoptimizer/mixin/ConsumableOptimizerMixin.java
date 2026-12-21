package com.allinonepvpoptimizer.mixin;

import com.allinonepvpoptimizer.ConsumableOptimizer;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftClient.class)
public abstract class ConsumableOptimizerMixin {
    @Inject(method = "doItemUse()V", at = @At("HEAD"), cancellable = true, require = 1)
    private void allinonepvpoptimizer$guardConsumableRestart(CallbackInfo callback) {
        MinecraftClient client = (MinecraftClient)(Object)this;
        if (ConsumableOptimizer.shouldSuppressItemUse(client)) {
            callback.cancel();
        }
    }
}
