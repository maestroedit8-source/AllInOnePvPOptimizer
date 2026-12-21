package com.allinonepvpoptimizer;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.EnderPearlItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;

/** Purely visual pearl trajectory and cooldown feedback. Vanilla remains authoritative. */
public final class EnderPearlOptimizer {
    private static final long RECENT_THROW_WINDOW_NANOS = 1_500_000_000L;
    private static long lastThrowNanos;
    private static float lastThrowPitch;

    private EnderPearlOptimizer() {
    }

    public static void noteThrow(PlayerEntity player, Hand hand) {
        if (!AllInOnePvPOptimizerClient.isEnderPearlOptimizerEnabled()
                || !player.getStackInHand(hand).isOf(Items.ENDER_PEARL)) {
            return;
        }
        lastThrowPitch = player.getPitch();
        lastThrowNanos = System.nanoTime();
    }

    public static void renderHud(DrawContext context, RenderTickCounter tickCounter) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!AllInOnePvPOptimizerClient.isEnderPearlOptimizerEnabled()
                || !AllInOnePvPOptimizerClient.isModuleEnabled("pearlCooldownCalculation")
                || client.player == null || client.world == null || client.currentScreen != null) {
            return;
        }

        ItemStack mainHand = client.player.getMainHandStack();
        ItemStack offHand = client.player.getOffHandStack();
        boolean holdingPearl = mainHand.isOf(Items.ENDER_PEARL) || offHand.isOf(Items.ENDER_PEARL);
        long now = System.nanoTime();
        boolean recentlyThrown = lastThrowNanos != 0L && now - lastThrowNanos < RECENT_THROW_WINDOW_NANOS;
        if (!holdingPearl && !recentlyThrown) {
            return;
        }

        float pitch = holdingPearl ? client.player.getPitch() : lastThrowPitch;
        float cooldown = client.player.getItemCooldownManager()
                .getCooldownProgress(Items.ENDER_PEARL.getDefaultStack(), 0.0F);
        int panelX = Math.max(4, client.getWindow().getScaledWidth() - 142);
        int panelY = 10;
        int panelWidth = 136;
        int panelHeight = 82;
        context.fill(panelX, panelY, panelX + panelWidth, panelY + panelHeight, 0xA8000000);
        context.drawTextWithShadow(client.textRenderer, "Pearl aim · estimate", panelX + 6, panelY + 5, 0xFFFFFFFF);

        String cooldownText = cooldown > 0.005F
                ? "Cooldown remaining: " + Math.round(cooldown * 100.0F) + "%"
                : "Cooldown: READY";
        context.drawTextWithShadow(client.textRenderer, cooldownText, panelX + 6, panelY + 17,
                cooldown > 0.005F ? 0xFFFFCC66 : 0xFF88FF88);
        context.fill(panelX + 6, panelY + 29, panelX + panelWidth - 6, panelY + 32, 0x66333333);
        int remainingWidth = Math.round((panelWidth - 12) * cooldown);
        if (remainingWidth > 0) {
            context.fill(panelX + 6, panelY + 29, panelX + 6 + remainingWidth, panelY + 32, 0xFFFFAA33);
        }

        int plotLeft = panelX + 7;
        int plotTop = panelY + 38;
        int plotWidth = panelWidth - 14;
        int baseline = panelY + 68;
        context.drawTextWithShadow(client.textRenderer, "Flight path (no collision prediction)", panelX + 6,
                panelY + 34, 0xFFCCCCCC);
        context.fill(plotLeft, baseline, plotLeft + plotWidth, baseline + 1, 0x66FFFFFF);
        drawTrajectory(context, plotLeft, plotTop, plotWidth, baseline, pitch);

        if (recentlyThrown) {
            context.drawTextWithShadow(client.textRenderer, "Local throw request", panelX + 6,
                    panelY + 72, 0xFFBBD7FF);
        }
    }

    private static void drawTrajectory(DrawContext context, int left, int top, int width, int baseline, float pitch) {
        double pitchRadians = Math.toRadians(pitch);
        double horizontalVelocity = Math.max(0.0, Math.cos(pitchRadians)) * EnderPearlItem.POWER;
        double verticalVelocity = -Math.sin(pitchRadians) * EnderPearlItem.POWER;
        double horizontalDistance = 0.0;
        double height = 0.0;
        int chartBottom = baseline + 8;

        for (int tick = 0; tick < 40; tick++) {
            horizontalDistance += horizontalVelocity;
            height += verticalVelocity;
            int x = left + (int)Math.round(Math.min(64.0, horizontalDistance) / 64.0 * width);
            int y = baseline - (int)Math.round(height * 0.40);
            y = Math.max(top, Math.min(chartBottom, y));
            context.fill(x, y, x + 2, y + 2, 0xFF66CCFF);

            horizontalVelocity *= 0.99;
            verticalVelocity = verticalVelocity * 0.99 - 0.03;
        }
    }
}
