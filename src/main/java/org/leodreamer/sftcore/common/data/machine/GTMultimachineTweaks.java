package org.leodreamer.sftcore.common.data.machine;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.common.data.lang.SFTTooltipsBuilder;

import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.recipe.modifier.RecipeModifier;
import com.gregtechceu.gtceu.api.recipe.modifier.RecipeModifierList;
import com.gregtechceu.gtceu.common.data.GTRecipeModifiers;
import com.gregtechceu.gtceu.common.machine.multiblock.part.DualHatchPartMachine;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.Set;
import java.util.function.BiConsumer;

import javax.annotation.ParametersAreNonnullByDefault;

import static org.leodreamer.sftcore.common.data.recipe.SFTRecipeModifiers.*;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
public final class GTMultimachineTweaks {

    private static final Set<String> HALF_PERFECT = Set.of(
        "assembly_line", "implosion_compressor", "pyrolyse_oven", "vacuum_freezer"
    );
    private static final Set<String> PERFECT = Set.of("large_chemical_reactor");
    private static final Set<String> GCYM = Set.of(
        "large_arc_smelter", "large_assembler", "large_autoclave", "large_brewer", "large_centrifuge",
        "large_chemical_bath", "large_circuit_assembler", "large_cutter", "large_distillery", "large_electrolyzer",
        "large_electromagnet", "large_engraving_laser", "large_extractor", "large_extruder", "large_maceration_tower",
        "large_material_press", "large_mixer", "large_packer", "large_sifting_funnel", "large_solidifier",
        "large_wiremill", "mega_vacuum_freezer"
    );

    @RegisterLanguage("Allows to run up to 16 recipes in parallel")
    static final String PARALLEL_MK5 = "gtceu.machine.parallel_hatch_mk5.tooltip";
    @RegisterLanguage("Allows to run up to 64 recipes in parallel")
    static final String PARALLEL_MK6 = "gtceu.machine.parallel_hatch_mk6.tooltip";
    @RegisterLanguage("Allows to run up to 256 recipes in parallel")
    static final String PARALLEL_MK7 = "gtceu.machine.parallel_hatch_mk7.tooltip";
    @RegisterLanguage("Allows to run up to 1024 recipes in parallel")
    static final String PARALLEL_MK8 = "gtceu.machine.parallel_hatch_mk8.tooltip";

    private GTMultimachineTweaks() {}

    public static void apply(ResourceLocation id, MachineDefinition.Properties properties) {
        String name = id.getPath();
        if (name.endsWith("_parallel_hatch")) {
            // parrel hatch
            appendTooltip(properties, (stack, lines) -> {
                replaceTooltip(
                    lines, "gtceu.part_sharing.disabled", Component.translatable("gtceu.part_sharing.enabled")
                );
                SFTTooltipsBuilder.of()
                    .modifiedBySFT().addTo(lines);
            });
        } else if (name.endsWith("_dual_input_hatch") || name.endsWith("_dual_output_hatch")) {
            // dual input/output hatch
            int tier = properties.tier();
            appendTooltip(properties, (stack, lines) -> {
                replaceTooltip(
                    lines, "gtceu.universal.tooltip.item_storage_capacity",
                    Component.translatable("gtceu.universal.tooltip.item_storage_capacity", tier * tier)
                );
                replaceTooltip(
                    lines, "gtceu.universal.tooltip.fluid_storage_capacity_mult",
                    Component.translatable(
                        "gtceu.universal.tooltip.fluid_storage_capacity_mult", tier,
                        DualHatchPartMachine.getTankCapacity(DualHatchPartMachine.INITIAL_TANK_CAPACITY, tier)
                    )
                );
                SFTTooltipsBuilder.of()
                    .modifiedBySFT().addTo(lines);
            });
        } else if (HALF_PERFECT.contains(name)) {
            modifiers(properties, OC_HALF_PERFECT, GTRecipeModifiers.BATCH_MODE);
            appendTooltip(
                properties, (stack, lines) -> SFTTooltipsBuilder.of()
                    .halfPerfectOverlock().addTo(lines)
            );
        } else if (PERFECT.contains(name)) {
            appendTooltip(
                properties, (stack, lines) -> SFTTooltipsBuilder.of()
                    .perfectOverlock().addTo(lines)
            );
        } else if (GCYM.contains(name)) {
            modifiers(
                properties, GTRecipeModifiers.PARALLEL_HATCH, OC_HALF_PERFECT_SUBTICK,
                GCYM_MACHINE_REDUCE, GTRecipeModifiers.BATCH_MODE
            );
            appendTooltip(
                properties, (stack, lines) -> SFTTooltipsBuilder.of()
                    .gcymReduce()
                    .halfPerfectOverlock()
                    .modifiedBySFT().addTo(lines)
            );
        } else if ("rotary_hearth_furnace".equals(name)) {
            modifiers(
                properties, GTRecipeModifiers.PARALLEL_HATCH, GTRecipeModifiers::ebfOverclock,
                GCYM_MACHINE_REDUCE, MEGA_COIL_MACHINE_REDUCE, GTRecipeModifiers.BATCH_MODE
            );
            appendTooltip(
                properties, (stack, lines) -> SFTTooltipsBuilder.of()
                    .energyMultiplier(GCYM_EUT_MULTIPLIER)
                    .timeMultiplier(GCYM_DURATION_MULTIPLIER)
                    .megaReduceWithCoil()
                    .modifiedBySFT().addTo(lines)
            );
        }
    }

    private static void modifiers(MachineDefinition.Properties properties, RecipeModifier... modifiers) {
        properties.recipeModifier(
            new RecipeModifierList(
                new RecipeModifierList(modifiers), GTRecipeModifiers.SPOILAGE_TRANSFER
            )
        );
    }

    private static void appendTooltip(
        MachineDefinition.Properties properties,
        BiConsumer<ItemStack, List<Component>> extra
    ) {
        var original = properties.tooltipBuilder();
        properties.tooltipBuilder(original == null ? extra : original.andThen(extra));
    }

    private static void replaceTooltip(List<Component> lines, String key, Component replacement) {
        for (var iterator = lines.listIterator(); iterator.hasNext();) {
            if (
                iterator.next().getContents() instanceof TranslatableContents contents && key.equals(contents.getKey())
            ) {
                iterator.set(replacement);
            }
        }
    }
}
