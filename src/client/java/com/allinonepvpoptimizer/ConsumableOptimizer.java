package com.allinonepvpoptimizer;

import net.minecraft.client.MinecraftClient;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.ItemStack;
import net.minecraft.client.network.PlayerListEntry;

/** Prevents an immediate client-side re-start while a completed consume is awaiting server reconciliation. */
public final class ConsumableOptimizer {
    private static long suppressNewUseUntilNanos;

    private ConsumableOptimizer() {
    }

    public static boolean isConsumable(ItemStack stack) {
        return !stack.isEmpty() && stack.get(DataComponentTypes.CONSUMABLE) != null;
    }

    public static boolean shouldSuppressItemUse(MinecraftClient client) {
        if (!AllInOnePvPOptimizerClient.isConsumableOptimizerEnabled() || client.player == null) {
            return false;
        }

        if (client.player.isUsingItem() && isConsumable(client.player.getActiveItem())) {
            return true;
        }

        if (System.nanoTime() >= suppressNewUseUntilNanos) {
            return false;
        }

        return isConsumable(client.player.getMainHandStack())
                || isConsumable(client.player.getOffHandStack());
    }

    public static void noteClientConsumptionFinished(MinecraftClient client) {
        if (!AllInOnePvPOptimizerClient.isConsumableOptimizerEnabled() || client.player == null) {
            return;
        }

        int pingMillis = 0;
        if (client.getNetworkHandler() != null) {
            PlayerListEntry entry = client.getNetworkHandler().getPlayerListEntry(client.player.getUuid());
            if (entry != null) {
                pingMillis = Math.max(0, entry.getLatency());
            }
        }

        // Hold only the next use start, not the active consume animation or vanilla consume duration.
        long delayMillis = Math.max(150L, Math.min(2_000L, pingMillis + 150L));
        suppressNewUseUntilNanos = System.nanoTime() + delayMillis * 1_000_000L;
    }
}
