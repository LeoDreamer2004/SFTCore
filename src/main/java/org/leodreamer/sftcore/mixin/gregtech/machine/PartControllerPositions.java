package org.leodreamer.sftcore.mixin.gregtech.machine;

import com.gregtechceu.gtceu.api.machine.multiblock.part.MultiblockPartMachine;

import net.minecraft.core.BlockPos;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Set;

@Mixin(value = MultiblockPartMachine.class, remap = false)
public interface PartControllerPositions {

    @Accessor("controllerPositions")
    Set<BlockPos> sftcore$controllerPositions();
}
