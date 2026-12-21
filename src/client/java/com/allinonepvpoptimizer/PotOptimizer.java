package com.allinonepvpoptimizer;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.LingeringPotionItem;
import net.minecraft.item.SplashPotionItem;
import net.minecraft.util.Hand;

/** Local-only feedback for potion uses; vanilla remains responsible for use, stack changes, and packets. */
public final class PotOptimizer {
    private static final long FEEDBACK_WINDOW_NANOS = 900_000_000L;
    private static long lastPredictedThrowNanos;
    private static String predictedStackLabel = "";
    private static String potionKind = "Potion";

    private PotOptimizer() {
    }

    public static boolean isPotion(Item item) {
        return item instanceof SplashPotionItem || item instanceof LingeringPotionItem;
    }

    /** Called after vanilla's client-side item use has already applied its predicted hand-stack result. */
    public static void noteLocalThrow(PlayerEntity player, Hand hand, Item usedItem) {
        if (!AllInOnePvPOptimizerClient.isPotOptimizerEnabled() || !isPotion(usedItem)) {
            return;
        }

        ItemStack predictedStack = player.getStackInHand(hand);
        potionKind = usedItem instanceof LingeringPotionItem ? "Lingering potion" : "Splash potion";
        predictedStackLabel = predictedStack.isEmpty()
                ? "empty hand"
                : predictedStack.getName().getString() + " ×" + predictedStack.getCount();
        lastPredictedThrowNanos = System.nanoTime();
    }

    /** Brief HUD confirmation makes the local throw/vanilla hotbar prediction visible while the server responds. */
    public static void renderHud(DrawContext context, RenderTickCounter tickCounter) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!AllInOnePvPOptimizerClient.isPotOptimizerEnabled()
                || !AllInOnePvPOptimizerClient.isModuleEnabled("potionNameCalculation")
                || client.player == null || client.currentScreen != null
                || lastPredictedThrowNanos == 0L
                || System.nanoTime() - lastPredictedThrowNanos > FEEDBACK_WINDOW_NANOS) {
            return;
        }

        int x = 8;
        int y = client.getWindow().getScaledHeight() - 44;
        context.drawTextWithShadow(client.textRenderer,
                potionKind + " predicted · hotbar: " + predictedStackLabel, x, y, 0xFFBBD7FF);
    }
}
