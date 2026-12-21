package com.allinonepvpoptimizer.mixin;

import com.allinonepvpoptimizer.AllInOnePvPOptimizerClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetworkHandler.class)
public abstract class TotemOverlayMixin {
    @Inject(
            method = "onEntityStatus",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/render/GameRenderer;showFloatingItem(Lnet/minecraft/item/ItemStack;)V"
            ),
            cancellable = true,
            require = 1
    )
    private void allinonepvpoptimizer$reduceTotemPopOverlay(EntityStatusS2CPacket packet, CallbackInfo callback) {
        if (packet.getStatus() == 35 && AllInOnePvPOptimizerClient.shouldReduceTotemPopOverlay()) {
            callback.cancel();
        }
    }
}
