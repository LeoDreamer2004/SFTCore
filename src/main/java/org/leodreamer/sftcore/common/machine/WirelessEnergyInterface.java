package org.leodreamer.sftcore.common.machine;

import org.leodreamer.sftcore.api.machine.trait.feature.IWirelessEnergyContainerHolder;
import org.leodreamer.sftcore.api.wireless.energy.WirelessEnergyContainer;
import org.leodreamer.sftcore.common.machine.multiblock.part.WirelessEnergyHatchPartMachine;
import org.leodreamer.sftcore.common.machine.trait.WirelessEnergyInterfaceFEAdapterTrait;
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
public class WirelessEnergyInterface extends TieredIOPartMachine implements IWirelessEnergyContainerHolder {

    private TickableSubscription energySubscription;

    @Getter
    @Setter
    @Nullable
    private WirelessEnergyContainer wirelessEnergyContainerCache;

    @SaveField
    public final NotifiableEnergyContainer energyContainer;

    public WirelessEnergyInterface(BlockEntityCreationInfo holder) {
        super(holder, GTValues.MAX, IO.IN);
        this.energyContainer = this
            .attachTrait(NotifiableEnergyContainer.receiverContainer(Long.MAX_VALUE, GTValues.VEX[tier], 67108864));
        this.energyContainer.setSideInputCondition(s -> s == getFrontFacing() && isWorkingEnabled());
        this.energyContainer.setCapabilityValidator(s -> s == null || s == getFrontFacing());
        attachTrait(new WirelessEnergyInterfaceFEAdapterTrait(energyContainer));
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
        var currentStored = energyContainer.getEnergyStored();
        if (currentStored <= 0) {
            return;
        }
        var container = getWirelessEnergyContainer();
        if (container == null) {
            return;
        }
        long changeEnergy = container.addTierEnergy(currentStored, this);
        if (changeEnergy > 0) {
            energyContainer.setEnergyStored(currentStored - changeEnergy);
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
            context.getPlayer().sendSystemMessage(
                Component.translatable(
                    WirelessEnergyHatchPartMachine.TOOLTIP_BIND, TeamUtils.getName(context.getPlayer())
                )
            );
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
        if (player.getItemInHand(hand).is(GTItems.TOOL_DATA_STICK.asItem())) {
            setOwnerUUID(null);
            setWirelessEnergyContainerCache(null);
            player.sendSystemMessage(Component.translatable(WirelessEnergyHatchPartMachine.TOOLTIP_UNBIND));
            updateEnergySubscription();
            return true;
        }
        return false;
    }

    @Override
    @Nullable
    public UUID getUUID() {
        return this.getOwnerUUID();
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
