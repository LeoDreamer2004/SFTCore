package org.leodreamer.sftcore.api.machine.modular;

import com.gregtechceu.gtceu.api.machine.trait.multiblock.MultiblockMachineTrait;
import com.gregtechceu.gtceu.api.multiblock.MultiblockWorldSavedData;
import com.gregtechceu.gtceu.api.multiblock.pattern.PatternState;
import com.gregtechceu.gtceu.api.multiblock.util.PatternOrientation;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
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
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;

/**
 * One link per controller. The core class identifies a family even when two families reuse a port block.
 * Only formed structures participate; no world scans or persistent links are needed.
 */
public class ModularLink extends MultiblockMachineTrait {

    private final Class<? extends ModularCoreMachine> coreType;
    private final Block dockingPort;

    /** A marker on a walk-through frame need not be at the point that joins the two structures. */
    public interface DockingFrame {

        BlockPos dockingCenter(BlockPos marker, Direction side, PatternOrientation orientation);
    }

    public record Port(BlockPos marker, Direction side, BlockPos center) {

        public BlockPos target() {
            return center.relative(side);
        }

        public BlockState aligned(BlockState state) {
            return state.hasProperty(HORIZONTAL_FACING) ? state.setValue(HORIZONTAL_FACING, side) : state;
        }
    }

    private final Map<BlockPos, Port> ports = new HashMap<>();
    private final ReferenceSet<ModularLink> neighbors = new ReferenceOpenHashSet<>();
    private ModularNetwork network = ModularNetwork.DISCONNECTED;

    public ModularLink(Class<? extends ModularCoreMachine> coreType, Block dockingPort) {
        this.coreType = coreType;
        this.dockingPort = dockingPort;
    }

    private boolean isEndpoint() {
        return !(getMachine() instanceof ModularUnitMachine module &&
            (module instanceof ModularCoreMachine || module.isJunction()));
    }

    public final Block dockingPort() {
        return dockingPort;
    }

    public final List<BlockPos> connectedPorts() {
        var result = new ArrayList<BlockPos>();
        for (var port : ports.values()) {
            var other = port.target();
            if (neighbors.stream().anyMatch(link -> link.faces(other, port.side().getOpposite()))) {
                result.add(port.marker());
            }
        }
        return result;
    }

    private boolean faces(BlockPos center, Direction side) {
        var port = ports.get(center);
        return port != null && port.side() == side;
    }

    public final ModularNetwork network() {
        return network;
    }

    @Override
    public final void onStructureFormed(String substructureName) {
        if (!DEFAULT_STRUCTURE.equals(substructureName) || !(getLevel() instanceof ServerLevel level)) {
            return;
        }
        if (unavailableReason() != null) {
            disconnect();
            return;
        }
        clearStructure();
        prepareStructure();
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
        if (neighbors.isEmpty() && ports.isEmpty() && network == ModularNetwork.DISCONNECTED) {
            return;
        }
        var pending = detach();
        network = ModularNetwork.DISCONNECTED;
        notifyMachine();
        clearStructure();
        rebuild(pending);
    }

    final void onRotated() {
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

    protected void prepareStructure() {}

    protected @Nullable Component unavailableReason() {
        return null;
    }

    private void readStructure(ServerLevel level, PatternState pattern) {
        var cache = pattern.getCache();
        var orientation = PatternOrientation.of(getMachine());
        for (var entry : cache.long2ObjectEntrySet()) {
            var state = entry.getValue().getBlockState();
            if (!state.is(dockingPort)) {
                onStructureBlock(pattern, entry.getLongKey(), state);
                continue;
            }
            var pos = BlockPos.of(entry.getLongKey());
            var port = resolvePort(pos, state, orientation, adjacent -> cache.containsKey(adjacent.asLong()));
            if (port == null) {
                continue;
            }
            ports.put(port.center(), port);
            var aligned = port.aligned(state);
            if (aligned != state) {
                level.setBlock(pos, aligned, Block.UPDATE_CLIENTS);
            }
        }
    }

    /** Six-way markers are oriented by the blueprint. Horizontal markers face out of the assembled frame. */
    @Nullable
    public static Port resolvePort(
        BlockPos marker, BlockState state, PatternOrientation orientation, Predicate<BlockPos> occupied
    ) {
        var side = dockingSide(marker, state, occupied);
        if (side == null) {
            return null;
        }
        var center = state.getBlock() instanceof DockingFrame frame ?
            frame.dockingCenter(marker, side, orientation) : marker;
        return new Port(marker, side, center);
    }

    @Nullable
    public static Direction dockingSide(BlockPos marker, BlockState state, Predicate<BlockPos> occupied) {
        if (state.hasProperty(FACING)) {
            return state.getValue(FACING);
        }
        if (state.hasProperty(HORIZONTAL_FACING)) {
            for (var side : Direction.Plane.HORIZONTAL) {
                if (!occupied.test(marker.relative(side))) {
                    return side;
                }
            }
        }
        return null;
    }

    protected void onStructureBlock(PatternState pattern, long pos, BlockState state) {}

    // Consult GTM's chunk index and the neighbor's own validated faces, without loading any chunks.
    private void connectNeighbors(ServerLevel level) {
        var structures = MultiblockWorldSavedData.getOrCreate(level);
        for (var port : ports.values()) {
            var adjacent = port.target();
            for (var pattern : structures.getPatternsInChunk(new ChunkPos(adjacent))) {
                var other = pattern.getController();
                if (
                    other == null || other.isRemoved() || !pattern.isFormed() ||
                        pattern != other.getDefaultPatternState()
                ) {
                    continue;
                }
                var link = other.getTrait(ModularLink.class);
                if (
                    link != null && link != this && link.coreType == coreType &&
                        link.faces(adjacent, port.side().getOpposite()) && !(isEndpoint() && link.isEndpoint())
                ) {
                    neighbors.add(link);
                    link.neighbors.add(this);
                }
            }
        }
    }

    private ReferenceSet<ModularLink> detach() {
        var pending = new ReferenceOpenHashSet<>(neighbors);
        for (var old : neighbors) {
            old.neighbors.remove(this);
        }
        neighbors.clear();
        return pending;
    }

    // Losing a junction can split the network. Rebuild each affected component exactly once.
    private static void rebuild(ReferenceSet<ModularLink> pending) {
        while (!pending.isEmpty()) {
            var component = collect(pending.iterator().next());
            pending.removeAll(component);
            updateNetwork(component, ModularNetwork.of(component));
        }
    }

    void setCoreEnabled(boolean enabled) {
        if (network.core() == getMachine() && network.enabled() != enabled) {
            updateNetwork(collect(this), network.withEnabled(enabled));
        }
    }

    private static void updateNetwork(ReferenceSet<ModularLink> component, ModularNetwork updated) {
        // Publish the snapshot to everyone before notifying any controller.
        for (var node : component) {
            node.network = updated;
        }
        component.forEach(ModularLink::notifyMachine);
    }

    private void notifyMachine() {
        var machine = getMachine();
        if (!(machine.getLevel() instanceof ServerLevel level)) {
            return;
        }
        if (!machine.isRemoved()) {
            if (machine instanceof ModularMultiblockMachine unit) {
                unit.updateModularStatus();
            }
            var render = getRenderState();
            if (render.hasProperty(IS_ACTIVE) && render.getValue(IS_ACTIVE) != network.enabled()) {
                setRenderState(render.setValue(IS_ACTIVE, network.enabled()));
            }
        }
        onNetworkChanged(level, network);
    }

    protected void onNetworkChanged(ServerLevel level, ModularNetwork network) {}

    private static ReferenceSet<ModularLink> collect(ModularLink start) {
        var visited = new ReferenceOpenHashSet<ModularLink>();
        var queue = new ArrayDeque<ModularLink>();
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
