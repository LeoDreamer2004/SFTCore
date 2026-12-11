package org.leodreamer.sftcore.common.cover;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.api.machine.trait.feature.IWirelessEnergyContainerHolder;
import org.leodreamer.sftcore.api.machine.trait.feature.WirelessEnergyReceiveCoverHolder;
import org.leodreamer.sftcore.api.wireless.energy.WirelessEnergyContainer;
import org.leodreamer.sftcore.common.data.lang.SFTTooltipsBuilder;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.capability.ICoverable;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.cover.CoverBehavior;
import com.gregtechceu.gtceu.api.cover.CoverDefinition;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.TickableSubscription;
import com.gregtechceu.gtceu.api.machine.TieredEnergyMachine;
import com.gregtechceu.gtceu.common.machine.electric.BatteryBufferMachine;
import com.gregtechceu.gtceu.common.machine.electric.HullMachine;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import lombok.Getter;
import lombok.Setter;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

import javax.annotation.ParametersAreNonnullByDefault;

import static com.gregtechceu.gtceu.api.capability.GTCapabilityHelper.getEnergyContainer;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
public class WirelessEnergyReceiveCover extends CoverBehavior implements IWirelessEnergyContainerHolder {

    @RegisterLanguage("§bPull Energy§7 from EU network to the machine as §fCover§7.")
    private static final String TOOLTIP_1 = "item.sftcore.wireless_energy_receive_cover.tooltip.1";

    @RegisterLanguage("§7Can only used for§e single block machine§7.Can't put on the machine blow the cover's voltage")
    private static final String TOOLTIP_2 = "item.sftcore.wireless_energy_receive_cover.tooltip.2";

    @RegisterLanguage("§bEnergy transfer speed: §f%s §7EU/t")
    private static final String TOOLTIP_3 = "item.sftcore.wireless_energy_receive_cover.tooltip.3";

    public static SFTTooltipsBuilder getTooltips(int tier, int amperage) {
        return SFTTooltipsBuilder.of().component(TOOLTIP_1)
            .component(TOOLTIP_2)
            .component(TOOLTIP_3, GTValues.VEX[tier] * amperage);
    }

    private TickableSubscription subscription;

    @Getter
    @Setter
    @Nullable
    private WirelessEnergyContainer wirelessEnergyContainerCache;

    private MetaMachine machine;

    private final long energyPerTick;

    private final int tier;

    private final int amperage;

    private long machineMaxEnergy;

    public WirelessEnergyReceiveCover(
        CoverDefinition definition,
        ICoverable coverHolder,
        Direction attachedSide,
        int tier,
        int amperage
    ) {
        super(definition, coverHolder, attachedSide);
        this.tier = tier;
        this.amperage = amperage;
        this.energyPerTick = GTValues.VEX[tier] * amperage;
    }

    @Override
    public boolean canAttach() {
        if (!super.canAttach()) {
            return false;
        }
        var machine = getMachine();
        switch (machine) {
            case TieredEnergyMachine tieredEnergyMachine when tieredEnergyMachine.energyContainer.getHandlerIO() ==
                IO.IN && tieredEnergyMachine.getTier() >= this.tier -> {
                var covers = tieredEnergyMachine.getCoverContainer().getCovers();
                for (var cover : covers) {
                    if (cover instanceof WirelessEnergyReceiveCover) {
                        return false;
                    }
                }
                return true;
            }
            case BatteryBufferMachine batteryBufferMachine -> {
                return batteryBufferMachine.getTier() >= this.tier;
            }
            case HullMachine hullMachine -> {
                return hullMachine.getTier() >= this.tier;
            }
            case WirelessEnergyReceiveCoverHolder holder -> {
                return holder.getTier() >= this.tier;
            }
            case null, default -> {
                return false;
            }
        }
    }

    @Override
    public void onAttached(ItemStack itemStack, @Nullable ServerPlayer player) {
        super.onAttached(itemStack, player);
        var machine = getMachine();
        if (machine != null && getUUID() == null && player != null) {
            machine.setOwnerUUID(player.getUUID());
        }
        updateCoverSub();
    }

    @Override
    public void onLoad() {
        super.onLoad();
        updateCoverSub();
    }

    @Override
    public void onRemoved() {
        super.onRemoved();
        machine = null;
        setWirelessEnergyContainerCache(null);
        if (subscription != null) {
            subscription.unsubscribe();
            subscription = null;
        }
    }

    private void updateCoverSub() {
        subscription = coverHolder.subscribeServerTick(subscription, this::updateEnergy);
    }

    private void updateEnergy() {
        var machine = getMachine();
        if (getUUID() == null) {
            return;
        }
        var energyContainer = getEnergyContainer(coverHolder.getLevel(), coverHolder.getBlockPos(), attachedSide);
        if (energyContainer == null) {
            return;
        }
        boolean networkInput = machine instanceof BatteryBufferMachine || machine instanceof HullMachine ||
            machine instanceof WirelessEnergyReceiveCoverHolder;
        long capacity = networkInput ? energyContainer.getEnergyCapacity() : machineMaxEnergy;
        long requested = Math.min(capacity - energyContainer.getEnergyStored(), energyPerTick);
        if (requested <= 0) {
            return;
        }
        var container = getWirelessEnergyContainer();
        if (container == null) {
            return;
        }
        long received = container.removeTierEnergy(requested, machine);
        if (received > 0) {
            if (networkInput) {
                energyContainer.acceptEnergyFromNetwork(null, received / amperage, amperage);
            } else {
                energyContainer.addEnergy(received);
            }
        }
    }

    @Override
    @Nullable
    public UUID getUUID() {
        var machine = getMachine();
        if (machine != null) {
            return machine.getOwnerUUID();
        }
        return null;
    }

    @Override
    public boolean cover() {
        return true;
    }

    @Nullable
    private MetaMachine getMachine() {
        if (machine == null) {
            machine = MetaMachine.getMachine(coverHolder.getLevel(), coverHolder.getBlockPos());
        }
        if (machine instanceof TieredEnergyMachine tieredEnergyMachine) {
            this.machineMaxEnergy = GTValues.VEX[tieredEnergyMachine.getTier()] << 6;
        }
        return machine;
    }
}
