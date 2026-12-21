package com.allinonepvpoptimizer.mixin;

import com.allinonepvpoptimizer.EntityCullingOptimizer;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.entity.EntityRenderManager;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WorldRenderer.class)
public abstract class EntityCullingMixin {
    @Inject(method = "fillEntityRenderStates", at = @At("HEAD"), require = 1)
    private void allinonepvpoptimizer$beginEntityCullingFrame(CallbackInfo callback) {
        EntityCullingOptimizer.beginFrame();
    }

    @Redirect(
            method = "fillEntityRenderStates",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/render/entity/EntityRenderManager;shouldRender(Lnet/minecraft/entity/Entity;Lnet/minecraft/client/render/Frustum;DDD)Z"),
            require = 1)
    private boolean allinonepvpoptimizer$filterVisibleEntity(
            EntityRenderManager renderManager,
            Entity entity,
            Frustum frustum,
            double cameraX,
            double cameraY,
            double cameraZ) {
        if (!renderManager.shouldRender(entity, frustum, cameraX, cameraY, cameraZ)) {
            return false;
        }
        return !EntityCullingOptimizer.shouldCull(entity, cameraX, cameraY, cameraZ);
    }
}
