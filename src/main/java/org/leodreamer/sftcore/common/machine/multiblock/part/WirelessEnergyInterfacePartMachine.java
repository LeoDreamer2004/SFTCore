package org.leodreamer.sftcore.common.machine.multiblock.part;

import org.leodreamer.sftcore.common.machine.trait.WirelessEnergyInterfaceFEAdapterTrait;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableEnergyContainer;

import net.minecraft.MethodsReturnNonnullByDefault;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class WirelessEnergyInterfacePartMachine extends WirelessEnergyHatchPartMachine {

    public WirelessEnergyInterfacePartMachine(BlockEntityCreationInfo holder) {
        super(
            holder, GTValues.MAX, IO.IN,
            NotifiableEnergyContainer.receiverContainer(Long.MAX_VALUE, GTValues.VEX[GTValues.MAX], 67_108_864)
        );
        energyContainer.setSideInputCondition(side -> side == getFrontFacing() && isWorkingEnabled());
        energyContainer.setCapabilityValidator(side -> side == null || side == getFrontFacing());
        attachTrait(new WirelessEnergyInterfaceFEAdapterTrait(energyContainer, this::isWorkingEnabled));
    }

    @Override
    protected void updateEnergy() {
        upload(Long.MAX_VALUE);
    }
}
