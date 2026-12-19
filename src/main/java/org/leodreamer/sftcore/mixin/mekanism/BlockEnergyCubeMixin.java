package org.leodreamer.sftcore.mixin.mekanism;

import org.leodreamer.sftcore.common.config.SFTStartupConfig;

import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import mekanism.common.block.BlockEnergyCube;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Arrays;

@Mixin(value = BlockEnergyCube.class, remap = false)
public abstract class BlockEnergyCubeMixin {

    @Shadow
    @Final
    private static VoxelShape[] bounds;

    // The rest of the initializer builds 64 side configurations for each of three orientations.
    @Inject(
        method = "<clinit>",
        at = @At(
            value = "FIELD",
            target = "Lmekanism/common/block/BlockEnergyCube;bounds:[Lnet/minecraft/world/phys/shapes/VoxelShape;",
            opcode = Opcodes.PUTSTATIC,
            shift = At.Shift.AFTER
        ),
        cancellable = true
    )
    private static void sftcore$simplifyShapes(CallbackInfo ci) {
        if (SFTStartupConfig.SIMPLIFY_COLLISION_SHAPES.getAsBoolean()) {
            Arrays.fill(bounds, Shapes.block());
            ci.cancel();
        }
    }
}
