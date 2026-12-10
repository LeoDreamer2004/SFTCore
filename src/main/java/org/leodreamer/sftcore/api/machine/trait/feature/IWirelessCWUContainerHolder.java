package org.leodreamer.sftcore.api.machine.trait.feature;

import org.leodreamer.sftcore.api.wireless.cwu.ICWUBindable;
import org.leodreamer.sftcore.api.wireless.cwu.WirelessCWUContainer;

import javax.annotation.Nullable;

public interface IWirelessCWUContainerHolder extends ICWUBindable {

    void setWirelessCWUContainerCache(WirelessCWUContainer container);

    WirelessCWUContainer getWirelessCWUContainerCache();

    @Nullable
    default WirelessCWUContainer getWirelessCWUContainer() {
        if (getUUID() != null && getWirelessCWUContainerCache() == null) {
            var container = WirelessCWUContainer.getOrCreateContainer(getUUID());
            setWirelessCWUContainerCache(container);
        }
        return getWirelessCWUContainerCache();
    }
}
