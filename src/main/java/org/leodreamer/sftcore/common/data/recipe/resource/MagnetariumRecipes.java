package org.leodreamer.sftcore.common.data.recipe.resource;

import org.leodreamer.sftcore.common.data.recipe.builder.SFTRecipeBuilder;
import org.leodreamer.sftcore.common.machine.multiblock.magnetic.FieldProfile;

import net.minecraft.data.recipes.RecipeOutput;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.*;
import static org.leodreamer.sftcore.api.optics.OpticalBand.IR;
import static org.leodreamer.sftcore.api.optics.OpticalBand.NUV;
import static org.leodreamer.sftcore.common.data.SFTMaterials.*;
import static org.leodreamer.sftcore.common.data.recipe.SFTRecipeTypes.LASER_ZONE_REFINER_RECIPES;
import static org.leodreamer.sftcore.common.data.recipe.SFTRecipeTypes.PHOTOCHEMICAL_REACTION_MODULE_RECIPES;
import static org.leodreamer.sftcore.common.data.recipe.SFTRecipeTypes.SUBSTITUTION_RECIPES;

public final class MagnetariumRecipes {

    private MagnetariumRecipes() {}

    public static void init(RecipeOutput provider) {
        concentrate(provider);
        photoactivation(provider);
        extraction(provider);
        refining(provider);
    }

    private static void concentrate(RecipeOutput provider) {
        SFTRecipeBuilder.of("stone_desilication", LARGE_CHEMICAL_RECIPES)
            .inputItems(dust, Stone, 64)
            .inputItems(dust, SodiumHydroxide, 12)
            .inputFluids(Water, 4000)
            .outputItems(dust, DESILICATED_RESIDUE, 16)
            .outputFluids(SODIUM_SILICATE_LIQUOR.getFluid(4000))
            .duration(240).EUt(VA[ZPM]).save(provider);

        SFTRecipeBuilder.of("silicate_alkali_recovery", ELECTROLYZER_RECIPES)
            .inputFluids(SODIUM_SILICATE_LIQUOR, 4000)
            .outputItems(dust, SiliconDioxide, 6)
            .outputItems(dust, SodiumHydroxide, 12)
            .outputFluids(Water.getFluid(4000))
            .duration(200).EUt(VA[ZPM]).save(provider);

        SFTRecipeBuilder.of("residue_pickling", CHEMICAL_BATH_RECIPES)
            .inputItems(dust, DESILICATED_RESIDUE, 16)
            .inputFluids(HydrochloricAcid, 2000)
            .outputItems(dust, MAGNETIC_RESIDUE, 8)
            .outputFluids(Iron2Chloride.getFluid(1000))
            .duration(160).EUt(VA[ZPM]).save(provider);

        SFTRecipeBuilder.of("magnetarium_concentration", ELECTROMAGNETIC_SEPARATOR_RECIPES)
            .inputItems(dust, MAGNETIC_RESIDUE, 8)
            .outputItems(dust, MAGNETARIUM_CONCENTRATE, 5)
            .outputItems(dust, VanadiumMagnetite, 2)
            .outputItems(dust, Rutile)
            .duration(200).EUt(VA[UV]).save(provider);
    }

    private static void photoactivation(RecipeOutput provider) {
        // The two catalyst plates stay in the reactor. Only the liquor enters the optical flow cell.
        SFTRecipeBuilder.of("magnetarium_leaching", LARGE_CHEMICAL_RECIPES)
            .inputItems(dust, MAGNETARIUM_CONCENTRATE, 5)
            .notConsumable(plate, ASTERIUM)
            .notConsumable(plate, ECLIPSIUM)
            .inputFluids(HydrochloricAcid, 10000)
            .inputFluids(HydrogenPeroxide, 5000)
            .outputFluids(MAGNETARIUM_LEACHATE.getFluid(10000))
            .duration(320).EUt(VA[UHV]).save(provider);

        SFTRecipeBuilder.of("magnetarium_photoactivation", PHOTOCHEMICAL_REACTION_MODULE_RECIPES)
            .inputLight(NUV, 2)
            .inputFluids(MAGNETARIUM_LEACHATE, 10000)
            .outputFluids(ACTIVATED_MAGNETARIUM_LEACHATE.getFluid(10000))
            .duration(240).EUt(VA[UHV]).save(provider);
    }

    private static void extraction(RecipeOutput provider) {
        SFTRecipeBuilder.of("magnetarium_extraction", CENTRIFUGE_RECIPES)
            .inputFluids(ACTIVATED_MAGNETARIUM_LEACHATE, 10000)
            .inputFluids(BLENDED_EXTRACTANT, 2000)
            .outputFluids(MAGNETARIUM_EXTRACT.getFluid(4000))
            .outputFluids(MAGNETARIUM_RAFFINATE.getFluid(8000))
            .duration(300).EUt(VA[UHV]).save(provider);

        // Strip four ingots' worth and send the organic phase to the existing rare earth solvent recovery tower.
        SFTRecipeBuilder.of("magnetarium_stripping", SUBSTITUTION_RECIPES)
            .inputFluids(MAGNETARIUM_EXTRACT, 4000)
            .inputFluids(DistilledWater, 2000)
            .outputFluids(MAGNETARIUM_CHLORIDE_SOLUTION.getFluid(4000))
            .outputFluids(SPENT_RARE_EARTH_EXTRACTANT.getFluid(2000))
            .duration(240).EUt(VA[UHV]).save(provider);

        // Evaporating the raffinate recovers the fifth ingot and supplies the next batch of stripping water.
        SFTRecipeBuilder.of("magnetarium_raffinate_recovery", DISTILLATION_RECIPES)
            .disableDistilleryRecipes(true)
            .inputFluids(MAGNETARIUM_RAFFINATE, 8000)
            .outputFluids(MAGNETARIUM_CHLORIDE_SOLUTION.getFluid(1000))
            .outputFluids(DistilledWater.getFluid(7000))
            .duration(480).EUt(VA[UHV]).save(provider);
    }

    private static void refining(RecipeOutput provider) {
        SFTRecipeBuilder.of("magnetarium_precipitation", LARGE_CHEMICAL_RECIPES)
            .inputFluids(MAGNETARIUM_CHLORIDE_SOLUTION, 1000)
            .inputFluids(Ammonia, 2000)
            .inputFluids(Water, 1000)
            .outputItems(dust, MAGNETARIUM_HYDROXIDE, 5)
            .outputItems(dust, AmmoniumChloride, 4)
            .duration(100).EUt(VA[UV]).save(provider);

        SFTRecipeBuilder.of("magnetarium_calcination", BLAST_RECIPES)
            .inputItems(dust, MAGNETARIUM_HYDROXIDE, 5)
            .outputItems(dust, MAGNETARIUM_OXIDE, 2)
            .outputFluids(Water.getFluid(1000))
            .blastFurnaceTemp(3600)
            .duration(120).EUt(VA[UV]).save(provider);

        SFTRecipeBuilder.of("magnetarium_reduction", BLAST_RECIPES)
            .inputItems(dust, MAGNETARIUM_OXIDE, 2)
            .inputFluids(Hydrogen, 2000)
            .outputItems(ingot, MAGNETARIUM)
            .outputFluids(Water.getFluid(1000))
            .blastFurnaceTemp(12600)
            .duration(240).EUt(VA[UHV]).save(provider);

        SFTRecipeBuilder.of("magnetarium_crystal_growth", LASER_ZONE_REFINER_RECIPES)
            .magneticField(FieldProfile.UNIFORM, 6)
            .minimumLight(IR, 16)
            .inputItems(ingot, MAGNETARIUM)
            .outputItems(gem, HIGH_PURITY_MAGNETARIUM)
            .duration(600).save(provider);
    }
}
