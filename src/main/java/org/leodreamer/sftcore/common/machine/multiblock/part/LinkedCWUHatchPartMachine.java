package org.leodreamer.sftcore.common.machine.multiblock.part;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.common.data.SFTDataComponents;
import org.leodreamer.sftcore.common.machine.trait.WirelessCWUReceiver;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.capability.IOpticalComputationProvider;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.feature.IDataStickInteractable;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.part.MultiblockPartMachine;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableComputationContainer;
import com.gregtechceu.gtceu.api.sync_system.annotations.SaveField;
import com.gregtechceu.gtceu.common.machine.owner.MachineOwner;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import org.jetbrains.annotations.Nullable;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
public final class LinkedCWUHatchPartMachine extends MultiblockPartMachine implements IDataStickInteractable {

    @RegisterLanguage("Transmitter recorded. Right-click a receiver to pair.")
    private static final String TRANSMITTER = "sftcore.machine.wireless_computation_transmitter_hatch.tobind";

    @RegisterLanguage("Receiver recorded. Right-click a transmitter to pair.")
    private static final String RECEIVER = "sftcore.machine.wireless_computation_receiver_hatch.tobind";

    @RegisterLanguage("Computation hatches paired.")
    private static final String LINKED = "sftcore.machine.wireless_computation_hatch.binded";

    @RegisterLanguage("Select a loaded hatch of the opposite type in this dimension.")
    private static final String INVALID = "sftcore.machine.wireless_computation_hatch.invalid";

    @SaveField
    @Nullable
    private BlockPos partnerPos;

    private final NotifiableComputationContainer computation;

    public LinkedCWUHatchPartMachine(BlockEntityCreationInfo holder, boolean transmitter) {
        super(holder);
        computation = attachTrait(
            transmitter ? new NotifiableComputationContainer(IO.IN, true) :
                new WirelessCWUReceiver(this::source)
        );
    }

    @Override
    public boolean canShared(MultiblockControllerMachine controller, String substructureName) {
        return false;
    }

    public boolean isTransmitter() {
        return computation.isTransmitter();
    }

    @Nullable
    private LinkedCWUHatchPartMachine find(@Nullable BlockPos pos) {
        var level = getLevel();
        return pos != null && level != null && level.isLoaded(pos) &&
            level.getBlockEntity(pos) instanceof LinkedCWUHatchPartMachine other &&
            other.isTransmitter() != isTransmitter() ? other : null;
    }

    @Nullable
    public LinkedCWUHatchPartMachine partner() {
        var other = find(partnerPos);
        return other != null && getBlockPos().equals(other.partnerPos) ? other : null;
    }

    @Nullable
    private IOpticalComputationProvider source() {
        var other = partner();
        return other == null ? null : other.computation;
    }

    private void disconnect() {
        var previous = partner();
        if (previous != null) {
            previous.partnerPos = null;
            previous.setChanged();
        }
        partnerPos = null;
    }

    @Override
    public void onMachineDestroyed() {
        disconnect();
        super.onMachineDestroyed();
    }

    @Override
    public InteractionResult onDataStickShiftUse(Player player, ItemStack dataStick) {
        if (!isRemote()) {
            dataStick.set(SFTDataComponents.CWU_LINK, GlobalPos.of(player.level().dimension(), getBlockPos()));
            player.sendSystemMessage(Component.translatable(isTransmitter() ? TRANSMITTER : RECEIVER));
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResult onDataStickUse(Player player, ItemStack dataStick) {
        var target = dataStick.get(SFTDataComponents.CWU_LINK);
        if (target == null) {
            return InteractionResult.PASS;
        }
        if (isRemote()) {
            return InteractionResult.SUCCESS;
        }
        var other = target.dimension().equals(player.level().dimension()) ? find(target.pos()) : null;
        if (other == null || !MachineOwner.canOpenOwnerMachine(player, other)) {
            player.sendSystemMessage(Component.translatable(INVALID));
            return InteractionResult.FAIL;
        }
        disconnect();
        other.disconnect();
        partnerPos = other.getBlockPos();
        other.partnerPos = getBlockPos();
        setChanged();
        other.setChanged();
        dataStick.remove(SFTDataComponents.CWU_LINK);
        player.sendSystemMessage(Component.translatable(LINKED));
        return InteractionResult.SUCCESS;
    }
}
