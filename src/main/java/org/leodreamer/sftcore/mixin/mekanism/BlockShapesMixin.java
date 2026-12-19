package org.leodreamer.sftcore.mixin.mekanism;

import org.leodreamer.sftcore.integration.mek.SimplifiedBlockShapes;

import net.minecraft.world.phys.shapes.VoxelShape;

import mekanism.common.content.blocktype.BlockShapes;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Slice;

@Mixin(value = BlockShapes.class, remap = false)
public abstract class BlockShapesMixin {

    @Unique
    private static final String SFTCORE_SHAPES = "Lmekanism/common/content/blocktype/BlockShapes;";
    @Unique
    private static final String SFTCORE_ARRAY = ":[Lnet/minecraft/world/phys/shapes/VoxelShape;";
    @Unique
    private static final String SFTCORE_COMBINE = "Lmekanism/common/util/VoxelShapeUtils;combine(" +
        "[Lnet/minecraft/world/phys/shapes/VoxelShape;)Lnet/minecraft/world/phys/shapes/VoxelShape;";

    // Each union sits between the previous shape array read and its own. Keep Mekanism's rotations.
    @ModifyArg(
        method = "<clinit>",
        slice = @Slice(
            from = @At(
                value = "FIELD",
                target = SFTCORE_SHAPES + "ELECTROLYTIC_SEPARATOR" + SFTCORE_ARRAY,
                opcode = Opcodes.GETSTATIC
            ),
            to = @At(
                value = "FIELD",
                target = SFTCORE_SHAPES + "DIGITAL_MINER" + SFTCORE_ARRAY,
                opcode = Opcodes.GETSTATIC
            )
        ),
        at = @At(value = "INVOKE", target = SFTCORE_COMBINE),
        index = 0,
        allow = 1
    )
    private static VoxelShape[] sftcore$simplifyDigitalMiner(VoxelShape[] parts) {
        return SimplifiedBlockShapes.digitalMiner(parts);
    }

    @ModifyArg(
        method = "<clinit>",
        slice = @Slice(
            from = @At(
                value = "FIELD",
                target = SFTCORE_SHAPES + "RESISTIVE_HEATER" + SFTCORE_ARRAY,
                opcode = Opcodes.GETSTATIC
            ),
            to = @At(
                value = "FIELD",
                target = SFTCORE_SHAPES + "SEISMIC_VIBRATOR" + SFTCORE_ARRAY,
                opcode = Opcodes.GETSTATIC
            )
        ),
        at = @At(value = "INVOKE", target = SFTCORE_COMBINE),
        index = 0,
        allow = 1
    )
    private static VoxelShape[] sftcore$simplifySeismicVibrator(VoxelShape[] parts) {
        return SimplifiedBlockShapes.seismicVibrator(parts);
    }

    @ModifyArg(
        method = "<clinit>",
        slice = @Slice(
            from = @At(
                value = "FIELD",
                target = SFTCORE_SHAPES + "QUANTUM_ENTANGLOPORTER" + SFTCORE_ARRAY,
                opcode = Opcodes.GETSTATIC
            ),
            to = @At(
                value = "FIELD",
                target = SFTCORE_SHAPES + "LOGISTICAL_SORTER" + SFTCORE_ARRAY,
                opcode = Opcodes.GETSTATIC
            )
        ),
        at = @At(value = "INVOKE", target = SFTCORE_COMBINE),
        index = 0,
        allow = 1
    )
    private static VoxelShape[] sftcore$simplifyLogisticalSorter(VoxelShape[] parts) {
        return SimplifiedBlockShapes.logisticalSorter(parts);
    }
}
