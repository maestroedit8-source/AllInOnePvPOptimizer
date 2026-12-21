package com.allinonepvpoptimizer.mixin;

import com.allinonepvpoptimizer.AllInOnePvPOptimizerClient;
import com.allinonepvpoptimizer.MaceOptimizer;
import com.allinonepvpoptimizer.SpearOptimizer;
import com.allinonepvpoptimizer.WindChargeOptimizer;
import com.allinonepvpoptimizer.FireworkOptimizer;
import com.allinonepvpoptimizer.CartOptimizer;
import com.allinonepvpoptimizer.CrossbowOptimizer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.entity.decoration.EndCrystalEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MinecraftClient.class)
public abstract class MinecraftClientMixin {
    @Shadow
    private int itemUseCooldown;

    @Shadow
    private int attackCooldown;

    @Unique
    private EndCrystalEntity allinonepvpoptimizer$attackedCrystal;

    @Inject(method = "doAttack", at = @At("HEAD"), require = 1)
    private void allinonepvpoptimizer$primeManualWeaponAttack(CallbackInfoReturnable<Boolean> callback) {
        MinecraftClient client = (MinecraftClient)(Object)this;
        if (MaceOptimizer.shouldPrimeManualAttack(client) || SpearOptimizer.shouldPrimeManualAttack(client)) {
            this.attackCooldown = 0;
        }
    }

    @Inject(method = "doAttack", at = @At("HEAD"), require = 1)
    private void allinonepvpoptimizer$captureCrystalTarget(CallbackInfoReturnable<Boolean> callback) {
        MinecraftClient client = (MinecraftClient)(Object)this;
        allinonepvpoptimizer$attackedCrystal = null;
        if (client.crosshairTarget instanceof EntityHitResult hit
                && hit.getEntity() instanceof EndCrystalEntity crystal) {
            allinonepvpoptimizer$attackedCrystal = crystal;
        }
    }

    @Inject(method = "doAttack", at = @At("RETURN"), require = 1)
    private void allinonepvpoptimizer$predictAfterVanillaAttack(CallbackInfoReturnable<Boolean> callback) {
        EndCrystalEntity attackedCrystal = allinonepvpoptimizer$attackedCrystal;
        allinonepvpoptimizer$attackedCrystal = null;
        if (!callback.getReturnValue() || attackedCrystal == null) return;
        MinecraftClient client = (MinecraftClient)(Object)this;
        AllInOnePvPOptimizerClient.beginPrediction(client, attackedCrystal);
    }

    @Inject(method = "handleInputEvents", at = @At("TAIL"), require = 1)
    private void allinonepvpoptimizer$resetSelectedUseCooldowns(CallbackInfo callback) {
        MinecraftClient client = (MinecraftClient)(Object)this;
        if (client.player == null
                || client.currentScreen != null
                || !client.options.useKey.isPressed()) {
            return;
        }

        ItemStack main = client.player.getMainHandStack();
        ItemStack off = client.player.getOffHandStack();
        boolean holdingXpBottle = main.isOf(Items.EXPERIENCE_BOTTLE) || off.isOf(Items.EXPERIENCE_BOTTLE);
        boolean holdingFastPlaceBlock = isFastPlaceBlock(main) || isFastPlaceBlock(off);
        boolean holdingSpear = SpearOptimizer.shouldResetManualUseCooldown(client);
        boolean holdingWindCharge = WindChargeOptimizer.shouldResetManualUseCooldown(client);
        boolean usingGlidingRocket = FireworkOptimizer.shouldResetManualUseCooldown(client);
        boolean placingTntMinecart = CartOptimizer.shouldResetManualUseCooldown(client);
        boolean usingLoadedCrossbow = CrossbowOptimizer.shouldResetManualUseCooldown(client);
        if ((holdingXpBottle && AllInOnePvPOptimizerClient.isFastXpEnabled()
                        && AllInOnePvPOptimizerClient.isModuleEnabled("xpBottleFastUse"))
                || (holdingFastPlaceBlock && AllInOnePvPOptimizerClient.isModuleEnabled("blockFastPlace"))
                || holdingSpear || holdingWindCharge || usingGlidingRocket || placingTntMinecart || usingLoadedCrossbow) {
            this.itemUseCooldown = 0;
        }
    }

    @Unique
    private static boolean isFastPlaceBlock(ItemStack stack) {
        return stack.isOf(Items.COBWEB) || stack.isOf(Items.OBSIDIAN) || stack.isOf(Items.RESPAWN_ANCHOR);
    }

    @ModifyConstant(method = "doAttack", constant = @org.spongepowered.asm.mixin.injection.Constant(intValue = 10), require = 1)
    private int allinonepvpoptimizer$removeMissSwingPenalty(int vanillaPenalty) {
        return AllInOnePvPOptimizerClient.isModuleEnabled("swingDelayOptimizer") ? 0 : vanillaPenalty;
    }
}
