package org.leodreamer.sftcore.common.data.recipe.chemistry;

import org.leodreamer.sftcore.common.data.recipe.builder.SFTRecipeBuilder;
import org.leodreamer.sftcore.common.recipe.condition.ChemicalModulesCondition;

import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MachineEntry;
import com.gregtechceu.gtceu.data.recipe.builder.GTRecipeBuilder;

import net.minecraft.data.recipes.RecipeOutput;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.dust;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.dustTiny;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static org.leodreamer.sftcore.common.data.SFTItems.*;
import static org.leodreamer.sftcore.common.data.SFTMaterials.*;
import static org.leodreamer.sftcore.common.data.machine.misc.SFTChemicalMachines.*;
import static org.leodreamer.sftcore.common.data.machine.misc.SFTOpticalMachines.PHOTOCHEMICAL_REACTION_MODULE;
import static org.leodreamer.sftcore.common.data.recipe.SFTRecipeTypes.CHEMICAL_PLANT_RECIPES;

public final class ChemicalPlantRecipes {

    private ChemicalPlantRecipes() {}

    public static void init(RecipeOutput provider) {
        electronicMaterials(provider);
        metallurgy(provider);
        integratedPolymers(provider);
        catalyticCyclization(provider);
        catalyticPolymerization(provider);
        catalyticOxidation(provider);
    }

    @SafeVarargs
    private static GTRecipeBuilder integrated(String id, MachineEntry<MultiblockMachineDefinition>... modules) {
        return SFTRecipeBuilder.of(id, CHEMICAL_PLANT_RECIPES)
            .addCondition(new ChemicalModulesCondition(modules))
            .EUt(VA[UEV]);
    }

    private static void electronicMaterials(RecipeOutput provider) {
        integrated("photoresist", GROUP_SUBSTITUTION_MODULE, POLYMERIZATION_MODULE)
            .inputFluids(HYDROQUINONE.getFluid(250))
            .inputFluids(Ethenone.getFluid(250))
            .inputFluids(Styrene.getFluid(500))
            .inputFluids(ELECTRONIC_GRADE_SOLVENT.getFluid(1000))
            .outputFluids(PHOTORESIST.getFluid(2000))
            .duration(360).save(provider);

        integrated("conductive_ink", MOLECULAR_CYCLIZATION_MODULE, MOLECULAR_COUPLING_MODULE, POLYMERIZATION_MODULE)
            .inputItems(dust, Silver, 2)
            .inputItems(dust, Graphene)
            .inputItems(dust, SodiumBisulfate)
            .inputFluids(THIOPHENE.getFluid(250))
            .inputFluids(ETHYLENE_GLYCOL.getFluid(250))
            .inputFluids(Styrene.getFluid(250))
            .inputFluids(ELECTRONIC_GRADE_SOLVENT.getFluid(500))
            .outputFluids(CONDUCTIVE_INK.getFluid(1000))
            .outputFluids(Hydrogen.getFluid(1000))
            .duration(480).save(provider);

        integrated("semiconductor_ink", MOLECULAR_COUPLING_MODULE, POLYMERIZATION_MODULE)
            .inputItems(dustTiny, Palladium)
            .inputFluids(THIOPHENE.getFluid(250))
            .inputFluids(Propene.getFluid(500))
            .inputFluids(ELECTRONIC_GRADE_SOLVENT.getFluid(500))
            .outputFluids(SEMICONDUCTOR_INK.getFluid(1000))
            .outputFluids(Hydrogen.getFluid(500))
            .duration(480).save(provider);

        integrated("photosensitive_ink", GROUP_SUBSTITUTION_MODULE, PHOTOCHEMICAL_REACTION_MODULE)
            .inputItems(dust, PHOTOSENSITIVE_CADMIUM_SULFIDE, 2)
            .inputFluids(SAMARIUM_SENSITIZER, 1000)
            .inputFluids(ELECTRONIC_GRADE_SOLVENT, 500)
            .inputFluids(DIELECTRIC_INK, 500)
            .outputFluids(PHOTOSENSITIVE_INK.getFluid(1000))
            .duration(480).save(provider);
    }

    private static void metallurgy(RecipeOutput provider) {
        // Extractant recovery returns 375 mB of crown ether and 900 mB of solvent. Salt electrolysis
        // also regenerates the sodium used to recover four magnesium dust from magnesium chloride.
        integrated("zirconium_hafnium_separation", MOLECULAR_CYCLIZATION_MODULE, GROUP_SUBSTITUTION_MODULE)
            .inputFluids(ZIRCONIUM_HAFNIUM_LIQUOR.getFluid(2000))
            .inputFluids(CROWN_ETHER.getFluid(125))
            .inputFluids(ELECTRONIC_GRADE_SOLVENT.getFluid(100))
            .outputItems(dust, Zirconium)
            .outputItems(dust, Hafnium)
            .outputFluids(Chlorine.getFluid(8000))
            .duration(600).save(provider);
    }

    @SafeVarargs
    private static GTRecipeBuilder catalytic(
        String id, Catalyst catalyst, MachineEntry<MultiblockMachineDefinition>... modules
    ) {
        return integrated(id, modules)
            .inputItems(catalyst.active())
            .outputItems(catalyst.spent());
    }

    private static void integratedPolymers(RecipeOutput provider) {
        // Each cartridge processes two batches and raises the yield from 32 to 40 ingots.
        catalytic(
            "integrated_polyimide", ZEOLITE_CATALYST,
            MOLECULAR_COUPLING_MODULE, POLYMERIZATION_MODULE, MOLECULAR_CYCLIZATION_MODULE
        )
            .inputFluids(PHENYLENEDIAMINE.getFluid(2000))
            .inputFluids(Dimethylbenzene.getFluid(2000))
            .inputFluids(Methanol.getFluid(4000))
            .inputFluids(Oxygen.getFluid(24000))
            .outputFluids(POLYIMIDE.getFluid(40 * L))
            .outputFluids(Water.getFluid(20000))
            .duration(900).save(provider);

        // Brine and HCl electrolysis close the chlorine loop. Two of the twelve hydrogen units
        // combine with oxygen to supply the water for bisphenol A cleavage.
        catalytic(
            "integrated_peek", PALLADIUM_CATALYST,
            MOLECULAR_CLEAVAGE_MODULE, GROUP_SUBSTITUTION_MODULE, MOLECULAR_COUPLING_MODULE, POLYMERIZATION_MODULE
        )
            .inputFluids(BisphenolA.getFluid(1000))
            .inputFluids(Benzene.getFluid(4000))
            .inputFluids(CarbonMonoxide.getFluid(2000))
            .inputFluids(Oxygen.getFluid(3000))
            .outputFluids(PEEK.getFluid(40 * L))
            .outputFluids(Acetone.getFluid(1000))
            .outputFluids(Hydrogen.getFluid(10000))
            .duration(960).save(provider);
    }

    private static void catalyticCyclization(RecipeOutput provider) {
        catalytic(
            "integrated_crown_ether", ZEOLITE_CATALYST,
            GROUP_SUBSTITUTION_MODULE, MOLECULAR_CYCLIZATION_MODULE
        )
            .inputItems(dustTiny, RockSalt)
            .inputFluids(Dichloroethane.getFluid(6000))
            .inputFluids(DistilledWater.getFluid(6000))
            .outputFluids(CROWN_ETHER.getFluid(1250))
            .outputFluids(HydrochloricAcid.getFluid(12000))
            .duration(480).save(provider);

        catalytic(
            "integrated_semiconductor_ink", PALLADIUM_CATALYST,
            MOLECULAR_CYCLIZATION_MODULE, MOLECULAR_COUPLING_MODULE, POLYMERIZATION_MODULE
        )
            .inputItems(dust, Sulfur)
            .inputFluids(Butadiene.getFluid(1000))
            .inputFluids(Propene.getFluid(2000))
            .inputFluids(ELECTRONIC_GRADE_SOLVENT.getFluid(2000))
            .outputFluids(SEMICONDUCTOR_INK.getFluid(5000))
            .outputFluids(Hydrogen.getFluid(4000))
            .duration(720).save(provider);
    }

    private static void catalyticPolymerization(RecipeOutput provider) {
        // Distinct comonomers keep both recipes unambiguous even when the plant buffers multiple batches.
        catalytic(
            "integrated_fluororubber", TITANIUM_MAGNESIUM_CATALYST,
            GROUP_SUBSTITUTION_MODULE, MOLECULAR_CLEAVAGE_MODULE, POLYMERIZATION_MODULE
        )
            .inputFluids(VinylChloride.getFluid(4000))
            .inputFluids(Fluorine.getFluid(8000))
            .inputFluids(HEXAFLUOROPROPYLENE.getFluid(2000))
            .outputFluids(FLUORORUBBER.getFluid(40 * L))
            .outputFluids(HydrochloricAcid.getFluid(4000))
            .duration(420).save(provider);

        // Distillation returns 1 B of TFE. Electrolyzing 2 B of HF returns 2 B each of hydrogen and fluorine.
        catalytic(
            "integrated_ferroelectric_polymer", TITANIUM_MAGNESIUM_CATALYST,
            GROUP_SUBSTITUTION_MODULE, MOLECULAR_CLEAVAGE_MODULE, POLYMERIZATION_MODULE
        )
            .inputFluids(VinylChloride.getFluid(6000))
            .inputFluids(Fluorine.getFluid(10000))
            .inputFluids(Tetrafluoroethylene.getFluid(2000))
            .inputFluids(Hydrogen.getFluid(2000))
            .outputFluids(FERROELECTRIC_POLYMER.getFluid(40 * L))
            .outputFluids(HydrochloricAcid.getFluid(6000))
            .duration(720).save(provider);
    }

    private static void catalyticOxidation(RecipeOutput provider) {
        catalytic(
            "integrated_aramid", VANADIUM_MOLYBDENUM_CATALYST,
            GROUP_SUBSTITUTION_MODULE, POLYMERIZATION_MODULE
        )
            .inputFluids(AminoPhenol.getFluid(2000))
            .inputFluids(Ammonia.getFluid(2000))
            .inputFluids(Dimethylbenzene.getFluid(2000))
            .inputFluids(Oxygen.getFluid(12000))
            .outputFluids(ARAMID.getFluid(40 * L))
            .outputFluids(Water.getFluid(10000))
            .duration(480).save(provider);

        catalytic(
            "integrated_pfpe", VANADIUM_MOLYBDENUM_CATALYST,
            MOLECULAR_CLEAVAGE_MODULE, MOLECULAR_CYCLIZATION_MODULE, POLYMERIZATION_MODULE
        )
            .inputFluids(Tetrafluoroethylene.getFluid(6000))
            .inputFluids(Oxygen.getFluid(4000))
            .outputFluids(PFPE.getFluid(5000))
            .duration(480).save(provider);
    }
}
