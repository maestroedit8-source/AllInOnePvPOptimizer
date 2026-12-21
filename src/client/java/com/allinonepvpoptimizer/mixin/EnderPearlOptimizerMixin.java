package com.allinonepvpoptimizer.mixin;

import com.allinonepvpoptimizer.EnderPearlOptimizer;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientPlayerInteractionManager.class)
public abstract class EnderPearlOptimizerMixin {
    @Inject(method = "interactItem", at = @At("HEAD"), require = 1)
    private void allinonepvpoptimizer$notePearlUse(
            PlayerEntity player,
            Hand hand,
            CallbackInfoReturnable<ActionResult> callback) {
        if (player.getStackInHand(hand).isOf(Items.ENDER_PEARL)) {
            EnderPearlOptimizer.noteThrow(player, hand);
        }
    }
}
