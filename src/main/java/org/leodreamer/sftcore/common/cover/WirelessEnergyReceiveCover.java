package org.leodreamer.sftcore.common.cover;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.api.machine.trait.feature.IWirelessEnergyContainerHolder;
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
import com.gregtechceu.gtceu.utils.lang.FormattingUtil;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import org.jetbrains.annotations.Nullable;

import java.util.UUID;

import javax.annotation.ParametersAreNonnullByDefault;

import static com.gregtechceu.gtceu.api.capability.GTCapabilityHelper.getEnergyContainer;
import static org.leodreamer.sftcore.common.data.lang.TooltipEntry.*;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
public class WirelessEnergyReceiveCover extends CoverBehavior implements IWirelessEnergyContainerHolder {

    @RegisterLanguage("Powers the attached machine from the wireless grid")
    private static final String DESCRIPTION = "item.sftcore.wireless_energy_receive_cover.tooltip.1";

    @Accent(TEAL)
    @RegisterLanguage("Fits: Power-consuming single-block machines, battery buffers and machine hulls")
    private static final String TARGETS = "item.sftcore.wireless_energy_receive_cover.tooltip.2";

    @Accent(SKY)
    @RegisterLanguage("Minimum machine tier: %s")
    private static final String MIN_TIER = "item.sftcore.wireless_energy_receive_cover.tooltip.tier";

    @Accent(MINT)
    @RegisterLanguage("Transfer limit: %1$s EU/t (%2$s A)")
    private static final String TRANSFER_LIMIT = "item.sftcore.wireless_energy_receive_cover.tooltip.3";

    public static SFTTooltipsBuilder getTooltips(int tier, int amperage) {
        return SFTTooltipsBuilder.of()
            .description(DESCRIPTION)
            .component(TARGETS)
            .component(MIN_TIER, GTValues.VN[tier])
            .component(TRANSFER_LIMIT, FormattingUtil.formatNumbers(GTValues.VEX[tier] * amperage), amperage);
    }

    private TickableSubscription subscription;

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
            case null, default -> {
                return false;
            }
        }
    }

    @Override
    public void onAttached(ItemStack itemStack, @Nullable ServerPlayer player) {
        super.onAttached(itemStack, player);
        var machine = getMachine();
        if (machine != null && machine.getOwnerUUID() == null && player != null) {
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
        if (machine == null || machine.getOwnerUUID() == null) {
            return;
        }
        var energyContainer = getEnergyContainer(coverHolder.getLevel(), coverHolder.getBlockPos(), attachedSide);
        if (energyContainer == null) {
            return;
        }
        boolean networkInput = machine instanceof BatteryBufferMachine || machine instanceof HullMachine;
        long capacity = networkInput ? energyContainer.getEnergyCapacity() : machineMaxEnergy;
        long requested = Math.min(capacity - energyContainer.getEnergyStored(), energyPerTick);
        if (requested <= 0) {
            return;
        }
        var container = getWirelessEnergyContainer(coverHolder.getLevel());
        if (container == null) {
            return;
        }
        if (networkInput) {
            container.transferTo(requested, machine, offered -> {
                long voltage = Math.min(offered, Math.min(GTValues.VEX[tier], energyContainer.getInputVoltage()));
                if (voltage <= 0) {
                    return 0;
                }
                long amps = Math.min(amperage, offered / voltage);
                return voltage * energyContainer.acceptEnergyFromNetwork(null, voltage, amps);
            });
        } else {
            container.transferTo(requested, machine, energyContainer::addEnergy);
        }
    }

    @Override
    @Nullable
    public UUID getOwnerUUID() {
        var machine = getMachine();
        if (machine != null) {
            return machine.getOwnerUUID();
        }
        return null;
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
