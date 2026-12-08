package org.leodreamer.sftcore.mixin.sophisticatedbackpacks;

import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackShapeHelper", remap = false)
public abstract class BackpackShapeHelperMixin {

    @Redirect(
        method = "composeAndRotate",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/phys/shapes/Shapes;or(Lnet/minecraft/world/phys/shapes/VoxelShape;Lnet/minecraft/world/phys/shapes/VoxelShape;)Lnet/minecraft/world/phys/shapes/VoxelShape;"
        )
    )
    private static VoxelShape sftcore$deferOptimization(VoxelShape composed, VoxelShape sleepingBag) {
        // composeAndRotate already optimizes the final, rotated shape.
        return Shapes.joinUnoptimized(composed, sleepingBag, BooleanOp.OR);
    }
}
