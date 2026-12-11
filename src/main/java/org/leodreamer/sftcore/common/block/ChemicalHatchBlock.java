package org.leodreamer.sftcore.common.block;

import org.leodreamer.sftcore.common.machine.multiblock.part.ChemicalHatchPartMachine;

import com.gregtechceu.gtceu.api.block.MetaMachineBlock;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;

import net.minecraft.MethodsReturnNonnullByDefault;

import mekanism.common.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class ChemicalHatchBlock extends MetaMachineBlock {

    public ChemicalHatchBlock(Properties properties, MachineDefinition definition) {
        super(properties, definition);
    }

    @Override
    public void attachCapabilities(RegisterCapabilitiesEvent event) {
        super.attachCapabilities(event);
        event.registerBlock(
            Capabilities.CHEMICAL.block(),
            (level, pos, state, blockEntity, side) -> blockEntity instanceof ChemicalHatchPartMachine hatch &&
                (side == null || side == hatch.getFrontFacing()) ? hatch.tank : null,
            this
        );
    }
}
