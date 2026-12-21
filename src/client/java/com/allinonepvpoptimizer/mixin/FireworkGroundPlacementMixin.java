package com.allinonepvpoptimizer.mixin;

import com.allinonepvpoptimizer.FireworkOptimizer;
import net.minecraft.item.FireworkRocketItem;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.util.ActionResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Routes a gliding rocket away from the block-use branch; vanilla item use may still launch it. */
@Mixin(FireworkRocketItem.class)
public abstract class FireworkGroundPlacementMixin {
    @Inject(method = "useOnBlock", at = @At("HEAD"), cancellable = true, require = 1)
    private void allinonepvpoptimizer$preventGlidingBlockPlacement(
            ItemUsageContext context,
            CallbackInfoReturnable<ActionResult> callback) {
        if (FireworkOptimizer.shouldPreventGroundBlockPlacement(context.getPlayer(), context.getStack())) {
            callback.setReturnValue(ActionResult.PASS);
        }
    }
}
