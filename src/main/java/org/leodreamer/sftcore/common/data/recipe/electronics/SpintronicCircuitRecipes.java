package org.leodreamer.sftcore.common.data.recipe.electronics;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.common.data.recipe.builder.SFTRecipeBuilder;
import org.leodreamer.sftcore.common.machine.multiblock.PrecisionCircuitFabricationLineMachine;

import com.gregtechceu.gtceu.api.machine.multiblock.CleanroomType;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.data.recipe.CustomTags;

import net.minecraft.data.recipes.RecipeOutput;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.*;
import static org.leodreamer.sftcore.api.optics.OpticalBand.NUV;
import static org.leodreamer.sftcore.common.data.SFTBlocks.OPTICAL_FIBER_PIPE;
import static org.leodreamer.sftcore.common.data.SFTBlocks.OPTICAL_TRUNK;
import static org.leodreamer.sftcore.common.data.SFTItems.*;
import static org.leodreamer.sftcore.common.data.SFTMaterials.*;
import static org.leodreamer.sftcore.common.data.recipe.SFTRecipeTypes.*;

public final class SpintronicCircuitRecipes {

    private SpintronicCircuitRecipes() {}

    public static void init(RecipeOutput provider) {
        substrates(provider);
        components(provider);
        processors(provider);
        masters(provider);
        assemblies(provider);
        supercomputers(provider);
        mainframes(provider);
    }

    private static void substrates(RecipeOutput provider) {
        ASSEMBLER_RECIPES.recipeBuilder(SPINTRONIC_CIRCUIT_BOARD.getId())
            .inputItems(plate, GADOLINIUM_GALLIUM_GARNET, 2)
            .inputItems(foil, PHASE_SILICIDE, 8)
            .inputItems(foil, MAGNETARIUM, 4)
            .inputItems(plate, ALUMINIUM_SCANDIUM_NITRIDE, 2)
            .inputFluids(SPIN_ON_GLASS, 500)
            .outputItems(SPINTRONIC_CIRCUIT_BOARD, 4)
            .cleanroom(CleanroomType.CLEANROOM)
            .duration(360).EUt(VA[UHV]).save(provider);

        LARGE_CHEMICAL_RECIPES.recipeBuilder(SPINTRONIC_PRINTED_CIRCUIT_BOARD.getId())
            .inputItems(SPINTRONIC_CIRCUIT_BOARD, 4)
            .inputItems(foil, MU_METAL, 8)
            .inputItems(wireFine, SCANDIUM_STARWEAVE, 16)
            .inputFluids(MAGNESIUM_ACETYLACETONATE, 250)
            .inputFluids(SPIN_POLARIZED_INK, 500)
            .inputFluids(MAGNETARIUM_PHOTORESIST, 250)
            .outputItems(SPINTRONIC_PRINTED_CIRCUIT_BOARD, 4)
            .cleanroom(CleanroomType.CLEANROOM)
            .duration(280).EUt(VA[UHV]).save(provider);

        SFTRecipeBuilder.of("spintronic_cpu_wafer", LASER_DIRECT_WRITER_RECIPES)
            .inputLight(NUV, 4)
            .inputItems(GTItems.QUBIT_CENTRAL_PROCESSING_UNIT_WAFER)
            .outputItems(SPINTRONIC_CPU_WAFER)
            .duration(1200).EUt(VA[UEV]).save(provider);

        WaferRecipes.photomask(provider, SPINTRONIC_CPU_WAFER, SPINTRONIC_CPU_PHOTOMASK, UEV);
        SFTRecipeBuilder.of("spintronic_cpu_wafer", PROJECTION_STEPPER_RECIPES)
            .inputLight(NUV, 16)
            .inputItems(GTItems.QUBIT_CENTRAL_PROCESSING_UNIT_WAFER)
            .notConsumable(SPINTRONIC_CPU_PHOTOMASK.asStack())
            .inputFluids(MAGNETARIUM_PHOTORESIST, 100)
            .outputItems(SPINTRONIC_CPU_WAFER)
            .duration(300).EUt(VA[UEV]).save(provider);

        WAFER_FABRICATION_RECIPES.recipeBuilder(SPINTRONIC_CPU_CHIP.getId())
            .inputItems(SPINTRONIC_CPU_WAFER)
            .inputItems(foil, MAGNETARIUM, 2)
            .inputFluids(Lubricant, 250)
            .inputFluids(MAGNETARIUM_PHOTORESIST, WaferRecipeOutput.RESIST_PER_BATCH)
            .outputItems(SPINTRONIC_CPU_CHIP, 8)
            .cleanroom(CleanroomType.CLEANROOM)
            .duration(320).EUt(VA[UHV]).save(provider);
    }

    private static void components(RecipeOutput provider) {
        LARGE_CHEMICAL_RECIPES.recipeBuilder(MAGNETIC_TUNNEL_JUNCTION_ARRAY.getId())
            .inputItems(FERROELECTRIC_MEMORY, 4)
            .inputItems(foil, GERMANIUM_ANTIMONY_TELLURIUM, 8)
            .inputItems(foil, MAGNETARIUM, 2)
            .inputFluids(MAGNESIUM_ACETYLACETONATE, 250)
            .inputFluids(SPIN_POLARIZED_INK, 500)
            .outputItems(MAGNETIC_TUNNEL_JUNCTION_ARRAY, 4)
            .cleanroom(CleanroomType.CLEANROOM)
            .duration(240).EUt(VA[UHV]).save(provider);

        // Dicing a photonic wafer supplies four interconnect chips per active chip.
        CIRCUIT_ASSEMBLER_RECIPES.recipeBuilder(PHOTONIC_INTERPOSER.getId())
            .inputItems(plate, GADOLINIUM_GALLIUM_GARNET)
            .inputItems(OPTICAL_INTERCONNECT_CHIP, 4)
            .inputItems(GRATING_COUPLER)
            .inputFluids(INDEX_MATCHING_GEL, 250)
            .outputItems(PHOTONIC_INTERPOSER)
            .cleanroom(CleanroomType.CLEANROOM)
            .duration(180).EUt(VA[UHV]).save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(MICROCHANNEL_COLD_PLATE.getId())
            .inputItems(plate, SILVER_ZIRCONIUM_COPPER)
            .inputItems(plate, BISMUTH_TELLURIDE, 2)
            .inputItems(pipeTinyFluid, NiobiumTitanium, 4)
            .inputFluids(DIAMOND_THERMAL_PASTE, 250)
            .outputItems(MICROCHANNEL_COLD_PLATE)
            .duration(150).EUt(VA[UV]).save(provider);
    }

    private static void processors(RecipeOutput provider) {
        CIRCUIT_ASSEMBLER_RECIPES.recipeBuilder(SFTCore.id("spintronic_processor_uv"))
            .inputItems(SPINTRONIC_PRINTED_CIRCUIT_BOARD)
            .inputItems(SPINTRONIC_CPU_CHIP, 2)
            .inputItems(MAGNETIC_TUNNEL_JUNCTION_ARRAY, 4)
            .inputItems(PRINTED_SMD_TRANSISTOR, 16)
            .inputItems(round, ECLIPSIUM, 16)
            .inputFluids(ANISOTROPIC_CONDUCTIVE_ADHESIVE, 125)
            .outputItems(SPINTRONIC_PROCESSOR, 4)
            .cleanroom(CleanroomType.CLEANROOM)
            .duration(400).EUt(VA[UHV]).save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(SPINTRONIC_ARRAY_PLATE.getId())
            .inputItems(CustomTags.UEV_CIRCUITS)
            .inputItems(SPINTRONIC_PROCESSOR, 4)
            .inputItems(plate, GADOLINIUM_GALLIUM_GARNET, 4)
            .inputItems(foil, MAGNETARIUM, 16)
            .inputItems(ACTIVE_PHOTONIC_CHIP, 4)
            .inputItems(DETECTOR_FILM, 8)
            .inputFluids(MAGNETARIUM_PHOTORESIST, 1000)
            .outputItems(SPINTRONIC_ARRAY_PLATE)
            .cleanroom(CleanroomType.CLEANROOM)
            .duration(900).EUt(VA[UEV]).save(provider);

        ROLL_TO_ROLL_RECIPES.recipeBuilder(SFTCore.id("spintronic_processor_uv_array"))
            .notConsumable(SPINTRONIC_ARRAY_PLATE.asStack())
            .inputItems(SPINTRONIC_PRINTED_CIRCUIT_BOARD, 2)
            .inputItems(SPINTRONIC_CPU_CHIP, 2)
            .inputItems(MAGNETIC_TUNNEL_JUNCTION_ARRAY, 4)
            .inputFluids(SPIN_POLARIZED_INK, 500)
            .inputFluids(MAGNESIUM_ACETYLACETONATE, 250)
            .inputFluids(DOPED_SEMICONDUCTOR_INK, 500)
            .inputFluids(SPIN_ON_GLASS, 500)
            .outputItems(SPINTRONIC_PROCESSOR, 16)
            .duration(640).EUt(VA[UEV]).save(provider);
    }

    private static void masters(RecipeOutput provider) {
        ASSEMBLER_RECIPES.recipeBuilder(BLANK_PROCESS_MASTER.getId())
            .inputItems(plate, GADOLINIUM_GALLIUM_GARNET, 8)
            .inputItems(foil, GERMANIUM_ANTIMONY_TELLURIUM, 32)
            .inputItems(plate, ASTERIUM, 4)
            .inputItems(POLISHED_LANTHANUM_GLASS, 8)
            .inputItems(PIEZOELECTRIC_FILM, 16)
            .inputItems(FERROELECTRIC_MEMORY, 32)
            .inputItems(MEMORY_CONTROLLER_CHIP, 8)
            .inputItems(CustomTags.UEV_CIRCUITS, 2)
            .inputFluids(SPIN_ON_GLASS, 2000)
            .outputItems(BLANK_PROCESS_MASTER)
            .cleanroom(CleanroomType.CLEANROOM)
            .duration(1800).EUt(VA[UEV]).save(provider);

        ASSEMBLY_LINE_RECIPES.recipeBuilder(SPINTRONIC_ASSEMBLY_MASTER.getId())
            .inputItems(BLANK_PROCESS_MASTER)
            .inputItems(SPINTRONIC_PROCESSOR_ASSEMBLY, 8)
            .inputItems(SPINTRONIC_CPU_WAFER, 8)
            .inputItems(GTItems.SENSOR_UEV, 2)
            .inputItems(GTItems.EMITTER_UEV, 2)
            .inputItems(ACTIVE_PHOTONIC_CHIP, 16)
            .inputItems(OPTICAL_INTERCONNECT_CHIP, 32)
            .inputItems(DETECTOR_FILM, 16)
            .inputItems(gem, HIGH_PURITY_MAGNETARIUM, 8)
            .inputItems(wireFine, SCANDIUM_STARWEAVE, 64)
            .inputFluids(MAGNETARIUM_PHOTORESIST, 8000)
            .inputFluids(MAGNESIUM_ACETYLACETONATE, 2000)
            .inputFluids(ANISOTROPIC_CONDUCTIVE_ADHESIVE, 2000)
            .outputItems(SPINTRONIC_ASSEMBLY_MASTER)
            .duration(3600).EUt(VA[UEV]).save(provider);

        ASSEMBLY_LINE_RECIPES.recipeBuilder(SPINTRONIC_SUPERCOMPUTER_MASTER.getId())
            .inputItems(BLANK_PROCESS_MASTER)
            .inputItems(SPINTRONIC_SUPERCOMPUTER, 6)
            .inputItems(GTItems.ROBOT_ARM_UEV, 4)
            .inputItems(GTItems.SENSOR_UEV, 4)
            .inputItems(GTItems.FIELD_GENERATOR_UHV, 4)
            .inputItems(ACTIVE_PHOTONIC_CHIP, 32)
            .inputItems(GRATING_COUPLER, 32)
            .inputItems(FERROELECTRIC_MEMORY, 64)
            .inputItems(gem, HIGH_PURITY_MAGNETARIUM, 16)
            .inputItems(foil, MU_METAL, 64)
            .inputItems(wireGtDouble, SCANDIUM_STARWEAVE, 16)
            .inputFluids(MAGNETARIUM_PHOTORESIST, 12000)
            .inputFluids(INDEX_MATCHING_GEL, 4000)
            .inputFluids(NANOSILVER_PASTE, 2000)
            .inputFluids(SUB_KELVIN_COOLANT, 2000)
            .outputItems(SPINTRONIC_SUPERCOMPUTER_MASTER)
            .duration(5400).EUt(VA[UEV]).save(provider);

        ASSEMBLY_LINE_RECIPES.recipeBuilder(SPINTRONIC_MAINFRAME_MASTER.getId())
            .inputItems(BLANK_PROCESS_MASTER)
            .inputItems(SPINTRONIC_MAINFRAME, 4)
            .inputItems(GTItems.FIELD_GENERATOR_UEV, 4)
            .inputItems(GTItems.SENSOR_UEV, 8)
            .inputItems(GTItems.EMITTER_UEV, 8)
            .inputItems(GTItems.GRAVI_STAR, 16)
            .inputItems(ACTIVE_PHOTONIC_CHIP, 64)
            .inputItems(OPTICAL_TRUNK, 16)
            .inputItems(MEMORY_CONTROLLER_CHIP, 64)
            .inputItems(gem, HIGH_PURITY_MAGNETARIUM, 32)
            .inputItems(plateDouble, ECLIPSE_STEEL, 16)
            .inputItems(wireGtQuadruple, ASTERIUM_GADOLINIUM_CUPRATE, 8)
            .inputFluids(MAGNETARIUM_PHOTORESIST, 16000)
            .inputFluids(DIAMOND_THERMAL_PASTE, 4000)
            .inputFluids(SPIN_POLARIZED_INK, 8000)
            .inputFluids(SUB_KELVIN_COOLANT, 8000)
            .outputItems(SPINTRONIC_MAINFRAME_MASTER)
            .duration(7200).EUt(VA[UIV]).save(provider);
    }

    private static void assemblies(RecipeOutput provider) {
        ASSEMBLY_LINE_RECIPES.recipeBuilder(SPINTRONIC_PROCESSOR_ASSEMBLY.getId())
            .inputItems(SPINTRONIC_PRINTED_CIRCUIT_BOARD, 2)
            .inputItems(SPINTRONIC_PROCESSOR, 4)
            .inputItems(MAGNETIC_TUNNEL_JUNCTION_ARRAY, 8)
            .inputItems(PRINTED_SMD_INDUCTOR, 8)
            .inputItems(PRINTED_SMD_DIODE, 16)
            .inputItems(MEMORY_CONTROLLER_CHIP, 4)
            .inputItems(OPTICAL_INTERCONNECT_CHIP, 8)
            .inputItems(ACTIVE_PHOTONIC_CHIP, 2)
            .inputItems(plate, ALUMINIUM_SCANDIUM_NITRIDE, 4)
            .inputItems(springSmall, SCANDIUM_STARWEAVE, 8)
            .inputItems(wireFine, ASTERIUM, 16)
            .inputFluids(ANISOTROPIC_CONDUCTIVE_ADHESIVE, 500)
            .inputFluids(INDEX_MATCHING_GEL, 250)
            .inputFluids(SPIN_ON_GLASS, 500)
            .stationResearch(b -> b.researchStack(SPINTRONIC_PROCESSOR.asStack()).CWUt(128).EUt(VA[UHV]))
            .outputItems(SPINTRONIC_PROCESSOR_ASSEMBLY)
            .duration(900).EUt(VA[UHV]).save(provider);

        PRECISION_CIRCUIT_FABRICATION_RECIPES.recipeBuilder(SPINTRONIC_ASSEMBLY_MASTER.getId())
            .addData(PrecisionCircuitFabricationLineMachine.REQUIRED_TIER, 1)
            .notConsumable(SPINTRONIC_ASSEMBLY_MASTER.asStack())
            .inputItems(SPINTRONIC_PRINTED_CIRCUIT_BOARD, 2)
            .inputItems(SPINTRONIC_PROCESSOR, 4)
            .inputItems(MAGNETIC_TUNNEL_JUNCTION_ARRAY, 4)
            .inputItems(MEMORY_CONTROLLER_CHIP, 4)
            .inputItems(ACTIVE_PHOTONIC_CHIP, 2)
            .inputItems(GRATING_COUPLER, 4)
            .inputItems(foil, PHASE_SILICIDE, 16)
            .inputItems(gem, HIGH_PURITY_MAGNETARIUM, 2)
            .inputFluids(SPIN_POLARIZED_INK, 500)
            .inputFluids(MAGNESIUM_ACETYLACETONATE, 250)
            .inputFluids(DOPED_SEMICONDUCTOR_INK, 500)
            .inputFluids(NANOSILVER_PASTE, 250)
            .outputItems(SPINTRONIC_PROCESSOR_ASSEMBLY, 4)
            .duration(300).EUt(VA[UHV]).save(provider);
    }

    private static void supercomputers(RecipeOutput provider) {
        ASSEMBLY_LINE_RECIPES.recipeBuilder(SPINTRONIC_SUPERCOMPUTER.getId())
            .inputItems(SPINTRONIC_PRINTED_CIRCUIT_BOARD, 8)
            .inputItems(SPINTRONIC_PROCESSOR_ASSEMBLY, 8)
            .inputItems(frameGt, MU_METAL, 4)
            .inputItems(MICROCHANNEL_COLD_PLATE, 4)
            .inputItems(FERROELECTRIC_MEMORY, 32)
            .inputItems(GTItems.ULTRA_HIGH_POWER_INTEGRATED_CIRCUIT, 16)
            .inputItems(foil, GERMANIUM_ANTIMONY_TELLURIUM, 32)
            .inputItems(wireFine, MAGNETARIUM, 64)
            .inputItems(round, ECLIPSIUM, 64)
            .inputItems(MEMORY_CONTROLLER_CHIP, 16)
            .inputItems(PHOTONIC_INTERPOSER, 8)
            .inputItems(ACTIVE_PHOTONIC_CHIP, 8)
            .inputFluids(ANISOTROPIC_CONDUCTIVE_ADHESIVE, 2000)
            .inputFluids(PCBCoolant, 4000)
            .stationResearch(b -> b.researchStack(SPINTRONIC_PROCESSOR_ASSEMBLY.asStack()).CWUt(192).EUt(VA[UHV]))
            .outputItems(SPINTRONIC_SUPERCOMPUTER)
            .duration(1800).EUt(VA[UEV]).save(provider);

        PRECISION_CIRCUIT_FABRICATION_RECIPES.recipeBuilder(SPINTRONIC_SUPERCOMPUTER_MASTER.getId())
            .addData(PrecisionCircuitFabricationLineMachine.REQUIRED_TIER, 1)
            .notConsumable(SPINTRONIC_SUPERCOMPUTER_MASTER.asStack())
            .inputItems(SPINTRONIC_PRINTED_CIRCUIT_BOARD, 4)
            .inputItems(SPINTRONIC_PROCESSOR_ASSEMBLY, 4)
            .inputItems(FERROELECTRIC_MEMORY, 16)
            .inputItems(GTItems.ULTRA_HIGH_POWER_INTEGRATED_CIRCUIT, 8)
            .inputItems(MEMORY_CONTROLLER_CHIP, 8)
            .inputItems(PHOTONIC_INTERPOSER, 4)
            .inputItems(ACTIVE_PHOTONIC_CHIP, 4)
            .inputItems(OPTICAL_FIBER_PIPE, 8)
            .inputItems(MICROCHANNEL_COLD_PLATE, 2)
            .inputItems(wireFine, ASTERIUM_GADOLINIUM_CUPRATE, 16)
            .inputFluids(MAGNETARIUM_ACETYLACETONATE, 1000)
            .inputFluids(SPIN_ON_GLASS, 2000)
            .inputFluids(NANOSILVER_PASTE, 1000)
            .inputFluids(SUB_KELVIN_COOLANT, 1000)
            .outputItems(SPINTRONIC_SUPERCOMPUTER, 2)
            .duration(600).EUt(VA[UEV]).save(provider);
    }

    private static void mainframes(RecipeOutput provider) {
        ASSEMBLY_LINE_RECIPES.recipeBuilder(SPINTRONIC_MAINFRAME.getId())
            .inputItems(frameGt, HASTELLOY_E_20, 8)
            .inputItems(SPINTRONIC_SUPERCOMPUTER, 8)
            .inputItems(FERROELECTRIC_MEMORY, 64)
            .inputItems(plateDouble, ECLIPSE_STEEL, 16)
            .inputItems(foil, GERMANIUM_ANTIMONY_TELLURIUM, 64)
            .inputItems(MICROCHANNEL_COLD_PLATE, 8)
            .inputItems(OPTICAL_FIBER_PIPE, 32)
            .inputItems(PIEZOELECTRIC_FILM, 64)
            .inputItems(wireGtDouble, SCANDIUM_STARWEAVE, 32)
            .inputItems(rodLong, ASTERIUM, 32)
            .inputItems(GTItems.ROBOT_ARM_UEV, 4)
            .inputItems(GTItems.SENSOR_UEV, 4)
            .inputItems(GTItems.EMITTER_UEV, 4)
            .inputItems(GTItems.FIELD_GENERATOR_UEV, 2)
            .inputItems(ACTIVE_PHOTONIC_CHIP, 32)
            .inputFluids(NANOSILVER_PASTE, 4000)
            .inputFluids(INDEX_MATCHING_GEL, 4000)
            .inputFluids(SUB_KELVIN_COOLANT, 4000)
            .stationResearch(b -> b.researchStack(SPINTRONIC_SUPERCOMPUTER.asStack()).CWUt(256).EUt(VA[UEV]))
            .outputItems(SPINTRONIC_MAINFRAME)
            .duration(3600).EUt(VA[UEV]).save(provider);

        PRECISION_CIRCUIT_FABRICATION_RECIPES.recipeBuilder(SPINTRONIC_MAINFRAME_MASTER.getId())
            .addData(PrecisionCircuitFabricationLineMachine.REQUIRED_TIER, 1)
            .notConsumable(SPINTRONIC_MAINFRAME_MASTER.asStack())
            .inputItems(frameGt, MU_METAL, 4)
            .inputItems(SPINTRONIC_SUPERCOMPUTER, 4)
            .inputItems(FERROELECTRIC_MEMORY, 64)
            .inputItems(OPTICAL_TRUNK, 4)
            .inputItems(plateDouble, HASTELLOY_E_20, 8)
            .inputItems(plate, GADOLINIUM_GALLIUM_GARNET, 8)
            .inputItems(gem, HIGH_PURITY_MAGNETARIUM, 8)
            .inputItems(wireGtSingle, ASTERIUM_GADOLINIUM_CUPRATE, 8)
            .inputItems(MICROCHANNEL_COLD_PLATE, 4)
            .inputItems(GTItems.ROBOT_ARM_UEV, 2)
            .inputItems(GTItems.SENSOR_UEV, 2)
            .inputItems(GTItems.EMITTER_UEV, 2)
            .inputItems(GTItems.FIELD_GENERATOR_UEV)
            .inputItems(ACTIVE_PHOTONIC_CHIP, 16)
            .inputFluids(SPIN_POLARIZED_INK, 2000)
            .inputFluids(NANOSILVER_PASTE, 2000)
            .inputFluids(MAGNESIUM_ACETYLACETONATE, 1000)
            .inputFluids(SUB_KELVIN_COOLANT, 2000)
            .outputItems(SPINTRONIC_MAINFRAME, 2)
            .duration(1200).EUt(VA[UEV]).save(provider);
    }
}
