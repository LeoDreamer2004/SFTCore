package org.leodreamer.sftcore.common.data.recipe.electronics;

import org.leodreamer.sftcore.SFTCore;

import com.gregtechceu.gtceu.api.machine.multiblock.CleanroomType;

import net.minecraft.data.recipes.RecipeOutput;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.*;
import static org.leodreamer.sftcore.common.data.SFTItems.*;
import static org.leodreamer.sftcore.common.data.SFTMaterials.*;
import static org.leodreamer.sftcore.common.data.recipe.SFTRecipeTypes.ROLL_TO_ROLL_RECIPES;

public final class FlexibleElectronicsRecipes {

    private FlexibleElectronicsRecipes() {}

    public static void init(RecipeOutput provider) {
        prototypeBoards(provider);
        prototypeComponents(provider);
        prototypeMemory(provider);
        printedSubstrates(provider);
        printedComponents(provider);
    }

    private static void prototypeBoards(RecipeOutput provider) {
        ASSEMBLER_RECIPES.recipeBuilder(SFTCore.id("flexible_circuit_board_prototype"))
            .inputItems(foil, POLYIMIDE, 4)
            .inputItems(ARAMID_FIBER, 2)
            .inputItems(foil, Copper, 8)
            .inputFluids(PEEK, L)
            .outputItems(FLEXIBLE_CIRCUIT_BOARD, 2)
            .EUt(VA[UV])
            .duration(480)
            .save(provider);

        CHEMICAL_RECIPES.recipeBuilder(SFTCore.id("flexible_printed_circuit_board_prototype"))
            .inputItems(FLEXIBLE_CIRCUIT_BOARD, 2)
            .inputItems(foil, Gold, 2)
            .inputFluids(CONDUCTIVE_INK, 125)
            .inputFluids(PHOTORESIST, 250)
            .inputFluids(ELECTRONIC_GRADE_SOLVENT, 500)
            .outputItems(FLEXIBLE_PRINTED_CIRCUIT_BOARD, 2)
            .EUt(VA[UV])
            .duration(720)
            .save(provider);
    }

    private static void prototypeComponents(RecipeOutput provider) {
        CHEMICAL_BATH_RECIPES.recipeBuilder(SFTCore.id("printed_smd_resistor_prototype"))
            .inputItems(foil, POLYIMIDE)
            .inputFluids(CONDUCTIVE_INK, 250)
            .outputItems(PRINTED_SMD_RESISTOR, 8)
            .EUt(VA[UV])
            .duration(240)
            .save(provider);

        CHEMICAL_RECIPES.recipeBuilder(SFTCore.id("printed_smd_capacitor_prototype"))
            .inputItems(foil, POLYIMIDE)
            .inputItems(foil, TANTALUM_HAFNIUM_CARBIDE, 2)
            .inputFluids(DIELECTRIC_INK, 125)
            .inputFluids(FERROELECTRIC_POLYMER, L)
            .outputItems(PRINTED_SMD_CAPACITOR, 8)
            .EUt(VA[UV])
            .duration(300)
            .save(provider);

        SPOOLING_RECIPES.recipeBuilder(SFTCore.id("printed_smd_inductor_prototype"))
            .inputItems(foil, POLYIMIDE)
            .inputItems(ring, NickelZincFerrite, 2)
            .inputItems(wireFine, SILVER_ZIRCONIUM_COPPER, 8)
            .inputFluids(CONDUCTIVE_INK, 125)
            .outputItems(PRINTED_SMD_INDUCTOR, 8)
            .EUt(VA[UV])
            .duration(360)
            .save(provider);

        LARGE_CHEMICAL_RECIPES.recipeBuilder(SFTCore.id("printed_smd_diode_prototype"))
            .inputItems(foil, POLYIMIDE)
            .inputItems(foil, SILICON_GERMANIUM, 2)
            .inputItems(foil, Platinum, 2)
            .inputFluids(CONDUCTIVE_INK, 125)
            .inputFluids(SEMICONDUCTOR_INK, 125)
            .inputFluids(PHOTORESIST, 125)
            .outputItems(PRINTED_SMD_DIODE, 8)
            .EUt(VA[UV])
            .duration(420)
            .save(provider);

        CIRCUIT_ASSEMBLER_RECIPES.recipeBuilder(SFTCore.id("printed_smd_transistor_prototype"))
            .inputItems(foil, POLYIMIDE)
            .inputItems(foil, SILICON_GERMANIUM, 4)
            .inputItems(foil, TUNGSTEN_RHENIUM, 4)
            .inputItems(PRINTED_SMD_DIODE, 2)
            .inputFluids(SEMICONDUCTOR_INK, 250)
            .outputItems(PRINTED_SMD_TRANSISTOR, 8)
            .cleanroom(CleanroomType.CLEANROOM)
            .EUt(VA[UV])
            .duration(480)
            .save(provider);
    }

    private static void prototypeMemory(RecipeOutput provider) {
        // Before roll-to-roll integration, each bit cell needs a discrete selector and capacitor.
        CIRCUIT_ASSEMBLER_RECIPES.recipeBuilder(SFTCore.id("ferroelectric_memory_prototype"))
            .inputItems(PIEZOELECTRIC_FILM, 2)
            .inputItems(foil, SILICON_GERMANIUM, 4)
            .inputItems(foil, TANTALUM_HAFNIUM_CARBIDE, 2)
            .inputItems(wireFine, SILVER_ZIRCONIUM_COPPER, 8)
            .inputItems(PRINTED_SMD_TRANSISTOR, 4)
            .inputItems(PRINTED_SMD_CAPACITOR, 4)
            .inputFluids(FERROELECTRIC_POLYMER, L * 2)
            .outputItems(FERROELECTRIC_MEMORY, 4)
            .cleanroom(CleanroomType.CLEANROOM)
            .EUt(VA[UV])
            .duration(900)
            .save(provider);
    }

    private static void printedSubstrates(RecipeOutput provider) {
        ROLL_TO_ROLL_RECIPES.recipeBuilder(SFTCore.id("flexible_circuit_board"))
            .inputItems(foil, POLYIMIDE, 8)
            .inputItems(ARAMID_FIBER, 4)
            .inputItems(foil, Copper, 16)
            .inputFluids(PEEK, L)
            .inputFluids(DIELECTRIC_INK, 250)
            .outputItems(FLEXIBLE_CIRCUIT_BOARD, 8)
            .EUt(VA[UV])
            .duration(320)
            .save(provider);

        ROLL_TO_ROLL_RECIPES.recipeBuilder(SFTCore.id("flexible_printed_circuit_board"))
            .inputItems(FLEXIBLE_CIRCUIT_BOARD, 8)
            .inputItems(foil, Gold, 4)
            .inputFluids(CONDUCTIVE_INK, 250)
            .inputFluids(PHOTORESIST, 500)
            .inputFluids(ELECTRONIC_GRADE_SOLVENT, 1000)
            .outputItems(FLEXIBLE_PRINTED_CIRCUIT_BOARD, 8)
            .EUt(VA[UV])
            .duration(480)
            .save(provider);

        ROLL_TO_ROLL_RECIPES.recipeBuilder(SFTCore.id("ferroelectric_memory"))
            .inputItems(PIEZOELECTRIC_FILM, 4)
            .inputItems(foil, SILICON_GERMANIUM, 8)
            .inputItems(foil, TANTALUM_HAFNIUM_CARBIDE, 4)
            .inputItems(wireFine, SILVER_ZIRCONIUM_COPPER, 16)
            .inputFluids(FERROELECTRIC_POLYMER, L * 4)
            .inputFluids(CONDUCTIVE_INK, 125)
            .inputFluids(DIELECTRIC_INK, 125)
            .inputFluids(SEMICONDUCTOR_INK, 125)
            .outputItems(FERROELECTRIC_MEMORY, 16)
            .EUt(VA[UHV])
            .duration(600)
            .save(provider);
    }

    private static void printedComponents(RecipeOutput provider) {
        ROLL_TO_ROLL_RECIPES.recipeBuilder(SFTCore.id("printed_smd_resistor"))
            .inputItems(foil, POLYIMIDE, 2)
            .inputItems(dust, Graphene, 4)
            .inputFluids(CONDUCTIVE_INK, 125)
            .outputItems(PRINTED_SMD_RESISTOR, 32)
            .EUt(VA[UV])
            .duration(160)
            .save(provider);

        ROLL_TO_ROLL_RECIPES.recipeBuilder(SFTCore.id("printed_smd_capacitor"))
            .inputItems(foil, POLYIMIDE, 2)
            .inputItems(foil, TANTALUM_HAFNIUM_CARBIDE, 4)
            .inputFluids(DIELECTRIC_INK, 125)
            .inputFluids(FERROELECTRIC_POLYMER, L)
            .outputItems(PRINTED_SMD_CAPACITOR, 32)
            .EUt(VA[UV])
            .duration(200)
            .save(provider);

        ROLL_TO_ROLL_RECIPES.recipeBuilder(SFTCore.id("printed_smd_inductor"))
            .inputItems(foil, POLYIMIDE, 2)
            .inputItems(ring, NickelZincFerrite, 4)
            .inputItems(wireFine, SILVER_ZIRCONIUM_COPPER, 16)
            .inputFluids(CONDUCTIVE_INK, 250)
            .outputItems(PRINTED_SMD_INDUCTOR, 32)
            .EUt(VA[UV])
            .duration(240)
            .save(provider);

        ROLL_TO_ROLL_RECIPES.recipeBuilder(SFTCore.id("printed_smd_diode"))
            .inputItems(foil, POLYIMIDE, 2)
            .inputItems(foil, SILICON_GERMANIUM, 4)
            .inputItems(foil, Platinum, 4)
            .inputFluids(CONDUCTIVE_INK, 125)
            .inputFluids(SEMICONDUCTOR_INK, 250)
            .inputFluids(PHOTORESIST, 250)
            .outputItems(PRINTED_SMD_DIODE, 32)
            .EUt(VA[UV])
            .duration(280)
            .save(provider);

        ROLL_TO_ROLL_RECIPES.recipeBuilder(SFTCore.id("printed_smd_transistor"))
            .inputItems(foil, POLYIMIDE, 2)
            .inputItems(foil, SILICON_GERMANIUM, 8)
            .inputItems(foil, TUNGSTEN_RHENIUM, 8)
            .inputFluids(CONDUCTIVE_INK, 125)
            .inputFluids(DIELECTRIC_INK, 250)
            .inputFluids(SEMICONDUCTOR_INK, 500)
            .inputFluids(PHOTORESIST, 250)
            .outputItems(PRINTED_SMD_TRANSISTOR, 32)
            .EUt(VA[UV])
            .duration(320)
            .save(provider);
    }
}
