package com.allinonepvpoptimizer;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

/** Client-side manual Elytra rocket readiness and an explicit guard for the block-use path. */
public final class FireworkOptimizer {
    private FireworkOptimizer() {
    }

    public static boolean shouldResetManualUseCooldown(MinecraftClient client) {
        return AllInOnePvPOptimizerClient.isModuleEnabled("fireworkOptimizer")
                && client.player != null
                && client.currentScreen == null
                && client.options.useKey.isPressed()
                && client.player.isGliding()
                && isRocket(client.player.getMainHandStack(), client.player.getOffHandStack());
    }

    public static boolean shouldPreventGroundBlockPlacement(PlayerEntity player, ItemStack stack) {
        return AllInOnePvPOptimizerClient.isModuleEnabled("fireworkOptimizer")
                && AllInOnePvPOptimizerClient.isModuleEnabled("preventGroundBlockPlacementWhileGliding")
                && player != null
                && player.isGliding()
                && stack.isOf(Items.FIREWORK_ROCKET);
    }

    private static boolean isRocket(ItemStack main, ItemStack off) {
        return main.isOf(Items.FIREWORK_ROCKET) || off.isOf(Items.FIREWORK_ROCKET);
    }
}
