package org.leodreamer.sftcore.common.data.machine;

import org.leodreamer.sftcore.common.data.lang.GTMRewriteTooltips;
import org.leodreamer.sftcore.common.data.lang.SFTTooltipsBuilder;

import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.recipe.modifier.RecipeModifier;
import com.gregtechceu.gtceu.api.recipe.modifier.RecipeModifierList;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MachineEntry;
import com.gregtechceu.gtceu.common.data.GTRecipeModifiers;
import com.gregtechceu.gtceu.common.data.machines.GCYMMachines;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.resources.ResourceLocation;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

import javax.annotation.ParametersAreNonnullByDefault;

import static com.gregtechceu.gtceu.api.item.spoilage.SpoilUtils.*;
import static com.gregtechceu.gtceu.api.machine.MachineDefinition.*;
import static com.gregtechceu.gtceu.common.data.GTMachines.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeModifiers.*;
import static com.gregtechceu.gtceu.common.data.machines.GCYMMachines.*;
import static com.gregtechceu.gtceu.common.data.machines.GTAEMachines.*;
import static com.gregtechceu.gtceu.common.data.machines.GTMultiMachines.*;
import static org.apache.commons.lang3.ArrayUtils.*;
import static org.leodreamer.sftcore.common.data.SFTMachines.*;
import static org.leodreamer.sftcore.common.data.lang.SFTTooltipsBuilder.*;
import static org.leodreamer.sftcore.common.data.recipe.SFTRecipeModifiers.*;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class GTMultimachineTweaks {

    private static final Map<ResourceLocation, Consumer<Properties>> TWEAKS = new HashMap<>();

    static {
        register(GTMRewriteTooltips::parallelHatch, GCYMMachines.PARALLEL_HATCH);
        register(GTMRewriteTooltips::dualHatch, DUAL_IMPORT_HATCH);
        register(GTMRewriteTooltips::dualHatch, DUAL_EXPORT_HATCH);
        register(GTMRewriteTooltips::patternBuffer, ME_PATTERN_BUFFER);
        register(of().optimizedMEOutput()::addTo, ITEM_EXPORT_BUS_ME, FLUID_EXPORT_HATCH_ME);
        register(GTMRewriteTooltips::steamMiner, STEAM_MINER.first(), STEAM_MINER.second());
        register(of().perfectOverlock()::addTo, LARGE_CHEMICAL_REACTOR);

        // Keep batch mode on the assembly line with standard overclocking.
        register(processing(of(), OC_NON_PERFECT), ASSEMBLY_LINE);
        register(processing(of().halfPerfectOverlock(), OC_HALF_PERFECT), IMPLOSION_COMPRESSOR, PYROLYSE_OVEN);

        var large = processing(
            of().gcymReduce().halfPerfectOverlock(),
            GTRecipeModifiers.PARALLEL_HATCH, OC_HALF_PERFECT_SUBTICK, GCYM_MACHINE_REDUCE
        );
        LARGE_GCYM_MACHINES.forEach(machine -> register(large, machine));
        register(large, MEGA_VACUUM_FREEZER);

        register(
            processing(
                of().gcymReduce().megaReduceWithCoil(),
                GTRecipeModifiers.PARALLEL_HATCH, GTRecipeModifiers::ebfOverclock,
                GCYM_MACHINE_REDUCE, MEGA_COIL_MACHINE_REDUCE
            ),
            ROTARY_HEARTH_FURNACE
        );
    }

    private GTMultimachineTweaks() {}

    private static void register(Consumer<Properties> tweak, MachineEntry<?>... machines) {
        for (var machine : machines) {
            // Tiered machine arrays have gaps. Only the ID is available while definitions are being built.
            if (machine != null) {
                TWEAKS.put(machine.getId(), tweak);
            }
        }
    }

    private static Consumer<Properties> processing(SFTTooltipsBuilder tooltips, RecipeModifier... modifiers) {
        var pipeline = new RecipeModifierList(
            spoilageEnabled() ? addAll(modifiers, BATCH_MODE, SPOILAGE_TRANSFER) : add(modifiers, BATCH_MODE)
        );
        tooltips.modifiedBySFT();
        return properties -> {
            properties.recipeModifier(pipeline);
            tooltips.addTo(properties);
        };
    }

    public static void apply(ResourceLocation id, Properties properties) {
        if (properties instanceof MultiblockMachineDefinition.Properties) {
            GTMRewriteTooltips.recipeTypes(properties);
        }
        var tweak = TWEAKS.get(id);
        if (tweak != null) {
            tweak.accept(properties);
        }
    }
}
