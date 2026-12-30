package org.leodreamer.sftcore.common.data.recipe.machine;

import org.leodreamer.sftcore.SFTCore;

import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MachineEntry;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.data.recipe.CustomTags;
import com.gregtechceu.gtceu.data.recipe.builder.GTRecipeBuilder;

import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.world.item.crafting.Ingredient;

import com.tterrag.registrate.util.entry.BlockEntry;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTItems.*;
import static com.gregtechceu.gtceu.common.data.GTMachines.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.ASSEMBLER_RECIPES;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.ASSEMBLY_LINE_RECIPES;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.BLAST_RECIPES;
import static com.gregtechceu.gtceu.common.data.machines.GTMultiMachines.CRACKER;
import static com.gregtechceu.gtceu.common.data.machines.GTMultiMachines.LARGE_CHEMICAL_REACTOR;
import static org.leodreamer.sftcore.common.data.SFTBlocks.*;
import static org.leodreamer.sftcore.common.data.SFTMaterials.ZIRCONIA;
import static org.leodreamer.sftcore.common.data.machine.misc.SFTChemicalMachines.*;

public final class ChemicalPlantConstructionRecipes {

    private ChemicalPlantConstructionRecipes() {}

    public static void init(RecipeOutput provider) {
        structuralParts(provider);
        processEquipment(provider);
        docking(provider);
        controllers(provider);
    }

    private static GTRecipeBuilder batch(BlockEntry<?> part, int tier) {
        return ASSEMBLER_RECIPES.recipeBuilder(part.getId())
            .outputItems(part, 2)
            .EUt(VA[tier]).duration(200);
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

        batch(ZIRCONIA_CERAMIC_CASING, LuV)
            .inputItems(plate, ZIRCONIA, 16)
            .inputItems(frameGt, TungstenSteel, 4)
            .inputFluids(Polybenzimidazole.getFluid(4 * L))
            .save(provider);

        batch(CHEMICAL_GRADE_GLASS, IV)
            .inputItems(GTBlocks.CASING_LAMINATED_GLASS, 8)
            .inputItems(wireFine, BorosilicateGlass, 32)
            .inputFluids(Polytetrafluoroethylene.getFluid(8 * L))
            .save(provider);

        batch(IRIDIUM_CASING, LuV)
            .inputItems(GTBlocks.CASING_TUNGSTENSTEEL_ROBUST, 4)
            .inputItems(plate, Iridium, 8)
            .inputFluids(TungstenCarbide.getFluid(4 * L))
            .save(provider);

        batch(NAQUADAH_ALLOY_CASING, LuV)
            .inputItems(frameGt, NaquadahAlloy, 4)
            .inputItems(plate, NaquadahAlloy, 12)
            .inputFluids(PolyphenyleneSulfide.getFluid(8 * L))
            .save(provider);

        batch(ALUMINUM_2090_CASING, IV)
            .inputItems(plate, Aluminium, 32)
            .inputItems(dust, Lithium, 2)
            .inputItems(foil, Copper, 16)
            .inputFluids(StyreneButadieneRubber.getFluid(8 * L))
            .save(provider);

        batch(NEUTRONIUM_STABLE_CASING, UV)
            .inputItems(NAQUADAH_ALLOY_CASING, 2)
            .inputItems(plate, Neutronium, 2)
            .inputFluids(Darmstadtium.getFluid(L))
            .save(provider);

        batch(HIGH_STRENGTH_SUPPORT_CASING, ZPM)
            .inputItems(frameGt, TungstenSteel, 4)
            .inputItems(plate, Tritanium, 8)
            .inputFluids(NaquadahAlloy.getFluid(4 * L))
            .save(provider);
    }

    private static void processEquipment(RecipeOutput provider) {
        batch(INCONEL_625_PIPE, LuV)
            .inputItems(pipeNormalFluid, TungstenSteel, 4)
            .inputItems(plate, Nickel, 8)
            .inputItems(dust, Chromium, 4)
            .inputItems(dust, Molybdenum, 2)
            .inputFluids(Niobium.getFluid(L))
            .save(provider);

        batch(HIGH_PRESSURE_PIPE_CASING, LuV)
            .inputItems(INCONEL_625_PIPE, 2)
            .inputItems(plate, TungstenSteel, 8)
            .inputFluids(TungstenCarbide.getFluid(4 * L))
            .save(provider);

        batch(CORROSION_RESISTANT_PIPE_CASING, LuV)
            .inputItems(INCONEL_625_PIPE, 2)
            .inputItems(dust, ZIRCONIA, 8)
            .inputFluids(Polytetrafluoroethylene.getFluid(8 * L))
            .save(provider);

        batch(PRESSURE_CONTAINMENT_CASING, ZPM)
            .inputItems(NAQUADAH_ALLOY_CASING, 2)
            .inputItems(plateDouble, TungstenSteel, 8)
            .inputFluids(Iridium.getFluid(4 * L))
            .save(provider);

        batch(GAS_TANK_CASING, ZPM)
            .inputItems(PRESSURE_CONTAINMENT_CASING, 2)
            .inputItems(HIGH_PRESSURE_PIPE_CASING, 2)
            .inputItems(ELECTRIC_PUMP_IV, 2)
            .inputFluids(Polybenzimidazole.getFluid(8 * L))
            .save(provider);

        batch(COOLANT_PIPE_CASING, LuV)
            .inputItems(pipeNormalFluid, Titanium, 8)
            .inputItems(plate, Aluminium, 16)
            .inputFluids(Helium.getFluid(4000))
            .save(provider);

        batch(HEAT_SINK_CASING, LuV)
            .inputItems(COOLANT_PIPE_CASING, 2)
            .inputItems(foil, Copper, 48)
            .inputFluids(Silver.getFluid(4 * L))
            .save(provider);

        batch(STERILE_WATER_CASING, LuV)
            .inputItems(CORROSION_RESISTANT_PIPE_CASING, 2)
            .inputItems(GTBlocks.FILTER_CASING_STERILE)
            .inputFluids(DistilledWater.getFluid(8000))
            .save(provider);

        batch(POWER_TRANSMISSION_CASING, ZPM)
            .inputItems(GTBlocks.HIGH_POWER_CASING, 4)
            .inputItems(cableGtSingle, Europium, 8)
            .inputFluids(Polybenzimidazole.getFluid(4 * L))
            .save(provider);

        batch(IMPROVED_SUPERCONDUCTOR_COIL, UV)
            .inputItems(GTBlocks.COIL_TRINIUM, 2)
            .inputItems(wireGtDouble, EnrichedNaquadahTriniumEuropiumDuranide, 8)
            .inputFluids(Naquadria.getFluid(2 * L))
            .save(provider);

        batch(MAGTECH_CASING, ZPM)
            .inputItems(IRIDIUM_CASING, 2)
            .inputItems(rodLong, SamariumMagnetic, 4)
            .inputItems(VOLTAGE_COIL_ZPM, 2)
            .inputFluids(SolderingAlloy.getFluid(4 * L))
            .save(provider);
    }

    private static void docking(RecipeOutput provider) {
        batch(PRECISION_PROCESSING_CASING, ZPM)
            .inputItems(IRIDIUM_CASING, 2)
            .inputItems(ROBOT_ARM_IV, 2)
            .inputItems(CustomTags.LuV_CIRCUITS, 2)
            .inputFluids(SolderingAlloy.getFluid(4 * L))
            .save(provider);

        batch(THREE_PROOF_COMPUTER_CASING, ZPM)
            .inputItems(GTBlocks.ADVANCED_COMPUTER_CASING, 2)
            .inputItems(plate, ZIRCONIA, 8)
            .inputItems(foil, Polybenzimidazole, 16)
            .inputFluids(Polytetrafluoroethylene.getFluid(4 * L))
            .save(provider);

        batch(CHEMICAL_DOCKING_FRAME, ZPM)
            .inputItems(NAQUADAH_ALLOY_CASING, 2)
            .inputItems(INCONEL_625_PIPE, 2)
            .inputItems(foil, Polybenzimidazole, 16)
            .inputFluids(SolderingAlloy.getFluid(4 * L))
            .save(provider);

        // Gate all modules here: ordered assembly lines extract even non-consumable item inputs.
        batch(CHEMICAL_DOCKING_PORT, ZPM)
            .notConsumable(Ingredient.of(ULTIMATE_BATTERY))
            .inputItems(CHEMICAL_DOCKING_FRAME, 2)
            .inputItems(SENSOR_LuV)
            .inputItems(EMITTER_LuV)
            .inputItems(CustomTags.ZPM_CIRCUITS, 2)
            .inputFluids(SolderingAlloy.getFluid(4 * L))
            .save(provider);

        batch(CHEMICAL_DISPLAY, LuV)
            .inputItems(THREE_PROOF_COMPUTER_CASING, 2)
            .inputItems(COVER_SCREEN, 2)
            .inputItems(CustomTags.IV_CIRCUITS, 2)
            .inputFluids(SolderingAlloy.getFluid(L))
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
            .inputFluids(Polybenzimidazole, 8 * L)
            .outputItems(controller)
            .stationResearch(b -> b.researchStack(sample.asStack()).CWUt(computation).EUt(VA[UV]))
            .EUt(VA[UV]);
    }

    private static void controllers(RecipeOutput provider) {
        ASSEMBLER_RECIPES.recipeBuilder(CHEMICAL_JUNCTION_MODULE.getId())
            .inputItems(HULL[UV])
            .inputItems(CHEMICAL_DOCKING_PORT)
            .inputItems(CustomTags.UV_CIRCUITS, 2)
            .inputItems(CHEMICAL_DOCKING_FRAME, 8)
            .inputItems(HIGH_PRESSURE_PIPE_CASING, 4)
            .inputItems(ELECTRIC_PUMP_ZPM, 4)
            .inputFluids(Polybenzimidazole, 8 * L)
            .outputItems(CHEMICAL_JUNCTION_MODULE)
            .EUt(VA[UV]).duration(600).save(provider);

        module(CHEMICAL_RESEARCH_MODULE, SCANNER[UV], 112)
            .inputItems(THREE_PROOF_COMPUTER_CASING, 8)
            .inputItems(CHEMICAL_DISPLAY, 4)
            .inputItems(TOOL_DATA_MODULE)
            .inputItems(SENSOR_UV, 2)
            .inputItems(EMITTER_UV, 2)
            .inputFluids(Naquadria, 2 * L)
            .duration(1200).save(provider);

        module(GROUP_SUBSTITUTION_MODULE, CHEMICAL_REACTOR[UV], 64)
            .inputItems(CHEMICAL_REACTOR[ZPM], 2)
            .inputItems(CORROSION_RESISTANT_PIPE_CASING, 8)
            .inputItems(STERILE_WATER_CASING, 4)
            .inputItems(ELECTRIC_PUMP_UV, 2)
            .inputFluids(Polytetrafluoroethylene, 16 * L)
            .duration(800).save(provider);

        module(MOLECULAR_COUPLING_MODULE, MIXER[UV], 64)
            .inputItems(MIXER[ZPM], 2)
            .inputItems(GAS_TANK_CASING, 8)
            .inputItems(HIGH_PRESSURE_PIPE_CASING, 4)
            .inputItems(ELECTRIC_PISTON_UV, 2)
            .inputFluids(Lubricant, 4000)
            .duration(800).save(provider);

        module(MOLECULAR_CLEAVAGE_MODULE, ELECTROLYZER[UV], 80)
            .inputItems(CRACKER)
            .inputItems(GTBlocks.COIL_TRINIUM, 8)
            .inputItems(HEAT_SINK_CASING, 8)
            .inputItems(EMITTER_UV, 2)
            .inputFluids(TungstenCarbide, 8 * L)
            .duration(900).save(provider);

        module(MOLECULAR_CYCLIZATION_MODULE, POLARIZER[UV], 96)
            .inputItems(POLARIZER[ZPM], 2)
            .inputItems(IMPROVED_SUPERCONDUCTOR_COIL, 8)
            .inputItems(MAGTECH_CASING, 8)
            .inputItems(FIELD_GENERATOR_UV)
            .inputFluids(Helium, 8000)
            .duration(1000).save(provider);

        module(POLYMERIZATION_MODULE, AUTOCLAVE[UV], 80)
            .inputItems(LARGE_CHEMICAL_REACTOR)
            .inputItems(PRESSURE_CONTAINMENT_CASING, 8)
            .inputItems(COOLANT_PIPE_CASING, 8)
            .inputItems(ELECTRIC_MOTOR_UV, 2)
            .inputFluids(StyreneButadieneRubber, 16 * L)
            .duration(900).save(provider);

        ASSEMBLY_LINE_RECIPES.recipeBuilder(CHEMICAL_CONTROL_CORE.getId())
            .inputItems(HULL[UHV])
            .inputItems(LARGE_CHEMICAL_REACTOR, 2)
            .inputItems(NEUTRONIUM_STABLE_CASING, 8)
            .inputItems(CHEMICAL_DOCKING_PORT, 3)
            .inputItems(CHEMICAL_DISPLAY, 8)
            .inputItems(FIELD_GENERATOR_UV, 2)
            .inputItems(ELECTRIC_PUMP_UV, 8)
            .inputItems(ROBOT_ARM_UV, 4)
            .inputItems(CustomTags.UHV_CIRCUITS, 2)
            .inputItems(CustomTags.UV_CIRCUITS, 4)
            .inputItems(wireGtDouble, EnrichedNaquadahTriniumEuropiumDuranide, 16)
            .inputFluids(SolderingAlloy.getFluid(32 * L))
            .inputFluids(Polybenzimidazole.getFluid(16 * L))
            .inputFluids(Naquadria.getFluid(8 * L))
            .outputItems(CHEMICAL_CONTROL_CORE)
            .stationResearch(b -> b.researchStack(LARGE_CHEMICAL_REACTOR.asStack()).CWUt(128).EUt(VA[UV]))
            .duration(1800).EUt(VA[UHV]).save(provider);
    }
}
