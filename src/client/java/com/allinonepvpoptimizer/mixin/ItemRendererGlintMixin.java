package com.allinonepvpoptimizer.mixin;

import com.allinonepvpoptimizer.AllInOnePvPOptimizerClient;
import com.allinonepvpoptimizer.GlintScalingVertexConsumer;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumers;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.item.ItemRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemRenderer.class)
public abstract class ItemRendererGlintMixin {
    @Redirect(
            method = "getItemGlintConsumer",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/render/VertexConsumers;union(Lnet/minecraft/client/render/VertexConsumer;Lnet/minecraft/client/render/VertexConsumer;)Lnet/minecraft/client/render/VertexConsumer;"),
            require = 2)
    private static VertexConsumer allinonepvpoptimizer$scaleNormalGlint(VertexConsumer glint, VertexConsumer item) {
        return allinonepvpoptimizer$compose(glint, item);
    }

    @Redirect(
            method = "getSpecialItemGlintConsumer",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/render/VertexConsumers;union(Lnet/minecraft/client/render/VertexConsumer;Lnet/minecraft/client/render/VertexConsumer;)Lnet/minecraft/client/render/VertexConsumer;"),
            require = 1)
    private static VertexConsumer allinonepvpoptimizer$scaleSpecialGlint(VertexConsumer glint, VertexConsumer item) {
        return allinonepvpoptimizer$compose(glint, item);
    }

    @Inject(method = "getGlintRenderLayers", at = @At("RETURN"), cancellable = true, require = 1)
    private static void allinonepvpoptimizer$adjustLayerGlint(
            RenderLayer itemLayer,
            boolean solid,
            boolean glint,
            CallbackInfoReturnable<List<RenderLayer>> callback) {
        if (!glint) {
            return;
        }
        int percent = AllInOnePvPOptimizerClient.getEnchantmentGlintPercent();
        List<RenderLayer> layers = callback.getReturnValue();
        if (percent <= 0) {
            callback.setReturnValue(List.of(itemLayer));
        } else if (percent > 100 && layers != null && layers.size() > 1) {
            // Color channels saturate at 255, so intensity above 100% must use additional
            // additive glint draws instead of relying on larger vertex color values.
            int passCount = Math.min(3, Math.max(1, (percent + 99) / 100));
            if (passCount > 1) {
                List<RenderLayer> layered = new ArrayList<>(passCount + 1);
                layered.add(layers.get(0));
                RenderLayer glintLayer = layers.get(layers.size() - 1);
                for (int pass = 0; pass < passCount; pass++) {
                    layered.add(glintLayer);
                }
                callback.setReturnValue(layered);
            }
        }
    }

    private static VertexConsumer allinonepvpoptimizer$compose(VertexConsumer glint, VertexConsumer item) {
        int percent = AllInOnePvPOptimizerClient.getEnchantmentGlintPercent();
        if (percent <= 0) {
            return item;
        }
        if (glint == null || glint == item) {
            return item;
        }
        if (percent == 100) {
            // Preserve vanilla's original delegate ordering and behavior at the default setting.
            return allinonepvpoptimizer$safeUnion(glint, item);
        }

        VertexConsumer scaledGlint = new GlintScalingVertexConsumer(glint, percent / 100.0F);
        return allinonepvpoptimizer$safeUnion(item, scaledGlint);
    }

    private static VertexConsumer allinonepvpoptimizer$safeUnion(VertexConsumer first, VertexConsumer second) {
        if (first == null) {
            return second;
        }
        if (second == null || first == second) {
            return first;
        }
        return VertexConsumers.union(first, second);
    }
}
