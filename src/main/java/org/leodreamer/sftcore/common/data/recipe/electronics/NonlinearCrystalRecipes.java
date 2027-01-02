package org.leodreamer.sftcore.common.data.recipe.electronics;

import org.leodreamer.sftcore.common.data.recipe.builder.SFTRecipeBuilder;

import com.gregtechceu.gtceu.api.machine.multiblock.CleanroomType;
import com.gregtechceu.gtceu.data.recipe.CustomTags;

import net.minecraft.data.recipes.RecipeOutput;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTItems.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.ASSEMBLER_RECIPES;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.ASSEMBLY_LINE_RECIPES;
import static org.leodreamer.sftcore.api.optics.OpticalBand.*;
import static org.leodreamer.sftcore.common.data.SFTBlocks.*;
import static org.leodreamer.sftcore.common.data.SFTItems.*;
import static org.leodreamer.sftcore.common.data.SFTMaterials.*;
import static org.leodreamer.sftcore.common.data.recipe.SFTRecipeTypes.INTERFERENCE_WRITER_RECIPES;
import static org.leodreamer.sftcore.common.data.recipe.SFTRecipeTypes.LASER_ANNEALING_FURNACE_RECIPES;

public final class NonlinearCrystalRecipes {

    private NonlinearCrystalRecipes() {}

    public static void init(RecipeOutput provider) {
        substrates(provider);
        infrared(provider);
        visible(provider);
        nearUltraviolet(provider);
    }

    private static void substrates(RecipeOutput provider) {
        ASSEMBLER_RECIPES.recipeBuilder(NONLINEAR_CRYSTAL_BLOCK.getId())
            .inputItems(OPTICAL_QUARTZ_GLASS)
            .inputItems(gemExquisite, Sapphire, 2)
            .inputItems(dust, Lithium, 2)
            .inputItems(dust, Niobium, 4)
            .inputItems(foil, Platinum, 4)
            .inputItems(VOLTAGE_COIL_ZPM)
            .inputFluids(Xenon, 1000)
            .outputItems(NONLINEAR_CRYSTAL_BLOCK)
            .cleanroom(CleanroomType.CLEANROOM)
            .duration(540).EUt(VA[UV]).save(provider);

        // Detector film and photonic chips already require NUV-activated extractant.
        SFTRecipeBuilder.of(POLED_LITHIUM_NIOBATE_WAFER.getId(), LASER_ANNEALING_FURNACE_RECIPES)
            .inputItems(NONLINEAR_CRYSTAL_BLOCK)
            .minimumLight(IR, 16)
            .outputItems(POLED_LITHIUM_NIOBATE_WAFER, 3)
            .duration(600).EUt(VA[UEV]).save(provider);

        SFTRecipeBuilder.of(PHASE_MATCHING_GRATING.getId(), INTERFERENCE_WRITER_RECIPES)
            .inputItems(POLED_LITHIUM_NIOBATE_WAFER)
            .inputLight(VIS, 8)
            .outputItems(PHASE_MATCHING_GRATING)
            .duration(900).EUt(VA[UEV]).save(provider);
    }

    private static void infrared(RecipeOutput provider) {
        var crystal = TUNED_CRYSTALS.get(IR);
        ASSEMBLY_LINE_RECIPES.recipeBuilder(crystal.getId())
            .inputItems(NONLINEAR_CRYSTAL_BLOCK)
            .inputItems(COLLIMATING_LENS_BLOCK)
            .inputItems(plate, ZINC_SELENIDE, 4)
            .inputItems(plate, BISMUTH_TELLURIDE, 2)
            .inputItems(foil, Gold, 8)
            .inputItems(wireFine, SILVER_ZIRCONIUM_COPPER, 16)
            .inputItems(EMITTER_UV)
            .inputItems(VOLTAGE_COIL_UV, 2)
            .inputItems(CustomTags.UV_CIRCUITS, 4)
            .inputFluids(Indium, 2 * L)
            .inputFluids(CERIA_SLURRY, 500)
            .outputItems(crystal)
            .stationResearch(b -> b.researchStack(NONLINEAR_CRYSTAL_BLOCK.asStack()).CWUt(96).EUt(VA[UV]))
            .duration(1200).EUt(VA[UEV]).save(provider);
    }

    private static void visible(RecipeOutput provider) {
        var crystal = TUNED_CRYSTALS.get(VIS);
        ASSEMBLY_LINE_RECIPES.recipeBuilder(crystal.getId())
            .inputItems(NONLINEAR_CRYSTAL_BLOCK)
            .inputItems(POLED_LITHIUM_NIOBATE_WAFER, 2)
            .inputItems(DICHROIC_SPLITTER_MIRROR, 2)
            .inputItems(PIEZO_FLEXURE_STAGE)
            .inputItems(plate, GADOLINIUM_GALLIUM_GARNET, 4)
            .inputItems(PIEZOELECTRIC_FILM, 8)
            .inputItems(foil, PHASE_SILICIDE, 16)
            .inputItems(ELECTRIC_PISTON_UHV)
            .inputItems(SENSOR_UHV)
            .inputItems(CustomTags.UHV_CIRCUITS, 3)
            .inputFluids(SolderingAlloy, 4 * L)
            .inputFluids(POLYIMIDE, 2 * L)
            .inputFluids(PFPE, 1000)
            .outputItems(crystal)
            .stationResearch(b -> b.researchStack(TUNED_CRYSTALS.get(IR).asStack()).CWUt(144).EUt(VA[UHV]))
            .duration(2400).EUt(VA[UEV]).save(provider);
    }

    private static void nearUltraviolet(RecipeOutput provider) {
        var crystal = TUNED_CRYSTALS.get(NUV);
        ASSEMBLY_LINE_RECIPES.recipeBuilder(crystal.getId())
            .inputItems(NONLINEAR_CRYSTAL_BLOCK)
            .inputItems(frameGt, HASTELLOY_E_20)
            .inputItems(PHASE_MATCHING_GRATING, 4)
            .inputItems(OBJECTIVE_BARREL)
            .inputItems(BEAM_HOMOGENIZER, 2)
            .inputItems(plate, ALUMINIUM_SCANDIUM_NITRIDE, 8)
            .inputItems(OPTICAL_INTERCONNECT_CHIP, 8)
            .inputItems(VOLTAGE_COIL_UEV, 2)
            .inputItems(SENSOR_UEV)
            .inputItems(EMITTER_UEV)
            .inputItems(CustomTags.UEV_CIRCUITS, 2)
            .inputItems(cableGtSingle, SCANDIUM_STARWEAVE, 4)
            .inputFluids(PHASE_SILICIDE, 8 * L)
            .inputFluids(FERROELECTRIC_POLYMER, 4 * L)
            .inputFluids(INDEX_MATCHING_GEL, 2000)
            .inputFluids(DIAMOND_THERMAL_PASTE, 1000)
            .outputItems(crystal)
            .stationResearch(b -> b.researchStack(TUNED_CRYSTALS.get(VIS).asStack()).CWUt(192).EUt(VA[UHV]))
            .duration(4800).EUt(VA[UEV]).save(provider);
    }
}
