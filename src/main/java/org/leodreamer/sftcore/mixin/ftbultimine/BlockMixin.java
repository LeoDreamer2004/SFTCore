package org.leodreamer.sftcore.mixin.ftbultimine;

import org.leodreamer.sftcore.integration.ftbultimine.DeferredDrops;
import org.leodreamer.sftcore.integration.ftbultimine.MiningBatch;

import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.function.Supplier;

@Mixin(Block.class)
public abstract class BlockMixin {

    @Shadow(remap = false)
    @Nullable
    private static List<ItemEntity> capturedDrops;

    @Inject(
        method = "popResource(Lnet/minecraft/world/level/Level;Ljava/util/function/Supplier;Lnet/minecraft/world/item/ItemStack;)V",
        at = @At(value = "INVOKE", target = "Ljava/util/function/Supplier;get()Ljava/lang/Object;"), cancellable = true
    )
    private static void sftcore$deferDrop(
        Level level, Supplier<ItemEntity> supplier, ItemStack stack, CallbackInfo ci
    ) {
        if (
            MiningBatch.current() != null && capturedDrops != null && capturedDrops.isEmpty() &&
                stack.isStackable() && !stack.getItem().hasCustomEntity(stack)
        ) {
            capturedDrops = new DeferredDrops(capturedDrops, stack, supplier);
            ci.cancel();
        }
    }

    @Inject(method = "spawnDestroyParticles", at = @At("HEAD"), cancellable = true)
    private void sftcore$limitBreakEffects(CallbackInfo ci) {
        var batch = MiningBatch.current();
        if (batch != null && !batch.showEffect()) {
            ci.cancel();
        }
    }
}
