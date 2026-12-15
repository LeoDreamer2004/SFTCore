package org.leodreamer.sftcore.common.machine.trait;

import org.leodreamer.sftcore.common.machine.GTWirelessControllerMachine;
import org.leodreamer.sftcore.common.save.WirelessSavedData;

import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.TickableSubscription;
import com.gregtechceu.gtceu.api.machine.multiblock.part.MultiblockPartMachine;
import com.gregtechceu.gtceu.api.machine.trait.MachineTrait;
import com.gregtechceu.gtceu.api.sync_system.annotations.SaveField;
import com.gregtechceu.gtceu.integration.ae2.machine.feature.IGridConnectedMachine;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;

import appeng.api.networking.GridHelper;
import appeng.api.networking.IGridConnection;
import appeng.api.networking.IGridNode;
import lombok.Getter;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

import javax.annotation.ParametersAreNonnullByDefault;

import static org.leodreamer.sftcore.common.save.WirelessSavedData.mayConfigure;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class WirelessGridHolder extends MachineTrait {

    @SaveField
    @Getter
    private @Nullable UUID target;

    private @Nullable IGridConnection link;
    private @Nullable TickableSubscription subscription;

    public static void attach(MetaMachine machine) {
        machine.attachPersistentTrait("sftcore_wireless", new WirelessGridHolder());
    }

    private @Nullable IGridNode node() {
        return ((IGridConnectedMachine) getMachine()).getGridNode();
    }

    public boolean isWired() {
        var node = node();
        return node != null && !node.getConnectedSides().isEmpty();
    }

    public static void detachFrom(GTWirelessControllerMachine controller) {
        var node = controller.getGridNode();
        if (node == null) {
            return;
        }
        for (var edge : List.copyOf(node.getConnections())) {
            if (edge.getOtherSide(node).getOwner() instanceof MetaMachine machine) {
                var holder = machine.getTrait(WirelessGridHolder.class);
                if (holder != null && holder.link == edge) {
                    holder.disconnect();
                }
            }
        }
    }

    public static void beforeCableConnection(IGridNode node) {
        if (node.getOwner() instanceof MetaMachine machine) {
            var holder = machine.getTrait(WirelessGridHolder.class);
            if (holder != null && holder.link != null && holder.node() == node) {
                holder.disconnect();
            }
        }
    }

    public void select(Player player, @Nullable UUID id, boolean entireMachine) {
        if (!(getLevel() instanceof ServerLevel level) || !mayConfigure(getMachine(), player)) {
            return;
        }
        if (id == null) {
            bind(null);
            return;
        }
        if (isWired() || WirelessSavedData.get(level).resolve(id, getMachine()) == null) {
            return;
        }
        if (!entireMachine) {
            bind(id);
            return;
        }
        if (!(getMachine() instanceof MultiblockPartMachine part) || part.getControllers().size() != 1) {
            return;
        }
        var machine = part.getControllers().first();
        if (!mayConfigure(machine, player)) {
            return;
        }
        for (var other : machine.getParts()) {
            var holder = other.getTrait(WirelessGridHolder.class);
            if (
                holder != null && other.getControllers().size() == 1 && holder.target == null && !holder.isWired() &&
                    mayConfigure(other, player)
            ) {
                holder.bind(id);
            }
        }
    }

    private void bind(@Nullable UUID id) {
        if (Objects.equals(target, id)) {
            return;
        }
        disconnect();
        target = id;
        getMachine().setChanged();
        updateSubscription();
        refresh();
    }

    @Override
    public void onMachineLoad() {
        super.onMachineLoad();
        if (!isRemote()) {
            updateSubscription();
        }
    }

    private void updateSubscription() {
        if (target == null) {
            unsubscribe(subscription);
            subscription = null;
        } else {
            subscription = subscribeServerTick(subscription, () -> {
                if (getMachine().getOffsetTimer() % 20 == 0) {
                    refresh();
                }
            });
        }
    }

    private void refresh() {
        var node = node();
        if (target == null || node == null || !(getLevel() instanceof ServerLevel level)) {
            return;
        }
        var controller = WirelessSavedData.get(level).resolve(target, getMachine());
        if (controller == null || isWired()) {
            disconnect();
            return;
        }
        var remote = controller.getGridNode();
        if (link != null && node.getConnections().contains(link) && link.getOtherSide(node) == remote) {
            return;
        }
        disconnect();
        if (remote != null && node.getConnections().isEmpty()) {
            link = GridHelper.createConnection(remote, node);
        }
    }

    private void disconnect() {
        var node = node();
        var previous = link;
        link = null;
        if (previous != null && node != null && node.getConnections().contains(previous)) {
            previous.destroy();
        }
    }

    @Override
    public void onMachineUnload() {
        // GridNodeHolder destroys the AE node and all of its connections on unload.
        unsubscribe(subscription);
        subscription = null;
        link = null;
        super.onMachineUnload();
    }
}
