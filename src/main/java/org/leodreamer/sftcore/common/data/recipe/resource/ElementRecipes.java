package org.leodreamer.sftcore.common.data.recipe.resource;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.common.data.recipe.builder.SFTRecipeBuilder;

import net.minecraft.data.recipes.RecipeOutput;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.dust;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.foil;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.gem;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.ingot;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.plate;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.BLAST_RECIPES;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.CENTRIFUGE_RECIPES;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.DISTILLATION_RECIPES;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.FUSION_RECIPES;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.LARGE_CHEMICAL_RECIPES;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.MIXER_RECIPES;
import static org.leodreamer.sftcore.api.optics.OpticalBand.VIS;
import static org.leodreamer.sftcore.common.data.SFTMaterials.*;
import static org.leodreamer.sftcore.common.data.recipe.SFTRecipeTypes.CLEAVAGE_RECIPES;
import static org.leodreamer.sftcore.common.data.recipe.SFTRecipeTypes.CYCLIZATION_RECIPES;
import static org.leodreamer.sftcore.common.data.recipe.SFTRecipeTypes.ELECTRIC_IMPLOSION_RECIPES;
import static org.leodreamer.sftcore.common.data.recipe.SFTRecipeTypes.LASER_ANNEALING_FURNACE_RECIPES;
import static org.leodreamer.sftcore.common.data.recipe.SFTRecipeTypes.PULSED_PHASE_TRANSITION_RECIPES;
import static org.leodreamer.sftcore.common.data.recipe.SFTRecipeTypes.ROLL_TO_ROLL_RECIPES;
import static org.leodreamer.sftcore.common.data.recipe.SFTRecipeTypes.SUBSTITUTION_RECIPES;

public final class ElementRecipes {

    private ElementRecipes() {}

    public static void init(RecipeOutput provider) {
        rareEarths(provider);
        zirconiumAndHafnium(provider);
        starweaveCermet(provider);
        boronNitride(provider);
        rhenium(provider);
        germanium(provider);
        fusion(provider);
        dopedAsterium(provider);
        phaseTransition(provider);
    }

    private static void rareEarths(RecipeOutput provider) {
        SFTRecipeBuilder.of("light_rare_earth_extraction", CENTRIFUGE_RECIPES)
            .inputItems(dust, LightRareEarthSludge, 8)
            .inputFluids(AceticAcid, 250)
            .inputFluids(HydrochloricAcid.getFluid(1000))
            .outputItems(dust, Cerium, 2)
            .outputItems(dust, Neodymium, 3)
            .outputItems(dust, Lanthanum, 3)
            .outputFluids(DilutedHydrochloricAcid.getFluid(1000))
            .duration(240).EUt(VA[UV]).save(provider);

        SFTRecipeBuilder.of("heavy_rare_earth_extraction", CENTRIFUGE_RECIPES)
            .inputItems(dust, HeavyRareEarthSludge, 8)
            .inputFluids(AceticAcid, 250)
            .inputFluids(HydrochloricAcid.getFluid(1000))
            .outputItems(dust, Cadmium, 2)
            .outputItems(dust, Samarium, 4)
            .outputItems(dust, Yttrium, 2)
            .outputFluids(DilutedHydrochloricAcid.getFluid(1000))
            .duration(240).EUt(VA[UV]).save(provider);
    }

    private static void zirconiumAndHafnium(RecipeOutput provider) {
        // The potassium ion templates a ring of six ether units.
        SFTRecipeBuilder.of("crown_ether", CYCLIZATION_RECIPES)
            .notConsumable(dust, RockSalt)
            .inputFluids(ETHYLENE_GLYCOL.getFluid(6000))
            .outputFluids(CROWN_ETHER.getFluid(1000))
            .outputFluids(Water.getFluid(6000))
            .duration(600).EUt(VA[UV]).save(provider);

        // Ilmenite represents a heavy mineral concentrate with associated zircon.
        LARGE_CHEMICAL_RECIPES.recipeBuilder(SFTCore.id("ilmenite_leaching"))
            .inputItems(dust, Ilmenite, 20)
            .inputFluids(HydrochloricAcid.getFluid(16000))
            .outputItems(dust, Rutile, 12)
            .outputFluids(Iron2Chloride.getFluid(4000))
            .outputFluids(ZIRCONIUM_HAFNIUM_LIQUOR.getFluid(2000))
            .duration(480).EUt(VA[UV]).save(provider);

        LARGE_CHEMICAL_RECIPES.recipeBuilder(SFTCore.id("ilmenite_slag_leaching"))
            .inputItems(dust, IlmeniteSlag, 8)
            .inputFluids(HydrochloricAcid.getFluid(8000))
            .outputFluids(ZIRCONIUM_HAFNIUM_LIQUOR.getFluid(2000))
            .duration(240).EUt(VA[UV]).save(provider);

        // The crown ether holds hafnium in the extract while the first half of the magnesium reduces zirconium.
        CENTRIFUGE_RECIPES.recipeBuilder(SFTCore.id("zirconium_hafnium_extraction"))
            .inputItems(dust, Magnesium, 2)
            .inputFluids(ZIRCONIUM_HAFNIUM_LIQUOR.getFluid(2000))
            .inputFluids(CROWN_ETHER.getFluid(500))
            .outputItems(dust, Zirconium)
            .outputFluids(HAFNIUM_EXTRACT.getFluid(1500))
            .duration(480).EUt(VA[UV]).save(provider);

        LARGE_CHEMICAL_RECIPES.recipeBuilder(SFTCore.id("hafnium_reduction"))
            .inputItems(dust, Magnesium, 2)
            .inputFluids(HAFNIUM_EXTRACT.getFluid(1500))
            .inputFluids(ELECTRONIC_GRADE_SOLVENT.getFluid(1000))
            .outputItems(dust, Hafnium)
            .outputFluids(SPENT_EXTRACTANT.getFluid(1500))
            .duration(480).EUt(VA[UV]).save(provider);

        // Recover the carrier and ligand separately; the reduction salts stay in the tower bottoms.
        DISTILLATION_RECIPES.recipeBuilder(SFTCore.id("extractant_regeneration"))
            .disableDistilleryRecipes(true)
            .inputFluids(SPENT_EXTRACTANT.getFluid(1500))
            .outputItems(dust, MagnesiumChloride, 12)
            .outputFluids(CROWN_ETHER.getFluid(375))
            .outputFluids(ELECTRONIC_GRADE_SOLVENT.getFluid(900))
            .duration(240).EUt(VA[ZPM]).save(provider);

        BLAST_RECIPES.recipeBuilder(SFTCore.id("hafnium_diboride"))
            .inputItems(dust, Hafnium)
            .inputItems(dust, Boron, 2)
            .inputFluids(Argon.getFluid(1000))
            .outputItems(ingot, HAFNIUM_DIBORIDE, 3)
            .blastFurnaceTemp(12_600)
            .duration(600).EUt(VA[UHV]).save(provider);
    }

    private static void starweaveCermet(RecipeOutput provider) {
        MIXER_RECIPES.recipeBuilder(SFTCore.id("starweave_cermet_blend"))
            .inputItems(dust, HAFNIUM_DIBORIDE, 4)
            .inputItems(dust, TANTALUM_HAFNIUM_CARBIDE, 2)
            .inputItems(dust, SCANDIUM_STARWEAVE, 2)
            .outputItems(dust, STARWEAVE_CERMET_BLEND, 8)
            .duration(360).EUt(VA[UHV]).save(provider);

        // One full VIS beam sinters enough material for a single heating coil.
        SFTRecipeBuilder.of("starweave_cermet", LASER_ANNEALING_FURNACE_RECIPES)
            .inputLight(VIS, 16)
            .inputItems(dust, STARWEAVE_CERMET_BLEND, 8)
            .outputItems(ingot, STARWEAVE_CERMET, 8)
            .duration(1200).EUt(VA[UEV]).save(provider);
    }

    private static void boronNitride(RecipeOutput provider) {
        SFTRecipeBuilder.of("hexagonal_boron_nitride", BLAST_RECIPES)
            .inputItems(dust, Boron)
            .inputFluids(Nitrogen, 1000)
            .outputItems(dust, HEXAGONAL_BORON_NITRIDE, 2)
            .blastFurnaceTemp(14_400)
            .duration(600).EUt(VA[UEV]).save(provider);

        SFTRecipeBuilder.of("cubic_boron_nitride", ELECTRIC_IMPLOSION_RECIPES)
            .inputItems(dust, HEXAGONAL_BORON_NITRIDE)
            .outputItems(gem, CUBIC_BORON_NITRIDE)
            .duration(90).EUt(VA[UHV]).save(provider);
    }

    private static void rhenium(RecipeOutput provider) {
        BLAST_RECIPES.recipeBuilder(SFTCore.id("molybdenite_roasting"))
            .inputItems(dust, Molybdenite, 12)
            .inputFluids(Oxygen.getFluid(19500))
            .outputItems(dust, Molybdenum, 4)
            .outputFluids(RHENIUM_RICH_FLUE_GAS.getFluid(8000))
            .blastFurnaceTemp(3600)
            .duration(480).EUt(VA[ZPM]).save(provider);

        CLEAVAGE_RECIPES.recipeBuilder(SFTCore.id("rhenium_recovery"))
            .inputFluids(RHENIUM_RICH_FLUE_GAS.getFluid(8000))
            .inputFluids(Hydrogen.getFluid(7000))
            .outputItems(dust, Rhenium)
            .outputFluids(SulfurDioxide.getFluid(8000))
            .outputFluids(Water.getFluid(3500))
            .duration(420).EUt(VA[UV]).save(provider);
    }

    private static void germanium(RecipeOutput provider) {
        SUBSTITUTION_RECIPES.recipeBuilder(SFTCore.id("sphalerite_chlorination"))
            .inputItems(dust, Sphalerite, 8)
            .inputFluids(Chlorine.getFluid(4000))
            .inputFluids(Oxygen.getFluid(12000))
            .outputItems(dust, Zincite, 8)
            .outputFluids(GERMANIUM_TETRACHLORIDE.getFluid(1000))
            .outputFluids(SulfurDioxide.getFluid(4000))
            .duration(360).EUt(VA[UV]).save(provider);

        LARGE_CHEMICAL_RECIPES.recipeBuilder(SFTCore.id("germanium_reduction"))
            .inputFluids(GERMANIUM_TETRACHLORIDE.getFluid(1000))
            .inputFluids(Hydrogen.getFluid(4000))
            .outputItems(dust, Germanium)
            .outputFluids(HydrochloricAcid.getFluid(4000))
            .duration(240).EUt(VA[UV]).save(provider);
    }

    private static void fusion(RecipeOutput provider) {
        FUSION_RECIPES.recipeBuilder(SFTCore.id("asterium"))
            .inputFluids(Tritanium, L)
            .inputFluids(Helium, 1000)
            .outputFluids(ASTERIUM.getFluid(L))
            .duration(400).EUt(VA[UV])
            .fusionStartEU(480_000_000)
            .save(provider);

        FUSION_RECIPES.recipeBuilder(SFTCore.id("eclipsium"))
            .inputFluids(Duranium, L)
            .inputFluids(Helium3, 1000)
            .outputFluids(ECLIPSIUM.getFluid(2 * L))
            .duration(1440).EUt(VA[ZPM])
            .fusionStartEU(280_000_000)
            .save(provider);
    }

    private static void dopedAsterium(RecipeOutput provider) {
        // Print the dopant between four foil layers, preserving one ingot of metal per plate.
        SFTRecipeBuilder.of("doped_asterium_plate", ROLL_TO_ROLL_RECIPES)
            .inputItems(foil, ASTERIUM, 4)
            .inputFluids(DOPED_SEMICONDUCTOR_INK, 125)
            .outputItems(plate, DOPED_ASTERIUM)
            .duration(240).EUt(VA[UHV]).save(provider);
    }

    // The chamber itself needs all three materials, so their original routes remain available.
    private static void phaseTransition(RecipeOutput provider) {
        SFTRecipeBuilder.of("asterium", PULSED_PHASE_TRANSITION_RECIPES)
            .inputItems(ingot, Tritanium)
            .inputFluids(Helium, 250)
            .outputItems(ingot, ASTERIUM)
            .duration(90).EUt(VA[UEV]).save(provider);

        SFTRecipeBuilder.of("eclipsium", PULSED_PHASE_TRANSITION_RECIPES)
            .inputItems(ingot, Duranium)
            .inputFluids(Helium3, 250)
            .outputItems(ingot, ECLIPSIUM, 2)
            .duration(180).EUt(VA[UEV]).save(provider);

        SFTRecipeBuilder.of("scandium_starweave", PULSED_PHASE_TRANSITION_RECIPES)
            .inputItems(dust, STARWEAVE, 8)
            .inputItems(dust, RutheniumTriniumAmericiumNeutronate, 2)
            .inputItems(dust, Scandium)
            .inputItems(dust, ECLIPSIUM)
            .outputFluids(SCANDIUM_STARWEAVE.getFluid(12 * L))
            .duration(900).EUt(VA[UEV]).save(provider);
    }
}
