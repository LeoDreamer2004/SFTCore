package org.leodreamer.sftcore.common.data.recipe.machine;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.common.data.machine.SFTMultiMachines;
import org.leodreamer.sftcore.common.data.recipe.utils.SFTVanillaRecipeHelper;

import com.gregtechceu.gtceu.api.fluids.store.FluidStorageKeys;
import com.gregtechceu.gtceu.data.recipe.CustomTags;
import com.gregtechceu.gtceu.data.recipe.GTCraftingComponents;

import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.world.item.Items;

import appeng.core.definitions.AEBlocks;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllItems;
import mekanism.common.content.blocktype.FactoryType;
import mekanism.common.registries.MekanismBlocks;
import mekanism.common.registries.MekanismItems;
import mekanism.common.tier.FactoryTier;
import mekanism.generators.common.registries.GeneratorsBlocks;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTBlocks.FILTER_CASING;
import static com.gregtechceu.gtceu.common.data.GTItems.*;
import static com.gregtechceu.gtceu.common.data.GTMachines.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.ASSEMBLER_RECIPES;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.ASSEMBLY_LINE_RECIPES;
import static com.gregtechceu.gtceu.common.data.machines.GCYMMachines.*;
import static com.gregtechceu.gtceu.common.data.machines.GTMultiMachines.*;
import static org.leodreamer.sftcore.common.data.SFTBlocks.*;
import static org.leodreamer.sftcore.common.data.SFTItems.*;
import static org.leodreamer.sftcore.common.data.SFTMaterials.*;
import static org.leodreamer.sftcore.common.data.machine.SFTMultiMachines.*;

public final class ControllerRecipes {

    private ControllerRecipes() {}

    public static void init(RecipeOutput provider) {
        resources(provider);
        metallurgy(provider);
        chemistry(provider);
        electronics(provider);
        manufacturing(provider);
        mekanism(provider);
    }

    private static void resources(RecipeOutput provider) {
        SFTVanillaRecipeHelper.addShapedRecipe("fishbig_maker")
            .pattern("RBR", "UPC", "RQR")
            .arg('B', AllItems.EXTENDO_GRIP)
            .arg('P', Items.PUFFERFISH)
            .arg('Q', MekanismBlocks.QUANTUM_ENTANGLOPORTER)
            .arg('C', AEBlocks.CONTROLLER)
            .arg('R', AllBlocks.RAILWAY_CASING.get())
            .arg('U', MekanismBlocks.ULTIMATE_INDUCTION_CELL)
            .output(WHALE_CULTIVATION_TANK.asStack())
            .save(provider);

        SFTVanillaRecipeHelper.addShapedRecipe("oil_drilling_rig")
            .pattern("CBC", "EDE", "CAC")
            .arg('A', pipeHugeFluid, StainlessSteel)
            .arg('B', ROBOT_ARM_HV)
            .arg('C', CustomTags.EV_CIRCUITS)
            .arg('D', HULL[HV])
            .arg('E', ELECTRIC_MOTOR_HV)
            .output(OIL_DRILLING_RIG.asStack())
            .save(provider);

        SFTVanillaRecipeHelper.addShapedRecipe("greenhouse")
            .pattern("ACA", "CSC", "WHW")
            .arg('A', rotor, Steel)
            .arg('W', cableGtSingle, Copper)
            .arg('C', CustomTags.MV_CIRCUITS)
            .arg('S', HULL[MV])
            .arg('H', MekanismBlocks.SUPERHEATING_ELEMENT)
            .output(GREENHOUSE.asStack())
            .save(provider);

        SFTVanillaRecipeHelper.addShapedRecipe("large_greenhouse")
            .pattern("ACA", "CSC", "WHW")
            .arg('A', rotor, TungstenSteel)
            .arg('W', cableGtQuadruple, Platinum)
            .arg('C', CustomTags.LuV_CIRCUITS)
            .arg('S', GREENHOUSE.asStack())
            .arg('H', FILTER_CASING.asStack())
            .output(LARGE_GREENHOUSE.asStack())
            .save(provider);

        ASSEMBLER_RECIPES
            .recipeBuilder(SFTCore.id("large_gas_collector"))
            .outputItems(LARGE_GAS_COLLECTOR)
            .inputItems(frameGt, TungstenSteel, 4)
            .inputItems(GAS_COLLECTOR[IV])
            .inputItems(EMITTER_IV, 4)
            .inputItems(ROBOT_ARM_IV, 2)
            .inputItems(cableGtDouble, NiobiumTitanium, 8)
            .inputFluids(Polybenzimidazole.getFluid(16 * L))
            .duration(1200)
            .EUt(VA[IV])
            .save(provider);

        ASSEMBLY_LINE_RECIPES
            .recipeBuilder(SFTCore.id("ore_processor"))
            .outputItems(ORE_PROCESSOR.asStack())
            .inputItems(HULL[LuV].asStack(), 4)
            .inputItems(LARGE_MACERATION_TOWER.asStack(), 2)
            .inputItems(LARGE_CENTRIFUGE.asStack(), 2)
            .inputItems(LARGE_CHEMICAL_BATH)
            .inputItems(GTCraftingComponents.CABLE_QUAD.get(IV), 12)
            .inputItems(GTCraftingComponents.EMITTER.get(LuV), 8)
            .inputItems(GTCraftingComponents.PUMP.get(LuV), 8)
            .inputItems(GTCraftingComponents.FIELD_GENERATOR.get(IV), 8)
            .inputItems(bolt, TungstenSteel, 64)
            .inputItems(rodLong, Iridium, 16)
            .inputItems(plate, Ruridit, 16)
            .inputItems(rotor, HSSS, 16)
            .inputItems(CustomTags.EV_CIRCUITS, 64)
            .inputItems(CustomTags.IV_CIRCUITS, 24)
            .inputItems(CustomTags.LuV_CIRCUITS, 12)
            .inputItems(CustomTags.ZPM_CIRCUITS, 4)
            .inputFluids(Lubricant.getFluid(8000))
            .inputFluids(Polybenzimidazole.getFluid(L * 16))
            .inputFluids(VanadiumSteel.getFluid(L * 16))
            .inputFluids(SodiumPotassium.getFluid(16000))
            .scannerResearch(
                b -> b.researchStack(LARGE_MACERATION_TOWER.asStack()).duration(3500).EUt(VA[LuV])
            )
            .duration(3000)
            .EUt(VA[LuV])
            .save(provider);
    }

    private static void metallurgy(RecipeOutput provider) {
        SFTVanillaRecipeHelper.addShapedRecipe("mega_blast_furnace")
            .pattern("ABA", "CDC", "EFE")
            .arg('A', spring, Naquadah)
            .arg('B', CustomTags.ZPM_CIRCUITS)
            .arg('C', FIELD_GENERATOR_ZPM)
            .arg('D', ELECTRIC_BLAST_FURNACE)
            .arg('E', plateDense, NaquadahAlloy)
            .arg('F', wireGtQuadruple, UraniumRhodiumDinaquadide)
            .output(ROTARY_HEARTH_FURNACE.asStack())
            .save(provider);

        SFTVanillaRecipeHelper.addShapedRecipe("mega_vacuum_freezer")
            .pattern("ABA", "CDC", "EFE")
            .arg('A', pipeNormalFluid, NiobiumTitanium)
            .arg('B', CustomTags.ZPM_CIRCUITS)
            .arg('C', FIELD_GENERATOR_ZPM)
            .arg('D', VACUUM_FREEZER)
            .arg('E', plateDense, RhodiumPlatedPalladium)
            .arg('F', wireGtQuadruple, UraniumRhodiumDinaquadide)
            .output(MEGA_VACUUM_FREEZER.asStack())
            .save(provider);

        SFTVanillaRecipeHelper.addShapedRecipe("mega_alloy_blast_smelter")
            .pattern("ABA", "CDC", "ECE")
            .arg('A', rotor, HSSS)
            .arg('B', CustomTags.ZPM_CIRCUITS)
            .arg('C', FIELD_GENERATOR_ZPM)
            .arg('D', BLAST_ALLOY_SMELTER)
            .arg('E', wireGtQuadruple, UraniumRhodiumDinaquadide)
            .output(MEGA_ALLOY_BLAST_SMELTER.asStack())
            .save(provider);

        ASSEMBLY_LINE_RECIPES.recipeBuilder(CRYOGENIC_RECOVERY.getId())
            .inputItems(HULL[UHV])
            .inputItems(VACUUM_FREEZER)
            .inputItems(CRYOGENIC_INSULATION_CASING, 2)
            .inputItems(foil, SILVER_ZIRCONIUM_COPPER, 64)
            .inputItems(COUNTERFLOW_HEAT_EXCHANGER, 2)
            .inputItems(pipeNormalFluid, Duranium, 8)
            .inputItems(rodLong, TUNGSTEN_RHENIUM, 8)
            .inputItems(rotor, ECLIPSIUM, 4)
            .inputItems(ring, FLUORORUBBER, 16)
            .inputItems(bolt, Duranium, 32)
            .inputItems(ELECTRIC_PUMP_UHV, 2)
            .inputItems(SENSOR_UV, 4)
            .inputItems(CustomTags.UV_CIRCUITS, 4)
            .inputItems(cableGtSingle, SILVER_ZIRCONIUM_COPPER, 8)
            .inputFluids(SolderingAlloy, 16 * L)
            .inputFluids(FLUORORUBBER, 16 * L)
            .inputFluids(PFPE, 2000)
            .inputFluids(Helium.getFluid(FluidStorageKeys.LIQUID, 4000))
            .outputItems(CRYOGENIC_RECOVERY)
            .stationResearch(b -> b.researchStack(ELECTRIC_PUMP_UHV.asStack()).CWUt(128).EUt(VA[UV]))
            .duration(1200).EUt(VA[UHV])
            .save(provider);
    }

    private static void chemistry(RecipeOutput provider) {
        SFTVanillaRecipeHelper.addShapedRecipe("chemical_factory")
            .pattern("ABA", "CDC", "EFE")
            .arg('A', CustomTags.LuV_CIRCUITS)
            .arg('B', rotor, RhodiumPlatedPalladium)
            .arg('C', pipeLargeFluid, Polybenzimidazole)
            .arg('D', LARGE_CHEMICAL_REACTOR)
            .arg('E', cableGtOctal, NiobiumTitanium)
            .arg('F', plateDouble, RhodiumPlatedPalladium)
            .output(CHEMICAL_FACTORY.asStack())
            .save(provider);

        SFTVanillaRecipeHelper.addShapedRecipe("desulfurizer")
            .pattern("WBW", "CSC", "WCW")
            .arg('B', ROBOT_ARM_HV)
            .arg('C', ELECTRIC_PUMP_HV)
            .arg('W', CustomTags.EV_CIRCUITS)
            .arg('S', HULL[HV])
            .output(DESULFURIZER.asStack())
            .save(provider);

        SFTVanillaRecipeHelper.addShapedRecipe("large_cracker")
            .pattern("ABA", "CDC", "EFE")
            .arg('A', plate, Tungsten)
            .arg('B', pipeHugeFluid, Tungsten)
            .arg('C', CustomTags.IV_CIRCUITS)
            .arg('D', CRACKER)
            .arg('E', ELECTRIC_PISTON_IV)
            .arg('F', cableGtSingle, Platinum)
            .output(LARGE_CRACKER.asStack())
            .save(provider);
    }

    private static void electronics(RecipeOutput provider) {
        SFTVanillaRecipeHelper.addShapedRecipe("crystal_reactor")
            .pattern("ABA", "CSC", "WCW")
            .arg('A', AEBlocks.QUARTZ_BLOCK)
            .arg('B', ELECTRIC_PISTON_HV)
            .arg('C', CustomTags.HV_CIRCUITS)
            .arg('W', cableGtSingle, Copper)
            .arg('S', HULL[HV])
            .output(CRYSTAL_REACTOR.asStack())
            .save(provider);

        SFTVanillaRecipeHelper.addShapedRecipe("semiconductor_blast_furnace")
            .pattern("ABA", "CDC", "FEF")
            .arg('A', SILICON_BOULE)
            .arg('B', ELECTRIC_PUMP_EV)
            .arg('C', ELECTRIC_MOTOR_EV)
            .arg('D', HULL[EV])
            .arg('E', ROBOT_ARM_EV)
            .arg('F', cableGtOctal, Aluminium)
            .output(SEMICONDUCTOR_BLAST_FURNACE.asStack())
            .save(provider);

        SFTVanillaRecipeHelper.addShapedRecipe("large_inscriber")
            .pattern("ACA", "CDC", "WBW")
            .arg('A', AEBlocks.CONTROLLER)
            .arg('B', ROBOT_ARM_HV)
            .arg('C', CustomTags.HV_CIRCUITS)
            .arg('D', HULL[HV])
            .arg('W', cableGtSingle, Gold)
            .output(LARGE_INSCRIBER.asStack())
            .save(provider);

        ASSEMBLY_LINE_RECIPES.recipeBuilder(WAFER_FABRICATION_CENTER.getId())
            .inputItems(HULL[UHV])
            .inputItems(PRECISION_SERVO_CASING, 2)
            .inputItems(springSmall, SILVER_ZIRCONIUM_COPPER, 16)
            .inputItems(screw, HAFNIUM_HIGH_ENTROPY_ALLOY, 32)
            .inputItems(LASER_ENGRAVER[UV], 2)
            .inputItems(lens, Sapphire, 8)
            .inputItems(CUTTER[UV], 2)
            .inputItems(ROBOT_ARM_UHV, 2)
            .inputItems(ELECTRIC_PUMP_UHV, 2)
            .inputItems(SENSOR_UHV, 2)
            .inputItems(EMITTER_UHV, 2)
            .inputItems(plate, PHASE_SILICIDE, 8)
            .inputItems(CustomTags.UHV_CIRCUITS, 2)
            .inputItems(MEMORY_CONTROLLER_CHIP, 8)
            .inputItems(OPTICAL_INTERCONNECT_CHIP, 4)
            .inputItems(cableGtSingle, STARWEAVE, 8)
            .inputFluids(SolderingAlloy, 24 * L)
            .inputFluids(POLYIMIDE, 8 * L)
            .inputFluids(PFPE, 2000)
            .inputFluids(ELECTRONIC_GRADE_SOLVENT, 2000)
            .outputItems(WAFER_FABRICATION_CENTER)
            .stationResearch(b -> b.researchStack(MOLECULAR_CPU_WAFER.asStack()).CWUt(128).EUt(VA[UV]))
            .duration(1620).EUt(VA[UHV])
            .save(provider);

        ASSEMBLY_LINE_RECIPES.recipeBuilder(ROLL_TO_ROLL_PRINTER.getId())
            .inputItems(HULL[UHV])
            .inputItems(frameGt, ECLIPSE_STEEL, 2)
            .inputItems(CIRCUIT_ASSEMBLER[UV], 2)
            .inputItems(ELECTRIC_MOTOR_UHV, 2)
            .inputItems(rod, ECLIPSE_STEEL, 16)
            .inputItems(round, ECLIPSIUM, 32)
            .inputItems(gear, PEEK, 4)
            .inputItems(rodLong, PEEK, 16)
            .inputItems(spring, TUNGSTEN_RHENIUM, 8)
            .inputItems(ELECTRIC_PUMP_UHV, 2)
            .inputItems(CONVEYOR_MODULE_UHV, 2)
            .inputItems(SENSOR_UV, 4)
            .inputItems(ROBOT_ARM_UHV, 2)
            .inputItems(CustomTags.UHV_CIRCUITS)
            .inputItems(foil, POLYIMIDE, 32)
            .inputItems(ARAMID_FIBER, 32)
            .inputFluids(SolderingAlloy, 24 * L)
            .inputFluids(FLUORORUBBER, 8 * L)
            .inputFluids(CONDUCTIVE_INK, 2000)
            .inputFluids(PHOTORESIST, 2000)
            .outputItems(ROLL_TO_ROLL_PRINTER)
            .stationResearch(b -> b.researchStack(FLEXIBLE_CIRCUIT_BOARD.asStack()).CWUt(144).EUt(VA[UV]))
            .duration(1440).EUt(VA[UHV])
            .save(provider);
    }

    private static void manufacturing(RecipeOutput provider) {
        ASSEMBLER_RECIPES
            .recipeBuilder(SFTCore.id("mechanical_box"))
            .inputItems(HULL[LV])
            .inputItems(ROBOT_ARM_LV, 2)
            .inputItems(CustomTags.LV_CIRCUITS, 2)
            .inputItems(AllItems.PRECISION_MECHANISM.get(), 4)
            .inputItems(AllBlocks.BRASS_CASING.asItem(), 2)
            .outputItems(MECHANICAL_BOX)
            .duration(200)
            .EUt(VA[LV])
            .save(provider);

        SFTVanillaRecipeHelper.addShapedRecipe("hurry_up")
            .pattern("CBC", "BAB", "CDC")
            .arg('A', HULL[MV])
            .arg('B', CustomTags.HV_CIRCUITS)
            .arg('C', ELECTRIC_PISTON_MV)
            .arg('D', WORLD_ACCELERATOR[LV])
            .output(HURRY_UP.asStack())
            .save(provider);

        SFTVanillaRecipeHelper.addShapedRecipe("common_factory")
            .pattern("ABA", "CDC", "AEA")
            .arg('A', plateDouble, Aluminium)
            .arg('B', ROBOT_ARM_MV)
            .arg('C', CustomTags.MV_CIRCUITS)
            .arg('D', MULTI_FUNCTIONAL_CASING)
            .arg('E', ELECTRIC_MOTOR_MV)
            .output(SFTMultiMachines.COMMON_FACTORY.asStack())
            .save(provider);

        ASSEMBLY_LINE_RECIPES.recipeBuilder(COMPONENT_WORKSHOP.getId())
            .inputItems(HULL[UHV])
            .inputItems(ASSEMBLY_LINE)
            .inputItems(plateDouble, HAFNIUM_HIGH_ENTROPY_ALLOY, 8)
            .inputItems(rodLong, ECLIPSE_STEEL, 16)
            .inputItems(bolt, ECLIPSE_STEEL, 32)
            .inputItems(PRECISION_SERVO_CASING, 2)
            .inputItems(gear, ECLIPSE_STEEL, 4)
            .inputItems(gearSmall, HAFNIUM_HIGH_ENTROPY_ALLOY, 8)
            .inputItems(ROBOT_ARM_UHV, 2)
            .inputItems(CONVEYOR_MODULE_UHV, 4)
            .inputItems(ELECTRIC_PUMP_UHV, 2)
            .inputItems(ELECTRIC_PISTON_UHV, 2)
            .inputItems(FIELD_GENERATOR_UHV)
            .inputItems(CustomTags.UHV_CIRCUITS)
            .inputItems(FERROELECTRIC_MEMORY, 16)
            .inputItems(cableGtSingle, STARWEAVE, 16)
            .inputFluids(SolderingAlloy, 32 * L)
            .inputFluids(PEEK, 16 * L)
            .inputFluids(PFPE, 4000)
            .inputFluids(CONDUCTIVE_INK, 2000)
            .outputItems(COMPONENT_WORKSHOP)
            .stationResearch(b -> b.researchStack(SENSOR_UHV.asStack()).CWUt(160).EUt(VA[UHV]))
            .duration(1800).EUt(VA[UHV])
            .save(provider);
    }

    private static void mekanism(RecipeOutput provider) {
        SFTVanillaRecipeHelper.addShapedRecipe("large_mekanism_nuclear_reactor")
            .pattern("WCW", "CDC", "WBW")
            .arg('D', GeneratorsBlocks.FUSION_REACTOR_CONTROLLER)
            .arg('C', CustomTags.MV_CIRCUITS)
            .arg('B', HULL[LV])
            .arg('W', MekanismItems.ANTIMATTER_PELLET)
            .output(LARGE_MEKANISM_NUCLEAR_REACTOR.asStack())
            .save(provider);

        ASSEMBLER_RECIPES
            .recipeBuilder(SFTCore.id("common_mekanism_process_factory"))
            .inputItems(MekanismBlocks.getFactory(FactoryTier.ULTIMATE, FactoryType.INFUSING).getSecondary())
            .inputItems(MekanismBlocks.getFactory(FactoryTier.ULTIMATE, FactoryType.ENRICHING).getSecondary())
            .inputItems(MekanismBlocks.getFactory(FactoryTier.ULTIMATE, FactoryType.SMELTING).getSecondary())
            .inputItems(MekanismBlocks.PRESSURIZED_REACTION_CHAMBER.getSecondary())
            .inputItems(MekanismBlocks.CHEMICAL_DISSOLUTION_CHAMBER.getSecondary())
            .inputItems(MekanismBlocks.ELECTROLYTIC_SEPARATOR.getSecondary())
            .inputItems(MekanismBlocks.SOLAR_NEUTRON_ACTIVATOR.getSecondary())
            .inputItems(MekanismBlocks.ISOTOPIC_CENTRIFUGE.getSecondary())
            .inputItems(MekanismBlocks.ROTARY_CONDENSENTRATOR.getSecondary())
            .inputFluids(Glue.getFluid(8000))
            .outputItems(COMMON_MEKANISM_PROCESS_FACTORY)
            .duration(1800)
            .EUt(VA[LV])
            .save(provider);
    }
}
