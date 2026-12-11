package org.leodreamer.sftcore.api.wireless.energy;

import org.leodreamer.sftcore.api.misc.time.TimeStat;
import org.leodreamer.sftcore.api.wireless.energy.feature.ITransferData;
import org.leodreamer.sftcore.api.wireless.energy.record.BasicTransferData;
import org.leodreamer.sftcore.api.wireless.energy.record.LossEnergy;
import org.leodreamer.sftcore.common.config.WirelessConfig;
import org.leodreamer.sftcore.common.saveddata.WirelessEnergySavedData;
import org.leodreamer.sftcore.util.BigNumberUtils;
import org.leodreamer.sftcore.util.TeamUtils;

import com.gregtechceu.gtceu.api.machine.MetaMachine;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.MinecraftServer;

import lombok.Getter;
import org.jetbrains.annotations.Nullable;

import java.math.BigInteger;
import java.util.UUID;
import java.util.WeakHashMap;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Getter
public class WirelessEnergyContainer {

    public static boolean observed;

    public static final WeakHashMap<MetaMachine, ITransferData> TRANSFER_DATA = new WeakHashMap<>();

    public static MinecraftServer server;

    public static WirelessEnergyContainer getOrCreateContainer(UUID uuid) {
        return WirelessEnergySavedData.INSTANCE.containerMap
            .computeIfAbsent(TeamUtils.getTeamUUID(uuid), WirelessEnergyContainer::new);
    }

    private BigInteger storage;

    private BigInteger rate;

    private GlobalPos bindPos;

    private final UUID UUID;

    private final TimeStat EnergyStat;

    public WirelessEnergyContainer(UUID uuid, BigInteger storage, BigInteger rate, GlobalPos bindPos) {
        this.storage = storage;
        this.rate = rate;
        this.bindPos = bindPos;
        this.UUID = uuid;
        this.EnergyStat = new TimeStat();
    }

    private WirelessEnergyContainer(UUID uuid) {
        this.UUID = uuid;
        this.storage = BigInteger.ZERO;
        this.rate = BigInteger.ZERO;
        int currentTick = server.getTickCount();
        this.EnergyStat = new TimeStat(currentTick);
    }

    public long addTierEnergy(long energy, @Nullable MetaMachine machine) {
        return this.addEnergy(energy, machine);
    }

    public long removeTierEnergy(long energy, @Nullable MetaMachine machine) {
        return this.removeEnergy(energy, machine);
    }

    public long addEnergy(long energy, @Nullable MetaMachine machine) {
        long change = energy;
        if (WirelessConfig.INSTANCE.isWirelessRateEnable) {
            change = Math.min(BigNumberUtils.getLongValue(this.rate), energy);
        }
        var loss = remainingEnergy(change, machine).getAfterEnergy();
        if (loss.getCabinEnergy() <= 0) {
            return 0;
        }
        change = loss.getWirelessEnergy();
        this.storage = this.storage.add(BigInteger.valueOf(change));
        WirelessEnergySavedData.INSTANCE.setDirty(true);
        if (machine != null) {
            this.EnergyStat.update(BigInteger.valueOf(change), server.getTickCount());
        }
        if (observed && machine != null) {
            TRANSFER_DATA.put(machine, new BasicTransferData(this.UUID, BigInteger.valueOf(change), machine));
        }
        return loss.getCabinEnergy();
    }

    public long removeEnergy(long energy, @Nullable MetaMachine machine) {
        long storageLong = BigNumberUtils.getLongValue(this.storage);
        long change = Math.min(storageLong, energy);
        if (WirelessConfig.INSTANCE.isWirelessRateEnable) {
            change = Math.min(storageLong, Math.min(BigNumberUtils.getLongValue(this.rate), energy));
        }
        var loss = remainingEnergy(change, machine);
        if (loss.getCabinEnergy() <= 0) {
            return 0;
        }
        change = loss.getWirelessEnergy();
        this.storage = this.storage.subtract(BigInteger.valueOf(change));
        WirelessEnergySavedData.INSTANCE.setDirty(true);
        if (machine != null) {
            this.EnergyStat.update(BigInteger.valueOf(-change), server.getTickCount());
        }
        if (observed && machine != null) {
            TRANSFER_DATA.put(machine, new BasicTransferData(this.UUID, BigInteger.valueOf(-change), machine));
        }
        return loss.getCabinEnergy();
    }

    public BigInteger addEnergy(BigInteger energy, @Nullable MetaMachine machine) {
        var change = energy;
        if (change.compareTo(BigInteger.ZERO) <= 0) {
            return BigInteger.ZERO;
        }
        this.storage = this.storage.add(change);
        WirelessEnergySavedData.INSTANCE.setDirty(true);
        if (machine != null) {
            this.EnergyStat.update(change, server.getTickCount());
        }
        if (observed && machine != null) {
            TRANSFER_DATA.put(machine, new BasicTransferData(UUID, change, machine));
        }
        return change;
    }

    public BigInteger removeEnergy(BigInteger energy, @Nullable MetaMachine machine) {
        var change = this.storage.min(energy);
        if (change.compareTo(BigInteger.ZERO) <= 0) {
            return BigInteger.ZERO;
        }
        this.storage = this.storage.subtract(change);
        WirelessEnergySavedData.INSTANCE.setDirty(true);
        if (machine != null) {
            this.EnergyStat.update(change.negate(), server.getTickCount());
        }
        if (observed && machine != null) {
            TRANSFER_DATA.put(machine, new BasicTransferData(this.UUID, change.negate(), machine));
        }
        return change;
    }

    public void setStorage(BigInteger energy) {
        this.storage = energy;
        WirelessEnergySavedData.INSTANCE.setDirty(true);
    }

    public void setRate(BigInteger rate) {
        this.rate = rate;
        WirelessEnergySavedData.INSTANCE.setDirty(true);
    }

    public void setBindPos(GlobalPos bindPos) {
        this.bindPos = bindPos;
        WirelessEnergySavedData.INSTANCE.setDirty(true);
    }

    private LossEnergy remainingEnergy(long energy, @Nullable MetaMachine machine) {
        if (!(machine instanceof IWirelessLoss lossMachine)) {
            return new LossEnergy(energy, energy);
        }
        long loss = lossMachine.LossNumber();
        long afterLoss = switch (lossMachine.LossType()) {
            case FIXED -> Math.max(energy - loss, 0);
            case PERCENTAGE -> {
                long numerator = energy * (100 - loss);
                yield Math.max((numerator >= 0 ? numerator + 50 : numerator - 50) / 100, 0);
            }
            case NONE -> energy;
        };
        return new LossEnergy(afterLoss, energy);
    }
}
