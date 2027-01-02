package org.leodreamer.sftcore.integration.ponder.scene.gregtech.uiv;

import org.leodreamer.sftcore.api.machine.expandable.ExpandablePattern;
import org.leodreamer.sftcore.api.machine.modular.ModularLink;
import org.leodreamer.sftcore.api.machine.pattern.StructurePlan;
import org.leodreamer.sftcore.integration.ponder.api.SFTSceneBuilder;

import com.gregtechceu.gtceu.api.block.MetaMachineBlock;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MachineEntry;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.function.Predicate;

/** Use the preview layout and the machine's own docking centres, including the off-centre rim markers. */
final class SpaceAssembly {

    private final Map<BlockPos, BlockState> blocks = new TreeMap<>();
    private final Map<Direction, BlockPos> sockets = new EnumMap<>(Direction.class);
    private final BoundingBox bounds;
    private final BlockPos controller;
    private final BlockState casing;
    private BlockPos offset;

    SpaceAssembly(MachineEntry<MultiblockMachineDefinition> machine, BlockPos base) {
        this(machine, base, Direction.SOUTH, false);
    }

    SpaceAssembly(MachineEntry<MultiblockMachineDefinition> machine, BlockPos base, Direction front, boolean upgraded) {
        var plan = Objects.requireNonNull(StructurePlan.create(machine.get()));
        if (upgraded && plan.pattern instanceof ExpandablePattern expansion) {
            plan = new StructurePlan(machine.get(), expansion.getLevels().getLast(), List.of());
        }
        var layout = plan.facing(front);
        var preview = layout.populate().getStructureBlocks();
        bounds = BoundingBox.encapsulatingPositions(preview.keySet()).orElseThrow();
        controller = layout.controllerPos();
        casing = machine.get().getAppearance().get();
        offset = base.subtract(bounds.getCenter().atY(bounds.minY()));
        preview.forEach((pos, info) -> {
            var state = info.getBlockState();
            if (state.getBlock() instanceof ModularLink.DockingFrame) {
                var port = ModularLink.resolvePort(pos, state, layout.orientation, preview::containsKey);
                if (port != null) {
                    sockets.put(port.side(), port.center());
                }
            }
            if (state.getBlock() instanceof MetaMachineBlock) {
                var symbol = layout.symbolAt(pos);
                if (symbol != null && (symbol == 'W' || symbol == 'b')) {
                    state = casing;
                }
            }
            blocks.put(pos, state);
        });
    }

    BlockPos controller() {
        return controller.offset(offset);
    }

    BlockPos socket(Direction side) {
        return Objects.requireNonNull(sockets.get(side), side::getName).offset(offset);
    }

    BlockPos find(Block block) {
        return find(state -> state.is(block));
    }

    BlockPos find(Predicate<BlockState> match) {
        return blocks.entrySet().stream().filter(entry -> match.test(entry.getValue()))
            .findFirst().orElseThrow().getKey().offset(offset);
    }

    void hatch(BlockPos pos, MetaMachineBlock block, Direction face) {
        var old = blocks.get(pos.subtract(offset));
        if (old == null || !old.is(casing.getBlock())) {
            throw new IllegalStateException("Unexpected Ponder hatch at " + pos + ": " + old + " for " + block);
        }
        blocks.put(pos.subtract(offset), block.defaultBlockState().setValue(block.getRotationState().property, face));
    }

    SpaceAssembly attach(MachineEntry<MultiblockMachineDefinition> child, Direction side) {
        var module = new SpaceAssembly(child, BlockPos.ZERO, side, false);
        module.offset = socket(side).relative(side).subtract(module.sockets.get(side.getOpposite()));
        return module;
    }

    Selection body(SceneBuildingUtil util) {
        return util.select().fromTo(
            new BlockPos(bounds.minX(), bounds.minY(), bounds.minZ()).offset(offset),
            new BlockPos(bounds.maxX(), bounds.maxY(), bounds.maxZ()).offset(offset)
        );
    }

    Selection upperDeck(SceneBuildingUtil util) {
        return util.select().fromTo(
            new BlockPos(bounds.minX(), controller.getY() + 2, bounds.minZ()).offset(offset),
            new BlockPos(bounds.maxX(), bounds.maxY(), bounds.maxZ()).offset(offset)
        );
    }

    void place(SFTSceneBuilder scene) {
        scene.addInstruction(
            ponder -> blocks.forEach((pos, state) -> ponder.getWorld().setBlockAndUpdate(pos.offset(offset), state))
        );
    }
}
