package org.leodreamer.sftcore.common.machine.multiblock.part;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.api.feature.IWirelessBindableInfo;
import org.leodreamer.sftcore.common.machine.trait.WirelessNotifiableComputationContainer;
import org.leodreamer.sftcore.util.TagUtils;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.feature.IDataStickInteractable;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.part.MultiblockPartMachine;
import com.gregtechceu.gtceu.api.sync_system.annotations.SaveField;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;

import lombok.Getter;

import javax.annotation.ParametersAreNonnullByDefault;

@Getter
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
@DataGenScanned
public class WirelessCWUHatchMachine extends MultiblockPartMachine
    implements IDataStickInteractable, IWirelessBindableInfo {

    @RegisterLanguage("Source Hatch data reading completed, please right-click the target Hatch to bind.")
    public static final String TRANSMITTER_TOBIND = "sftcore.machine.wireless_computation_transmitter_hatch.tobind";

    @RegisterLanguage("Target Hatch data reading completed, please right-click the source Hatch to bind.")
    public static final String RECEIVER_TOBIND = "sftcore.machine.wireless_computation_receiver_hatch.tobind";

    @RegisterLanguage("Wireless computational power data Hatch binding completed.")
    public static final String BINDED = "sftcore.machine.wireless_computation_hatch.binded";

    @Getter
    private final boolean transmitter;

    @SaveField
    private BlockPos transmitterPos;

    @SaveField
    private BlockPos receiverPos;

    protected final WirelessNotifiableComputationContainer computationContainer;

    public WirelessCWUHatchMachine(BlockEntityCreationInfo holder, boolean transmitter) {
        super(holder);
        this.transmitter = transmitter;
        this.computationContainer = this.attachTrait(new WirelessNotifiableComputationContainer(IO.IN, transmitter));
    }

    public boolean shouldOpenUI(Player player, InteractionHand hand, BlockHitResult hit) {
        return false;
    }

    @Override
    public boolean canShared(MultiblockControllerMachine controller, String substructureName) {
        return false;
    }

    @Override
    public boolean isBound() {
        return isTransmitter() ? receiverPos != null : transmitterPos != null;
    }

    @Override
    public String getBindPos() {
        var pos = isTransmitter() ? receiverPos : transmitterPos;
        return pos == null ? "" : pos.toShortString();
    }

    private static final String KEY_TRANSMITTER = "wireless_computation_transmitter";

    private static final String KEY_RECEIVER = "wireless_computation_receiver";

    private void setTransmitterPos(BlockPos pos) {
        if (transmitterPos != null) {
            var level = getLevel();
            if (level != null) {
                if (MetaMachine.getMachine(level, transmitterPos) instanceof WirelessCWUHatchMachine machine) {
                    machine.receiverPos = null;
                }
            }
        }
        transmitterPos = pos;
    }

    private void setReceiverPos(BlockPos pos) {
        if (receiverPos != null) {
            var level = getLevel();
            if (level != null) {
                if (MetaMachine.getMachine(level, receiverPos) instanceof WirelessCWUHatchMachine machine) {
                    machine.transmitterPos = null;
                }
            }
        }
        receiverPos = pos;
    }

    @Override
    public InteractionResult onDataStickShiftUse(Player player, ItemStack dataStick) {
        if (isRemote()) {
            return InteractionResult.SUCCESS;
        }
        var currentPos = getBlockPos();
        if (isTransmitter()) {
            TagUtils.updateTag(dataStick, tag -> tag.put(KEY_TRANSMITTER, NbtUtils.writeBlockPos(currentPos)));
            player.sendSystemMessage(Component.translatable(TRANSMITTER_TOBIND));
        } else {
            TagUtils.updateTag(dataStick, tag -> tag.put(KEY_RECEIVER, NbtUtils.writeBlockPos(currentPos)));
            player.sendSystemMessage(Component.translatable(RECEIVER_TOBIND));
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResult onDataStickUse(Player player, ItemStack dataStick) {
        if (isRemote()) {
            return InteractionResult.sidedSuccess(true);
        }
        var tag = TagUtils.getTag(dataStick);
        if (tag.isEmpty()) {
            return InteractionResult.PASS;
        }
        var otherPos = NbtUtils.readBlockPos(tag, isTransmitter() ? KEY_RECEIVER : KEY_TRANSMITTER);
        return otherPos.filter(pos -> bindWith(pos, player)).isPresent() ? InteractionResult.SUCCESS :
            InteractionResult.PASS;
    }

    private boolean bindWith(BlockPos otherPos, Player player) {
        var level = getLevel();
        if (level == null || otherPos.equals(this.getBlockPos())) {
            return false;
        }
        var otherMachine = MetaMachine.getMachine(level, otherPos);
        if (otherMachine instanceof WirelessCWUHatchMachine otherHatch) {
            if (this.isTransmitter() == otherHatch.isTransmitter()) {
                return false;
            }
            if (isTransmitter()) {
                this.setReceiverPos(otherPos);
                otherHatch.setTransmitterPos(this.getBlockPos());
            } else {
                this.setTransmitterPos(otherPos);
                otherHatch.setReceiverPos(this.getBlockPos());
            }
            player.sendSystemMessage(Component.translatable(BINDED));
            return true;
        }
        return false;
    }
}
