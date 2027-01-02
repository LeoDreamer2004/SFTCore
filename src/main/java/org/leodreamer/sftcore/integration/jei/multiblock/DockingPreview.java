package org.leodreamer.sftcore.integration.jei.multiblock;

import org.leodreamer.sftcore.api.machine.modular.ModularLink;
import org.leodreamer.sftcore.api.machine.pattern.StructurePlan;

import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.multiblock.util.BlockInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;

import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;
import static org.leodreamer.sftcore.common.data.SFTBlocks.CHEMICAL_DOCKING_PORT;
import static org.leodreamer.sftcore.common.data.machine.misc.SFTChemicalMachines.*;
import static org.leodreamer.sftcore.common.data.machine.misc.SFTOpticalMachines.PHOTOCHEMICAL_REACTION_MODULE;

/** One optional attachment per page. Only the core is context, never another required module. */
record DockingPreview(Block port, List<MultiblockMachineDefinition> machines) {

    private static final DockingPreview CHEMICAL = new DockingPreview(
        CHEMICAL_DOCKING_PORT.get(), List.of(
            CHEMICAL_CONTROL_CORE.get(), CHEMICAL_JUNCTION_MODULE.get(), CHEMICAL_RESEARCH_MODULE.get(),
            MOLECULAR_COUPLING_MODULE.get(), MOLECULAR_CLEAVAGE_MODULE.get(), GROUP_SUBSTITUTION_MODULE.get(),
            MOLECULAR_CYCLIZATION_MODULE.get(), POLYMERIZATION_MODULE.get(), PHOTOCHEMICAL_REACTION_MODULE.get(),
            INTEGRATED_CHEMICAL_MODULE.get(), AUTOMATED_CATALYST_MODULE.get()
        )
    );

    @Nullable
    static DockingPreview find(MultiblockMachineDefinition machine) {
        return CHEMICAL.machines.contains(machine) ? CHEMICAL : null;
    }

    StructureIndex build(int index) {
        var core = Objects.requireNonNull(StructurePlan.create(machines.getFirst()));
        var base = core.populate().getStructureBlocks();
        var side = core.front.getCounterClockWise();
        var socket = locate(base, side);
        if (index == 0) {
            return new StructureIndex(core, base, Map.of());
        }
        var module = Objects.requireNonNull(StructurePlan.create(machines.get(index))).facing(side);
        var blocks = module.populate().getStructureBlocks();
        var inlet = locate(blocks, side.getOpposite());
        // A module may dock through a side port instead of the rear of its controller.
        for (int turn = 1; inlet == null && turn < 4; turn++) {
            module = module.facing(module.front.getClockWise());
            blocks = module.populate().getStructureBlocks();
            inlet = locate(blocks, side.getOpposite());
        }
        // Never include the core in the order, even if a future port layout cannot be placed.
        if (socket == null || inlet == null) {
            return new StructureIndex(module, blocks, Map.of());
        }
        var offset = inlet.relative(side.getOpposite()).subtract(socket);
        var context = new HashMap<BlockPos, BlockInfo>();
        for (var cell : base.entrySet()) {
            var target = cell.getKey().offset(offset);
            if (blocks.containsKey(target)) {
                return new StructureIndex(module, blocks, Map.of());
            }
            context.put(target, cell.getValue());
        }
        return new StructureIndex(module, blocks, context);
    }

    @Nullable
    private BlockPos locate(Map<BlockPos, BlockInfo> blocks, Direction side) {
        BlockPos found = null;
        for (var entry : blocks.entrySet()) {
            var state = entry.getValue().getBlockState();
            if (!state.is(port)) {
                continue;
            }
            var pos = entry.getKey();
            var face = ModularLink.exposedSide(pos, blocks::containsKey);
            if (face == side) {
                found = pos;
            }
            if (face != null && state.hasProperty(HORIZONTAL_FACING)) {
                entry.setValue(entry.getValue().withBlockState(state.setValue(HORIZONTAL_FACING, face)));
            }
        }
        return found;
    }
}
