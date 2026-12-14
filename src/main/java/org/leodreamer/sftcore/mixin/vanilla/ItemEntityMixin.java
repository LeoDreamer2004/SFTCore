package org.leodreamer.sftcore.mixin.vanilla;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(ItemEntity.class)
public abstract class ItemEntityMixin {

    @ModifyConstant(method = "mergeWithNeighbours", constant = @Constant(doubleValue = 0.5D), expect = 2)
    private double sftcore$horizontalMergeRadius(double radius) {
        return 1.25D;
    }

    @WrapOperation(
        method = "tick", at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;noCollision(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/AABB;)Z"
        )
    )
    private boolean sftcore$checkBeforeMove(Level level, Entity item, AABB bounds, Operation<Boolean> original) {
        // Match the four-tick movement interval used by vanilla for resting items.
        if (
            item.onGround() && item.getDeltaMovement().horizontalDistanceSqr() <= 1.0E-5F &&
                (item.tickCount + item.getId()) % 4 != 0 && !item.noPhysics && !item.isInFluidType()
        ) {
            return true;
        }
        return original.call(level, item, bounds);
    }

    @WrapOperation(
        method = "tick", at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/item/ItemEntity;updateInWaterStateAndDoFluidPushing()Z"
        )
    )
    private boolean sftcore$skipDuplicateFluidCheck(ItemEntity item, Operation<Boolean> original) {
        // Entity.baseTick already checked this position before movement.
        if (
            item.onGround() && !item.isInFluidType() && item.xo == item.getX() && item.yo == item.getY() &&
                item.zo == item.getZ()
        ) {
            return false;
        }
        return original.call(item);
    }
}
