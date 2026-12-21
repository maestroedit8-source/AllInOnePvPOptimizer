package com.allinonepvpoptimizer.mixin;

import com.allinonepvpoptimizer.AllInOnePvPOptimizerClient;
import net.minecraft.client.render.WeatherRendering;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WeatherRendering.class)
public abstract class WeatherRenderingMixin {
    @Inject(method = "renderPrecipitation", at = @At("HEAD"), cancellable = true, require = 1)
    private void allinonepvpoptimizer$skipWeatherRender(CallbackInfo callback) {
        if (AllInOnePvPOptimizerClient.isHideWeatherEnabled()) {
            callback.cancel();
        }
    }
}
