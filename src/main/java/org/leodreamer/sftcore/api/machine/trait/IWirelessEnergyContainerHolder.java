package org.leodreamer.sftcore.api.machine.trait;

import org.leodreamer.sftcore.api.machine.wireless.IBindable;
import org.leodreamer.sftcore.api.machine.wireless.WirelessNetworks;
import org.leodreamer.sftcore.api.machine.wireless.energy.WirelessEnergyContainer;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

import org.jetbrains.annotations.Nullable;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public interface IWirelessEnergyContainerHolder extends IBindable {

    @Nullable
    default WirelessEnergyContainer getWirelessEnergyContainer(@Nullable Level level) {
        var owner = getOwnerUUID();
        return owner != null && level instanceof ServerLevel serverLevel ?
            WirelessNetworks.get(serverLevel.getServer()).energy(owner) : null;
    }
}
