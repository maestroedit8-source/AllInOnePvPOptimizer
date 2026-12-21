package com.allinonepvpoptimizer.mixin;

import com.allinonepvpoptimizer.ResourcePackOptimizer;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.MinecraftClient;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Shares an existing reload future; a new or changed pack selection still performs vanilla reload. */
@Mixin(MinecraftClient.class)
public abstract class ResourcePackOptimizerMixin {
    @Shadow
    @Nullable
    private CompletableFuture<Void> resourceReloadFuture;

    @Inject(method = "reloadResources", at = @At("HEAD"), cancellable = true, require = 1)
    private void allinonepvpoptimizer$reuseInFlightReload(CallbackInfoReturnable<CompletableFuture<Void>> callback) {
        if (ResourcePackOptimizer.shouldReuseInFlightReload(this.resourceReloadFuture)) {
            callback.setReturnValue(this.resourceReloadFuture);
        }
    }
}
