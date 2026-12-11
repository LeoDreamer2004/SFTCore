package org.leodreamer.sftcore.api.machine.trait.feature;

import org.leodreamer.sftcore.api.wireless.energy.IEnergyBindable;
import org.leodreamer.sftcore.api.wireless.energy.WirelessEnergyContainer;

import net.minecraft.MethodsReturnNonnullByDefault;

import org.jetbrains.annotations.Nullable;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public interface IWirelessEnergyContainerHolder extends IEnergyBindable {

    void setWirelessEnergyContainerCache(WirelessEnergyContainer container);

    WirelessEnergyContainer getWirelessEnergyContainerCache();

    @Nullable
    default WirelessEnergyContainer getWirelessEnergyContainer() {
        if (getUUID() != null && getWirelessEnergyContainerCache() == null) {
            var container = WirelessEnergyContainer.getOrCreateContainer(getUUID());
            setWirelessEnergyContainerCache(container);
        }
        return getWirelessEnergyContainerCache();
    }
}
