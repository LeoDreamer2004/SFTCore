package org.leodreamer.sftcore.common.machine.multiblock.chemical;

import com.gregtechceu.gtceu.api.machine.trait.multiblock.MultiblockMachineTrait;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;
import com.gregtechceu.gtceu.api.multiblock.MultiblockWorldSavedData;
import com.gregtechceu.gtceu.api.multiblock.pattern.PatternState;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;

import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import it.unimi.dsi.fastutil.objects.ReferenceSet;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

import static com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine.DEFAULT_STRUCTURE;
import static com.gregtechceu.gtceu.api.machine.property.GTMachineModelProperties.IS_ACTIVE;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;
import static org.leodreamer.sftcore.common.data.SFTBlocks.CHEMICAL_DISPLAY;
import static org.leodreamer.sftcore.common.data.SFTBlocks.CHEMICAL_DOCKING_PORT;

final class ChemicalLink extends MultiblockMachineTrait {

    private final ReferenceSet<ChemicalLink> neighbors = new ReferenceOpenHashSet<>();
    private final List<ChemicalPanel> panels = new ArrayList<>();
    private ChemicalNetwork network = ChemicalNetwork.DISCONNECTED;

    ChemicalNetwork network() {
        return network;
    }

    @Override
    public void onStructureFormed(String substructureName) {
        if (DEFAULT_STRUCTURE.equals(substructureName) && getMachine().getLevel() instanceof ServerLevel level) {
            panels.clear();
            reconnect(findNeighbors(level));
        }
    }

    @Override
    public void onStructureInvalid(String substructureName) {
        if (DEFAULT_STRUCTURE.equals(substructureName)) {
            disconnect();
        }
    }

    @Override
    public void onMachineUnload() {
        disconnect();
    }

    private void disconnect() {
        if (neighbors.isEmpty() && panels.isEmpty() && network == ChemicalNetwork.DISCONNECTED) {
            return;
        }
        reconnect(ReferenceSet.of());
        panels.clear();
    }

    void onRotated() {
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

    // Match two exterior port blocks using GT's validated structure caches. Never load a neighboring chunk.
    private ReferenceSet<ChemicalLink> findNeighbors(ServerLevel level) {
        var result = new ReferenceOpenHashSet<ChemicalLink>();
        var structures = MultiblockWorldSavedData.getOrCreate(level);
        var pattern = getMachine().getDefaultPatternState();
        var cache = pattern.getCache();
        for (var entry : cache.long2ObjectEntrySet()) {
            var state = entry.getValue().getBlockState();
            if (state.is(CHEMICAL_DISPLAY.get())) {
                panels
                    .add(ChemicalPanel.locate(pattern, BlockPos.of(entry.getLongKey()), getMachine().getFrontFacing()));
                continue;
            }
            if (!state.is(CHEMICAL_DOCKING_PORT.get())) {
                continue;
            }
            var pos = BlockPos.of(entry.getLongKey());
            for (var side : Direction.Plane.HORIZONTAL) {
                var adjacent = pos.relative(side);
                if (cache.containsKey(adjacent.asLong())) {
                    continue;
                }
                // A flange encloses four sides, and the high-pressure pipe closes the inside.
                if (state.getValue(HORIZONTAL_FACING) != side) {
                    level.setBlock(pos, state.setValue(HORIZONTAL_FACING, side), Block.UPDATE_CLIENTS);
                }
                collectNeighbors(structures, result, pos, adjacent);
                break;
            }
        }
        return result;
    }

    private static void collectNeighbors(
        MultiblockWorldSavedData structures, ReferenceSet<ChemicalLink> result, BlockPos pos, BlockPos adjacent
    ) {
        for (var pattern : structures.getPatternsInChunk(new ChunkPos(adjacent))) {
            var other = pattern.getController();
            if (
                other == null || other.isRemoved() || !pattern.isFormed() || pattern != other.getDefaultPatternState()
            ) {
                continue;
            }
            var otherCache = pattern.getCache();
            var match = otherCache.get(adjacent.asLong());
            if (
                match == null || !match.getBlockState().is(CHEMICAL_DOCKING_PORT.get()) ||
                    otherCache.containsKey(pos.asLong())
            ) {
                continue;
            }
            var link = other.getTrait(ChemicalLink.class);
            if (link != null) {
                result.add(link);
            }
        }
    }

    private void reconnect(ReferenceSet<ChemicalLink> next) {
        var pending = new ReferenceOpenHashSet<>(neighbors);
        for (var old : neighbors) {
            old.neighbors.remove(this);
        }
        neighbors.clear();
        neighbors.addAll(next);
        for (var neighbor : neighbors) {
            neighbor.neighbors.add(this);
        }

        // Removing a junction can split one plant into several. Rebuild each affected component once.
        pending.add(this);
        while (!pending.isEmpty()) {
            var component = collect(pending.iterator().next());
            pending.removeAll(component);
            updateNetwork(component, ChemicalNetwork.of(component));
        }
    }

    void setCoreEnabled(boolean enabled) {
        if (network.core() == getMachine() && network.powered() != enabled) {
            updateNetwork(collect(this), network.withPower(enabled));
        }
    }

    private static void updateNetwork(ReferenceSet<ChemicalLink> component, ChemicalNetwork updated) {
        // A status callback can suspend the core. Publish the whole snapshot before notifying any machine.
        for (var node : component) {
            node.network = updated;
        }
        component.forEach(ChemicalLink::onNetworkChanged);
    }

    private void onNetworkChanged() {
        var machine = getMachine();
        if (!(machine.getLevel() instanceof ServerLevel level)) {
            return;
        }
        if (machine instanceof ChemicalProcessMachine unit && !unit.isRemoved()) {
            var logic = unit.getRecipeLogic();
            boolean suspendingCore = unit == network.core() && !network.powered();
            if (logic.isWorking() && !suspendingCore && !unit.isRecipeLogicAvailable()) {
                // Keep the in-flight batch and its inputs. A status change also updates GTM's tick subscription.
                logic.setStatus(RecipeLogic.Status.WAITING);
            } else {
                logic.updateTickSubscription();
            }
        }
        setActive(network.powered());
        for (var panel : panels) {
            panel.update(level, network);
        }
    }

    private void setActive(boolean active) {
        var machine = getMachine();
        var render = machine.getRenderState();
        if (!machine.isRemoved() && render.getValue(IS_ACTIVE) != active) {
            machine.setRenderState(render.setValue(IS_ACTIVE, active));
        }
    }

    private static ReferenceSet<ChemicalLink> collect(ChemicalLink start) {
        var visited = new ReferenceOpenHashSet<ChemicalLink>();
        var queue = new ArrayDeque<ChemicalLink>();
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
