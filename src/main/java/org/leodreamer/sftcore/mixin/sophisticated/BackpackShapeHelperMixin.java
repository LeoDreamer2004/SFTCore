package org.leodreamer.sftcore.mixin.sophisticated;

import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackShapeHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(value = BackpackShapeHelper.class, remap = false)
public abstract class BackpackShapeHelperMixin {

    @Redirect(
        method = "composeAndRotate",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/phys/shapes/Shapes;or(Lnet/minecraft/world/phys/shapes/VoxelShape;Lnet/minecraft/world/phys/shapes/VoxelShape;)Lnet/minecraft/world/phys/shapes/VoxelShape;"
        )
    )
    private static VoxelShape sftcore$deferOptimization(VoxelShape shape1, VoxelShape shape2) {
        // composeAndRotate already optimizes the final, rotated shape.
        return Shapes.joinUnoptimized(shape1, shape2, BooleanOp.OR);
    }
}
