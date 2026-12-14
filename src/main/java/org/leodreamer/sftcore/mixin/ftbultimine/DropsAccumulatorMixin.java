package org.leodreamer.sftcore.mixin.ftbultimine;

import org.leodreamer.sftcore.integration.ftbultimine.MiningBatch;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.ftb.mods.ftbultimine.api.util.ItemCollector;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "dev.ftb.mods.ftbultimine.FTBUltimine$DropsAccumulator", remap = false)
public abstract class DropsAccumulatorMixin {

    @Inject(method = "start", at = @At("RETURN"))
    private void sftcore$begin(CallbackInfo ci) {
        MiningBatch.begin();
    }

    @WrapOperation(
        method = "handleEntity", at = @At(
            value = "INVOKE",
            target = "Ldev/ftb/mods/ftbultimine/api/util/ItemCollector;add(Lnet/minecraft/world/item/ItemStack;)V"
        )
    )
    private void sftcore$collect(ItemCollector collector, ItemStack stack, Operation<Void> original) {
        var batch = MiningBatch.current();
        if (batch != null && stack.isStackable()) {
            batch.collect(stack);
        } else {
            original.call(collector, stack);
        }
    }

    @WrapMethod(method = "finish")
    private void sftcore$finish(ServerLevel level, BlockPos origPos, Operation<Void> original) {
        var batch = MiningBatch.end();
        original.call(level, origPos);
        if (batch != null) {
            batch.drop(level, origPos);
        }
    }
}
