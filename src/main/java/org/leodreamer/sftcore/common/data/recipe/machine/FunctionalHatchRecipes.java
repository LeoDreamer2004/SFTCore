package org.leodreamer.sftcore.common.data.recipe.machine;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.common.data.SFTItems;
import org.leodreamer.sftcore.common.data.SFTMaterials;
import org.leodreamer.sftcore.common.data.machine.SFTPartMachines;
import org.leodreamer.sftcore.common.data.recipe.utils.SFTVanillaRecipeHelper;

import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.data.recipe.CustomTags;

import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.world.item.Items;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllItems;

import java.util.Locale;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTItems.*;
import static com.gregtechceu.gtceu.common.data.GTMachines.AUTO_MAINTENANCE_HATCH;
import static com.gregtechceu.gtceu.common.data.GTMachines.CLEANING_MAINTENANCE_HATCH;
import static com.gregtechceu.gtceu.common.data.GTMachines.CONFIGURABLE_MAINTENANCE_HATCH;
import static com.gregtechceu.gtceu.common.data.GTMachines.FLUID_PASSTHROUGH_HATCH;
import static com.gregtechceu.gtceu.common.data.GTMachines.ITEM_PASSTHROUGH_HATCH;
import static com.gregtechceu.gtceu.common.data.GTMachines.ROTOR_HOLDER;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.ASSEMBLER_RECIPES;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.ASSEMBLY_LINE_RECIPES;
import static com.gregtechceu.gtceu.data.recipe.GTCraftingComponents.*;

public final class FunctionalHatchRecipes {

    private FunctionalHatchRecipes() {}

    public static void init(RecipeOutput provider) {
        maintenanceHatches(provider);
        kineticInputs(provider);
        mechanicalPatternHatch(provider);
        energyHatch(provider, true);
        energyHatch(provider, false);
        parallelHatches(provider);
        rotorHolder(provider);
        cleanroomHatches(provider);
    }

    private static void maintenanceHatches(RecipeOutput provider) {
        SFTVanillaRecipeHelper.addShapedRecipe("cleaning_maintenance_hatch")
            .pattern("ABA", "CDC", "ABA")
            .arg('A', AUTO_MAINTENANCE_HATCH)
            .arg('B', CustomTags.EV_CIRCUITS)
            .arg('C', ROBOT_ARM_HV)
            .arg('D', HULL, HV)
            .output(CLEANING_MAINTENANCE_HATCH.asStack())
            .save(provider);

        ASSEMBLY_LINE_RECIPES
            .recipeBuilder(SFTCore.id("configurable_auto_maintenance_hatch"))
            .outputItems(SFTPartMachines.CONFIGURABLE_AUTO_MAINTENANCE_HATCH)
            .inputItems(frameGt, HastelloyX)
            .inputItems(AUTO_MAINTENANCE_HATCH)
            .inputItems(CONFIGURABLE_MAINTENANCE_HATCH, 4)
            .inputItems(ROBOT_ARM_IV, 8)
            .inputItems(FIELD_GENERATOR_EV, 4)
            .inputItems(plateDouble, VanadiumGallium, 8)
            .inputItems(bolt, Ruridit, 16)
            .inputItems(plate, TungstenSteel, 16)
            .inputItems(foil, TungstenSteel, 64)
            .inputFluids(Polybenzimidazole.getFluid(L * 8))
            .inputFluids(Lubricant.getFluid(4000))
            .scannerResearch(
                b -> b.researchStack(AUTO_MAINTENANCE_HATCH.asStack()).duration(1500).EUt(VA[IV])
            )
            .duration(800)
            .EUt(VA[LuV])
            .save(provider);

        SFTVanillaRecipeHelper.addShapedRecipe("configurable_cleaning_maintenance_hatch")
            .pattern("ABA", "CDC", "ABA")
            .arg('A', CLEANING_MAINTENANCE_HATCH)
            .arg('B', plateDouble, RhodiumPlatedPalladium)
            .arg('C', CustomTags.LuV_CIRCUITS)
            .arg('D', SFTPartMachines.CONFIGURABLE_AUTO_MAINTENANCE_HATCH)
            .output(SFTPartMachines.CONFIGURABLE_CLEANING_MAINTENANCE_HATCH.asStack())
            .save(provider);

        ASSEMBLER_RECIPES
            .recipeBuilder(SFTCore.id("configurable_sterile_maintenance_hatch"))
            .inputItems(SFTPartMachines.CONFIGURABLE_CLEANING_MAINTENANCE_HATCH)
            .inputItems(FIELD_GENERATOR_ZPM, 2)
            .inputItems(STEM_CELLS, 64)
            .inputItems(GTBlocks.FILTER_CASING_STERILE, 2)
            .inputItems(CustomTags.ZPM_CIRCUITS, 4)
            .inputFluids(Polybenzimidazole.getFluid(L * 8))
            .outputItems(SFTPartMachines.CONFIGURABLE_STERILE_MAINTENANCE_HATCH)
            .duration(1200)
            .EUt(VA[ZPM])
            .save(provider);
    }

    private static void kineticInputs(RecipeOutput provider) {
        for (int tier : tiersBetween(LV, EV)) {
            SFTVanillaRecipeHelper.addShapedRecipe(VN[tier].toLowerCase(Locale.ROOT) + "_kinetic_input")
                .pattern("CIC", "DUD", "CIC").arg('C', AllItems.PRECISION_MECHANISM)
                .arg(
                    'D', tier == LV ? AllBlocks.SHAFT.asStack() : SFTPartMachines.KINETIC_INPUT_BOX[tier - 1].asStack()
                ).arg('I', CustomTags.CIRCUITS_ARRAY[tier - 1]).arg('U', AllBlocks.BRASS_CASING)
                .output(SFTPartMachines.KINETIC_INPUT_BOX[tier].asStack()).save(provider);
        }
    }

    private static void mechanicalPatternHatch(RecipeOutput provider) {
        SFTVanillaRecipeHelper.addShapedRecipe("mechanical_pattern_hatch")
            .pattern(" A ", " B ", " C ")
            .arg('A', Items.CHEST)
            .arg('B', GTMachines.HULL[LV])
            .arg('C', ELECTRIC_MOTOR_LV)
            .output(SFTPartMachines.MECHANICAL_PATTERN_HATCH.asStack())
            .save(provider);
    }

    // Single-hatch machines need these before UEV optics and superconductors are available.
    private static void energyHatch(RecipeOutput provider, boolean input) {
        var hatches = input ? GTMachines.ENERGY_INPUT_HATCH : GTMachines.ENERGY_OUTPUT_HATCH;
        ASSEMBLY_LINE_RECIPES.recipeBuilder(SFTCore.id(input ? "energy_hatch_uev" : "dynamo_hatch_uev"))
            .inputItems(GTMachines.HULL[UEV])
            .inputItems(input ? cableGtSingle : spring, SFTMaterials.SCANDIUM_STARWEAVE, 4)
            .inputItems(ULTRA_HIGH_POWER_INTEGRATED_CIRCUIT, 4)
            .inputItems(CustomTags.UEV_CIRCUITS)
            .inputItems(wireGtQuadruple, RutheniumTriniumAmericiumNeutronate, 2)
            .inputItems(plate, SFTMaterials.BISMUTH_TELLURIDE, 4)
            .inputFluids(SodiumPotassium, 14000)
            .inputFluids(SolderingAlloy, 48 * L)
            .outputItems(hatches[UEV])
            .stationResearch(b -> b.researchStack(hatches[UHV].asStack()).CWUt(192).EUt(VA[UHV]))
            .duration(1200).EUt(VA[UHV])
            .save(provider);

        // Bootstrap the first UIV supply from UEV power and a spintronic mainframe.
        ASSEMBLY_LINE_RECIPES.recipeBuilder(SFTCore.id(input ? "energy_hatch_uiv" : "dynamo_hatch_uiv"))
            .inputItems(GTMachines.HULL[UIV])
            .inputItems(input ? cableGtDouble : spring, SFTMaterials.SCANDIUM_STARWEAVE, 8)
            .inputItems(ULTRA_HIGH_POWER_INTEGRATED_CIRCUIT, 8)
            .inputItems(CustomTags.UIV_CIRCUITS)
            .inputItems(wireGtQuadruple, SFTMaterials.ASTERIUM_GADOLINIUM_CUPRATE, 4)
            .inputItems(SFTItems.MICROCHANNEL_COLD_PLATE, 8)
            .inputFluids(SFTMaterials.SUB_KELVIN_COOLANT, 4000)
            .inputFluids(SolderingAlloy, 64 * L)
            .outputItems(hatches[UIV])
            .stationResearch(b -> b.researchStack(hatches[UEV].asStack()).CWUt(256).EUt(VA[UEV]))
            .duration(1800).EUt(VA[UEV])
            .save(provider);
    }

    private static void parallelHatches(RecipeOutput provider) {
        for (var hatch : SFTPartMachines.PARALLEL_HATCH) {
            if (hatch == null) {
                continue;
            }
            int tier = hatch.getTier();
            // GTM's sensors and emitters end at OpV. SFT's double cables currently end at UEV.
            int componentTier = Math.min(tier, OpV);
            SFTVanillaRecipeHelper.addShapedRecipe(hatch.getId())
                .pattern("SZE", "ZHZ", "CZC")
                .arg('S', SENSOR, componentTier)
                .arg('E', EMITTER, componentTier)
                .arg('Z', BETTER_CIRCUIT, tier)
                .arg('H', HULL, tier)
                .arg('C', CABLE_DOUBLE, Math.min(tier, UEV))
                .output(hatch.asStack())
                .save(provider);
        }
    }

    private static void rotorHolder(RecipeOutput provider) {
        ASSEMBLY_LINE_RECIPES.recipeBuilder(SFTCore.id(ROTOR_HOLDER[UHV].getId().getPath()))
            .inputItems(ROTOR_HOLDER[UV])
            .inputItems(HULL.get(UHV))
            .inputItems(FRAME.get(UHV))
            .inputItems(gear, SFTMaterials.ECLIPSE_STEEL, 4)
            .inputItems(gearSmall, SFTMaterials.ECLIPSE_STEEL, 4)
            .inputItems(VOLTAGE_COIL.get(UHV), 4)
            .inputItems(SFTItems.PIEZOELECTRIC_FILM, 8)
            .inputItems(plate, SFTMaterials.FLUORORUBBER, 4)
            .inputItems(CIRCUIT.get(UHV), 2)
            .inputFluids(SolderingAlloy, L * 8)
            .inputFluids(SFTMaterials.PFPE, 1000)
            .inputFluids(SFTMaterials.PEEK, L * 8)
            .outputItems(ROTOR_HOLDER[UHV])
            .stationResearch(b -> b.researchStack(ROTOR_HOLDER[UV].asStack()).CWUt(128).EUt(VA[UV]))
            .duration(800)
            .EUt(VA[UHV])
            .save(provider);
    }

    private static void cleanroomHatches(RecipeOutput provider) {
        ASSEMBLER_RECIPES.recipeBuilder(SFTCore.id(ITEM_PASSTHROUGH_HATCH[UHV].getId().getPath()))
            .inputItems(ITEM_PASSTHROUGH_HATCH[HV])
            .inputItems(HULL.get(UHV))
            .inputItems(CONVEYOR.get(UHV))
            .inputItems(gearSmall, SFTMaterials.PEEK, 16)
            .inputItems(SFTItems.ARAMID_FIBER, 8)
            .inputItems(plate, SFTMaterials.POLYIMIDE, 4)
            .outputItems(ITEM_PASSTHROUGH_HATCH[UHV])
            .duration(200)
            .EUt(VA[UHV])
            .save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(SFTCore.id(FLUID_PASSTHROUGH_HATCH[UHV].getId().getPath()))
            .inputItems(FLUID_PASSTHROUGH_HATCH[HV])
            .inputItems(HULL.get(UHV))
            .inputItems(FLUID_REGULATOR_UHV)
            .inputItems(PIPE_NORMAL.get(UHV), 2)
            .inputItems(ring, SFTMaterials.FLUORORUBBER, 8)
            .inputItems(plate, SFTMaterials.POLYIMIDE, 4)
            .outputItems(FLUID_PASSTHROUGH_HATCH[UHV])
            .duration(200)
            .EUt(VA[UHV])
            .save(provider);
    }
}
