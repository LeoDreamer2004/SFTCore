package org.leodreamer.sftcore.common.machine.trait;

import com.gregtechceu.gtceu.api.capability.compat.FeCompat;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.trait.ICapabilityTrait;
import com.gregtechceu.gtceu.api.machine.trait.MachineTrait;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableEnergyContainer;

import net.minecraft.MethodsReturnNonnullByDefault;

import net.neoforged.neoforge.energy.IEnergyStorage;

import java.util.function.BooleanSupplier;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class WirelessEnergyInterfaceFEAdapterTrait extends MachineTrait
    implements ICapabilityTrait, IEnergyStorage {

    private final NotifiableEnergyContainer container;

    private final BooleanSupplier enabled;

    public WirelessEnergyInterfaceFEAdapterTrait(NotifiableEnergyContainer container, BooleanSupplier enabled) {
        this.container = container;
        this.enabled = enabled;
        setCapabilityValidator(container::hasCapability);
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
        long eu = Math.min(FeCompat.toEu(maxReceive, ratio), container.getEnergyCanBeInserted());
        long accepted = simulate ? eu : container.addEnergy(eu);
        return FeCompat.toFeBounded(accepted, ratio, maxReceive);
    }

    @Override
    public int extractEnergy(int maxExtract, boolean simulate) {
        return 0;
    }

    @Override
    public int getEnergyStored() {
        return euToFeStoredInt(container.getEnergyStored());
    }

    @Override
    public int getMaxEnergyStored() {
        return euToFeStoredInt(container.getEnergyCapacity());
    }

    @Override
    public boolean canExtract() {
        return false;
    }

    @Override
    public boolean canReceive() {
        return enabled.getAsBoolean() && container.getEnergyCanBeInserted() > 0;
    }

    private static int euToFeStoredInt(long eu) {
        int ratio = FeCompat.ratio(false);
        if (ratio <= 0 || eu <= 0) {
            return 0;
        }
        return eu > Integer.MAX_VALUE / ratio ? Integer.MAX_VALUE : FeCompat.toFe(eu, ratio);
    }
}
