package org.leodreamer.sftcore.common.machine.multiblock.part;

import org.leodreamer.sftcore.api.wireless.IBindable;
import org.leodreamer.sftcore.api.wireless.WirelessNetworks;
import org.leodreamer.sftcore.api.wireless.cwu.WirelessCWUContainer;
import org.leodreamer.sftcore.common.machine.trait.WirelessCWUReceiver;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.part.MultiblockPartMachine;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableComputationContainer;
import com.gregtechceu.gtceu.utils.ExtendedUseOnContext;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;

import org.jetbrains.annotations.Nullable;

import java.util.UUID;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class TeamCWUHatchPartMachine extends MultiblockPartMachine implements IBindable {

    private final NotifiableComputationContainer computation;

    public TeamCWUHatchPartMachine(BlockEntityCreationInfo holder, boolean transmitter) {
        super(holder);
        computation = attachTrait(
            transmitter ? new NotifiableComputationContainer(IO.IN, true) :
                new WirelessCWUReceiver(this::getNetwork)
        );
    }

    @Nullable
    public WirelessCWUContainer getNetwork() {
        var owner = getOwnerUUID();
        return owner != null && getLevel() instanceof ServerLevel serverLevel ?
            WirelessNetworks.get(serverLevel.getServer()).computation(owner) : null;
    }

    @Override
    public boolean canShared(MultiblockControllerMachine controller, String substructureName) {
        return false;
    }

    @Override
    public void setOwnerUUID(@Nullable UUID uuid) {
        updateBinding(false);
        super.setOwnerUUID(uuid);
        updateBinding(true);
    }

    private void updateBinding(boolean connect) {
        if (!computation.isTransmitter() || !isFormed()) {
            return;
        }
        var network = getNetwork();
        if (network == null) {
            return;
        }
        if (connect) {
            network.registerTransmitter(computation);
        } else {
            network.unregisterTransmitter(computation);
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
    public void addedToController(MultiblockControllerMachine controller, String substructureName) {
        super.addedToController(controller, substructureName);
        updateBinding(true);
    }

    @Override
    public void removedFromController(MultiblockControllerMachine controller) {
        updateBinding(false);
        super.removedFromController(controller);
    }

    @Override
    public void onUnload() {
        updateBinding(false);
        super.onUnload();
    }
}
