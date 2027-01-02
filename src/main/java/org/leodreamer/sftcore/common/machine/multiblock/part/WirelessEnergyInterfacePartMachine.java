package org.leodreamer.sftcore.common.machine.multiblock.part;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.capability.compat.FeCompat;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.trait.ICapabilityTrait;
import com.gregtechceu.gtceu.api.machine.trait.MachineTrait;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableEnergyContainer;

import net.neoforged.neoforge.energy.IEnergyStorage;

public final class WirelessEnergyInterfacePartMachine extends WirelessEnergyHatchPartMachine {

    public WirelessEnergyInterfacePartMachine(BlockEntityCreationInfo holder) {
        super(
            holder, GTValues.MAX, IO.IN,
            NotifiableEnergyContainer.receiverContainer(Long.MAX_VALUE, GTValues.VEX[GTValues.MAX], 67_108_864)
        );
        energyContainer.setSideInputCondition(side -> side == getFrontFacing() && isWorkingEnabled());
        energyContainer.setCapabilityValidator(side -> side == null || side == getFrontFacing());
        attachTrait(new FeInput());
    }

    @Override
    protected void updateEnergy() {
        upload(Long.MAX_VALUE);
    }

    private final class FeInput extends MachineTrait
        implements ICapabilityTrait, IEnergyStorage {

        private FeInput() {
            setCapabilityValidator(energyContainer::hasCapability);
        }

        @Override
        public IO getCapabilityIO() {
            return IO.IN;
        }

        @Override
        public int receiveEnergy(int maxReceive, boolean simulate) {
            int ratio = FeCompat.ratio(true);
            if (maxReceive <= 0 || ratio <= 0 || !canReceive()) {
                return 0;
            }
            long eu = Math.min(FeCompat.toEu(maxReceive, ratio), energyContainer.getEnergyCanBeInserted());
            long accepted = simulate ? eu : energyContainer.addEnergy(eu);
            return FeCompat.toFeBounded(accepted, ratio, maxReceive);
        }

        @Override
        public int extractEnergy(int maxExtract, boolean simulate) {
            return 0;
        }

        @Override
        public int getEnergyStored() {
            return euToFeStoredInt(energyContainer.getEnergyStored());
        }

        @Override
        public int getMaxEnergyStored() {
            return euToFeStoredInt(energyContainer.getEnergyCapacity());
        }

        @Override
        public boolean canExtract() {
            return false;
        }

        @Override
        public boolean canReceive() {
            return isWorkingEnabled() && energyContainer.getEnergyCanBeInserted() > 0;
        }

        private static int euToFeStoredInt(long eu) {
            int ratio = FeCompat.ratio(false);
            if (ratio <= 0 || eu <= 0) {
                return 0;
            }
            return eu > Integer.MAX_VALUE / ratio ? Integer.MAX_VALUE : FeCompat.toFe(eu, ratio);
        }
    }
}
