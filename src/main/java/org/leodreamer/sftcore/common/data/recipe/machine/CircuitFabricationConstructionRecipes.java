package org.leodreamer.sftcore.common.data.recipe.machine;

import com.gregtechceu.gtceu.api.machine.multiblock.CleanroomType;
import com.gregtechceu.gtceu.data.recipe.CustomTags;

import net.minecraft.data.recipes.RecipeOutput;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTItems.*;
import static com.gregtechceu.gtceu.common.data.GTMachines.HULL;
import static com.gregtechceu.gtceu.common.data.GTMaterials.PCBCoolant;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.*;
import static org.leodreamer.sftcore.common.data.SFTBlocks.*;
import static org.leodreamer.sftcore.common.data.SFTItems.*;
import static org.leodreamer.sftcore.common.data.SFTMaterials.*;
import static org.leodreamer.sftcore.common.data.machine.SFTMultiMachines.PRECISION_CIRCUIT_FABRICATION_LINE;
import static org.leodreamer.sftcore.common.data.machine.SFTPartMachines.PROCESS_MASTER_HATCH;

public final class CircuitFabricationConstructionRecipes {

    private CircuitFabricationConstructionRecipes() {}

    public static void init(RecipeOutput provider) {
        transport(provider);
        bondingHead(provider);
        machines(provider);
    }

    private static void transport(RecipeOutput provider) {
        ASSEMBLER_RECIPES.recipeBuilder(INDEXED_CARRIER_TRACK.getId())
            .inputItems(plateDouble, ECLIPSE_STEEL, 2)
            .inputItems(rodLong, ECLIPSIUM, 4)
            .inputItems(gearSmall, HASTELLOY_E_20, 4)
            .inputItems(CONVEYOR_MODULE_UV)
            .inputItems(SENSOR_ZPM)
            .inputItems(PIEZOELECTRIC_FILM, 8)
            .inputItems(screw, HAFNIUM_HIGH_ENTROPY_ALLOY, 16)
            .inputFluids(PFPE, 500)
            .outputItems(INDEXED_CARRIER_TRACK)
            .duration(420).EUt(VA[UV]).save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(OPTICAL_TRUNK.getId())
            .inputItems(frameGt, ECLIPSE_STEEL)
            .inputItems(OPTICAL_FIBER_PIPE, 4)
            .inputItems(GRATING_COUPLER, 2)
            .inputItems(OPTICAL_INTERCONNECT_CHIP, 4)
            .inputItems(foil, MU_METAL, 16)
            .inputItems(plate, ZINC_SELENIDE, 2)
            .inputFluids(INDEX_MATCHING_GEL, 500)
            .outputItems(OPTICAL_TRUNK)
            .cleanroom(CleanroomType.CLEANROOM)
            .duration(600).EUt(VA[UHV]).save(provider);
    }

    private static void bondingHead(RecipeOutput provider) {
        var spin = BONDING_HEADS.getFirst();
        ASSEMBLY_LINE_RECIPES.recipeBuilder(spin.getId())
            .inputItems(PIEZO_FLEXURE_STAGE)
            .inputItems(plateDouble, ECLIPSE_STEEL, 4)
            .inputItems(ELECTRIC_PISTON_UEV, 2)
            .inputItems(EMITTER_UEV, 2)
            .inputItems(FIELD_GENERATOR_UHV, 2)
            .inputItems(CustomTags.UEV_CIRCUITS, 8)
            .inputItems(GRATING_COUPLER, 16)
            .inputItems(gem, HIGH_PURITY_MAGNETARIUM, 4)
            .inputItems(wireFine, ASTERIUM_GADOLINIUM_CUPRATE, 32)
            .inputItems(MICROCHANNEL_COLD_PLATE, 2)
            .inputFluids(MAGNETARIUM_ACETYLACETONATE, 1000)
            .inputFluids(NANOSILVER_PASTE, 1000)
            .outputItems(spin)
            .duration(2400).EUt(VA[UEV]).save(provider);
    }

    private static void machines(RecipeOutput provider) {
        ASSEMBLER_RECIPES.recipeBuilder(PROCESS_MASTER_HATCH.getId())
            .inputItems(HULL[UEV])
            .inputItems(SENSOR_UHV, 4)
            .inputItems(CustomTags.UHV_CIRCUITS, 4)
            .inputItems(POLISHED_LANTHANUM_GLASS, 4)
            .inputItems(MEMORY_CONTROLLER_CHIP, 4)
            .inputItems(OPTICAL_INTERCONNECT_CHIP, 8)
            .inputItems(wireFine, MAGNETARIUM, 16)
            .inputFluids(ANISOTROPIC_CONDUCTIVE_ADHESIVE, 500)
            .outputItems(PROCESS_MASTER_HATCH)
            .duration(900).EUt(VA[UHV]).save(provider);

        ASSEMBLY_LINE_RECIPES.recipeBuilder(PRECISION_CIRCUIT_FABRICATION_LINE.getId())
            .inputItems(HULL[UEV], 4)
            .inputItems(CLEANROOM_LITHOGRAPHY_CASING, 8)
            .inputItems(ROBOT_ARM_UEV, 4)
            .inputItems(CONVEYOR_MODULE_UEV, 4)
            .inputItems(SENSOR_UEV, 4)
            .inputItems(EMITTER_UEV, 4)
            .inputItems(CustomTags.UEV_CIRCUITS, 16)
            .inputItems(ACTIVE_PHOTONIC_CHIP, 32)
            .inputItems(FERROELECTRIC_MEMORY, 64)
            .inputItems(gear, ECLIPSE_STEEL, 8)
            .inputItems(rodLong, HASTELLOY_E_20, 16)
            .inputItems(foil, MU_METAL, 64)
            .inputItems(cableGtQuadruple, SCANDIUM_STARWEAVE, 8)
            .inputFluids(NANOSILVER_PASTE, 4000)
            .inputFluids(INDEX_MATCHING_GEL, 4000)
            .inputFluids(PFPE, 8000)
            .inputFluids(PCBCoolant, 16000)
            .stationResearch(b -> b.researchStack(BONDING_HEADS.getFirst().asStack()).CWUt(192).EUt(VA[UHV]))
            .outputItems(PRECISION_CIRCUIT_FABRICATION_LINE)
            .duration(4800).EUt(VA[UEV]).save(provider);
    }
}
