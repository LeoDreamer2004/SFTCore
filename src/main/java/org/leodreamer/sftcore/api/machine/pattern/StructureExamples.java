package org.leodreamer.sftcore.api.machine.pattern;

import org.leodreamer.sftcore.common.data.SFTBlocks;
import org.leodreamer.sftcore.common.data.machine.SFTMultiMachines;
import org.leodreamer.sftcore.common.data.machine.misc.SFTMagneticMachines;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.block.MetaMachineBlock;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;
import com.gregtechceu.gtceu.api.multiblock.MultiPredicate;
import com.gregtechceu.gtceu.api.multiblock.util.BlockInfo;
import com.gregtechceu.gtceu.api.multiblock.util.RelativeDirection;
import com.gregtechceu.gtceu.common.block.BatteryBlock;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.machines.GCYMMachines;
import com.gregtechceu.gtceu.common.data.machines.GTMultiMachines;
import com.gregtechceu.gtceu.common.data.machines.GTResearchMachines;
import com.gregtechceu.gtceu.common.mui.multipreview.MultiblockSchemaInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import it.unimi.dsi.fastutil.ints.IntIntPair;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

/** Complete GTM's sample layouts before JEI counts or renders them. Never change the shared pattern. */
final class StructureExamples {

    private StructureExamples() {}

    static IntIntPair bounds(MultiblockMachineDefinition machine, RelativeDirection direction, IntIntPair range) {
        if (machine != GTMultiMachines.CHARCOAL_PILE_IGNITER.get()) {
            return range;
        }
        // The floor scan starts one block below the igniter. The wall scan stops at the radius itself.
        int offset = switch (direction) {
            case DOWN -> 1;
            case LEFT, RIGHT, FRONT, BACK -> -1;
            case UP -> 0;
        };
        return IntIntPair.of(range.leftInt() + offset, range.rightInt() + offset);
    }

    static int minimum(MultiblockSchemaInfo info, RelativeDirection direction, int minimum) {
        // The monitor needs two rows and columns. Either side of the controller can supply the extra cell.
        if (
            info.getDefinition() == GTMultiMachines.CENTRAL_MONITOR.get() &&
                info.getUserDimensions().getInt(direction.oppositeOrdinal()) == 0
        ) {
            return Math.max(1, minimum);
        }
        return minimum;
    }

    static void complete(StructurePlan plan, MultiblockSchemaInfo info) {
        var machine = info.getDefinition();
        var blocks = info.getStructureBlocks();
        if (machine == GTMultiMachines.DISTILLATION_TOWER.get() || machine == GCYMMachines.LARGE_DISTILLERY.get()) {
            distillation(plan, info);
        } else if (
            machine == SFTMagneticMachines.SUPERCONDUCTING_MAGNETIC_HALL.get() ||
                machine == SFTMagneticMachines.ADIABATIC_DEMAGNETIZATION_REFRIGERATOR.get() ||
                machine == SFTMagneticMachines.CONTAINERLESS_LEVITATION_SMELTER.get() ||
                machine == SFTMultiMachines.PULSED_PHASE_TRANSITION_CHAMBER.get()
        ) {
            // Show practical hatches without restricting the pattern.
            var hatches = List.of(
                GTMachines.ENERGY_INPUT_HATCH, GTMachines.ITEM_IMPORT_BUS, GTMachines.ITEM_EXPORT_BUS,
                GTMachines.FLUID_IMPORT_HATCH, GTMachines.FLUID_EXPORT_HATCH
            );
            boolean hall = machine == SFTMagneticMachines.SUPERCONDUCTING_MAGNETIC_HALL.get();
            blocks.replaceAll((pos, block) -> {
                if (info.getUserGlobalBlockPreferences().containsKey(pos)) {
                    return block;
                }
                var state = block.getBlockState();
                if (hall && (state.is(Blocks.IRON_DOOR) || state.is(SFTBlocks.FIELD_DISPLAY_BLOCK.get()))) {
                    var direction = state.is(SFTBlocks.FIELD_DISPLAY_BLOCK.get()) ? plan.front.getOpposite() :
                        plan.front;
                    return BlockInfo.fromBlockState(state.setValue(BlockStateProperties.HORIZONTAL_FACING, direction));
                }
                if (!(state.getBlock() instanceof MetaMachineBlock)) {
                    return block;
                }
                for (var family : hatches) {
                    if (state.is(family[GTValues.ULV].getBlock()) && family[GTValues.UEV] != null) {
                        block = BlockInfo.fromBlockState(family[GTValues.UEV].getBlock().withPropertiesOf(state));
                        break;
                    }
                }
                if (!hall) {
                    return block;
                }
                return facing(
                    block, state.is(SFTMagneticMachines.MAGNETIC_CONTROL_HATCH.getBlock()) ?
                        plan.front.getOpposite() : plan.front
                );
            });
        } else if (machine == SFTMultiMachines.ADVANCED_ASSEMBLY_LINE.get()) {
            // The line has one fluid port for up to four recipe fluids. Keep manual choices intact.
            blocks.replaceAll((pos, block) -> {
                if (info.getUserGlobalBlockPreferences().containsKey(pos)) {
                    return block;
                }
                var state = block.getBlockState();
                if (state.is(GTMachines.FLUID_IMPORT_HATCH[GTValues.ULV].getBlock())) {
                    return facing(
                        BlockInfo.fromBlock(GTMachines.FLUID_IMPORT_HATCH_4X[GTValues.IV].getBlock()), Direction.UP
                    );
                }
                if (state.is(GTMachines.ENERGY_INPUT_HATCH[GTValues.ULV].getBlock())) {
                    return facing(
                        BlockInfo.fromBlock(GTMachines.ENERGY_INPUT_HATCH[GTValues.UV].getBlock()), Direction.UP
                    );
                }
                return block;
            });
        } else if (machine == GTMultiMachines.POWER_SUBSTATION.get()) {
            prefer(
                plan, blocks, state -> state.getBlock() instanceof BatteryBlock battery &&
                    battery.getData().getCapacity() == 0,
                state -> state.getBlock() instanceof BatteryBlock battery &&
                    battery.getData().getCapacity() > 0
            );
        } else if (machine == GTMultiMachines.CHARCOAL_PILE_IGNITER.get()) {
            prefer(plan, blocks, BlockState::isAir, state -> state.is(BlockTags.LOGS_THAT_BURN));
        } else if (machine == GTResearchMachines.RESEARCH_STATION.get()) {
            var holder = GTResearchMachines.OBJECT_HOLDER.getBlock();
            blocks.replaceAll(
                (pos, block) -> block.getBlockState().is(holder) ?
                    facing(block, plan.front.getOpposite()) : block
            );
        }
    }

    private static void distillation(StructurePlan plan, MultiblockSchemaInfo info) {
        var blocks = info.getStructureBlocks();
        var machine = info.getDefinition();
        var casing = machine.getAppearance().get().getBlock();
        var outlets = new IntOpenHashSet();
        var missing = new ArrayList<>(
            List.of(PartAbility.INPUT_ENERGY, PartAbility.MAINTENANCE, PartAbility.IMPORT_FLUIDS)
        );
        BlockPos controller = null;
        for (var entry : blocks.entrySet()) {
            var state = entry.getValue().getBlockState();
            if (state.is(machine.getBlock())) {
                controller = entry.getKey();
            } else if (!state.is(casing) && !state.isAir()) {
                missing.removeIf(ability -> ability.isApplicable(state.getBlock()));
                if (PartAbility.EXPORT_FLUIDS.isApplicable(state.getBlock())) {
                    outlets.add(entry.getKey().getY());
                }
            }
        }
        if (controller == null) {
            return;
        }

        // GTM sets only a per-layer maximum, but the controller rejects towers without any output.
        // Follow the Ponder example, with one port above the controller on each eligible layer.
        for (var pos = controller.above(); blocks.containsKey(pos); pos = pos.above()) {
            if (!outlets.contains(pos.getY()) && blocks.get(pos).getBlockState().is(casing)) {
                install(plan, blocks, pos, PartAbility.EXPORT_FLUIDS_1X);
            }
        }

        // The large distillery's casing minimum can consume every base slot before GTM gets to the hatches.
        if (missing.isEmpty()) {
            return;
        }
        var axis = plan.front.getAxis();
        int face = controller.get(axis);
        int base = controller.getY();
        var slots = blocks.keySet().stream()
            .filter(pos -> pos.getY() <= base && pos.get(axis) == face)
            .sorted().toList();
        for (var ability : missing) {
            for (var pos : slots) {
                if (blocks.get(pos).getBlockState().is(casing) && install(plan, blocks, pos, ability)) {
                    break;
                }
            }
        }
    }

    private static boolean install(
        StructurePlan plan, Map<BlockPos, BlockInfo> blocks, BlockPos pos, PartAbility ability
    ) {
        var rule = plan.ruleAt(pos);
        // Dual hatches can appear before the ordinary input in the item bus alternatives.
        var candidate = ability == PartAbility.IMPORT_FLUIDS ?
            find(rule, state -> PartAbility.IMPORT_FLUIDS_1X.isApplicable(state.getBlock())) : null;
        if (candidate == null) {
            candidate = find(rule, state -> ability.isApplicable(state.getBlock()));
        }
        if (candidate == null) {
            return false;
        }
        blocks.put(pos, facing(candidate, plan.front));
        return true;
    }

    private static BlockInfo facing(BlockInfo block, Direction direction) {
        var state = block.getBlockState();
        if (state.getBlock() instanceof MetaMachineBlock machine && machine.getRotationState().test(direction)) {
            return BlockInfo.fromBlockState(state.setValue(machine.getRotationState().property, direction));
        }
        return block;
    }

    private static void prefer(
        StructurePlan plan, Map<BlockPos, BlockInfo> blocks, Predicate<BlockState> replace,
        Predicate<BlockState> preferred
    ) {
        var choices = new IdentityHashMap<MultiPredicate, BlockInfo>();
        blocks.replaceAll((pos, block) -> {
            if (!replace.test(block.getBlockState())) {
                return block;
            }
            var rule = plan.ruleAt(pos);
            var choice = choices.computeIfAbsent(rule, key -> find(key, preferred));
            return choice == null ? block : choice;
        });
    }

    @Nullable
    private static BlockInfo find(@Nullable MultiPredicate rule, Predicate<BlockState> matches) {
        if (rule == null) {
            return null;
        }
        for (var group : rule.getCandidates()) {
            for (var candidate : group) {
                if (matches.test(candidate.getBlockState())) {
                    return candidate;
                }
            }
        }
        return null;
    }
}
