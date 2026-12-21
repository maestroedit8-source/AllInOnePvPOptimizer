package com.allinonepvpoptimizer;

import net.minecraft.client.MinecraftClient;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

/** Manual-use readiness for a crossbow whose charged-projectile state is already synchronized. */
public final class CrossbowOptimizer {
    private CrossbowOptimizer() {
    }

    /**
     * Allows the existing vanilla use path to run without its local item-use delay only while the
     * player is physically holding use, the settings are enabled, and the selected stack is loaded.
     * This never creates or edits the charged-projectile component and never sends a packet itself.
     */
    public static boolean shouldResetManualUseCooldown(MinecraftClient client) {
        if (client == null
                || client.player == null
                || client.currentScreen != null
                || !client.options.useKey.isPressed()
                || !AllInOnePvPOptimizerClient.isModuleEnabled("crossbowOptimizer")) {
            return false;
        }

        ItemStack mainHand = client.player.getMainHandStack();
        return mainHand.isOf(Items.CROSSBOW) && CrossbowItem.isCharged(mainHand);
    }
}
