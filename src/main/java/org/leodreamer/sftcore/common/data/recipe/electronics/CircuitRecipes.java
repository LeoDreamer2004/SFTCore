package org.leodreamer.sftcore.common.data.recipe.electronics;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.common.data.SFTItems;

import com.gregtechceu.gtceu.api.machine.multiblock.CleanroomType;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.data.recipe.CustomTags;
import com.gregtechceu.gtceu.data.recipe.VanillaRecipeHelper;

import net.minecraft.data.recipes.RecipeOutput;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.MethylAcetate;
import static com.gregtechceu.gtceu.common.data.GTMaterials.PCBCoolant;
import static com.gregtechceu.gtceu.common.data.GTMaterials.RutheniumTriniumAmericiumNeutronate;
import static com.gregtechceu.gtceu.common.data.GTMaterials.SolderingAlloy;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.*;
import static org.leodreamer.sftcore.common.data.SFTItems.*;
import static org.leodreamer.sftcore.common.data.SFTMaterials.*;
import static org.leodreamer.sftcore.common.data.recipe.SFTRecipeTypes.ROLL_TO_ROLL_RECIPES;

public final class CircuitRecipes {

    private CircuitRecipes() {}

    public static void init(RecipeOutput provider) {
        universalCircuits(provider);
        molecularProcessors(provider);
        molecularComputers(provider);
    }

    private static void universalCircuits(RecipeOutput provider) {
        for (int voltage = ULV; voltage < SFTItems.UNIVERSAL_CIRCUITS.size(); voltage++) {
            var tag = CustomTags.CIRCUITS_ARRAY[voltage];
            var circuit = SFTItems.UNIVERSAL_CIRCUITS.get(voltage);
            String name = VN[voltage] + "_universal_circuit";
            // crafting
            VanillaRecipeHelper.addShapelessRecipe(
                provider, SFTCore.id(name + "_by_crafting"), circuit.asStack(), tag
            );

            // packer
            PACKER_RECIPES
                .recipeBuilder(SFTCore.id(name + "_by_assembling"))
                .inputItems(tag)
                .outputItems(circuit)
                .EUt(VA[ULV])
                .duration(60)
                .save(provider);
        }
    }

    private static void molecularProcessors(RecipeOutput provider) {
        CIRCUIT_ASSEMBLER_RECIPES.recipeBuilder(SFTCore.id("molecular_processor_zpm"))
            .inputItems(FLEXIBLE_PRINTED_CIRCUIT_BOARD)
            .inputItems(MOLECULAR_CPU_CHIP, 2)
            .inputItems(FERROELECTRIC_MEMORY, 2)
            .inputItems(PRINTED_SMD_TRANSISTOR, 8)
            .inputItems(PRINTED_SMD_CAPACITOR, 8)
            .inputItems(wireFine, STARWEAVE, 8)
            .outputItems(MOLECULAR_PROCESSOR, 4)
            .cleanroom(CleanroomType.CLEANROOM)
            .EUt(VA[UV])
            .duration(320)
            .save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(MOLECULAR_ARRAY_PLATE.getId())
            .inputItems(CustomTags.UHV_CIRCUITS)
            .inputItems(plate, PHASE_SILICIDE, 4)
            .inputItems(foil, EVERBURN_ALLOY, 8)
            .inputItems(PIEZOELECTRIC_FILM, 8)
            .inputFluids(PHOTORESIST, 1000)
            .outputItems(MOLECULAR_ARRAY_PLATE)
            .cleanroom(CleanroomType.CLEANROOM)
            .EUt(VA[UV])
            .duration(600)
            .save(provider);

        ROLL_TO_ROLL_RECIPES.recipeBuilder(SFTCore.id("molecular_processor_zpm_array"))
            .notConsumable(MOLECULAR_ARRAY_PLATE.asStack())
            .inputItems(FLEXIBLE_PRINTED_CIRCUIT_BOARD, 2)
            .inputItems(MOLECULAR_CPU_CHIP, 2)
            .inputItems(FERROELECTRIC_MEMORY, 2)
            .inputFluids(CONDUCTIVE_INK, 500)
            .inputFluids(SEMICONDUCTOR_INK, 500)
            .inputFluids(DIELECTRIC_INK, 500)
            .inputFluids(MethylAcetate, 250)
            .outputItems(MOLECULAR_PROCESSOR, 16)
            .EUt(VA[UHV])
            .duration(480)
            .save(provider);

        ASSEMBLY_LINE_RECIPES.recipeBuilder(SFTCore.id("molecular_processor_assembly_uv"))
            .inputItems(FLEXIBLE_PRINTED_CIRCUIT_BOARD, 2)
            .inputItems(MOLECULAR_PROCESSOR, 4)
            .inputItems(FERROELECTRIC_MEMORY, 4)
            .inputItems(PRINTED_SMD_INDUCTOR, 4)
            .inputItems(PRINTED_SMD_DIODE, 8)
            .inputItems(wireFine, STARWEAVE, 16)
            .inputItems(GTItems.NANO_CENTRAL_PROCESSING_UNIT, 4)
            .inputItems(MEMORY_CONTROLLER_CHIP, 2)
            .inputItems(PRINTED_SMD_RESISTOR, 4)
            .inputFluids(SolderingAlloy, L)
            .outputItems(MOLECULAR_PROCESSOR_ASSEMBLY, 2)
            .stationResearch(b -> b.researchStack(MOLECULAR_PROCESSOR.asStack()).CWUt(64).EUt(VA[ZPM]))
            .EUt(VA[UV])
            .duration(480)
            .save(provider);
    }

    private static void molecularComputers(RecipeOutput provider) {
        ASSEMBLY_LINE_RECIPES.recipeBuilder(SFTCore.id("molecular_supercomputer_uhv"))
            .inputItems(FLEXIBLE_PRINTED_CIRCUIT_BOARD, 4)
            .inputItems(MOLECULAR_PROCESSOR_ASSEMBLY, 2)
            .inputItems(PRINTED_SMD_RESISTOR, 16)
            .inputItems(PRINTED_SMD_DIODE, 16)
            .inputItems(PRINTED_SMD_CAPACITOR, 16)
            .inputItems(FERROELECTRIC_MEMORY, 8)
            .inputItems(GTItems.ULTRA_HIGH_POWER_INTEGRATED_CIRCUIT, 4)
            .inputItems(foil, POLYIMIDE, 16)
            .inputItems(wireFine, STARWEAVE, 32)
            .inputItems(plate, PHASE_SILICIDE, 4)
            .inputItems(GTItems.NOR_MEMORY_CHIP, 16)
            .inputItems(MEMORY_CONTROLLER_CHIP, 4)
            .inputItems(OPTICAL_INTERCONNECT_CHIP, 4)
            .inputFluids(SolderingAlloy, L * 16)
            .inputFluids(POLYIMIDE, L * 8)
            .inputFluids(FERROELECTRIC_POLYMER, L * 4)
            .inputFluids(ELECTRONIC_GRADE_SOLVENT, 2000)
            .outputItems(MOLECULAR_SUPERCOMPUTER)
            .stationResearch(b -> b.researchStack(MOLECULAR_PROCESSOR_ASSEMBLY.asStack()).CWUt(128).EUt(VA[UV]))
            .EUt(VA[UV])
            .duration(1200)
            .save(provider);

        var mainframe = ASSEMBLY_LINE_RECIPES.recipeBuilder(SFTCore.id("molecular_mainframe_uev"))
            .inputItems(frameGt, ECLIPSE_STEEL, 2)
            .inputItems(CustomTags.UHV_CIRCUITS, 2)
            .inputItems(FERROELECTRIC_MEMORY, 32)
            .inputItems(PRINTED_SMD_RESISTOR, 32)
            .inputItems(PRINTED_SMD_CAPACITOR, 32)
            .inputItems(PRINTED_SMD_INDUCTOR, 32)
            .inputItems(PRINTED_SMD_DIODE, 32)
            .inputItems(PRINTED_SMD_TRANSISTOR, 32)
            .inputItems(PIEZOELECTRIC_FILM, 32)
            .inputItems(wireGtDouble, RutheniumTriniumAmericiumNeutronate, 16)
            .inputItems(plate, ASTERIUM, 8)
            .inputItems(GTItems.ROBOT_ARM_UHV, 2)
            .inputItems(GTItems.SENSOR_UHV, 2)
            .inputItems(GTItems.EMITTER_UHV, 2)
            .inputItems(GTItems.FIELD_GENERATOR_UHV)
            .inputFluids(SolderingAlloy, L * 32)
            .inputFluids(PEEK, L * 16)
            .inputFluids(FERROELECTRIC_POLYMER, L * 16)
            .inputFluids(PCBCoolant, 1000)
            .outputItems(MOLECULAR_MAINFRAME)
            .stationResearch(b -> b.researchStack(MOLECULAR_ARRAY_PLATE.asStack()).CWUt(192).EUt(VA[UHV]))
            .EUt(VA[UHV])
            .duration(2400);

        // The copy shares the research condition. Only the original generates the research station recipe.
        var photonic = mainframe.copy(SFTCore.id("molecular_mainframe_uev_photonic"));
        mainframe.inputItems(OPTICAL_INTERCONNECT_CHIP, 8).save(provider);
        photonic.inputItems(ACTIVE_PHOTONIC_CHIP, 2).save(provider);
    }
}
