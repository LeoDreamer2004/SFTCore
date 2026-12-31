package org.leodreamer.sftcore.integration.jade.provider;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.common.data.lang.StructureLabels;
import org.leodreamer.sftcore.common.machine.multiblock.SFTPartAbility;

import com.gregtechceu.gtceu.api.GTCEuAPI;
import com.gregtechceu.gtceu.api.block.ICoilType;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;
import com.gregtechceu.gtceu.api.multiblock.error.*;
import com.gregtechceu.gtceu.api.multiblock.util.BlockInfo;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;

import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;

import javax.annotation.ParametersAreNonnullByDefault;

import static java.util.Map.entry;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
record StructureIssue(Component message, BlockPos pos) {

    @RegisterLanguage("Component")
    private static final String COMPONENT = "sftcore.jade.structure.component";
    @RegisterLanguage("%s: %s")
    private static final String COUNT = "sftcore.jade.structure.count";
    @RegisterLanguage("%s: expected %s")
    private static final String EXPECTED = "sftcore.jade.structure.expected";
    @RegisterLanguage("Incorrect block at %s")
    private static final String WRONG_BLOCK = "sftcore.jade.structure.wrong_block";
    @RegisterLanguage("Coil mismatch: %s / %s")
    private static final String COILS = "sftcore.jade.structure.coils";
    @RegisterLanguage("Filter mismatch: %s / %s")
    private static final String FILTERS = "sftcore.jade.structure.filters";
    @RegisterLanguage("Mutually exclusive components")
    private static final String EXCLUSIVE = "sftcore.jade.structure.exclusive";
    @RegisterLanguage("Energy Hatch")
    private static final String INPUT_ENERGY = "sftcore.jade.structure.input_energy";
    @RegisterLanguage("Dynamo Hatch")
    private static final String OUTPUT_ENERGY = "sftcore.jade.structure.output_energy";
    @RegisterLanguage("Input Bus")
    private static final String IMPORT_ITEMS = "sftcore.jade.structure.import_items";
    @RegisterLanguage("Output Bus")
    private static final String EXPORT_ITEMS = "sftcore.jade.structure.export_items";
    @RegisterLanguage("Input Hatch")
    private static final String IMPORT_FLUIDS = "sftcore.jade.structure.import_fluids";
    @RegisterLanguage("Output Hatch")
    private static final String EXPORT_FLUIDS = "sftcore.jade.structure.export_fluids";
    @RegisterLanguage("Parallel Control Hatch")
    private static final String PARALLEL_HATCH = "sftcore.jade.structure.parallel_hatch";
    @RegisterLanguage("Steam Hatch")
    private static final String STEAM = "sftcore.jade.structure.steam";
    @RegisterLanguage("Kinetic Input Hatch")
    private static final String INPUT_KINETIC = "sftcore.jade.structure.input_kinetic";
    @RegisterLanguage("Chemical Input Hatch")
    private static final String IMPORT_CHEMICALS = "sftcore.jade.structure.import_chemicals";
    @RegisterLanguage("Chemical Output Hatch")
    private static final String EXPORT_CHEMICALS = "sftcore.jade.structure.export_chemicals";

    private static final Map<PartAbility, String> PART_NAMES = Map.ofEntries(
        entry(PartAbility.INPUT_ENERGY, INPUT_ENERGY),
        entry(PartAbility.OUTPUT_ENERGY, OUTPUT_ENERGY),
        entry(PartAbility.IMPORT_ITEMS, IMPORT_ITEMS),
        entry(PartAbility.EXPORT_ITEMS, EXPORT_ITEMS),
        entry(PartAbility.IMPORT_FLUIDS, IMPORT_FLUIDS),
        entry(PartAbility.EXPORT_FLUIDS, EXPORT_FLUIDS),
        entry(PartAbility.MAINTENANCE, "machine.gtceu.maintenance_hatch"),
        entry(PartAbility.MUFFLER, StructureLabels.MUFFLER),
        entry(PartAbility.ROTOR_HOLDER, StructureLabels.ROTOR),
        entry(PartAbility.DATA_ACCESS, "machine.gtceu.data_access_hatch"),
        entry(PartAbility.PARALLEL_HATCH, PARALLEL_HATCH),
        entry(PartAbility.STEAM, STEAM),
        entry(SFTPartAbility.INPUT_KINETIC, INPUT_KINETIC),
        entry(SFTPartAbility.IMPORT_CHEMICALS, IMPORT_CHEMICALS),
        entry(SFTPartAbility.EXPORT_CHEMICALS, EXPORT_CHEMICALS)
    );

    @Nullable
    static StructureIssue find(MultiblockControllerMachine machine) {
        var issue = select(machine.getDefaultPatternState().getErrors());
        if (issue != null) {
            return issue;
        }
        for (String name : machine.getStructureNames()) {
            if (!MultiblockControllerMachine.DEFAULT_STRUCTURE.equals(name)) {
                issue = select(machine.getPatternState(name).getErrors());
                if (issue != null) {
                    return issue;
                }
            }
        }
        return null;
    }

    @Nullable
    private static PatternError selectError(List<PatternError> errors) {
        // Failed minimum checks also append literal predicate dumps. Only show actual diagnostics.
        PatternError best = null;
        int priority = 0;
        for (var error : errors) {
            int rank = switch (error) {
                case PatternStringError text when text.component.getContents() instanceof TranslatableContents -> 5;
                case MismatchError<?> ignored -> 4;
                case SinglePredicateError ignored -> 3;
                case PatternStringError text when text.component.getString().startsWith("XOR error") -> 2;
                case BlockMatchingError ignored -> 1;
                case SimplePatternError ignored -> 1;
                case PartAbilityError ignored -> 1;
                default -> 0;
            };
            if (rank > priority) {
                best = error;
                priority = rank;
            }
        }
        return best;
    }

    @Nullable
    static StructureIssue select(List<PatternError> errors) {
        var best = selectError(errors);
        if (best == null) {
            return null;
        }
        var pos = best.pos().immutable();
        var message = switch (best) {
            case PatternStringError text -> text.component.getContents() instanceof TranslatableContents ?
                text.component : Component.translatable(EXCLUSIVE);
            case CoilMatchingError coils -> Component.translatable(
                COILS, coilName(coils.getExpected()), coilName(coils.getActual())
            );
            case FilterMatchingError filters -> Component.translatable(
                FILTERS, Component.translatable(filters.getExpected().getTranslationKey()),
                Component.translatable(filters.getActual().getTranslationKey())
            );
            case MismatchError<?> mismatch -> mismatch.lang();
            case SinglePredicateError count -> countMessage(count);
            default -> blockMessage(best, errors);
        };
        return new StructureIssue(message, pos);
    }

    private static Component coilName(ICoilType coil) {
        var block = GTCEuAPI.HEATING_COILS.get(coil);
        return block == null ? Component.literal(coil.getName()) : block.get().getName();
    }

    private static Component countMessage(SinglePredicateError error) {
        var count = switch (error.type) {
            case MIN_COUNT -> Component
                .translatable("multiblock.gtceu.pattern_error.limit_min", error.predMinCount, error.actualCount);
            case MAX_COUNT -> Component
                .translatable("multiblock.gtceu.pattern_error.limit_max", error.predMaxCount, error.actualCount);
            case MIN_LAYER_COUNT -> Component.translatable(
                "multiblock.gtceu.pattern_error.limit_layer_min", error.predMinLayerCount, error.actualCount
            );
            case MAX_LAYER_COUNT -> Component.translatable(
                "multiblock.gtceu.pattern_error.limit_layer_max", error.predMaxLayerCount, error.actualCount
            );
        };
        var subject = candidateName(error.candidates);
        return Component.translatable(COUNT, subject == null ? Component.translatable(COMPONENT) : subject, count);
    }

    private static Component blockMessage(PatternError error, List<PatternError> errors) {
        var pos = error.pos();
        // Alternative predicates at one position are choices, not separate missing hatches.
        boolean ambiguous = errors.stream().anyMatch(other -> other != error && pos.equals(other.pos()));
        var expected = ambiguous ? null : switch (error) {
            case BlockMatchingError blocks when blocks.getBlocks().size() == 1 -> blocks.getBlocks().getFirst()
                .getName();
            case SimplePatternError simple when simple.getCandidates().size() == 1 -> candidateName(
                simple.getCandidates().getFirst()
            );
            case PartAbilityError part -> partName(part);
            default -> null;
        };
        return expected == null ? Component.translatable(WRONG_BLOCK, pos.toShortString()) :
            Component.translatable(EXPECTED, pos.toShortString(), expected);
    }

    @Nullable
    private static Component partName(PartAbilityError error) {
        var ability = PartAbility.VALUES.get(error.getPartAbilityName());
        if (ability == null) {
            return null;
        }
        var key = PART_NAMES.get(ability);
        if (key != null) {
            return Component.translatable(key);
        }
        var blocks = ability.getAllBlocks();
        return blocks.size() == 1 ? blocks.iterator().next().getName() : null;
    }

    @Nullable
    private static Component candidateName(List<BlockInfo> candidates) {
        if (candidates.isEmpty()) {
            return null;
        }
        if (candidates.size() == 1) {
            return candidates.getFirst().getBlockState().getBlock().getName();
        }
        for (var entry : PART_NAMES.entrySet()) {
            if (candidates.stream().allMatch(info -> entry.getKey().isApplicable(info.getBlockState().getBlock()))) {
                return Component.translatable(entry.getValue());
            }
        }
        return null;
    }
}
