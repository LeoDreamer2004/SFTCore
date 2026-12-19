package org.leodreamer.sftcore.mixin.sophisticated;

import org.leodreamer.sftcore.common.config.SFTStartupConfig;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackShapeHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.stream.Stream;

@Pseudo
@Mixin(value = BackpackShapeHelper.class, remap = false)
public abstract class BackpackShapeHelperMixin {

    // Only simplify assembly: the sleeping bag still needs its own precise hit boxes.
    @WrapOperation(
        method = "composeAndRotate",
        at = @At(
            value = "INVOKE",
            target = "Lnet/p3pp3rf1y/sophisticatedbackpacks/backpack/BackpackShapeHelper;or(Ljava/util/stream/Stream;)Lnet/minecraft/world/phys/shapes/VoxelShape;"
        )
    )
    private static VoxelShape sftcore$combineParts(Stream<VoxelShape> shapes, Operation<VoxelShape> original) {
        return SFTStartupConfig.SIMPLIFY_COLLISION_SHAPES.getAsBoolean() ?
            sftcore$bounds(shapes) : original.call(shapes);
    }

    @WrapOperation(
        method = "composeAndRotate",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/phys/shapes/Shapes;or(Lnet/minecraft/world/phys/shapes/VoxelShape;Lnet/minecraft/world/phys/shapes/VoxelShape;)Lnet/minecraft/world/phys/shapes/VoxelShape;"
        )
    )
    private static VoxelShape sftcore$addSleepingBag(
        VoxelShape shape1, VoxelShape shape2, Operation<VoxelShape> original
    ) {
        return SFTStartupConfig.SIMPLIFY_COLLISION_SHAPES.getAsBoolean() ?
            sftcore$bounds(Stream.of(shape1, shape2)) : original.call(shape1, shape2);
    }

    @Unique
    private static VoxelShape sftcore$bounds(Stream<VoxelShape> parts) {
        return parts.filter(part -> !part.isEmpty())
            .map(VoxelShape::bounds)
            .reduce(AABB::minmax)
            .map(Shapes::create)
            .orElseGet(Shapes::empty);
    }
}
