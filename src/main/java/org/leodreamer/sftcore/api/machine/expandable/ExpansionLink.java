package org.leodreamer.sftcore.api.machine.expandable;

import com.gregtechceu.gtceu.api.machine.trait.multiblock.MultiblockMachineTrait;
import com.gregtechceu.gtceu.api.multiblock.MultiblockWorldSavedData;
import com.gregtechceu.gtceu.api.multiblock.pattern.PatternState;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import it.unimi.dsi.fastutil.objects.ReferenceSet;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

import static com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine.DEFAULT_STRUCTURE;
import static com.gregtechceu.gtceu.api.machine.property.GTMachineModelProperties.IS_ACTIVE;

/**
 * One link per controller. The core class identifies a family even when two families reuse a port block.
 * Only formed structures participate; no world scans or persistent links are needed.
 */
public class ExpansionLink extends MultiblockMachineTrait {

    private final Class<? extends ExpandableMultiblockMachine> coreType;
    private final Block dockingPort;
    private final Map<BlockPos, Direction> ports = new HashMap<>();
    private final ReferenceSet<ExpansionLink> neighbors = new ReferenceOpenHashSet<>();
    private ExpansionNetwork network = ExpansionNetwork.DISCONNECTED;

    public ExpansionLink(Class<? extends ExpandableMultiblockMachine> coreType, Block dockingPort) {
        this.coreType = coreType;
        this.dockingPort = dockingPort;
    }

    final boolean isCore() {
        return coreType.isInstance(getMachine());
    }

    private boolean isEndpoint() {
        return !isCore() && !(getMachine() instanceof ExpansionModuleMachine module && module.isJunction());
    }

    public final Block dockingPort() {
        return dockingPort;
    }

    public final List<BlockPos> connectedPorts() {
        var result = new ArrayList<BlockPos>();
        ports.forEach((port, side) -> {
            var other = port.relative(side);
            if (neighbors.stream().anyMatch(link -> link.ports.get(other) == side.getOpposite())) {
                result.add(port);
            }
        });
        return result;
    }

    public final ExpansionNetwork network() {
        return network;
    }

    @Override
    public final void onStructureFormed(String substructureName) {
        if (!DEFAULT_STRUCTURE.equals(substructureName) || !(getLevel() instanceof ServerLevel level)) {
            return;
        }
        clearStructure();
        readStructure(level, getMachine().getDefaultPatternState());
        // A functional module has a single inlet. An invalid layout must not turn it into a bridge.
        if (isEndpoint() && ports.size() != 1) {
            ports.clear();
        }
        var pending = detach();
        connectNeighbors(level);
        pending.add(this);
        rebuild(pending);
    }

    @Override
    public final void onStructureInvalid(String substructureName) {
        if (DEFAULT_STRUCTURE.equals(substructureName)) {
            disconnect();
        }
    }

    @Override
    public final void onMachineUnload() {
        disconnect();
    }

    private void disconnect() {
        if (neighbors.isEmpty() && ports.isEmpty() && network == ExpansionNetwork.DISCONNECTED) {
            return;
        }
        var pending = detach();
        network = ExpansionNetwork.DISCONNECTED;
        notifyMachine();
        clearStructure();
        rebuild(pending);
    }

    public final void onRotated() {
        var machine = getMachine();
        if (!(machine.getLevel() instanceof ServerLevel)) {
            return;
        }
        // GT clears the blocks but retains a valid check result. The BE gets its new facing after onRemove.
        if (machine.isFormed()) {
            machine.invalidateStructure();
        }
        var pattern = machine.getDefaultPatternState();
        pattern.getCache().clear();
        pattern.setState(PatternState.CheckState.UNINITIALIZED);
        machine.scheduleForNextServerTick(machine::checkAndFormStructure);
    }

    protected void clearStructure() {
        ports.clear();
    }

    private void readStructure(ServerLevel level, PatternState pattern) {
        var cache = pattern.getCache();
        for (var entry : cache.long2ObjectEntrySet()) {
            var state = entry.getValue().getBlockState();
            if (!state.is(dockingPort)) {
                onStructureBlock(pattern, entry.getLongKey(), state);
                continue;
            }
            var pos = BlockPos.of(entry.getLongKey());
            var side = exposedSide(pos, adjacent -> cache.containsKey(adjacent.asLong()));
            if (side != null) {
                ports.put(pos, side);
                onPortLocated(level, pos, state, side);
            }
        }
    }

    /** The open side of the docking frame, independent of its block's initial facing. */
    @Nullable
    public static Direction exposedSide(BlockPos port, Predicate<BlockPos> occupied) {
        for (var side : Direction.Plane.HORIZONTAL) {
            if (!occupied.test(port.relative(side))) {
                return side;
            }
        }
        return null;
    }

    protected void onStructureBlock(PatternState pattern, long pos, BlockState state) {}

    protected void onPortLocated(ServerLevel level, BlockPos pos, BlockState state, Direction outward) {}

    // Consult GTM's chunk index and the neighbor's own validated faces, without loading any chunks.
    private void connectNeighbors(ServerLevel level) {
        var structures = MultiblockWorldSavedData.getOrCreate(level);
        ports.forEach((pos, side) -> {
            var adjacent = pos.relative(side);
            for (var pattern : structures.getPatternsInChunk(new ChunkPos(adjacent))) {
                var other = pattern.getController();
                if (
                    other == null || other.isRemoved() || !pattern.isFormed() ||
                        pattern != other.getDefaultPatternState()
                ) {
                    continue;
                }
                var link = other.getTrait(ExpansionLink.class);
                if (
                    link != null && link != this && link.coreType == coreType &&
                        link.ports.get(adjacent) == side.getOpposite() && !(isEndpoint() && link.isEndpoint())
                ) {
                    neighbors.add(link);
                    link.neighbors.add(this);
                }
            }
        });
    }

    private ReferenceSet<ExpansionLink> detach() {
        var pending = new ReferenceOpenHashSet<>(neighbors);
        for (var old : neighbors) {
            old.neighbors.remove(this);
        }
        neighbors.clear();
        return pending;
    }

    // Losing a junction can split the network. Rebuild each affected component exactly once.
    private static void rebuild(ReferenceSet<ExpansionLink> pending) {
        while (!pending.isEmpty()) {
            var component = collect(pending.iterator().next());
            pending.removeAll(component);
            updateNetwork(component, ExpansionNetwork.of(component));
        }
    }

    void setCoreEnabled(boolean enabled) {
        if (network.core() == getMachine() && network.enabled() != enabled) {
            updateNetwork(collect(this), network.withEnabled(enabled));
        }
    }

    private static void updateNetwork(ReferenceSet<ExpansionLink> component, ExpansionNetwork updated) {
        // Status callbacks can suspend the core. Publish the snapshot to everyone before notifying anyone.
        for (var node : component) {
            node.network = updated;
        }
        component.forEach(ExpansionLink::notifyMachine);
    }

    private void notifyMachine() {
        var machine = getMachine();
        if (!(machine.getLevel() instanceof ServerLevel level)) {
            return;
        }
        if (!machine.isRemoved()) {
            if (machine instanceof ExpandableMultiblockMachine unit) {
                unit.updateExpansionStatus();
            }
            var render = getRenderState();
            if (render.hasProperty(IS_ACTIVE) && render.getValue(IS_ACTIVE) != network.enabled()) {
                setRenderState(render.setValue(IS_ACTIVE, network.enabled()));
            }
        }
        onNetworkChanged(level, network);
    }

    protected void onNetworkChanged(ServerLevel level, ExpansionNetwork network) {}

    private static ReferenceSet<ExpansionLink> collect(ExpansionLink start) {
        var visited = new ReferenceOpenHashSet<ExpansionLink>();
        var queue = new ArrayDeque<ExpansionLink>();
        queue.add(start);
        while (!queue.isEmpty()) {
            var node = queue.remove();
            if (visited.add(node)) {
                queue.addAll(node.neighbors);
            }
        }
        return visited;
    }
}
