package org.leodreamer.sftcore.mixin.vanilla;

import org.leodreamer.sftcore.common.data.SFTDimensions;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(Entity.class)
public abstract class EntityMixin {

    @Shadow
    private Level level;

    @ModifyReturnValue(method = "getGravity", at = @At("RETURN"))
    private double sftcore$scaleGravity(double gravity) {
        return gravity * SFTDimensions.gravityScale(level);
    }

    // Scale the impact once, leaving the actual fall distance intact for movement and statistics.
    @ModifyArg(
        method = "checkFallDamage", at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/Block;fallOn(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/Entity;F)V"
        ), index = 4
    )
    private float sftcore$scaleImpact(float distance) {
        return (float) (distance * SFTDimensions.gravityScale(level));
    }
}
