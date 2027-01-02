package org.leodreamer.sftcore.api.machine.wireless.energy;

import org.leodreamer.sftcore.api.machine.wireless.WirelessStats;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.capability.GTCapabilityHelper;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.common.machine.electric.BatteryBufferMachine;
import com.gregtechceu.gtceu.common.machine.multiblock.electric.PowerSubstationMachine;

import net.minecraft.core.GlobalPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.Level;

import lombok.Getter;
import org.jetbrains.annotations.Nullable;

import java.math.BigInteger;
import java.util.function.BooleanSupplier;
import java.util.function.LongUnaryOperator;

public final class WirelessEnergyContainer {

    private static BooleanSupplier rateLimitEnabled = () -> true;

    public static void configureRateLimit(BooleanSupplier enabled) {
        rateLimitEnabled = enabled;
    }

    public static boolean isRateLimitEnabled() {
        return rateLimitEnabled.getAsBoolean();
    }

    private final Runnable markDirty;

    @Getter
    private final WirelessStats stats = new WirelessStats();

    @Getter
    private BigInteger storage;

    @Getter
    private BigInteger rate = BigInteger.ZERO;

    @Getter
    @Nullable
    private GlobalPos bindPos;

    public WirelessEnergyContainer(Runnable markDirty, BigInteger storage, @Nullable GlobalPos bindPos) {
        this.markDirty = markDirty;
        this.storage = storage;
        this.bindPos = bindPos;
    }

    public ResourceKey<Level> home() {
        return bindPos == null ? Level.OVERWORLD : bindPos.dimension();
    }

    public long addEnergy(long amount, MetaMachine machine) {
        long accepted = limit(amount);
        if (accepted > 0) {
            var change = BigInteger.valueOf(accepted);
            storage = storage.add(change);
            stats.record(change, machine);
            markDirty.run();
        }
        return accepted;
    }

    public void transferTo(long amount, MetaMachine machine, LongUnaryOperator receive) {
        long offered = available(amount);
        if (offered <= 0) {
            return;
        }
        // Reserve before calling the capability: it may re-enter the same network.
        storage = storage.subtract(BigInteger.valueOf(offered));
        long accepted = 0;
        try {
            accepted = Math.clamp(receive.applyAsLong(offered), 0L, offered);
        } finally {
            if (accepted < offered) {
                storage = storage.add(BigInteger.valueOf(offered - accepted));
            }
        }
        if (accepted > 0) {
            stats.record(BigInteger.valueOf(-accepted), machine);
            markDirty.run();
        }
    }

    public boolean tryConsume(long amount) {
        if (amount <= 0 || available(amount) < amount) {
            return false;
        }
        var cost = BigInteger.valueOf(amount);
        storage = storage.subtract(cost);
        stats.record(cost.negate(), null);
        markDirty.run();
        return true;
    }

    private long available(long amount) {
        return storage.min(BigInteger.valueOf(limit(amount))).longValueExact();
    }

    public long limit(long amount) {
        if (amount <= 0) {
            return 0;
        }
        return isRateLimitEnabled() ? rate.min(BigInteger.valueOf(amount)).longValueExact() : amount;
    }

    public void bind(GlobalPos pos, BigInteger rate) {
        this.rate = rate;
        if (!pos.equals(bindPos)) {
            bindPos = pos;
            markDirty.run();
        }
    }

    public void refreshRate(MinecraftServer server) {
        if (bindPos == null) {
            return;
        }
        var level = server.getLevel(bindPos.dimension());
        rate = level != null && level.isLoaded(bindPos.pos()) ?
            rateOf(MetaMachine.getMachine(level, bindPos.pos())) : BigInteger.ZERO;
    }

    public static BigInteger rateOf(@Nullable MetaMachine machine) {
        if (machine instanceof BatteryBufferMachine battery) {
            var inventory = battery.getBatteryInventory();
            var rate = BigInteger.ZERO;
            for (int slot = 0; slot < inventory.getSlots(); slot++) {
                var electric = GTCapabilityHelper.getElectricItem(inventory.getStackInSlot(slot));
                if (electric != null) {
                    rate = rate.add(BigInteger.valueOf(GTValues.VEX[electric.getTier()]));
                }
            }
            return rate;
        }
        if (machine instanceof PowerSubstationMachine station && station.isFormed()) {
            return station.getEnergyInfo().capacity().divide(BigInteger.valueOf(160));
        }
        return BigInteger.ZERO;
    }
}
