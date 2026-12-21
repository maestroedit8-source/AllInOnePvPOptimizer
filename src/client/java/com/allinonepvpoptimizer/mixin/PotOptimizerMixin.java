package com.allinonepvpoptimizer.mixin;

import com.allinonepvpoptimizer.PotOptimizer;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Observes vanilla client prediction only; it does not change item use, cooldowns, or packets. */
@Mixin(ClientPlayerInteractionManager.class)
public abstract class PotOptimizerMixin {
    @Unique
    private Item allinonepvpoptimizer$pendingUsedItem;

    @Inject(method = "interactItem", at = @At("HEAD"), require = 1)
    private void allinonepvpoptimizer$capturePotionItem(
            PlayerEntity player, Hand hand, CallbackInfoReturnable<ActionResult> callback) {
        allinonepvpoptimizer$pendingUsedItem = player.getStackInHand(hand).getItem();
    }

    @Inject(method = "interactItem", at = @At("RETURN"), require = 1)
    private void allinonepvpoptimizer$recordPotionPrediction(
            PlayerEntity player, Hand hand, CallbackInfoReturnable<ActionResult> callback) {
        Item usedItem = allinonepvpoptimizer$pendingUsedItem;
        allinonepvpoptimizer$pendingUsedItem = null;
        if (callback.getReturnValue() != null && callback.getReturnValue().isAccepted()) {
            PotOptimizer.noteLocalThrow(player, hand, usedItem);
        }
    }
}
