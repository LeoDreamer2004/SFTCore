package org.leodreamer.sftcore.api.wireless.cwu;

import org.leodreamer.sftcore.api.misc.time.TimeStat;
import org.leodreamer.sftcore.api.wireless.cwu.feature.ITransferData;
import org.leodreamer.sftcore.api.wireless.cwu.record.BasicTransferData;
import org.leodreamer.sftcore.common.saveddata.WirelessCWUSavedData;
import org.leodreamer.sftcore.util.TeamUtils;

import com.gregtechceu.gtceu.api.capability.IOpticalComputationProvider;
import com.gregtechceu.gtceu.api.machine.MetaMachine;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.server.MinecraftServer;

import org.jetbrains.annotations.Nullable;

import java.math.BigInteger;
import java.util.Collection;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class WirelessCWUContainer implements IOpticalComputationProvider {

    public static boolean observed;
    public static final WeakHashMap<MetaMachine, ITransferData> TRANSFER_DATA = new WeakHashMap<>();
    public static MinecraftServer server;

    private final UUID uuid;
    private final TimeStat cwuStat;
    private final Map<IOpticalComputationProvider, MetaMachine> transmitters = new IdentityHashMap<>();

    public WirelessCWUContainer(UUID uuid) {
        this.uuid = uuid;
        this.cwuStat = new TimeStat(currentTick());
    }

    public static WirelessCWUContainer getOrCreateContainer(UUID uuid) {
        var team = TeamUtils.getTeamUUID(uuid);
        var data = WirelessCWUSavedData.INSTANCE;
        var container = data.containerMap.get(team);
        if (container == null) {
            container = new WirelessCWUContainer(team);
            data.containerMap.put(team, container);
            data.setDirty();
        }
        return container;
    }

    public UUID getUUID() {
        return uuid;
    }

    public TimeStat getCWUStat() {
        return cwuStat;
    }

    /** Available computation is queried live, never stored across ticks or saves. */
    public BigInteger getStorage() {
        return BigInteger.valueOf(requestCWUt(Integer.MAX_VALUE, true));
    }

    public void registerTransmitter(IOpticalComputationProvider provider, @Nullable MetaMachine machine) {
        if (provider != this) {
            transmitters.put(provider, machine);
        }
    }

    public void unregisterTransmitter(IOpticalComputationProvider provider) {
        transmitters.remove(provider);
    }

    public void clearTransmitters() {
        transmitters.clear();
    }

    @Override
    public int requestCWUt(int cwut, boolean simulate, Collection<IOpticalComputationProvider> seen) {
        return requestCWUt(cwut, simulate, seen, null);
    }

    public int requestCWUt(
        int cwut, boolean simulate, Collection<IOpticalComputationProvider> seen, @Nullable MetaMachine consumer
    ) {
        if (cwut <= 0) {
            return 0;
        }
        seen.add(this);
        int remaining = cwut;
        for (var entry : transmitters.entrySet()) {
            var provider = entry.getKey();
            if (seen.contains(provider)) {
                continue;
            }
            int supplied = Math.clamp(provider.requestCWUt(remaining, simulate, seen), 0, remaining);
            if (!simulate && supplied > 0) {
                recordTransfer(supplied, entry.getValue());
            }
            remaining -= supplied;
            if (remaining == 0) {
                break;
            }
        }
        int supplied = cwut - remaining;
        if (!simulate && supplied > 0) {
            recordTransfer(-supplied, consumer);
        }
        return supplied;
    }

    @Override
    public int getMaxCWUt(Collection<IOpticalComputationProvider> seen) {
        seen.add(this);
        int total = 0;
        for (var provider : transmitters.keySet()) {
            if (!seen.contains(provider)) {
                total += Math.clamp(provider.getMaxCWUt(seen), 0, Integer.MAX_VALUE - total);
            }
        }
        return total;
    }

    @Override
    public boolean canBridge(Collection<IOpticalComputationProvider> seen) {
        seen.add(this);
        for (var provider : transmitters.keySet()) {
            if (!seen.contains(provider) && !provider.canBridge(seen)) {
                return false;
            }
        }
        return true;
    }

    private void recordTransfer(int amount, @Nullable MetaMachine machine) {
        cwuStat.update(BigInteger.valueOf(amount), currentTick());
        if (observed && machine != null) {
            var previous = TRANSFER_DATA.get(machine);
            long total = amount;
            if (previous != null && uuid.equals(previous.ownerId())) {
                total += previous.throughput();
            }
            TRANSFER_DATA.put(
                machine,
                new BasicTransferData(uuid, (int) Math.clamp(total, -Integer.MAX_VALUE, Integer.MAX_VALUE), machine)
            );
        }
    }

    private static int currentTick() {
        return server == null ? 0 : server.getTickCount();
    }
}
