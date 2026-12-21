package com.allinonepvpoptimizer;

import com.allinonepvpoptimizer.mixin.PersistentProjectileEntityAccessor;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.FallingBlockEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

/** Client-only render filtering; it never removes or mutates world entities. */
public final class EntityCullingOptimizer {
    private static final double MAX_RANGE = 24.0;
    private static final double MAX_RANGE_SQUARED = MAX_RANGE * MAX_RANGE;
    private static final double XP_CLUSTER_RADIUS_SQUARED = 2.5 * 2.5;
    private static final int MAX_VISIBLE_XP_ORBS = 16;
    private static final List<Vec3d> acceptedXpPositions = new ArrayList<>();

    private EntityCullingOptimizer() {
    }

    public static void beginFrame() {
        acceptedXpPositions.clear();
    }

    /** Called only after vanilla's frustum test has deemed the entity visible. */
    public static boolean shouldCull(Entity entity, double cameraX, double cameraY, double cameraZ) {
        if (entity instanceof FallingBlockEntity && AllInOnePvPOptimizerClient.isHideFallingBlocksEnabled()) {
            return true;
        }

        boolean item = entity instanceof ItemEntity;
        boolean xpOrb = entity instanceof ExperienceOrbEntity;
        boolean fallingBlock = entity instanceof FallingBlockEntity;
        boolean stuckArrow = entity instanceof ArrowEntity arrow
                && ((PersistentProjectileEntityAccessor)(Object)arrow).allinonepvpoptimizer$isInGround();
        Vec3d cameraPosition = new Vec3d(cameraX, cameraY, cameraZ);
        Vec3d entityPosition = entity.getBoundingBox().getCenter();

        if (AllInOnePvPOptimizerClient.isEntityCullingEnabled()
                && (item || xpOrb || fallingBlock || stuckArrow)) {
            if (entityPosition.squaredDistanceTo(cameraPosition) > MAX_RANGE_SQUARED) {
                return true;
            }

            if (isOccluded(entity, cameraPosition)) {
                return true;
            }
        }

        if (xpOrb && AllInOnePvPOptimizerClient.isXpClumpsEnabled()) {
            if (acceptedXpPositions.size() >= MAX_VISIBLE_XP_ORBS) {
                return true;
            }

            for (Vec3d acceptedPosition : acceptedXpPositions) {
                if (entityPosition.squaredDistanceTo(acceptedPosition) < XP_CLUSTER_RADIUS_SQUARED) {
                    return true;
                }
            }
            acceptedXpPositions.add(entityPosition);
        }

        return false;
    }

    private static boolean isOccluded(Entity entity, Vec3d cameraPosition) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null) {
            return false;
        }

        Vec3d target = entity.getBoundingBox().getCenter();
        if (cameraPosition.squaredDistanceTo(target) < 0.25) {
            return false;
        }

        BlockHitResult hit = client.world.raycast(new RaycastContext(
                cameraPosition,
                target,
                RaycastContext.ShapeType.COLLIDER,
                RaycastContext.FluidHandling.NONE,
                entity));
        return hit.getType() != HitResult.Type.MISS;
    }
}
