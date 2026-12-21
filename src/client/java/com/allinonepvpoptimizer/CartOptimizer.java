package com.allinonepvpoptimizer;

import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Items;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.util.hit.BlockHitResult;

/** Local readiness for a manually initiated TNT minecart placement on a rail. */
public final class CartOptimizer {
    private CartOptimizer() {
    }

    public static boolean shouldResetManualUseCooldown(MinecraftClient client) {
        if (!AllInOnePvPOptimizerClient.isModuleEnabled("cartOptimizer")
                || client.player == null
                || client.world == null
                || client.currentScreen != null
                || !client.options.useKey.isPressed()
                || !(client.crosshairTarget instanceof BlockHitResult hit)
                || !client.world.getBlockState(hit.getBlockPos()).isIn(BlockTags.RAILS)) {
            return false;
        }
        return client.player.getMainHandStack().isOf(Items.TNT_MINECART)
                || client.player.getOffHandStack().isOf(Items.TNT_MINECART);
    }
}
