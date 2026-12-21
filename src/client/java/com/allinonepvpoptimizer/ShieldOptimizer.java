package com.allinonepvpoptimizer;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ShieldItem;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;

/** Reinforces only local shield pose feedback after vanilla accepts item use; never sends or changes packets. */
public final class ShieldOptimizer {
    private ShieldOptimizer() {
    }

    public static void confirmAcceptedRaise(PlayerEntity player, Hand hand, ActionResult result) {
        if (!AllInOnePvPOptimizerClient.isShieldOptimizerEnabled()
                || result == null || !result.isAccepted()) {
            return;
        }

        ItemStack stack = player.getStackInHand(hand);
        if (stack.getItem() instanceof ShieldItem && !player.isUsingItem()) {
            player.setCurrentHand(hand);
        }
    }
}
