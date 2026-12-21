package com.allinonepvpoptimizer;

import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Items;

/** Allows the normal input loop to respond immediately to manually held Wind Charge use. */
public final class WindChargeOptimizer {
    private WindChargeOptimizer() {
    }

    public static boolean shouldResetManualUseCooldown(MinecraftClient client) {
        return AllInOnePvPOptimizerClient.isModuleEnabled("windChargeOptimizer")
                && client.player != null
                && client.currentScreen == null
                && client.options.useKey.isPressed()
                && !client.player.isUsingItem()
                && (client.player.getMainHandStack().isOf(Items.WIND_CHARGE)
                    || client.player.getOffHandStack().isOf(Items.WIND_CHARGE));
    }
}
