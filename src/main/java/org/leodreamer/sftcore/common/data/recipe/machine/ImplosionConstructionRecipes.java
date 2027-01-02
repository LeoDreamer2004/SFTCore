package org.leodreamer.sftcore.common.data.recipe.machine;

import com.gregtechceu.gtceu.data.recipe.CustomTags;
import com.gregtechceu.gtceu.data.recipe.GTCraftingComponents;

import net.minecraft.data.recipes.RecipeOutput;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTBlocks.CASING_LAMINATED_GLASS;
import static com.gregtechceu.gtceu.common.data.GTBlocks.CASING_TUNGSTENSTEEL_ROBUST;
import static com.gregtechceu.gtceu.common.data.GTBlocks.OPTICAL_PIPES;
import static com.gregtechceu.gtceu.common.data.GTItems.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.*;
import static com.gregtechceu.gtceu.common.data.machines.GTMultiMachines.IMPLOSION_COMPRESSOR;
import static org.leodreamer.sftcore.common.data.SFTBlocks.*;
import static org.leodreamer.sftcore.common.data.machine.SFTMultiMachines.LARGE_IMPLOSION_COMPRESSOR;

public final class ImplosionConstructionRecipes {

    private ImplosionConstructionRecipes() {}

    public static void init(RecipeOutput provider) {
        ASSEMBLER_RECIPES.recipeBuilder(LARGE_IMPLOSION_COMPRESSOR.getId())
            .inputItems(IMPLOSION_COMPRESSOR)
            .inputItems(TUNGSTENSTEEL_IMPACT_ANVIL, 2)
            .inputItems(ELECTRIC_PISTON_IV, 4)
            .inputItems(CustomTags.IV_CIRCUITS, 4)
            .inputItems(GTCraftingComponents.CABLE_QUAD.get(IV), 4)
            .inputFluids(SolderingAlloy, 4 * L)
            .outputItems(LARGE_IMPLOSION_COMPRESSOR)
            .duration(400).EUt(VA[IV])
            .save(provider);

        WELDER_RECIPES.recipeBuilder(TUNGSTEN_ALLOY_IMPACT_RESISTANT_CASING.getId())
            .inputItems(frameGt, TungstenSteel)
            .inputItems(plateDouble, TungstenSteel, 3)
            .inputItems(plate, TungstenCarbide, 2)
            .inputItems(bolt, TungstenSteel, 8)
            .inputFluids(VanadiumSteel, L)
            .outputItems(TUNGSTEN_ALLOY_IMPACT_RESISTANT_CASING)
            .duration(240).EUt(VA[EV])
            .save(provider);

        FORMING_PRESS_RECIPES.recipeBuilder(TUNGSTENSTEEL_IMPACT_ANVIL.getId())
            .inputItems(CASING_TUNGSTENSTEEL_ROBUST)
            .inputItems(block, TungstenSteel)
            .inputItems(plateDouble, TungstenCarbide, 2)
            .outputItems(TUNGSTENSTEEL_IMPACT_ANVIL)
            .duration(360).EUt(VA[IV])
            .save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(TUNGSTENSTEEL_SHOCKPROOF_GLASS.getId())
            .inputItems(CASING_LAMINATED_GLASS)
            .inputItems(rod, TungstenSteel, 4)
            .inputItems(bolt, TungstenSteel, 8)
            .inputFluids(Polyethylene, L)
            .outputItems(TUNGSTENSTEEL_SHOCKPROOF_GLASS)
            .duration(270).EUt(VA[EV])
            .save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(DUAL_PULSE_DISTRIBUTOR.getId())
            .inputItems(NAQUADAH_ALLOY_CASING)
            .inputItems(VOLTAGE_COIL_ZPM, 2)
            .inputItems(FIELD_GENERATOR_ZPM)
            .inputItems(CustomTags.ZPM_CIRCUITS, 2)
            .inputItems(HIGH_POWER_INTEGRATED_CIRCUIT, 16)
            .inputFluids(SolderingAlloy, 4 * L)
            .outputItems(DUAL_PULSE_DISTRIBUTOR)
            .duration(540).EUt(VA[ZPM])
            .save(provider);

        WELDER_RECIPES.recipeBuilder(TUNGSTEN_ALLOY_RADIATION_SHIELDING_CASING.getId())
            .inputItems(TUNGSTEN_ALLOY_IMPACT_RESISTANT_CASING)
            .inputItems(plate, Lead, 8)
            .inputItems(plate, Iridium, 3)
            .inputItems(NEUTRON_REFLECTOR, 2)
            .inputFluids(TungstenCarbide, L)
            .outputItems(TUNGSTEN_ALLOY_RADIATION_SHIELDING_CASING)
            .duration(330).EUt(VA[LuV])
            .save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(FOCUSING_CRYSTAL_CONDUIT.getId())
            .inputItems(TUNGSTENSTEEL_SHOCKPROOF_GLASS, 2)
            .inputItems(OPTICAL_PIPES[0], 2)
            .inputItems(lens, Diamond, 4)
            .inputItems(EMITTER_UV)
            .inputItems(plateDouble, Tritanium, 2)
            .inputFluids(NaquadahAlloy, 2 * L)
            .outputItems(FOCUSING_CRYSTAL_CONDUIT, 2)
            .duration(600).EUt(VA[ZPM])
            .save(provider);
    }
}
