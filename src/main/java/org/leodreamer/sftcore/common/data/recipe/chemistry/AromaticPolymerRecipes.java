package org.leodreamer.sftcore.common.data.recipe.chemistry;

import org.leodreamer.sftcore.common.data.recipe.builder.SFTRecipeBuilder;

import net.minecraft.data.recipes.RecipeOutput;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.dust;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.CENTRIFUGE_RECIPES;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.CHEMICAL_RECIPES;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.DISTILLATION_RECIPES;
import static org.leodreamer.sftcore.common.data.SFTMaterials.*;
import static org.leodreamer.sftcore.common.data.recipe.SFTRecipeTypes.*;

public final class AromaticPolymerRecipes {

    private AromaticPolymerRecipes() {}

    public static void init(RecipeOutput provider) {
        SFTRecipeBuilder.of("phenylenediamine", SUBSTITUTION_RECIPES)
            .inputFluids(AminoPhenol.getFluid(1000))
            .inputFluids(Ammonia.getFluid(1000))
            .outputFluids(PHENYLENEDIAMINE.getFluid(1000))
            .outputFluids(Water.getFluid(1000))
            .duration(180).EUt(VA[ZPM]).save(provider);

        polyimide(provider);
        aramid(provider);
        peek(provider);
    }

    private static void polyimide(RecipeOutput provider) {
        // GT's methanol route converts the acid back into the two chloromethane feeds.
        SFTRecipeBuilder.of("durene", COUPLING_RECIPES)
            .inputFluids(Dimethylbenzene.getFluid(1000))
            .inputFluids(Chloromethane.getFluid(2000))
            .outputFluids(DURENE.getFluid(1000))
            .outputFluids(HydrochloricAcid.getFluid(2000))
            .duration(180).EUt(VA[ZPM]).save(provider);

        SFTRecipeBuilder.of("pyromellitic_acid", CHEMICAL_RECIPES)
            .notConsumable(dust, Vanadium)
            .inputFluids(DURENE.getFluid(1000))
            .inputFluids(Oxygen.getFluid(12000))
            .outputFluids(PYROMELLITIC_ACID.getFluid(1000))
            .outputFluids(Water.getFluid(4000))
            .duration(240).EUt(VA[ZPM]).save(provider);

        // The two rings release two buckets of water. GT's acid column recovers all four buckets of acid.
        SFTRecipeBuilder.of("pyromellitic_dianhydride", CYCLIZATION_RECIPES)
            .inputFluids(PYROMELLITIC_ACID.getFluid(1000))
            .inputFluids(SulfuricAcid.getFluid(4000))
            .outputFluids(PYROMELLITIC_DIANHYDRIDE.getFluid(1000))
            .outputFluids(DilutedSulfuricAcid.getFluid(6000))
            .duration(240).EUt(VA[UV]).save(provider);

        SFTRecipeBuilder.of("polyamic_acid", POLYMERIZATION_RECIPES)
            .inputFluids(PHENYLENEDIAMINE.getFluid(1000))
            .inputFluids(PYROMELLITIC_DIANHYDRIDE.getFluid(1000))
            .outputFluids(POLYAMIC_ACID.getFluid(2000))
            .duration(240).EUt(VA[UV]).save(provider);

        SFTRecipeBuilder.of("polyimide", CYCLIZATION_RECIPES)
            .inputFluids(POLYAMIC_ACID.getFluid(2000))
            .inputFluids(ELECTRONIC_GRADE_SOLVENT.getFluid(2000))
            .outputFluids(POLYIMIDE.getFluid(16 * L))
            .outputFluids(IMIDIZATION_CONDENSATE.getFluid(4000))
            .duration(360).EUt(VA[UV]).save(provider);

        SFTRecipeBuilder.of("imidization_condensate", DISTILLATION_RECIPES)
            .inputFluids(IMIDIZATION_CONDENSATE.getFluid(4000))
            .outputFluids(ELECTRONIC_GRADE_SOLVENT.getFluid(2000))
            .outputFluids(Water.getFluid(2000))
            .duration(180).EUt(VA[LuV]).save(provider);
    }

    private static void aramid(RecipeOutput provider) {
        SFTRecipeBuilder.of("terephthalaldehyde", CHEMICAL_RECIPES)
            .notConsumable(dust, Molybdenum)
            .inputFluids(Dimethylbenzene.getFluid(1000))
            .inputFluids(Oxygen.getFluid(4000))
            .outputFluids(TEREPHTHALALDEHYDE.getFluid(1000))
            .outputFluids(Water.getFluid(2000))
            .duration(210).EUt(VA[ZPM]).save(provider);

        // Electrolyzing the acid from both reactions returns the entire chlorine charge.
        SFTRecipeBuilder.of("terephthaloyl_chloride", SUBSTITUTION_RECIPES)
            .inputFluids(TEREPHTHALALDEHYDE.getFluid(1000))
            .inputFluids(Chlorine.getFluid(4000))
            .outputFluids(TEREPHTHALOYL_CHLORIDE.getFluid(1000))
            .outputFluids(HydrochloricAcid.getFluid(2000))
            .duration(180).EUt(VA[ZPM]).save(provider);

        SFTRecipeBuilder.of("aramid", POLYMERIZATION_RECIPES)
            .inputFluids(PHENYLENEDIAMINE.getFluid(1000))
            .inputFluids(TEREPHTHALOYL_CHLORIDE.getFluid(1000))
            .outputFluids(ARAMID.getFluid(16 * L))
            .outputFluids(HydrochloricAcid.getFluid(2000))
            .duration(360).EUt(VA[UV]).save(provider);
    }

    private static void peek(RecipeOutput provider) {
        SFTRecipeBuilder.of("hydroquinone", CLEAVAGE_RECIPES)
            .inputFluids(BisphenolA.getFluid(1000))
            .inputFluids(DistilledWater.getFluid(1000))
            .inputFluids(Oxygen.getFluid(2000))
            .outputFluids(HYDROQUINONE.getFluid(2000))
            .outputFluids(Acetone.getFluid(1000))
            .duration(240).EUt(VA[UV]).save(provider);

        SFTRecipeBuilder.of("chlorobenzoyl_chloride", CHEMICAL_RECIPES)
            .inputFluids(Chlorobenzene.getFluid(1000))
            .inputFluids(CarbonMonoxide.getFluid(1000))
            .inputFluids(Chlorine.getFluid(2000))
            .outputFluids(CHLOROBENZOYL_CHLORIDE.getFluid(1000))
            .outputFluids(HydrochloricAcid.getFluid(1000))
            .duration(180).EUt(VA[ZPM]).save(provider);

        SFTRecipeBuilder.of("dichlorobenzophenone", COUPLING_RECIPES)
            .inputFluids(CHLOROBENZOYL_CHLORIDE.getFluid(1000))
            .inputFluids(Chlorobenzene.getFluid(1000))
            .outputFluids(DICHLOROBENZOPHENONE.getFluid(1000))
            .outputFluids(HydrochloricAcid.getFluid(1000))
            .duration(270).EUt(VA[UV]).save(provider);

        SFTRecipeBuilder.of("diphenyl_sulfone", CHEMICAL_RECIPES)
            .circuitMeta(22)
            .inputFluids(Benzene.getFluid(2000))
            .inputFluids(SulfuricAcid.getFluid(1000))
            .outputFluids(DIPHENYL_SULFONE.getFluid(1000))
            .outputFluids(Water.getFluid(2000))
            .duration(240).EUt(VA[ZPM]).save(provider);

        // Two brine electrolyses supply six NaOH dust. Carbonation with the off-gas regenerates six soda ash.
        SFTRecipeBuilder.of("peek_suspension", POLYMERIZATION_RECIPES)
            .inputItems(dust, SodaAsh, 6)
            .inputFluids(HYDROQUINONE.getFluid(1000))
            .inputFluids(DICHLOROBENZOPHENONE.getFluid(1000))
            .inputFluids(DIPHENYL_SULFONE.getFluid(1000))
            .outputItems(dust, Salt, 4)
            .outputFluids(PEEK_SUSPENSION.getFluid(16 * L + 2000))
            .outputFluids(CarbonDioxide.getFluid(1000))
            .duration(420).EUt(VA[UV]).save(provider);

        SFTRecipeBuilder.of("peek", CENTRIFUGE_RECIPES)
            .inputFluids(PEEK_SUSPENSION.getFluid(16 * L + 2000))
            .outputFluids(PEEK.getFluid(16 * L))
            .outputFluids(WET_DIPHENYL_SULFONE.getFluid(2000))
            .duration(180).EUt(VA[ZPM]).save(provider);

        SFTRecipeBuilder.of("wet_diphenyl_sulfone", DISTILLATION_RECIPES)
            .inputFluids(WET_DIPHENYL_SULFONE.getFluid(2000))
            .outputFluids(DIPHENYL_SULFONE.getFluid(1000))
            .outputFluids(Water.getFluid(1000))
            .duration(240).EUt(VA[LuV]).save(provider);
    }
}
