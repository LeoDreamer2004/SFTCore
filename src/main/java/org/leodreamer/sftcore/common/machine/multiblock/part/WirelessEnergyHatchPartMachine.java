package org.leodreamer.sftcore.common.machine.multiblock.part;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.api.machine.trait.feature.IWirelessEnergyContainerHolder;
import org.leodreamer.sftcore.api.wireless.energy.WirelessEnergyContainer;
import org.leodreamer.sftcore.util.TeamUtils;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.TickableSubscription;
import com.gregtechceu.gtceu.api.machine.multiblock.part.TieredIOPartMachine;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableEnergyContainer;
import com.gregtechceu.gtceu.api.sync_system.annotations.SaveField;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.utils.ExtendedUseOnContext;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;

import lombok.Getter;
import lombok.Setter;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
public class WirelessEnergyHatchPartMachine extends TieredIOPartMachine implements IWirelessEnergyContainerHolder {

    @RegisterLanguage("Bind to: %s")
    public static final String TOOLTIP_BIND = "sftcore.machine.wireless_energy_hatch.tooltip.bind";

    @RegisterLanguage("Unbind!")
    public static final String TOOLTIP_UNBIND = "sftcore.machine.wireless_energy_hatch.tooltip.unbind";

    @Nullable
    @Getter
    @Setter
    private WirelessEnergyContainer wirelessEnergyContainerCache;

    @SaveField
    public final NotifiableEnergyContainer energyContainer;

    @Getter
    protected final int amperage;

    private final boolean laser;

    private TickableSubscription energySubscription;

    public WirelessEnergyHatchPartMachine(
        BlockEntityCreationInfo holder,
        int tier,
        IO io,
        int amperage,
        boolean laser
    ) {
        super(holder, tier, io);
        this.amperage = amperage;
        this.laser = laser;
        this.energyContainer = this.attachTrait(createEnergyContainer());
    }

    protected NotifiableEnergyContainer createEnergyContainer() {
        long capacity = getEnergyCapacity(tier, amperage, laser);
        return this.io == IO.IN ?
            NotifiableEnergyContainer.receiverContainer(capacity, GTValues.VEX[this.tier], this.amperage) :
            NotifiableEnergyContainer.emitterContainer(capacity, GTValues.VEX[this.tier], this.amperage);
    }

    public static long getEnergyCapacity(int tier, int amperage, boolean laser) {
        return GTValues.VEX[tier] * (laser ? 64L : 16L) * amperage;
    }

    @Override
    public void onLoad() {
        super.onLoad();
        updateEnergySubscription();
    }

    @Override
    public void onUnload() {
        super.onUnload();
        if (energySubscription != null) {
            energySubscription.unsubscribe();
            energySubscription = null;
        }
    }

    private void updateEnergySubscription() {
        if (this.getUUID() != null) {
            energySubscription = subscribeServerTick(energySubscription, this::updateEnergy);
        } else if (energySubscription != null) {
            energySubscription.unsubscribe();
            energySubscription = null;
        }
    }

    private void updateEnergy() {
        if (this.getUUID() == null) {
            return;
        }
        if (io == IO.IN) {
            useEnergy();
        } else {
            addEnergy();
        }
    }

    private void useEnergy() {
        var currentStored = energyContainer.getEnergyStored();
        var maxStored = energyContainer.getEnergyCapacity();
        var changeStored = Math
            .min(maxStored - currentStored, energyContainer.getInputVoltage() * energyContainer.getInputAmperage());
        if (changeStored <= 0) {
            return;
        }
        var container = getWirelessEnergyContainer();
        if (container == null) {
            return;
        }
        changeStored = container.removeTierEnergy(changeStored, this);
        if (changeStored > 0) {
            energyContainer.setEnergyStored(currentStored + changeStored);
        }
    }

    private void addEnergy() {
        var currentStored = energyContainer.getEnergyStored();
        if (currentStored <= 0) {
            return;
        }
        var changeStored = Math
            .min(energyContainer.getOutputVoltage() * energyContainer.getOutputAmperage(), currentStored);
        var container = getWirelessEnergyContainer();
        if (container == null) {
            return;
        }
        changeStored = container.addTierEnergy(changeStored, this);
        if (changeStored > 0) {
            energyContainer.setEnergyStored(currentStored - changeStored);
        }
    }

    @Override
    public InteractionResult onUseWithItem(ExtendedUseOnContext context) {
        if (isRemote()) {
            return InteractionResult.PASS;
        }
        var item = context.getItemInHand();
        if (item.isEmpty()) {
            return InteractionResult.PASS;
        }
        if (item.is(GTItems.TOOL_DATA_STICK.asItem())) {
            setOwnerUUID(context.getPlayer().getUUID());
            setWirelessEnergyContainerCache(null);
            context.getPlayer()
                .sendSystemMessage(Component.translatable(TOOLTIP_BIND, TeamUtils.getName(context.getPlayer())));
            updateEnergySubscription();
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    @Override
    public boolean onLeftClick(Player player, InteractionHand hand, @Nullable Direction face) {
        if (isRemote()) {
            return false;
        }
        var item = player.getItemInHand(hand);
        if (item.isEmpty()) {
            return false;
        }
        if (item.is(GTItems.TOOL_DATA_STICK.asItem())) {
            setOwnerUUID(null);
            setWirelessEnergyContainerCache(null);
            player.sendSystemMessage(Component.translatable(TOOLTIP_UNBIND));
            updateEnergySubscription();
            return true;
        }
        return false;
    }

    @Override
    @Nullable
    public UUID getUUID() {
        return getOwnerUUID();
    }

    // ********** Misc **********//
    @Override
    public int tintColor(int index) {
        if (index == 2) {
            return GTValues.VC[getTier()];
        }
        return super.tintColor(index);
    }
}
