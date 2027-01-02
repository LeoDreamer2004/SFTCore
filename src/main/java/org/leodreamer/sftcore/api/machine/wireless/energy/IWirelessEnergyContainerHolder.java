package org.leodreamer.sftcore.api.machine.wireless.energy;

import org.leodreamer.sftcore.api.machine.wireless.IBindable;
import org.leodreamer.sftcore.api.machine.wireless.WirelessNetworks;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

import org.jetbrains.annotations.Nullable;

public interface IWirelessEnergyContainerHolder extends IBindable {

    @Nullable
    default WirelessEnergyContainer getWirelessEnergyContainer(@Nullable Level level) {
        var owner = getOwnerUUID();
        return owner != null && level instanceof ServerLevel serverLevel ?
            WirelessNetworks.get(serverLevel.getServer()).energyAt(serverLevel, owner) : null;
    }
}
