package org.leodreamer.sftcore.api.machine.wireless.cwu;

import org.leodreamer.sftcore.api.machine.wireless.WirelessStats;

import com.gregtechceu.gtceu.api.capability.IOpticalComputationProvider;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableComputationContainer;

import net.minecraft.MethodsReturnNonnullByDefault;

import lombok.Getter;
import org.jetbrains.annotations.Nullable;

import java.math.BigInteger;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class WirelessCWUContainer implements IOpticalComputationProvider {

    @Getter
    private final WirelessStats stats = new WirelessStats();
    private final Set<NotifiableComputationContainer> transmitters = new LinkedHashSet<>();

    /** Available computation is queried live, never stored across ticks or saves. */
    public int getAvailableCWUt() {
        return requestCWUt(Integer.MAX_VALUE, true);
    }

    public void registerTransmitter(NotifiableComputationContainer transmitter) {
        transmitters.add(transmitter);
    }

    public void unregisterTransmitter(NotifiableComputationContainer transmitter) {
        transmitters.remove(transmitter);
    }

    public void moveTransmitters(UUID owner, WirelessCWUContainer target) {
        transmitters.removeIf(transmitter -> {
            if (!owner.equals(transmitter.getMachine().getOwnerUUID())) {
                return false;
            }
            target.registerTransmitter(transmitter);
            return true;
        });
    }

    @Override
    public int requestCWUt(
        int cwut, boolean simulate, Set<IOpticalComputationProvider> seen,
        Map<IOpticalComputationProvider, Object> simulationState
    ) {
        return requestCWUt(cwut, simulate, seen, simulationState, null);
    }

    public int requestCWUt(
        int cwut, boolean simulate, Set<IOpticalComputationProvider> seen,
        Map<IOpticalComputationProvider, Object> simulationState, @Nullable MetaMachine consumer
    ) {
        if (cwut <= 0) {
            return 0;
        }
        seen.add(this);
        int remaining = cwut;
        for (var provider : transmitters) {
            if (seen.contains(provider)) {
                continue;
            }
            int supplied = Math.clamp(provider.requestCWUt(remaining, simulate, seen, simulationState), 0, remaining);
            if (!simulate && supplied > 0) {
                stats.record(BigInteger.valueOf(supplied), provider.getMachine());
            }
            remaining -= supplied;
            if (remaining == 0) {
                break;
            }
        }
        int supplied = cwut - remaining;
        if (!simulate && supplied > 0) {
            stats.record(BigInteger.valueOf(-supplied), consumer);
        }
        return supplied;
    }

    @Override
    public int getMaxCWUt(
        Set<IOpticalComputationProvider> seen, Map<IOpticalComputationProvider, Object> simulationState
    ) {
        seen.add(this);
        int total = 0;
        for (var provider : transmitters) {
            if (!seen.contains(provider)) {
                total += Math.clamp(provider.getMaxCWUt(seen, simulationState), 0, Integer.MAX_VALUE - total);
            }
        }
        return total;
    }

    @Override
    public boolean canBridge(
        Set<IOpticalComputationProvider> seen, Map<IOpticalComputationProvider, Object> simulationState
    ) {
        seen.add(this);
        for (var provider : transmitters) {
            if (!seen.contains(provider) && !provider.canBridge(seen, simulationState)) {
                return false;
            }
        }
        return true;
    }
}
