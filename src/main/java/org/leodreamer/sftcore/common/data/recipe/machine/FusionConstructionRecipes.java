package org.leodreamer.sftcore.common.data.recipe.machine;

import com.gregtechceu.gtceu.api.fluids.store.FluidStorageKeys;
import com.gregtechceu.gtceu.data.recipe.CustomTags;

import net.minecraft.data.recipes.RecipeOutput;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTBlocks.OPTICAL_PIPES;
import static com.gregtechceu.gtceu.common.data.GTItems.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.*;
import static com.gregtechceu.gtceu.common.data.machines.GTMultiMachines.FUSION_REACTOR;
import static org.leodreamer.sftcore.common.data.SFTBlocks.*;
import static org.leodreamer.sftcore.common.data.SFTMaterials.*;
import static org.leodreamer.sftcore.common.data.machine.SFTMultiMachines.LARGE_FUSION_REACTOR;

public final class FusionConstructionRecipes {

    private FusionConstructionRecipes() {}

    public static void init(RecipeOutput provider) {
        controls(provider);
        magnets(provider);
        busbars(provider);
        structuralParts(provider);
    }

    private static void controls(RecipeOutput provider) {
        ASSEMBLY_LINE_RECIPES.recipeBuilder(LARGE_FUSION_REACTOR.getId())
            .inputItems(ULTIMATE_BATTERY)
            .inputItems(frameGt, NaquadahAlloy, 4)
            .inputItems(CustomTags.UHV_CIRCUITS, 8)
            .inputItems(QUANTUM_STAR, 4)
            .inputItems(plateDouble, Neutronium, 4)
            .inputItems(plateDouble, Americium, 8)
            .inputItems(FIELD_GENERATOR_UV, 4)
            .inputItems(SENSOR_UV, 4)
            .inputItems(ULTRA_HIGH_POWER_INTEGRATED_CIRCUIT, 64)
            .inputItems(ULTRA_HIGH_POWER_INTEGRATED_CIRCUIT_WAFER, 32)
            .inputItems(wireGtDouble, RutheniumTriniumAmericiumNeutronate, 32)
            .inputItems(bolt, Neutronium, 32)
            .inputFluids(SolderingAlloy, 32 * L)
            .inputFluids(YttriumBariumCuprate, 16 * L)
            .inputFluids(Naquadria, 8 * L)
            .inputFluids(Helium.getFluid(FluidStorageKeys.LIQUID, 8000))
            .outputItems(LARGE_FUSION_REACTOR)
            .stationResearch(b -> b.researchStack(FUSION_REACTOR[UV].asStack()).CWUt(128).EUt(VA[UV]))
            .duration(2400).EUt(VA[UV])
            .save(provider);

        CIRCUIT_ASSEMBLER_RECIPES.recipeBuilder(FUSION_MONITOR_PANEL.getId())
            .inputItems(COVER_SCREEN)
            .inputItems(CustomTags.ZPM_CIRCUITS, 2)
            .inputItems(plate, Glass, 4)
            .inputItems(SENSOR_IV)
            .inputItems(wireFine, Platinum, 16)
            .inputItems(foil, Europium, 8)
            .inputFluids(SolderingAlloy, L)
            .outputItems(FUSION_MONITOR_PANEL)
            .duration(180).EUt(VA[LuV])
            .save(provider);
    }

    private static void magnets(RecipeOutput provider) {
        SPOOLING_RECIPES.recipeBuilder(FUSION_MAGNET_CASING.getId())
            .inputItems(rodLong, SamariumMagnetic, 4)
            .inputItems(wireGtDouble, IndiumTinBariumTitaniumCuprate, 8)
            .inputItems(foil, NiobiumTitanium, 8)
            .inputFluids(TungstenSteel, 2 * L)
            .outputItems(FUSION_MAGNET_CASING, 2)
            .duration(150).EUt(VA[LuV])
            .save(provider);

        SPOOLING_RECIPES.recipeBuilder(FUSION_MAGNET_CASING_MK2.getId())
            .inputItems(rodLong, SamariumMagnetic, 4)
            .inputItems(wireGtDouble, UraniumRhodiumDinaquadide, 8)
            .inputItems(foil, NaquadahEnriched, 8)
            .inputFluids(NaquadahAlloy, 2 * L)
            .outputItems(FUSION_MAGNET_CASING_MK2, 2)
            .duration(210).EUt(VA[ZPM])
            .save(provider);

        SPOOLING_RECIPES.recipeBuilder(FUSION_MAGNET_CASING_MK3.getId())
            .inputItems(rodLong, SamariumMagnetic, 4)
            .inputItems(wireGtDouble, EnrichedNaquadahTriniumEuropiumDuranide, 8)
            .inputItems(foil, Naquadria, 8)
            .inputFluids(Tritanium, 2 * L)
            .outputItems(FUSION_MAGNET_CASING_MK3, 2)
            .duration(300).EUt(VA[UV])
            .save(provider);
    }

    private static void busbars(RecipeOutput provider) {
        ASSEMBLER_RECIPES.recipeBuilder(SUPERCONDUCTING_BUSBAR.getId())
            .inputItems(plateDouble, Copper, 8)
            .inputItems(wireGtQuadruple, IndiumTinBariumTitaniumCuprate, 4)
            .inputItems(springSmall, Platinum, 8)
            .inputItems(foil, Polybenzimidazole, 16)
            .inputItems(bolt, TungstenSteel, 16)
            .inputFluids(Helium.getFluid(FluidStorageKeys.LIQUID, 1000))
            .outputItems(SUPERCONDUCTING_BUSBAR, 2)
            .duration(240).EUt(VA[ZPM])
            .save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(SUPERCONDUCTING_BUSBAR_MK2.getId())
            .inputItems(plateDouble, SILVER_ZIRCONIUM_COPPER, 8)
            .inputItems(wireGtQuadruple, UraniumRhodiumDinaquadide, 4)
            .inputItems(springSmall, STARWEAVE, 8)
            .inputItems(foil, POLYIMIDE, 16)
            .inputItems(bolt, Duranium, 16)
            .inputItems(ELECTRIC_MOTOR_UHV)
            .inputItems(ring, ECLIPSIUM, 4)
            .inputFluids(Helium.getFluid(FluidStorageKeys.LIQUID, 2000))
            .outputItems(SUPERCONDUCTING_BUSBAR_MK2, 2)
            .duration(360).EUt(VA[UV])
            .save(provider);

        ASSEMBLY_LINE_RECIPES.recipeBuilder(SUPERCONDUCTING_BUSBAR_MK3.getId())
            .inputItems(plateDouble, SILVER_ZIRCONIUM_COPPER, 8)
            .inputItems(wireGtQuadruple, EnrichedNaquadahTriniumEuropiumDuranide, 4)
            .inputItems(springSmall, STARWEAVE, 16)
            .inputItems(foil, POLYIMIDE, 32)
            .inputItems(bolt, Neutronium, 16)
            .inputItems(ELECTRIC_MOTOR_UHV)
            .inputItems(ring, ECLIPSIUM, 8)
            .inputItems(CustomTags.UEV_CIRCUITS)
            .inputItems(OPTICAL_PIPES[0], 4)
            .inputItems(plate, PHASE_SILICIDE, 4)
            .inputFluids(Helium.getFluid(FluidStorageKeys.LIQUID, 4000))
            .inputFluids(SolderingAlloy, 4 * L)
            .inputFluids(PEEK, 2 * L)
            .outputItems(SUPERCONDUCTING_BUSBAR_MK3, 2)
            .stationResearch(b -> b.researchStack(SUPERCONDUCTING_BUSBAR_MK2.asStack()).CWUt(160).EUt(VA[UHV]))
            .duration(540).EUt(VA[UHV])
            .save(provider);
    }

    private static void structuralParts(RecipeOutput provider) {
        WELDER_RECIPES.recipeBuilder(CRYOGENIC_RADIATOR_CASING.getId())
            .inputItems(plateDouble, Aluminium, 6)
            .inputItems(pipeTinyFluid, NiobiumTitanium, 12)
            .inputItems(foil, Copper, 48)
            .inputItems(rod, Silver, 8)
            .inputFluids(Indium, L)
            .outputItems(CRYOGENIC_RADIATOR_CASING, 2)
            .duration(120).EUt(VA[IV])
            .save(provider);

        WELDER_RECIPES.recipeBuilder(EXTREME_STRENGTH_TRITANIUM_CASING.getId())
            .inputItems(frameGt, HAFNIUM_HIGH_ENTROPY_ALLOY, 2)
            .inputItems(plateDouble, Tritanium, 6)
            .inputItems(rodLong, ECLIPSE_STEEL, 4)
            .inputItems(bolt, Neutronium, 16)
            .inputFluids(TUNGSTEN_RHENIUM, 4 * L)
            .outputItems(EXTREME_STRENGTH_TRITANIUM_CASING, 2)
            .duration(390).EUt(VA[UV])
            .save(provider);
    }
}
