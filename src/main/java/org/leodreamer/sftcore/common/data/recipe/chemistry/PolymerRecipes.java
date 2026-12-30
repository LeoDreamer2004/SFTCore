package org.leodreamer.sftcore.common.data.recipe.chemistry;

import org.leodreamer.sftcore.common.data.recipe.builder.SFTRecipeBuilder;

import com.gregtechceu.gtceu.api.registry.registrate.entry.MaterialRegistryEntry;

import net.minecraft.data.recipes.RecipeOutput;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.dust;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.plate;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.wireFine;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.DISTILLATION_RECIPES;
import static org.leodreamer.sftcore.common.data.SFTMaterials.*;
import static org.leodreamer.sftcore.common.data.recipe.SFTRecipeTypes.*;

public final class PolymerRecipes {

    private PolymerRecipes() {}

    public static void init(RecipeOutput provider) {
        commodityPolymers(provider);
        elastomers(provider);
        fluoropolymers(provider);
    }

    private static void commodityPolymers(RecipeOutput provider) {
        addition(provider, Ethylene, Polyethylene);
        addition(provider, VinylChloride, PolyvinylChloride);
        addition(provider, VinylAcetate, PolyvinylAcetate);
        addition(provider, Tetrafluoroethylene, Polytetrafluoroethylene);

        SFTRecipeBuilder.of("polyvinyl_butyral", POLYMERIZATION_RECIPES)
            .inputFluids(PolyvinylAcetate.getFluid(L))
            .inputFluids(Butyraldehyde.getFluid(250))
            .outputFluids(PolyvinylButyral.getFluid(2 * L))
            .duration(30).EUt(VA[MV]).save(provider);

        SFTRecipeBuilder.of("polycaprolactam", POLYMERIZATION_RECIPES)
            .inputItems(dust, Caprolactam)
            .outputFluids(Polycaprolactam.getFluid(2 * L))
            .duration(30).EUt(VA[MV]).save(provider);

        SFTRecipeBuilder.of("epoxy", POLYMERIZATION_RECIPES)
            .inputFluids(Epichlorohydrin.getFluid(1000))
            .inputFluids(BisphenolA.getFluid(1000))
            .outputFluids(Epoxy.getFluid(2000))
            .duration(60).EUt(VA[HV]).save(provider);

        // Centrifuging reinforced resin recovers all of its epoxy. Save fibre, not resin.
        SFTRecipeBuilder.of("reinforced_epoxy_sheet", POLYMERIZATION_RECIPES)
            .inputItems(wireFine, BorosilicateGlass)
            .inputFluids(Epoxy.getFluid(4 * L))
            .outputItems(plate, ReinforcedEpoxyResin, 4)
            .duration(30).EUt(VA[MV]).save(provider);

        SFTRecipeBuilder.of("polyphenylene_sulfide", POLYMERIZATION_RECIPES)
            .inputItems(dust, Sulfur)
            .inputFluids(Dichlorobenzene.getFluid(1000))
            .outputFluids(PolyphenyleneSulfide.getFluid(3000))
            .duration(60).EUt(VA[HV]).save(provider);

        SFTRecipeBuilder.of("polybenzimidazole", POLYMERIZATION_RECIPES)
            .inputFluids(Diaminobenzidine.getFluid(1000))
            .inputFluids(PhthalicAcid.getFluid(1000))
            .outputFluids(Polybenzimidazole.getFluid(14 * L))
            .duration(60).EUt(VA[EV]).save(provider);
    }

    private static void addition(RecipeOutput provider, MaterialRegistryEntry monomer, MaterialRegistryEntry polymer) {
        SFTRecipeBuilder.of(monomer.getId().getPath() + "_polymerization", POLYMERIZATION_RECIPES)
            .inputFluids(monomer.getFluid(L))
            .outputFluids(polymer.getFluid(4 * L))
            .duration(15).EUt(VA[MV]).save(provider);
    }

    private static void elastomers(RecipeOutput provider) {
        SFTRecipeBuilder.of("rubber", POLYMERIZATION_RECIPES)
            .inputItems(dust, Sulfur)
            .inputFluids(Isoprene.getFluid(3 * L))
            .outputFluids(Rubber.getFluid(18 * L))
            .duration(60).EUt(VA[MV]).save(provider);

        SFTRecipeBuilder.of("styrene_butadiene_rubber", POLYMERIZATION_RECIPES)
            .inputItems(dust, Sulfur)
            .inputFluids(Butadiene.getFluid(750))
            .inputFluids(Styrene.getFluid(250))
            .outputFluids(StyreneButadieneRubber.getFluid(20 * L))
            .duration(60).EUt(VA[HV]).save(provider);

        SFTRecipeBuilder.of("silicone_rubber", POLYMERIZATION_RECIPES)
            .inputItems(dust, Sulfur)
            .inputFluids(Dimethyldichlorosilane.getFluid(1000))
            .outputFluids(SiliconeRubber.getFluid(6 * L))
            .duration(30).EUt(VA[HV]).save(provider);
    }

    private static void fluoropolymers(RecipeOutput provider) {
        fluoroolefins(provider);

        SFTRecipeBuilder.of("fluororubber", POLYMERIZATION_RECIPES)
            .inputFluids(VINYLIDENE_FLUORIDE.getFluid(2000))
            .inputFluids(HEXAFLUOROPROPYLENE.getFluid(1000))
            .outputFluids(FLUORORUBBER.getFluid(16 * L))
            .duration(360).EUt(VA[UV]).save(provider);

        SFTRecipeBuilder.of("hexafluoropropylene_oxide", CYCLIZATION_RECIPES)
            .inputFluids(HEXAFLUOROPROPYLENE.getFluid(1000))
            .inputFluids(Oxygen.getFluid(1000))
            .outputFluids(HEXAFLUOROPROPYLENE_OXIDE.getFluid(1000))
            .duration(180).EUt(VA[UV]).save(provider);

        SFTRecipeBuilder.of("pfpe", POLYMERIZATION_RECIPES)
            .inputFluids(HEXAFLUOROPROPYLENE_OXIDE.getFluid(1000))
            .outputFluids(PFPE.getFluid(1000))
            .duration(300).EUt(VA[UV]).save(provider);

        SFTRecipeBuilder.of("ferroelectric_polymer", POLYMERIZATION_RECIPES)
            .inputFluids(VINYLIDENE_FLUORIDE.getFluid(3000))
            .inputFluids(TRIFLUOROETHYLENE.getFluid(1000))
            .outputFluids(FERROELECTRIC_POLYMER.getFluid(16 * L))
            .duration(480).EUt(VA[UV]).save(provider);
    }

    private static void fluoroolefins(RecipeOutput provider) {
        SFTRecipeBuilder.of("chlorodifluoroethane", SUBSTITUTION_RECIPES)
            .inputFluids(VinylChloride.getFluid(1000))
            .inputFluids(Fluorine.getFluid(2000))
            .outputFluids(CHLORODIFLUOROETHANE.getFluid(1000))
            .duration(180).EUt(VA[ZPM]).save(provider);

        SFTRecipeBuilder.of("vinylidene_fluoride", CLEAVAGE_RECIPES)
            .inputFluids(CHLORODIFLUOROETHANE.getFluid(1000))
            .outputFluids(VINYLIDENE_FLUORIDE.getFluid(1000))
            .outputFluids(HydrochloricAcid.getFluid(1000))
            .duration(120).EUt(VA[ZPM]).save(provider);

        // Both towers return unconverted tetrafluoroethylene to the feed header.
        SFTRecipeBuilder.of("fluoroolefin_cracking", CLEAVAGE_RECIPES)
            .inputFluids(Tetrafluoroethylene.getFluid(4000))
            .outputFluids(FLUOROOLEFIN_CUT.getFluid(3000))
            .duration(240).EUt(VA[UV]).save(provider);

        SFTRecipeBuilder.of("hexafluoropropylene", DISTILLATION_RECIPES)
            .inputFluids(FLUOROOLEFIN_CUT.getFluid(3000))
            .outputFluids(HEXAFLUOROPROPYLENE.getFluid(2000))
            .outputFluids(Tetrafluoroethylene.getFluid(1000))
            .duration(120).EUt(VA[ZPM]).save(provider);

        SFTRecipeBuilder.of("trifluoroethylene_cut", SUBSTITUTION_RECIPES)
            .inputFluids(Tetrafluoroethylene.getFluid(1500))
            .inputFluids(Hydrogen.getFluid(2000))
            .outputFluids(TRIFLUOROETHYLENE_CUT.getFluid(2500))
            .duration(240).EUt(VA[ZPM]).save(provider);

        SFTRecipeBuilder.of("trifluoroethylene", DISTILLATION_RECIPES)
            .inputFluids(TRIFLUOROETHYLENE_CUT.getFluid(2500))
            .outputFluids(HydrofluoricAcid.getFluid(1000))
            .outputFluids(TRIFLUOROETHYLENE.getFluid(1000))
            .outputFluids(Tetrafluoroethylene.getFluid(500))
            .duration(150).EUt(VA[ZPM]).save(provider);
    }
}
