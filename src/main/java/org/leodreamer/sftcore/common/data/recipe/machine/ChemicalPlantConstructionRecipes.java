package org.leodreamer.sftcore.common.data.recipe.machine;

import org.leodreamer.sftcore.SFTCore;

import com.gregtechceu.gtceu.api.fluids.store.FluidStorageKeys;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.CleanroomType;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MachineEntry;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.data.recipe.CustomTags;
import com.gregtechceu.gtceu.data.recipe.builder.GTRecipeBuilder;

import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.world.item.crafting.Ingredient;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTItems.*;
import static com.gregtechceu.gtceu.common.data.GTMachines.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.*;
import static com.gregtechceu.gtceu.common.data.machines.GTMultiMachines.CRACKER;
import static com.gregtechceu.gtceu.common.data.machines.GTMultiMachines.LARGE_CHEMICAL_REACTOR;
import static org.leodreamer.sftcore.common.data.SFTBlocks.*;
import static org.leodreamer.sftcore.common.data.SFTMaterials.ZIRCONIA;
import static org.leodreamer.sftcore.common.data.machine.misc.SFTChemicalMachines.*;

public final class ChemicalPlantConstructionRecipes {

    private ChemicalPlantConstructionRecipes() {}

    public static void init(RecipeOutput provider) {
        structuralParts(provider);
        pressureSystems(provider);
        fluidSystems(provider);
        powerSystems(provider);
        controlSystems(provider);
        docking(provider);
        controllers(provider);
    }

    private static void structuralParts(RecipeOutput provider) {
        BLAST_RECIPES.recipeBuilder(SFTCore.id("zirconia_dust"))
            .inputItems(dust, Rutile, 8)
            .inputItems(ingot, Yttrium)
            .inputItems(dust, SiliconDioxide, 4)
            .inputFluids(Oxygen.getFluid(4000))
            .outputItems(dust, ZIRCONIA, 16)
            .blastFurnaceTemp(5400)
            .EUt(VA[LuV]).duration(240).save(provider);

        BLAST_RECIPES.recipeBuilder(ZIRCONIA_CERAMIC_CASING.getId())
            .inputItems(frameGt, TungstenSteel, 4)
            .inputItems(plate, ZIRCONIA, 16)
            .inputItems(foil, TungstenCarbide, 16)
            .inputFluids(Argon, 1000)
            .outputItems(ZIRCONIA_CERAMIC_CASING, 2)
            .blastFurnaceTemp(4500)
            .duration(300).EUt(VA[LuV])
            .save(provider);

        FORMING_PRESS_RECIPES.recipeBuilder(CHEMICAL_GRADE_GLASS.getId())
            .inputItems(ingot, BorosilicateGlass, 16)
            .inputItems(plate, PolyvinylButyral, 8)
            .inputItems(wireFine, BorosilicateGlass, 32)
            .inputItems(plate, Polytetrafluoroethylene, 8)
            .outputItems(CHEMICAL_GRADE_GLASS, 2)
            .duration(150).EUt(VA[IV])
            .save(provider);

        FORMING_PRESS_RECIPES.recipeBuilder(ALUMINUM_2090_CASING.getId())
            .inputItems(plateDouble, Aluminium, 16)
            .inputItems(dust, Lithium, 2)
            .inputItems(foil, Copper, 16)
            .inputItems(plate, StyreneButadieneRubber, 8)
            .outputItems(ALUMINUM_2090_CASING, 2)
            .duration(120).EUt(VA[EV])
            .save(provider);

        WELDER_RECIPES.recipeBuilder(IRIDIUM_CASING.getId())
            .inputItems(frameGt, TungstenSteel, 2)
            .inputItems(plateDouble, TungstenSteel, 6)
            .inputItems(plateDouble, Iridium, 4)
            .inputItems(bolt, Iridium, 16)
            .inputFluids(TungstenCarbide, 4 * L)
            .outputItems(IRIDIUM_CASING, 2)
            .duration(180).EUt(VA[IV])
            .save(provider);

        WELDER_RECIPES.recipeBuilder(NAQUADAH_ALLOY_CASING.getId())
            .inputItems(plate, NaquadahAlloy, 12)
            .inputItems(frameGt, NaquadahAlloy, 4)
            .circuitMeta(6)
            .inputFluids(PolyphenyleneSulfide, 8 * L)
            .outputItems(NAQUADAH_ALLOY_CASING, 2)
            .duration(120).EUt(VA[LuV])
            .save(provider);

        WELDER_RECIPES.recipeBuilder(HIGH_STRENGTH_SUPPORT_CASING.getId())
            .inputItems(frameGt, TungstenSteel, 4)
            .inputItems(rodLong, Tritanium, 4)
            .inputItems(plateDouble, Tritanium, 2)
            .inputItems(bolt, TungstenSteel, 16)
            .inputFluids(NaquadahAlloy, 4 * L)
            .outputItems(HIGH_STRENGTH_SUPPORT_CASING, 2)
            .duration(150).EUt(VA[ZPM])
            .save(provider);

        ASSEMBLY_LINE_RECIPES.recipeBuilder(NEUTRONIUM_STABLE_CASING.getId())
            .inputItems(frameGt, NaquadahAlloy, 2)
            .inputItems(plateDense, NaquadahAlloy, 2)
            .inputItems(rodLong, Duranium, 4)
            .inputItems(NEUTRON_REFLECTOR, 2)
            .inputItems(plate, Neutronium, 2)
            .inputItems(bolt, Duranium, 16)
            .inputFluids(Darmstadtium, L)
            .inputFluids(Polybenzimidazole, 2 * L)
            .outputItems(NEUTRONIUM_STABLE_CASING, 2)
            .duration(390).EUt(VA[UV])
            .save(provider);
    }

    private static void pressureSystems(RecipeOutput provider) {
        WELDER_RECIPES.recipeBuilder(INCONEL_625_PIPE.getId())
            .inputItems(pipeNormalFluid, TungstenSteel, 4)
            .inputItems(plateDouble, Nickel, 4)
            .inputItems(dust, Chromium, 4)
            .inputItems(foil, Molybdenum, 8)
            .inputFluids(Niobium, L)
            .outputItems(INCONEL_625_PIPE, 2)
            .duration(210).EUt(VA[IV])
            .save(provider);

        WELDER_RECIPES.recipeBuilder(HIGH_PRESSURE_PIPE_CASING.getId())
            .inputItems(pipeNormalFluid, Titanium, 8)
            .inputItems(rodLong, TungstenSteel, 4)
            .inputItems(plateDouble, TungstenSteel, 4)
            .inputItems(ring, HSSS, 8)
            .inputFluids(TungstenCarbide, 4 * L)
            .outputItems(HIGH_PRESSURE_PIPE_CASING, 2)
            .duration(180).EUt(VA[LuV])
            .save(provider);

        CHEMICAL_RECIPES.recipeBuilder(CORROSION_RESISTANT_PIPE_CASING.getId())
            .inputItems(pipeNormalFluid, StainlessSteel, 8)
            .inputItems(dust, ZIRCONIA, 8)
            .inputFluids(Polytetrafluoroethylene, 8 * L)
            .outputItems(CORROSION_RESISTANT_PIPE_CASING, 2)
            .duration(240).EUt(VA[IV])
            .save(provider);

        WELDER_RECIPES.recipeBuilder(PRESSURE_CONTAINMENT_CASING.getId())
            .inputItems(frameGt, HastelloyC276, 2)
            .inputItems(plateDouble, TungstenSteel, 8)
            .inputItems(ring, NaquadahAlloy, 4)
            .inputItems(bolt, HSSS, 16)
            .inputFluids(Iridium, 4 * L)
            .outputItems(PRESSURE_CONTAINMENT_CASING, 2)
            .duration(240).EUt(VA[ZPM])
            .save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(GAS_TANK_CASING.getId())
            .inputItems(plateDense, TungstenSteel, 2)
            .inputItems(plateDouble, HastelloyX, 6)
            .inputItems(rodLong, HSSS, 4)
            .inputItems(bolt, NaquadahAlloy, 16)
            .inputItems(pipeLargeFluid, StainlessSteel, 4)
            .inputItems(ELECTRIC_PUMP_IV)
            .inputItems(FLUID_REGULATOR_IV)
            .inputItems(ring, SiliconeRubber, 8)
            .inputFluids(Polybenzimidazole, 8 * L)
            .outputItems(GAS_TANK_CASING, 2)
            .duration(270).EUt(VA[LuV])
            .save(provider);
    }

    private static void fluidSystems(RecipeOutput provider) {
        CANNER_RECIPES.recipeBuilder(COOLANT_PIPE_CASING.getId())
            .inputItems(pipeNormalFluid, Titanium, 8)
            .inputItems(plateDouble, Aluminium, 8)
            .inputFluids(Helium, 4000)
            .outputItems(COOLANT_PIPE_CASING, 2)
            .duration(90).EUt(VA[EV])
            .save(provider);

        WELDER_RECIPES.recipeBuilder(HEAT_SINK_CASING.getId())
            .inputItems(plateDouble, Aluminium, 4)
            .inputItems(pipeTinyFluid, Copper, 8)
            .inputItems(foil, Copper, 48)
            .inputItems(rod, Silver, 8)
            .inputFluids(Silver, 4 * L)
            .outputItems(HEAT_SINK_CASING, 2)
            .duration(120).EUt(VA[IV])
            .save(provider);

        AUTOCLAVE_RECIPES.recipeBuilder(STERILE_WATER_CASING.getId())
            .inputItems(pipeSmallFluid, Polytetrafluoroethylene, 16)
            .inputItems(GTBlocks.FILTER_CASING_STERILE)
            .inputFluids(DistilledWater, 8000)
            .outputItems(STERILE_WATER_CASING, 2)
            .duration(240).EUt(VA[LuV])
            .save(provider);
    }

    private static void powerSystems(RecipeOutput provider) {
        ASSEMBLER_RECIPES.recipeBuilder(POWER_TRANSMISSION_CASING.getId())
            .inputItems(plateDouble, Iridium, 4)
            .inputItems(plate, ZIRCONIA, 8)
            .inputItems(cableGtQuadruple, Europium, 2)
            .inputItems(wireGtDouble, IndiumTinBariumTitaniumCuprate, 4)
            .inputItems(foil, Copper, 16)
            .inputItems(springSmall, Platinum, 8)
            .inputItems(SENSOR_IV, 2)
            .inputFluids(Polybenzimidazole, 4 * L)
            .outputItems(POWER_TRANSMISSION_CASING, 2)
            .duration(210).EUt(VA[LuV])
            .save(provider);

        SPOOLING_RECIPES.recipeBuilder(IMPROVED_SUPERCONDUCTOR_COIL.getId())
            .inputItems(GTBlocks.COIL_TRINIUM)
            .inputItems(wireGtDouble, EnrichedNaquadahTriniumEuropiumDuranide, 8)
            .inputItems(foil, NiobiumTitanium, 8)
            .inputFluids(Naquadria, L)
            .outputItems(IMPROVED_SUPERCONDUCTOR_COIL)
            .duration(210).EUt(VA[UV])
            .save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(MAGTECH_CASING.getId())
            .inputItems(frameGt, Ruridit, 2)
            .inputItems(plateDouble, Iridium, 4)
            .inputItems(rodLong, SamariumMagnetic, 4)
            .inputItems(VOLTAGE_COIL_ZPM, 2)
            .inputItems(wireGtSingle, NiobiumTitanium, 16)
            .inputItems(ring, Osmiridium, 4)
            .inputItems(screw, Trinium, 16)
            .inputFluids(SolderingAlloy, 4 * L)
            .outputItems(MAGTECH_CASING, 2)
            .duration(270).EUt(VA[ZPM])
            .save(provider);
    }

    private static void controlSystems(RecipeOutput provider) {
        ASSEMBLER_RECIPES.recipeBuilder(PRECISION_PROCESSING_CASING.getId())
            .inputItems(frameGt, HSSE, 2)
            .inputItems(plate, RhodiumPlatedPalladium, 8)
            .inputItems(ROBOT_ARM_IV, 2)
            .inputItems(rodLong, TungstenSteel, 4)
            .inputItems(gearSmall, HSSS, 8)
            .inputItems(round, Osmiridium, 16)
            .inputItems(screw, TungstenCarbide, 16)
            .inputItems(CustomTags.LuV_CIRCUITS, 2)
            .inputFluids(SolderingAlloy, 4 * L)
            .outputItems(PRECISION_PROCESSING_CASING, 2)
            .duration(330).EUt(VA[ZPM])
            .save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(THREE_PROOF_COMPUTER_CASING.getId())
            .inputItems(frameGt, StainlessSteel, 2)
            .inputItems(CustomTags.ZPM_CIRCUITS, 2)
            .inputItems(GTBlocks.OPTICAL_PIPES[0], 2)
            .inputItems(wireFine, Platinum, 32)
            .inputItems(wireFine, Electrum, 64)
            .inputItems(wireGtSingle, IndiumTinBariumTitaniumCuprate, 8)
            .inputItems(plate, ZIRCONIA, 8)
            .inputItems(foil, Polybenzimidazole, 16)
            .inputFluids(Polytetrafluoroethylene, 4 * L)
            .outputItems(THREE_PROOF_COMPUTER_CASING, 2)
            .cleanroom(CleanroomType.CLEANROOM)
            .duration(300).EUt(VA[ZPM])
            .save(provider);

        CIRCUIT_ASSEMBLER_RECIPES.recipeBuilder(CHEMICAL_DISPLAY.getId())
            .inputItems(COVER_SCREEN)
            .inputItems(plate, Glass, 4)
            .inputItems(CustomTags.IV_CIRCUITS)
            .inputItems(wireFine, Gold, 8)
            .inputItems(foil, Electrum, 4)
            .inputItems(screw, StainlessSteel, 8)
            .inputFluids(SolderingAlloy, L / 2)
            .outputItems(CHEMICAL_DISPLAY)
            .duration(60).EUt(VA[IV])
            .save(provider);
    }

    private static void docking(RecipeOutput provider) {
        WELDER_RECIPES.recipeBuilder(CHEMICAL_DOCKING_FRAME.getId())
            .inputItems(frameGt, NaquadahAlloy, 2)
            .inputItems(pipeSmallFluid, Iridium, 8)
            .inputItems(foil, Polybenzimidazole, 16)
            .inputItems(screw, TungstenCarbide, 16)
            .inputFluids(SolderingAlloy, 4 * L)
            .outputItems(CHEMICAL_DOCKING_FRAME, 2)
            .duration(150).EUt(VA[LuV])
            .save(provider);

        // Gate all modules here: ordered assembly lines extract even non-consumable item inputs.
        ASSEMBLER_RECIPES.recipeBuilder(CHEMICAL_DOCKING_PORT.getId())
            .notConsumable(Ingredient.of(ULTIMATE_BATTERY))
            .inputItems(CHEMICAL_DOCKING_FRAME)
            .inputItems(ring, SiliconeRubber, 4)
            .inputItems(springSmall, NiobiumTitanium, 4)
            .inputItems(GTBlocks.OPTICAL_PIPES[0], 2)
            .inputItems(SENSOR_LuV)
            .inputItems(EMITTER_LuV)
            .inputItems(CustomTags.ZPM_CIRCUITS)
            .inputItems(wireFine, Europium, 8)
            .inputFluids(SolderingAlloy, 2 * L)
            .outputItems(CHEMICAL_DOCKING_PORT)
            .duration(180).EUt(VA[UV])
            .save(provider);
    }

    private static GTRecipeBuilder module(
        MachineEntry<MultiblockMachineDefinition> controller, MachineEntry<?> sample, int computation
    ) {
        return ASSEMBLY_LINE_RECIPES.recipeBuilder(controller.getId())
            .inputItems(HULL[UV])
            .inputItems(CHEMICAL_DOCKING_PORT)
            .inputItems(CustomTags.UV_CIRCUITS, 2)
            .inputFluids(SolderingAlloy, 8 * L)
            .outputItems(controller)
            .stationResearch(b -> b.researchStack(sample.asStack()).CWUt(computation).EUt(VA[UV]))
            .EUt(VA[UV]);
    }

    private static void controllers(RecipeOutput provider) {
        ASSEMBLER_RECIPES.recipeBuilder(CHEMICAL_JUNCTION_MODULE.getId())
            .inputItems(HULL[UV])
            .inputItems(CHEMICAL_DOCKING_PORT)
            .inputItems(CHEMICAL_DOCKING_FRAME, 4)
            .inputItems(pipeLargeFluid, Duranium, 4)
            .inputItems(ring, NaquadahAlloy, 16)
            .inputItems(bolt, TungstenCarbide, 32)
            .inputItems(ELECTRIC_PUMP_ZPM, 4)
            .inputItems(GTBlocks.OPTICAL_PIPES[0], 4)
            .inputItems(CustomTags.UV_CIRCUITS, 2)
            .inputFluids(Polybenzimidazole, 8 * L)
            .outputItems(CHEMICAL_JUNCTION_MODULE)
            .EUt(VA[UV]).duration(600).save(provider);

        module(CHEMICAL_RESEARCH_MODULE, SCANNER[UV], 112)
            .inputItems(THREE_PROOF_COMPUTER_CASING, 2)
            .inputItems(lens, Diamond, 4)
            .inputItems(SENSOR_UV, 2)
            .inputItems(EMITTER_UV, 2)
            .inputItems(GTBlocks.OPTICAL_PIPES[0], 8)
            .inputItems(wireFine, Europium, 32)
            .inputItems(screw, Platinum, 16)
            .inputItems(TOOL_DATA_MODULE)
            .inputItems(CHEMICAL_DISPLAY, 2)
            .inputFluids(Polybenzimidazole, 8 * L)
            .inputFluids(Naquadria, 2 * L)
            .duration(1200).save(provider);

        module(GROUP_SUBSTITUTION_MODULE, CHEMICAL_REACTOR[UV], 64)
            .inputItems(CHEMICAL_REACTOR[ZPM], 2)
            .inputItems(plateDouble, HastelloyC276, 8)
            .inputItems(CORROSION_RESISTANT_PIPE_CASING, 2)
            .inputItems(pipeSmallFluid, Polytetrafluoroethylene, 16)
            .inputItems(foil, Platinum, 32)
            .inputItems(ring, SiliconeRubber, 16)
            .inputItems(screw, Iridium, 32)
            .inputItems(ELECTRIC_PUMP_UV, 2)
            .inputItems(FLUID_REGULATOR_ZPM, 2)
            .inputFluids(Polytetrafluoroethylene, 16 * L)
            .duration(780).save(provider);

        module(MOLECULAR_COUPLING_MODULE, MIXER[UV], 64)
            .inputItems(MIXER[ZPM], 2)
            .inputItems(GAS_TANK_CASING, 2)
            .inputItems(plateDense, NaquadahAlloy, 4)
            .inputItems(rodLong, Tritanium, 8)
            .inputItems(rotor, Osmiridium, 4)
            .inputItems(round, Osmiridium, 32)
            .inputItems(gearSmall, RhodiumPlatedPalladium, 8)
            .inputItems(ELECTRIC_PISTON_UV, 2)
            .inputFluids(Osmiridium, 4 * L)
            .inputFluids(Lubricant, 4000)
            .duration(840).save(provider);

        module(MOLECULAR_CLEAVAGE_MODULE, ELECTROLYZER[UV], 80)
            .inputItems(CRACKER)
            .inputItems(plateDouble, HastelloyX, 12)
            .inputItems(pipeNormalFluid, Tungsten, 8)
            .inputItems(GTBlocks.COIL_TRINIUM, 4)
            .inputItems(spring, Trinium, 16)
            .inputItems(foil, Osmium, 32)
            .inputItems(bolt, Molybdenum, 32)
            .inputItems(wireGtQuadruple, UraniumRhodiumDinaquadide, 8)
            .inputItems(EMITTER_UV, 2)
            .inputFluids(TungstenCarbide, 8 * L)
            .duration(900).save(provider);

        module(MOLECULAR_CYCLIZATION_MODULE, POLARIZER[UV], 96)
            .inputItems(POLARIZER[ZPM], 2)
            .inputItems(rodLong, SamariumMagnetic, 8)
            .inputItems(ring, Tritanium, 16)
            .inputItems(IMPROVED_SUPERCONDUCTOR_COIL, 4)
            .inputItems(wireGtDouble, EnrichedNaquadahTriniumEuropiumDuranide, 16)
            .inputItems(foil, NiobiumTitanium, 32)
            .inputItems(bolt, Duranium, 32)
            .inputItems(FIELD_GENERATOR_UV)
            .inputFluids(Helium.getFluid(FluidStorageKeys.LIQUID, 8000))
            .duration(1020).save(provider);

        module(POLYMERIZATION_MODULE, AUTOCLAVE[UV], 80)
            .inputItems(LARGE_CHEMICAL_REACTOR)
            .inputItems(PRESSURE_CONTAINMENT_CASING, 2)
            .inputItems(rodLong, Darmstadtium, 8)
            .inputItems(rotor, NaquadahAlloy, 4)
            .inputItems(gear, Tritanium, 4)
            .inputItems(ELECTRIC_MOTOR_UV, 2)
            .inputItems(pipeSmallFluid, NiobiumTitanium, 16)
            .inputItems(ring, SiliconeRubber, 16)
            .inputItems(bolt, Darmstadtium, 32)
            .inputFluids(Polybenzimidazole, 8 * L)
            .inputFluids(StyreneButadieneRubber, 16 * L)
            .duration(960).save(provider);

        ASSEMBLY_LINE_RECIPES.recipeBuilder(CHEMICAL_CONTROL_CORE.getId())
            .inputItems(HULL[UHV])
            .inputItems(NEUTRONIUM_STABLE_CASING, 2)
            .inputItems(rodLong, Duranium, 16)
            .inputItems(plateDouble, Darmstadtium, 8)
            .inputItems(bolt, Neutronium, 32)
            .inputItems(LARGE_CHEMICAL_REACTOR, 2)
            .inputItems(pipeLargeFluid, Duranium, 8)
            .inputItems(CHEMICAL_DOCKING_PORT, 3)
            .inputItems(ELECTRIC_PUMP_UV, 8)
            .inputItems(ROBOT_ARM_UV, 4)
            .inputItems(FIELD_GENERATOR_UV, 2)
            .inputItems(CustomTags.UHV_CIRCUITS, 2)
            .inputItems(CustomTags.UV_CIRCUITS, 4)
            .inputItems(wireGtDouble, EnrichedNaquadahTriniumEuropiumDuranide, 16)
            .inputItems(GTBlocks.OPTICAL_PIPES[0], 16)
            .inputItems(CHEMICAL_DISPLAY, 2)
            .inputFluids(SolderingAlloy.getFluid(32 * L))
            .inputFluids(Polybenzimidazole.getFluid(16 * L))
            .inputFluids(Naquadria.getFluid(8 * L))
            .outputItems(CHEMICAL_CONTROL_CORE)
            .stationResearch(b -> b.researchStack(LARGE_CHEMICAL_REACTOR.asStack()).CWUt(128).EUt(VA[UV]))
            .duration(1800).EUt(VA[UHV]).save(provider);
    }
}
