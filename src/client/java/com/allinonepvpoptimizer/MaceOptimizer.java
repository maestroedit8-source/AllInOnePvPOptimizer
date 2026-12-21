package com.allinonepvpoptimizer;

import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Items;

/** Client-side input readiness for a manually initiated mace attack; server attack validation is unchanged. */
public final class MaceOptimizer {
    private MaceOptimizer() {
    }

    public static boolean shouldPrimeManualAttack(MinecraftClient client) {
        if (!AllInOnePvPOptimizerClient.isModuleEnabled("maceOptimizer")
                || client.player == null
                || !client.player.getMainHandStack().isOf(Items.MACE)) {
            return false;
        }
        return client.player.fallDistance > 0.0F || client.player.isGliding();
    }
}
