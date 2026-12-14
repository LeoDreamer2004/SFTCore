package org.leodreamer.sftcore.common.machine.multiblock.part;

import org.leodreamer.sftcore.api.machine.trait.feature.IWirelessEnergyContainerHolder;
import org.leodreamer.sftcore.api.wireless.IBindable;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.TickableSubscription;
import com.gregtechceu.gtceu.api.machine.multiblock.part.TieredIOPartMachine;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableEnergyContainer;
import com.gregtechceu.gtceu.api.sync_system.annotations.SaveField;
import com.gregtechceu.gtceu.utils.ExtendedUseOnContext;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;

import org.jetbrains.annotations.Nullable;

import java.util.UUID;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class WirelessEnergyHatchPartMachine extends TieredIOPartMachine implements IWirelessEnergyContainerHolder {

    @SaveField
    public final NotifiableEnergyContainer energyContainer;

    @Nullable
    private TickableSubscription energySubscription;

    public WirelessEnergyHatchPartMachine(
        BlockEntityCreationInfo holder,
        int tier,
        IO io,
        int amperage,
        boolean laser
    ) {
        this(
            holder, tier, io, io == IO.IN ?
                NotifiableEnergyContainer
                    .receiverContainer(getEnergyCapacity(tier, amperage, laser), GTValues.VEX[tier], amperage) :
                NotifiableEnergyContainer
                    .emitterContainer(getEnergyCapacity(tier, amperage, laser), GTValues.VEX[tier], amperage)
        );
    }

    protected WirelessEnergyHatchPartMachine(
        BlockEntityCreationInfo holder,
        int tier,
        IO io,
        NotifiableEnergyContainer buffer
    ) {
        super(holder, tier, io);
        energyContainer = attachTrait(buffer);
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
        if (getLevel() != null && getOwnerUUID() != null) {
            energySubscription = subscribeServerTick(energySubscription, this::updateEnergy);
        } else if (energySubscription != null) {
            energySubscription.unsubscribe();
            energySubscription = null;
        }
    }

    protected void updateEnergy() {
        if (io == IO.OUT) {
            upload(energyContainer.getOutputVoltage() * energyContainer.getOutputAmperage());
            return;
        }
        long requested = Math.min(
            energyContainer.getEnergyCanBeInserted(),
            energyContainer.getInputVoltage() * energyContainer.getInputAmperage()
        );
        if (requested > 0) {
            var network = getWirelessEnergyContainer(getLevel());
            if (network != null) {
                network.transferTo(requested, this, energyContainer::addEnergy);
            }
        }
    }

    protected final void upload(long limit) {
        long stored = energyContainer.getEnergyStored();
        if (stored > 0) {
            var network = getWirelessEnergyContainer(getLevel());
            if (network != null) {
                energyContainer.setEnergyStored(stored - network.addEnergy(Math.min(stored, limit), this));
            }
        }
    }

    @Override
    public InteractionResult onUseWithItem(ExtendedUseOnContext context) {
        return IBindable.bind(this, context);
    }

    @Override
    public boolean onLeftClick(Player player, InteractionHand hand, @Nullable Direction face) {
        return IBindable.unbind(this, player, hand);
    }

    @Override
    public void setOwnerUUID(@Nullable UUID uuid) {
        super.setOwnerUUID(uuid);
        updateEnergySubscription();
    }

    @Override
    public int tintColor(int index) {
        if (index == 2) {
            return GTValues.VC[getTier()];
        }
        return super.tintColor(index);
    }
}
