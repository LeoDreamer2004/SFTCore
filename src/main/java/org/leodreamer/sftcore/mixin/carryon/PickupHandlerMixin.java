package org.leodreamer.sftcore.mixin.carryon;

import org.leodreamer.sftcore.common.block.VoidPortalBlockEntity;

import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.world.level.block.entity.BlockEntity;

import com.llamalad7.mixinextras.sugar.Local;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import tschipp.carryon.common.carry.PickupHandler;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(PickupHandler.class)
public abstract class PickupHandlerMixin {

    @Inject(
        method = "tryPickUpBlock",
        at = @At(
            value = "INVOKE_ASSIGN",
            target = "Lnet/minecraft/world/level/Level;getBlockEntity(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/entity/BlockEntity;"
        ),
        cancellable = true,
        remap = false
    )
    private static void sftcore$preventPickup(
        CallbackInfoReturnable<Boolean> cir, @Local @Nullable BlockEntity blockEntity
    ) {
        // Decline pickup so the block can handle the original sneak-right-click.
        if (blockEntity instanceof VoidPortalBlockEntity || blockEntity instanceof MultiblockControllerMachine) {
            cir.setReturnValue(false);
        }
    }
}
