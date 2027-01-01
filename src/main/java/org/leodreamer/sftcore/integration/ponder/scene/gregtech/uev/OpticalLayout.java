package org.leodreamer.sftcore.integration.ponder.scene.gregtech.uev;

import org.leodreamer.sftcore.api.machine.pattern.RelativeBlockInfo;
import org.leodreamer.sftcore.api.machine.pattern.StructurePlan;
import org.leodreamer.sftcore.common.block.OpticalComponentBlock;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.block.MetaMachineBlock;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;
import com.gregtechceu.gtceu.api.multiblock.util.PatternOrientation;
import com.gregtechceu.gtceu.api.multiblock.util.RelativeDirection;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.config.ConfigHolder;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;

import static net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING;
import static org.leodreamer.sftcore.common.data.SFTBlocks.CLEANROOM_LITHOGRAPHY_CASING;
import static org.leodreamer.sftcore.common.data.machine.misc.SFTChemicalMachines.CHEMICAL_CONTROL_CORE;
import static org.leodreamer.sftcore.common.data.machine.misc.SFTOpticalMachines.*;

/** The JEI layout, with the ports used in each experiment brought to the front service row. */
class OpticalLayout {

    final Map<BlockPos, BlockState> blocks = new TreeMap<>();
    final BlockPos controller;
    final Direction front;

    OpticalLayout(MultiblockMachineDefinition machine, BlockPos controller, Direction front) {
        this.controller = controller;
        this.front = front;
        var plan = Objects.requireNonNull(StructurePlan.create(machine)).facing(front);
        var preview = plan.populate().getStructureBlocks();
        var delta = controller.subtract(plan.controllerPos());
        var orientation = new PatternOrientation(front, Direction.UP, false);
        var service = new ArrayList<BlockPos>();
        preview.forEach((local, info) -> {
            var pos = local.offset(delta);
            var state = info.getBlockState();
            if (pos.equals(controller)) {
                state = facing(machine.getBlock(), front);
            } else if (machine != CHEMICAL_CONTROL_CORE.get()) {
                var symbol = plan.symbolAt(local);
                if (symbol == null) {
                    return;
                }
                if (symbol == 'M') {
                    service.add(pos);
                    state = machine.getAppearance().get();
                } else if (machine == ACTIVE_BEAM_SPLITTER.get() && symbol == 'P') {
                    state = CLEANROOM_LITHOGRAPHY_CASING.getDefaultState();
                } else if (machine == MASTER_OSCILLATOR_LASER.get() && symbol == 'W') {
                    state = CLEANROOM_LITHOGRAPHY_CASING.getDefaultState();
                } else if (machine == PHOTOCHEMICAL_REACTION_MODULE.get()) {
                    state = switch (symbol) {
                        case 'E' -> facing(GTMachines.ENERGY_INPUT_HATCH[GTValues.UHV].getBlock(), front);
                        case 'i' -> facing(GTMachines.ITEM_IMPORT_BUS[GTValues.UV].getBlock(), front);
                        case 'o' -> facing(GTMachines.ITEM_EXPORT_BUS[GTValues.UV].getBlock(), front);
                        case 'u' -> facing(GTMachines.FLUID_IMPORT_HATCH[GTValues.UV].getBlock(), front);
                        case 'v' -> facing(GTMachines.FLUID_EXPORT_HATCH[GTValues.UV].getBlock(), front);
                        default -> state;
                    };
                }
                if (state.getBlock() instanceof OpticalComponentBlock) {
                    state = state.setValue(FACING, front);
                } else if (
                    state.is(INPUT_PORT.getBlock()) || state.is(OUTPUT_PORT.getBlock()) ||
                        state.is(OPTICAL_MONITOR.getBlock())
                ) {
                    var rule = plan.pattern.getPredicates().get(symbol.charValue());
                    var candidate = rule.predicates().getFirst().getCandidates().getFirst();
                    if (candidate instanceof RelativeBlockInfo relative) {
                        state = relative.orientation(orientation).apply(state);
                    }
                }
            }
            blocks.put(pos, state);
        });
        if (!service.isEmpty()) {
            install(machine, service);
        }
    }

    private void install(MultiblockMachineDefinition machine, List<BlockPos> service) {
        var depth = RelativeDirection.BACK.getPosSorter(front, Direction.UP, false);
        var right = RelativeDirection.RIGHT.getPosSorter(front, Direction.UP, false);
        service.sort(Comparator.comparingInt(depth).thenComparingDouble(controller::distSqr).thenComparingInt(right));
        var parts = new ArrayList<MetaMachineBlock>();
        if (machine != PHOTOCHEMICAL_REACTION_MODULE.get()) {
            if (machine != LASER_ZONE_REFINER.get()) {
                parts.add(GTMachines.ENERGY_INPUT_HATCH[GTValues.UHV].getBlock());
            }
            if (machine == MASTER_OSCILLATOR_LASER.get()) {
                parts.add(GTMachines.FLUID_IMPORT_HATCH[GTValues.UV].getBlock());
            } else if (machine != ACTIVE_BEAM_SPLITTER.get() && machine != FREQUENCY_CONVERSION_TOWER.get()) {
                if (machine == PROJECTION_STEPPER.get()) {
                    parts.add(MASK_HATCH.getBlock());
                }
                parts.add(GTMachines.ITEM_IMPORT_BUS[GTValues.UV].getBlock());
                parts.add(GTMachines.ITEM_EXPORT_BUS[GTValues.UV].getBlock());
                if (machine == PROJECTION_STEPPER.get()) {
                    parts.add(GTMachines.FLUID_IMPORT_HATCH[GTValues.UV].getBlock());
                }
            }
        }
        if (ConfigHolder.INSTANCE.machines.enableMaintenance) {
            parts.add(GTMachines.AUTO_MAINTENANCE_HATCH.getBlock());
        }
        for (var part : parts) {
            var pos = service.removeFirst();
            var side = blocks.containsKey(pos.relative(front)) ? front.getOpposite() : front;
            if (blocks.containsKey(pos.relative(side))) {
                side = right.applyAsInt(pos.subtract(controller)) > 0 ?
                    front.getClockWise() : front.getCounterClockWise();
            }
            blocks.put(pos, facing(part, side));
        }
    }

    static BlockState facing(MetaMachineBlock machine, Direction facing) {
        return machine.defaultBlockState().setValue(machine.getRotationState().property, facing);
    }

    void replace(BlockPos pos, BlockState state) {
        blocks.put(pos, state);
    }

    void energyTier(int tier) {
        var pos = energy();
        replace(pos, facing(GTMachines.ENERGY_INPUT_HATCH[tier].getBlock(), facing(pos)));
    }

    void port(BlockPos pos, Direction side, boolean input) {
        replace(pos, facing((input ? INPUT_PORT : OUTPUT_PORT).getBlock(), side));
    }

    Direction facing(BlockPos pos) {
        return blocks.get(pos).getValue(FACING);
    }

    List<BlockPos> positions(Block block) {
        return blocks.entrySet().stream().filter(entry -> entry.getValue().is(block))
            .map(Map.Entry::getKey).toList();
    }

    BlockPos controller() {
        return controller;
    }

    BlockPos input() {
        return input(0);
    }

    BlockPos input(int index) {
        return positions(INPUT_PORT.getBlock()).get(index);
    }

    BlockPos output() {
        return positions(OUTPUT_PORT.getBlock()).getFirst();
    }

    BlockPos monitor() {
        return positions(OPTICAL_MONITOR.getBlock()).getFirst();
    }

    BlockPos energy() {
        return blocks.entrySet().stream()
            .filter(e -> PartAbility.INPUT_ENERGY.isApplicable(e.getValue().getBlock()))
            .findFirst().orElseThrow().getKey();
    }

    BlockPos mask() {
        return positions(MASK_HATCH.getBlock()).getFirst();
    }

    BlockPos itemsIn() {
        return positions(GTMachines.ITEM_IMPORT_BUS[GTValues.UV].getBlock()).getFirst();
    }

    BlockPos itemsOut() {
        return positions(GTMachines.ITEM_EXPORT_BUS[GTValues.UV].getBlock()).getFirst();
    }

    BlockPos fluidsIn() {
        return positions(GTMachines.FLUID_IMPORT_HATCH[GTValues.UV].getBlock()).getFirst();
    }

    BlockPos fluidsOut() {
        return positions(GTMachines.FLUID_EXPORT_HATCH[GTValues.UV].getBlock()).getFirst();
    }
}
