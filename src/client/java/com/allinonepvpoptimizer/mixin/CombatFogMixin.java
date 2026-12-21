package com.allinonepvpoptimizer.mixin;

import com.allinonepvpoptimizer.AllInOnePvPOptimizerClient;
import net.minecraft.block.enums.CameraSubmersionType;
import net.minecraft.client.render.fog.AtmosphericFogModifier;
import net.minecraft.client.render.fog.BlindnessEffectFogModifier;
import net.minecraft.client.render.fog.DarknessEffectFogModifier;
import net.minecraft.client.render.fog.FogModifier;
import net.minecraft.client.render.fog.FogRenderer;
import net.minecraft.client.render.fog.LavaFogModifier;
import net.minecraft.client.render.fog.WaterFogModifier;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Filters selected fog modifiers at the renderer call site, including inherited effect modifiers. */
@Mixin(FogRenderer.class)
public abstract class CombatFogMixin {
    @Redirect(
            method = "getFogColor",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/render/fog/FogModifier;shouldApply(Lnet/minecraft/block/enums/CameraSubmersionType;Lnet/minecraft/entity/Entity;)Z"),
            require = 1)
    private boolean allinonepvpoptimizer$filterColorFog(
            FogModifier modifier, CameraSubmersionType submersionType, Entity cameraEntity) {
        return allinonepvpoptimizer$shouldApply(modifier, submersionType, cameraEntity);
    }

    @Redirect(
            method = "applyFog(Lnet/minecraft/client/render/Camera;ILnet/minecraft/client/render/RenderTickCounter;FLnet/minecraft/client/world/ClientWorld;)Lorg/joml/Vector4f;",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/render/fog/FogModifier;shouldApply(Lnet/minecraft/block/enums/CameraSubmersionType;Lnet/minecraft/entity/Entity;)Z"),
            require = 1)
    private boolean allinonepvpoptimizer$filterDistanceFog(
            FogModifier modifier, CameraSubmersionType submersionType, Entity cameraEntity) {
        return allinonepvpoptimizer$shouldApply(modifier, submersionType, cameraEntity);
    }

    private static boolean allinonepvpoptimizer$shouldApply(
            FogModifier modifier, CameraSubmersionType submersionType, Entity cameraEntity) {
        boolean disabled = (modifier instanceof AtmosphericFogModifier
                        && AllInOnePvPOptimizerClient.isModuleEnabled("noAtmosphericFog"))
                || (modifier instanceof WaterFogModifier
                        && AllInOnePvPOptimizerClient.isModuleEnabled("noWaterFog"))
                || (modifier instanceof LavaFogModifier
                        && AllInOnePvPOptimizerClient.isModuleEnabled("noLavaFog"))
                || (modifier instanceof BlindnessEffectFogModifier
                        && AllInOnePvPOptimizerClient.isModuleEnabled("noBlindnessFog"))
                || (modifier instanceof DarknessEffectFogModifier
                        && AllInOnePvPOptimizerClient.isModuleEnabled("noDarknessFog"));
        return !disabled && modifier.shouldApply(submersionType, cameraEntity);
    }
}
