package org.leodreamer.sftcore.common.data.recipe.electronics;

import org.leodreamer.sftcore.common.data.recipe.builder.SFTRecipeBuilder;

import com.gregtechceu.gtceu.api.machine.multiblock.CleanroomType;

import net.minecraft.data.recipes.RecipeOutput;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.dust;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.foil;
import static com.gregtechceu.gtceu.common.data.GTItems.QUBIT_CENTRAL_PROCESSING_UNIT_WAFER;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.*;
import static org.leodreamer.sftcore.api.optics.OpticalBand.*;
import static org.leodreamer.sftcore.common.data.SFTBlocks.OPTICAL_QUARTZ_GLASS;
import static org.leodreamer.sftcore.common.data.SFTItems.*;
import static org.leodreamer.sftcore.common.data.SFTMaterials.*;
import static org.leodreamer.sftcore.common.data.recipe.SFTRecipeTypes.*;

public final class PhotonicChipRecipes {

    private PhotonicChipRecipes() {}

    public static void init(RecipeOutput provider) {
        gratingCouplers(provider);
        gainChips(provider);
        detectorFilm(provider);
        photonicWafers(provider);
    }

    private static void gratingCouplers(RecipeOutput provider) {
        // Prime the polishing loop. Each subsequent batch gets two ceria dusts from each of leaching and recovery.
        SFTRecipeBuilder.of("optical_ceria", LARGE_CHEMICAL_RECIPES)
            .inputItems(dust, Cerium, 2)
            .inputFluids(Oxygen, 4000)
            .outputItems(dust, OPTICAL_CERIA, 2)
            .duration(160).EUt(VA[UV]).save(provider);

        SFTRecipeBuilder.of("ceria_slurry", MIXER_RECIPES)
            .inputItems(dust, OPTICAL_CERIA)
            .inputFluids(DistilledWater, 500)
            .outputFluids(CERIA_SLURRY.getFluid(500))
            .duration(100).EUt(VA[ZPM]).save(provider);

        SFTRecipeBuilder.of("polished_lanthanum_glass", LARGE_CHEMICAL_RECIPES)
            .inputItems(OPTICAL_QUARTZ_GLASS)
            .inputFluids(LANTHANUM_WAVEGUIDE_SOL, 250)
            .inputFluids(CERIA_SLURRY, 500)
            .outputItems(POLISHED_LANTHANUM_GLASS)
            .outputItems(CERIA_FILTER_CAKE)
            .cleanroom(CleanroomType.CLEANROOM)
            .duration(240).EUt(VA[UHV]).save(provider);

        SFTRecipeBuilder.of("ceria_recovery", CENTRIFUGE_RECIPES)
            .inputItems(CERIA_FILTER_CAKE, 4)
            .outputItems(dust, OPTICAL_CERIA, 2)
            .outputFluids(Water.getFluid(1000))
            .duration(200).EUt(VA[UV]).save(provider);

        SFTRecipeBuilder.of("grating_coupler", INTERFERENCE_WRITER_RECIPES)
            .inputLight(VIS, 4)
            .inputItems(POLISHED_LANTHANUM_GLASS)
            .outputItems(GRATING_COUPLER)
            .duration(320).EUt(VA[UHV]).save(provider);
    }

    private static void gainChips(RecipeOutput provider) {
        SFTRecipeBuilder.of("nd_yag_feedstock", LARGE_CHEMICAL_RECIPES)
            .inputItems(dust, Sapphire, 5)
            .inputFluids(NEODYMIUM_DOPANT, 1000)
            .inputFluids(YTTRIUM_RAFFINATE, 2000)
            .inputFluids(Ammonia, 2000)
            .outputItems(ND_YAG_FEEDSTOCK, 4)
            .outputItems(dust, AmmoniumChloride, 4)
            .duration(480).EUt(VA[UHV]).save(provider);

        SFTRecipeBuilder.of("gain_chip", LASER_ZONE_REFINER_RECIPES)
            .minimumLight(IR, 8)
            .inputItems(ND_YAG_FEEDSTOCK)
            .outputItems(GAIN_CHIP)
            .duration(600).save(provider);
    }

    private static void detectorFilm(RecipeOutput provider) {
        SFTRecipeBuilder.of("detector_film", ROLL_TO_ROLL_RECIPES)
            .inputItems(foil, POLYIMIDE, 4)
            .inputItems(foil, Gold, 4)
            .inputFluids(PHOTOSENSITIVE_INK, 1000)
            .inputFluids(CONDUCTIVE_INK, 250)
            .outputItems(DETECTOR_FILM, 4)
            .duration(400).EUt(VA[UHV]).save(provider);
    }

    private static void photonicWafers(RecipeOutput provider) {
        SFTRecipeBuilder.of("photonic_wafer_blank", ASSEMBLER_RECIPES)
            .inputItems(QUBIT_CENTRAL_PROCESSING_UNIT_WAFER)
            .inputItems(GRATING_COUPLER)
            .inputItems(GAIN_CHIP)
            .inputItems(DETECTOR_FILM)
            .inputFluids(Indium, L / 2)
            .outputItems(PHOTONIC_WAFER_BLANK)
            .cleanroom(CleanroomType.CLEANROOM)
            .duration(300).EUt(VA[UHV]).save(provider);

        SFTRecipeBuilder.of("photonic_wafer", LASER_DIRECT_WRITER_RECIPES)
            .inputLight(NUV, 1)
            .inputItems(PHOTONIC_WAFER_BLANK)
            .outputItems(PATTERNED_PHOTONIC_WAFER)
            .duration(800).EUt(VA[UHV]).save(provider);

        WaferRecipes.photomask(provider, PATTERNED_PHOTONIC_WAFER, PHOTONIC_CIRCUIT_PHOTOMASK, UHV);

        SFTRecipeBuilder.of("photonic_wafer", PROJECTION_STEPPER_RECIPES)
            .inputLight(VIS, 16)
            .inputItems(PHOTONIC_WAFER_BLANK)
            .notConsumable(PHOTONIC_CIRCUIT_PHOTOMASK.asStack())
            .inputFluids(PHOTORESIST, 50)
            .outputItems(PATTERNED_PHOTONIC_WAFER)
            .duration(200).EUt(VA[UHV]).save(provider);

        SFTRecipeBuilder.of("annealed_photonic_wafer", LASER_ANNEALING_FURNACE_RECIPES)
            .minimumLight(IR, 8)
            .inputItems(PATTERNED_PHOTONIC_WAFER)
            .outputItems(ANNEALED_PHOTONIC_WAFER)
            .duration(240).EUt(VA[UHV]).save(provider);

        SFTRecipeBuilder.of("active_photonic_chip", WAFER_FABRICATION_RECIPES)
            .inputItems(ANNEALED_PHOTONIC_WAFER)
            .inputFluids(Lubricant, 250)
            .inputFluids(PHOTORESIST, WaferRecipeOutput.RESIST_PER_BATCH)
            .outputItems(ACTIVE_PHOTONIC_CHIP, 2)
            .outputItems(OPTICAL_INTERCONNECT_CHIP, 8)
            .cleanroom(CleanroomType.CLEANROOM)
            .duration(300).EUt(VA[UHV]).save(provider);
    }
}
