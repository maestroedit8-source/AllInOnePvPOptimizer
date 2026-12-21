package com.allinonepvpoptimizer.mixin;

import com.allinonepvpoptimizer.AllInOnePvPOptimizerClient;
import com.allinonepvpoptimizer.ConsumableOptimizer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayerEntity.class)
public abstract class ClientPlayerEntityMixin {
    @Unique private boolean allinonepvpoptimizer$wasUsingConsumable;
    @Unique private Hand allinonepvpoptimizer$consumableHand;
    @Unique private Item allinonepvpoptimizer$consumableItem;
    @Unique private int allinonepvpoptimizer$consumableCount;

    @Inject(method = "tick", at = @At("TAIL"), require = 1)
    private void allinonepvpoptimizer$trackConsumableCompletion(CallbackInfo callback) {
        ClientPlayerEntity player = (ClientPlayerEntity)(Object)this;
        if (!AllInOnePvPOptimizerClient.isConsumableOptimizerEnabled()) {
            allinonepvpoptimizer$wasUsingConsumable = false;
            return;
        }

        if (player.isUsingItem() && ConsumableOptimizer.isConsumable(player.getActiveItem())) {
            ItemStack activeStack = player.getActiveItem();
            allinonepvpoptimizer$wasUsingConsumable = true;
            allinonepvpoptimizer$consumableHand = player.getActiveHand();
            allinonepvpoptimizer$consumableItem = activeStack.getItem();
            allinonepvpoptimizer$consumableCount = activeStack.getCount();
            return;
        }

        if (!allinonepvpoptimizer$wasUsingConsumable) {
            return;
        }

        ItemStack currentStack = player.getStackInHand(allinonepvpoptimizer$consumableHand);
        boolean locallyConsumed = currentStack.isEmpty()
                || currentStack.getItem() != allinonepvpoptimizer$consumableItem
                || currentStack.getCount() < allinonepvpoptimizer$consumableCount;
        if (locallyConsumed) {
            ConsumableOptimizer.noteClientConsumptionFinished(MinecraftClient.getInstance());
        }
        allinonepvpoptimizer$wasUsingConsumable = false;
    }
}
