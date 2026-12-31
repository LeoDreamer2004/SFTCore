package org.leodreamer.sftcore.common.data.recipe.machine;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.common.data.machine.SFTPartMachines;
import org.leodreamer.sftcore.common.data.recipe.utils.SFTVanillaRecipeHelper;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MaterialRegistryEntry;
import com.gregtechceu.gtceu.common.data.GTMaterials;

import net.minecraft.data.recipes.RecipeOutput;

import mekanism.common.registries.MekanismBlocks;
import mekanism.common.registries.MekanismItems;

import java.util.List;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.block;
import static com.gregtechceu.gtceu.common.data.GTMachines.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.Lead;
import static com.gregtechceu.gtceu.common.data.GTMaterials.SolderingAlloy;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.ASSEMBLER_RECIPES;
import static com.gregtechceu.gtceu.common.data.machines.GTMachineUtils.ELECTRIC_TIERS;
import static com.gregtechceu.gtceu.data.recipe.GTCraftingComponents.*;
import static com.gregtechceu.gtceu.data.recipe.GTCraftingComponents.HULL;

public final class IOHatchRecipes {

    private IOHatchRecipes() {}

    public static void init(RecipeOutput provider) {
        basicHatches(provider);
        dualHatches(provider);
        chemicalHatches(provider);
        hugeHatches(provider);
    }

    private static void basicHatches(RecipeOutput provider) {
        SFTVanillaRecipeHelper.addShapedRecipe("ulv_input_bus")
            .pattern("ABA", "ACA", "AAA")
            .arg('A', block, Lead)
            .arg('B', MekanismBlocks.ULTIMATE_BIN)
            .arg('C', MekanismItems.ULTIMATE_CONTROL_CIRCUIT)
            .output(ITEM_IMPORT_BUS[ULV].asStack())
            .save(provider);

        SFTVanillaRecipeHelper.addShapedRecipe("ulv_output_bus")
            .pattern("AAA", "ACA", "ABA")
            .arg('A', block, Lead)
            .arg('B', MekanismBlocks.ULTIMATE_BIN)
            .arg('C', MekanismItems.ULTIMATE_CONTROL_CIRCUIT)
            .output(ITEM_EXPORT_BUS[ULV].asStack())
            .save(provider);

        SFTVanillaRecipeHelper.addShapedRecipe("ulv_input_hatch")
            .pattern("ABA", "ACA", "AAA")
            .arg('A', block, Lead)
            .arg('B', MekanismBlocks.ULTIMATE_FLUID_TANK)
            .arg('C', MekanismItems.ULTIMATE_CONTROL_CIRCUIT)
            .output(FLUID_IMPORT_HATCH[ULV].asStack())
            .save(provider);

        SFTVanillaRecipeHelper.addShapedRecipe("ulv_output_hatch")
            .pattern("AAA", "ACA", "ABA")
            .arg('A', block, Lead)
            .arg('B', MekanismBlocks.ULTIMATE_FLUID_TANK)
            .arg('C', MekanismItems.ULTIMATE_CONTROL_CIRCUIT)
            .output(FLUID_EXPORT_HATCH[ULV].asStack())
            .save(provider);
    }

    private static void dualHatches(RecipeOutput provider) {
        var fluidMap = new MaterialRegistryEntry[] {
            GTMaterials.Glue,
            GTMaterials.Polyethylene,
            GTMaterials.Polytetrafluoroethylene,
            GTMaterials.Polybenzimidazole
        };

        for (var machine : SFTPartMachines.DUAL_IMPORT_HATCH) {
            if (machine == null) {
                continue;
            }
            int tier = machine.getTier();
            int j = Math.min(fluidMap.length - 1, tier / 2);
            for (; j < fluidMap.length; j++) {
                int fluidAmount = L * 8 * (tier + 1);

                ASSEMBLER_RECIPES
                    .recipeBuilder(
                        SFTCore.id("dual_import_bus_" + VNL[tier] + "_" + fluidMap[j].getName())
                    )
                    .inputItems(ITEM_IMPORT_BUS[tier])
                    .inputItems(FLUID_IMPORT_HATCH[tier])
                    .inputItems(PIPE_NORMAL.get(tier), 2)
                    .inputItems(FRAME.get(tier), 3)
                    .circuitMeta(1)
                    .inputFluids(fluidMap[j].getFluid(fluidAmount >> j))
                    .outputItems(machine)
                    .duration(300)
                    .EUt(VA[tier])
                    .save(provider);
            }
        }

        for (var machine : SFTPartMachines.DUAL_EXPORT_HATCH) {
            if (machine == null) {
                continue;
            }
            int tier = machine.getTier();
            int j = Math.min(fluidMap.length - 1, tier / 2);
            for (; j < fluidMap.length; j++) {
                int fluidAmount = L * 8 * (tier + 1);

                ASSEMBLER_RECIPES
                    .recipeBuilder(
                        SFTCore.id("dual_export_bus_" + VNL[tier] + "_" + fluidMap[j].getName())
                    )
                    .inputItems(ITEM_IMPORT_BUS[tier])
                    .inputItems(FLUID_IMPORT_HATCH[tier])
                    .inputItems(PIPE_NORMAL.get(tier), 2)
                    .inputItems(FRAME.get(tier), 3)
                    .circuitMeta(2)
                    .inputFluids(fluidMap[j].getFluid(fluidAmount >> j))
                    .outputItems(machine)
                    .duration(300)
                    .EUt(VA[tier])
                    .save(provider);
            }
        }
    }

    private static void chemicalHatches(RecipeOutput provider) {
        for (int tier : ALL_TIERS) {
            var chemicalTank = MekanismBlocks.BASIC_CHEMICAL_TANK;
            if (tier >= LuV) {
                chemicalTank = MekanismBlocks.ULTIMATE_CHEMICAL_TANK;
            } else if (tier >= EV) {
                chemicalTank = MekanismBlocks.ELITE_CHEMICAL_TANK;
            } else if (tier >= MV) {
                chemicalTank = MekanismBlocks.ADVANCED_CHEMICAL_TANK;
            }

            SFTVanillaRecipeHelper.addShapedRecipe(VNL[tier] + "_chemical_input")
                .pattern(" A ", " B ", "   ")
                .arg('A', chemicalTank)
                .arg('B', HULL, tier)
                .output(SFTPartMachines.CHEMICAL_IMPORT_HATCH[tier].asStack())
                .save(provider);

            SFTVanillaRecipeHelper.addShapedRecipe(VNL[tier] + "_chemical_output")
                .pattern("   ", " B ", " A ")
                .arg('A', chemicalTank)
                .arg('B', HULL, tier)
                .output(SFTPartMachines.CHEMICAL_EXPORT_HATCH[tier].asStack())
                .save(provider);

            SFTVanillaRecipeHelper.addShapedRecipe(VNL[tier] + "_chemical_input_to_output")
                .pattern(" d ", " B ", "   ")
                .arg('B', SFTPartMachines.CHEMICAL_IMPORT_HATCH[tier])
                .output(SFTPartMachines.CHEMICAL_EXPORT_HATCH[tier].asStack())
                .save(provider);

            SFTVanillaRecipeHelper.addShapedRecipe(VNL[tier] + "_chemical_output_to_input")
                .pattern(" d ", " B ", "   ")
                .arg('B', SFTPartMachines.CHEMICAL_EXPORT_HATCH[tier])
                .output(SFTPartMachines.CHEMICAL_IMPORT_HATCH[tier].asStack())
                .save(provider);

            var input4x = SFTPartMachines.CHEMICAL_IMPORT_HATCH_4X[tier];
            var output4x = SFTPartMachines.CHEMICAL_EXPORT_HATCH_4X[tier];
            if (input4x != null && output4x != null) {
                SFTVanillaRecipeHelper.addShapedRecipe(VNL[tier] + "_4x_chemical_input")
                    .pattern("ACA", " B ", "   ")
                    .arg('A', chemicalTank)
                    .arg('B', HULL, tier)
                    .arg('C', PIPE_NORMAL, tier)
                    .output(input4x.asStack())
                    .save(provider);

                SFTVanillaRecipeHelper.addShapedRecipe(VNL[tier] + "_4x_chemical_output")
                    .pattern("   ", " B ", "ACA")
                    .arg('A', chemicalTank)
                    .arg('B', HULL, tier)
                    .arg('C', PIPE_NORMAL, tier)
                    .output(output4x.asStack())
                    .save(provider);

                SFTVanillaRecipeHelper.addShapedRecipe(VNL[tier] + "_4x_chemical_input_to_output")
                    .pattern(" d ", " B ", "   ")
                    .arg('B', input4x)
                    .output(output4x.asStack())
                    .save(provider);

                SFTVanillaRecipeHelper.addShapedRecipe(VNL[tier] + "_4x_chemical_output_to_input")
                    .pattern(" d ", " B ", "   ")
                    .arg('B', output4x)
                    .output(input4x.asStack())
                    .save(provider);
            }
            var input9x = SFTPartMachines.CHEMICAL_IMPORT_HATCH_9X[tier];
            var output9x = SFTPartMachines.CHEMICAL_EXPORT_HATCH_9X[tier];
            if (input9x != null && output9x != null) {
                SFTVanillaRecipeHelper.addShapedRecipe(VNL[tier] + "_9x_chemical_input")
                    .pattern("ACA", "ABA", "   ")
                    .arg('A', chemicalTank)
                    .arg('B', HULL, tier)
                    .arg('C', PIPE_LARGE, tier)
                    .output(input9x.asStack())
                    .save(provider);

                SFTVanillaRecipeHelper.addShapedRecipe(VNL[tier] + "_9x_chemical_output")
                    .pattern("   ", "ABA", "ACA")
                    .arg('A', chemicalTank)
                    .arg('B', HULL, tier)
                    .arg('C', PIPE_LARGE, tier)
                    .output(output9x.asStack())
                    .save(provider);

                SFTVanillaRecipeHelper.addShapedRecipe(VNL[tier] + "_9x_chemical_input_to_output")
                    .pattern(" d ", " B ", "   ")
                    .arg('B', input9x)
                    .output(output9x.asStack())
                    .save(provider);

                SFTVanillaRecipeHelper.addShapedRecipe(VNL[tier] + "_9x_chemical_output_to_input")
                    .pattern(" d ", " B ", "   ")
                    .arg('B', output9x)
                    .output(input9x.asStack())
                    .save(provider);
            }
        }
    }

    private static void hugeHatches(RecipeOutput provider) {
        // Super chests start at LV, but the assembly line needs a single-slot bus.
        ASSEMBLER_RECIPES.recipeBuilder(SFTCore.id("huge_item_import_bus_ulv"))
            .inputItems(ITEM_IMPORT_BUS[ULV])
            .inputItems(SUPER_CHEST[LV])
            .inputFluids(SolderingAlloy, L)
            .outputItems(SFTPartMachines.HUGE_ITEM_IMPORT_BUS[ULV])
            .duration(200).EUt(VA[LV])
            .save(provider);

        for (int tier : ELECTRIC_TIERS) {
            for (var io : List.of(IO.IN, IO.OUT)) {
                boolean input = io == IO.IN;
                String id = (input ? "huge_item_import_bus_" : "huge_item_export_bus_") + VNL[tier];
                var recipe = ASSEMBLER_RECIPES.recipeBuilder(SFTCore.id(id))
                    .inputItems(input ? ITEM_IMPORT_BUS[tier] : ITEM_EXPORT_BUS[tier])
                    .inputItems(tier > EV ? QUANTUM_CHEST[tier] : SUPER_CHEST[tier]);
                if (tier == UHV) {
                    recipe.inputItems(FRAME.get(tier), 3);
                }
                recipe.inputFluids(SolderingAlloy, L)
                    .outputItems(
                        input ? SFTPartMachines.HUGE_ITEM_IMPORT_BUS[tier] : SFTPartMachines.HUGE_ITEM_EXPORT_BUS[tier]
                    )
                    .duration(200).EUt(VA[tier])
                    .save(provider);
            }

            ASSEMBLER_RECIPES.recipeBuilder(SFTCore.id("huge_dual_hatch_" + VNL[tier]))
                .inputItems(SFTPartMachines.HUGE_ITEM_IMPORT_BUS[tier])
                .inputItems(tier > EV ? QUANTUM_TANK[tier] : SUPER_TANK[tier])
                .inputFluids(SolderingAlloy, L)
                .outputItems(SFTPartMachines.HUGE_INPUT_DUAL_HATCH[tier])
                .duration(200).EUt(VA[tier])
                .save(provider);
        }
    }
}
