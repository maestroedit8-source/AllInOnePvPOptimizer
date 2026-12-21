package com.allinonepvpoptimizer;

import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

/** Manual-input-only client readiness for Minecraft 1.21.11's tiered spear items. */
public final class SpearOptimizer {
    private SpearOptimizer() {
    }

    public static boolean isSpear(ItemStack stack) {
        return stack.isOf(Items.WOODEN_SPEAR)
                || stack.isOf(Items.STONE_SPEAR)
                || stack.isOf(Items.COPPER_SPEAR)
                || stack.isOf(Items.IRON_SPEAR)
                || stack.isOf(Items.GOLDEN_SPEAR)
                || stack.isOf(Items.DIAMOND_SPEAR)
                || stack.isOf(Items.NETHERITE_SPEAR);
    }

    public static boolean shouldPrimeManualAttack(MinecraftClient client) {
        return AllInOnePvPOptimizerClient.isModuleEnabled("spearOptimizer")
                && client.player != null
                && isSpear(client.player.getMainHandStack());
    }

    public static boolean shouldResetManualUseCooldown(MinecraftClient client) {
        return AllInOnePvPOptimizerClient.isModuleEnabled("spearOptimizer")
                && client.player != null
                && client.currentScreen == null
                && client.options.useKey.isPressed()
                && !client.player.isUsingItem()
                && (isSpear(client.player.getMainHandStack()) || isSpear(client.player.getOffHandStack()));
    }
}
