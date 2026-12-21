package com.allinonepvpoptimizer;

/**
 * Compatibility marker for the inventory setting. Minecraft 1.21.11 already predicts each
 * manual click locally before sending its normal ClickSlot packet. This helper intentionally
 * does not synthesize clicks, alter packet contents, or change server inventory authority.
 */
public final class InventoryOptimizer {
    private InventoryOptimizer() {
    }

    public static boolean isEnabled() {
        return AllInOnePvPOptimizerClient.isModuleEnabled("inventoryOptimizer");
    }
}
