package com.allinonepvpoptimizer.mixin;

import com.allinonepvpoptimizer.AllInOnePvPOptimizerClient;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Box;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(World.class)
public abstract class CrystalPlacementPredictionMixin {
    @Inject(
            method = "getOtherEntities(Lnet/minecraft/entity/Entity;Lnet/minecraft/util/math/Box;Ljava/util/function/Predicate;)Ljava/util/List;",
            at = @At("RETURN"),
            cancellable = true,
            require = 1)
    private void allinonepvpoptimizer$ignorePredictedCrystalsForLocalPlacement(
            Entity except,
            Box box,
            Predicate<? super Entity> predicate,
            CallbackInfoReturnable<List<Entity>> callback) {
        World world = (World) (Object) this;
        if (!(world instanceof ClientWorld) || !AllInOnePvPOptimizerClient.isModuleEnabled("crystalOptimizer")) {
            return;
        }

        List<Entity> entities = callback.getReturnValue();
        if (entities == null || entities.isEmpty()) {
            return;
        }

        List<Entity> filtered = new ArrayList<>(entities.size());
        for (Entity entity : entities) {
            if (!AllInOnePvPOptimizerClient.isPredictedCrystal(entity)) {
                filtered.add(entity);
            }
        }
        if (filtered.size() != entities.size()) {
            callback.setReturnValue(filtered);
        }
    }
}
