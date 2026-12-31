package org.leodreamer.sftcore.common.item.terminal;

import org.leodreamer.sftcore.api.machine.expandable.ExpansionLink;

import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.common.item.behavior.TerminalBehavior.ControllerInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.List;

record DockingStatus(Block port, State state, int modules, List<BlockPos> connected) {

    enum State {
        OFFLINE,
        UNFORMED,
        CONFLICT,
        NO_CORE,
        DISABLED,
        CONNECTED
    }

    private static final DockingStatus OFFLINE = new DockingStatus(Blocks.AIR, State.OFFLINE, 0, List.of());

    static DockingStatus read(Player player, ControllerInfo info) {
        var anchor = info.pos().pos();
        if (
            !(player.level() instanceof ServerLevel level) || !info.pos().dimension().equals(level.dimension()) ||
                !level.isLoaded(anchor) ||
                !(MetaMachine.getMachine(level, anchor) instanceof MultiblockControllerMachine machine) ||
                machine.getDefinition() != info.definition()
        ) {
            return OFFLINE;
        }
        var link = machine.getTrait(ExpansionLink.class);
        if (link == null) {
            return OFFLINE;
        }
        var network = link.network();
        var state = !machine.isFormed() ? State.UNFORMED : network.conflict() ? State.CONFLICT :
            network.core() == null ? State.NO_CORE : network.enabled() ? State.CONNECTED : State.DISABLED;
        int count = network.modules().values().stream().mapToInt(Integer::intValue).sum();
        var connected = link.connectedPorts().stream().map(pos -> pos.subtract(anchor)).toList();
        return new DockingStatus(link.dockingPort(), state, count, connected);
    }

    void write(FriendlyByteBuf buf) {
        buf.writeVarInt(Block.getId(port.defaultBlockState()));
        buf.writeEnum(state);
        buf.writeVarInt(modules);
        buf.writeCollection(connected, BlockPos.STREAM_CODEC);
    }

    static DockingStatus read(FriendlyByteBuf buf) {
        return new DockingStatus(
            Block.stateById(buf.readVarInt()).getBlock(), buf.readEnum(State.class),
            buf.readVarInt(), buf.readList(BlockPos.STREAM_CODEC)
        );
    }
}
