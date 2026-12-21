package com.allinonepvpoptimizer.mixin;

import com.allinonepvpoptimizer.ShieldOptimizer;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Client-side pose feedback only, after vanilla has accepted the shield use. */
@Mixin(ClientPlayerInteractionManager.class)
public abstract class ShieldOptimizerMixin {
    @Inject(method = "interactItem", at = @At("RETURN"), require = 1)
    private void allinonepvpoptimizer$confirmShieldRaise(
            PlayerEntity player, Hand hand, CallbackInfoReturnable<ActionResult> callback) {
        ShieldOptimizer.confirmAcceptedRaise(player, hand, callback.getReturnValue());
    }
}
