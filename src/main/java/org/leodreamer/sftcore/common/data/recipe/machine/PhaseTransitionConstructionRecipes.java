package org.leodreamer.sftcore.common.data.recipe.machine;

import com.gregtechceu.gtceu.data.recipe.CustomTags;

import net.minecraft.data.recipes.RecipeOutput;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTItems.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.*;
import static org.leodreamer.sftcore.common.data.SFTBlocks.*;
import static org.leodreamer.sftcore.common.data.SFTItems.ACTIVE_PHOTONIC_CHIP;
import static org.leodreamer.sftcore.common.data.SFTMaterials.*;
import static org.leodreamer.sftcore.common.data.machine.SFTMultiMachines.LARGE_IMPLOSION_COMPRESSOR;
import static org.leodreamer.sftcore.common.data.machine.SFTMultiMachines.PULSED_PHASE_TRANSITION_CHAMBER;

public final class PhaseTransitionConstructionRecipes {

    private PhaseTransitionConstructionRecipes() {}

    public static void init(RecipeOutput provider) {
        WELDER_RECIPES.recipeBuilder(TIE_ROD.getId())
            .inputItems(rodLong, ECLIPSE_STEEL, 4)
            .inputItems(ring, HASTELLOY_E_20, 2)
            .inputItems(foil, MU_METAL, 8)
            .inputFluids(TUNGSTEN_RHENIUM, L)
            .outputItems(TIE_ROD)
            .duration(300).EUt(VA[UV]).save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(TIE_LOCK.getId())
            .inputItems(frameGt, HASTELLOY_E_20)
            .inputItems(plateDouble, ECLIPSE_STEEL, 2)
            .inputItems(gearSmall, HASTELLOY_E_20, 4)
            .inputItems(bolt, Neutronium, 8)
            .inputFluids(Lubricant, 500)
            .outputItems(TIE_LOCK)
            .duration(360).EUt(VA[UHV]).save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(PULSED_PHASE_TRANSITION_CHAMBER.getId())
            .inputItems(LARGE_IMPLOSION_COMPRESSOR)
            .inputItems(DUAL_PULSE_DISTRIBUTOR, 4)
            .inputItems(SUPERCONDUCTING_BUSBAR_MK3, 2)
            .inputItems(EMITTER_UEV, 2)
            .inputItems(SENSOR_UEV, 2)
            .inputItems(ACTIVE_PHOTONIC_CHIP, 4)
            .inputItems(CustomTags.UEV_CIRCUITS, 4)
            .inputItems(cableGtQuadruple, SCANDIUM_STARWEAVE, 4)
            .inputFluids(SolderingAlloy, 16 * L)
            .outputItems(PULSED_PHASE_TRANSITION_CHAMBER)
            .duration(1200).EUt(VA[UEV]).save(provider);

        ASSEMBLY_LINE_RECIPES.recipeBuilder(BORON_NITRIDE_ANVIL.getId())
            .inputItems(TUNGSTENSTEEL_IMPACT_ANVIL, 8)
            .inputItems(gem, CUBIC_BORON_NITRIDE, 64)
            .inputItems(plateDouble, Neutronium, 16)
            .inputItems(frameGt, ECLIPSE_STEEL, 8)
            .inputItems(rodLong, HASTELLOY_E_20, 32)
            .inputItems(bolt, Neutronium, 64)
            .inputItems(COIL_STARWEAVE_CERMET, 4)
            .inputItems(gem, HIGH_PURITY_MAGNETARIUM, 8)
            .inputItems(ELECTRIC_PISTON_UEV, 8)
            .inputItems(ROBOT_ARM_UEV, 2)
            .inputItems(SENSOR_UEV, 4)
            .inputItems(CustomTags.UEV_CIRCUITS, 8)
            .inputItems(ACTIVE_PHOTONIC_CHIP, 16)
            .inputItems(ULTRA_HIGH_POWER_INTEGRATED_CIRCUIT, 64)
            .inputItems(cableGtQuadruple, SCANDIUM_STARWEAVE, 16)
            .inputItems(CRYOGENIC_RADIATOR_CASING, 8)
            .inputFluids(TANTALUM_HAFNIUM_CARBIDE, 32 * L)
            .inputFluids(Naquadria, 16 * L)
            .inputFluids(SolderingAlloy, 64 * L)
            .inputFluids(SUB_KELVIN_COOLANT, 16_000)
            .outputItems(BORON_NITRIDE_ANVIL)
            .stationResearch(b -> b.researchStack(TUNGSTENSTEEL_IMPACT_ANVIL.asStack()).CWUt(192).EUt(VA[UHV]))
            .duration(3600).EUt(VA[UEV]).save(provider);
    }
}
