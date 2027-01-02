package org.leodreamer.sftcore.common.data.recipe.component;

import org.leodreamer.sftcore.SFTCore;

import com.gregtechceu.gtceu.api.item.ComponentItem;
import com.gregtechceu.gtceu.data.recipe.CustomTags;
import com.gregtechceu.gtceu.data.recipe.builder.GTRecipeBuilder;

import net.minecraft.data.recipes.RecipeOutput;

import com.tterrag.registrate.util.entry.ItemEntry;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTItems.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.ASSEMBLY_LINE_RECIPES;
import static org.leodreamer.sftcore.common.data.SFTBlocks.*;
import static org.leodreamer.sftcore.common.data.SFTItems.*;
import static org.leodreamer.sftcore.common.data.SFTMaterials.*;
import static org.leodreamer.sftcore.common.data.recipe.component.ComponentRecipes.batch;

/** The ground launch chain uses UEV drives. UIV drives start with the first orbital sample. */
record SpaceComponentRecipes(RecipeOutput provider, boolean workshop) {

    void register() {
        drive(
            component(ELECTRIC_MOTORS)
                .inputItems(rodLong, SamariumMagnetic, 4)
                .inputItems(rodLong, ECLIPSE_STEEL, 8)
                .inputItems(ring, HASTELLOY_E_20, 8)
                .inputItems(round, HASTELLOY_E_20, 16)
                .inputItems(VOLTAGE_COIL_UEV, 8)
                .inputItems(wireGtSingle, ASTERIUM_GADOLINIUM_CUPRATE, 32)
                .inputItems(MAGNETIC_TUNNEL_JUNCTION_ARRAY, 4)
                .inputItems(SOLAR_WIND_FOIL)
                .inputFluids(POLYIMIDE, 8 * L)
        );

        drive(
            component(ELECTRIC_PUMPS)
                .inputItems(ELECTRIC_MOTOR_UIV)
                .inputItems(pipeHugeFluid, Neutronium, 2)
                .inputItems(plateDouble, ECLIPSE_STEEL, 2)
                .inputItems(screw, HASTELLOY_E_20, 16)
                .inputItems(rotor, ECLIPSE_STEEL)
                .inputItems(ring, FLUORORUBBER, 32)
                .inputItems(MICROCHANNEL_COLD_PLATE, 8)
                .inputFluids(PEEK, 16 * L)
        );

        drive(
            component(CONVEYOR_MODULES)
                .inputItems(ELECTRIC_MOTOR_UIV, 2)
                .inputItems(plateDouble, ECLIPSE_STEEL, 2)
                .inputItems(ring, HASTELLOY_E_20, 8)
                .inputItems(round, HASTELLOY_E_20, 32)
                .inputItems(gear, ECLIPSE_STEEL, 4)
                .inputItems(spring, SCANDIUM_STARWEAVE, 8)
                .inputItems(ARAMID_FIBER, 64)
                .inputItems(PIEZOELECTRIC_FILM, 16)
                .inputFluids(FLUORORUBBER, 16 * L)
        );

        drive(
            component(ELECTRIC_PISTONS)
                .inputItems(ELECTRIC_MOTOR_UIV)
                .inputItems(plateDouble, ECLIPSE_STEEL, 4)
                .inputItems(rodLong, ECLIPSE_STEEL, 4)
                .inputItems(ring, HASTELLOY_E_20, 8)
                .inputItems(round, HASTELLOY_E_20, 16)
                .inputItems(gear, ECLIPSE_STEEL, 2)
                .inputItems(gearSmall, ECLIPSE_STEEL, 4)
                .inputItems(PIEZOELECTRIC_FILM, 32)
                .inputItems(plate, ALUMINIUM_SCANDIUM_NITRIDE, 8)
                .inputFluids(PEEK, 16 * L)
        );

        drive(
            component(ROBOT_ARMS)
                .inputItems(ELECTRIC_MOTOR_UIV, 2)
                .inputItems(ELECTRIC_PISTON_UIV)
                .inputItems(SENSOR_UIV)
                .inputItems(rodLong, ECLIPSE_STEEL, 8)
                .inputItems(gear, ECLIPSE_STEEL, 2)
                .inputItems(gearSmall, ECLIPSE_STEEL, 6)
                .inputItems(CustomTags.UIV_CIRCUITS)
                .inputItems(CustomTags.UEV_CIRCUITS, 2)
                .inputItems(CustomTags.UHV_CIRCUITS, 4)
                .inputItems(PHOTONIC_INTERPOSER, 4)
                .inputItems(FERROELECTRIC_MEMORY, 16)
                .inputFluids(FLUORORUBBER, 16 * L)
        );

        instrument(true);
        instrument(false);

        component(FIELD_GENERATORS)
            .inputItems(frameGt, ECLIPSE_STEEL, 2)
            .inputItems(plateDouble, ECLIPSE_STEEL, 6)
            .inputItems(GRAVI_STAR, 4)
            .inputItems(EMITTER_UIV, 2)
            .inputItems(SENSOR_UIV)
            .inputItems(CustomTags.UIV_CIRCUITS, 2)
            .inputItems(FLUX_COIL, 8)
            .inputItems(CAPTURE_FIELD, 4)
            .inputItems(ICE_SPIRES, 4)
            .inputItems(MANTLE_ORE, 4)
            .inputItems(wireGtQuadruple, ASTERIUM_GADOLINIUM_CUPRATE, 16)
            .inputItems(PRINTED_SMD_CAPACITOR, 64)
            .inputItems(cableGtDouble, SCANDIUM_STARWEAVE, 8)
            .inputFluids(SolderingAlloy, 48 * L)
            .inputFluids(SUB_KELVIN_COOLANT, 4000)
            .inputFluids(FERROELECTRIC_POLYMER, 24 * L)
            .save(provider);
    }

    private GTRecipeBuilder component(ItemEntry<ComponentItem>[] parts) {
        var output = parts[UIV];
        if (workshop) {
            return batch(output, UXV, 2400);
        }
        return ASSEMBLY_LINE_RECIPES.recipeBuilder(SFTCore.id(output.getId().getPath()))
            .stationResearch(b -> b.researchStack(parts[UEV].asStack()).CWUt(256).EUt(VA[UEV]))
            .outputItems(output)
            .duration(1200).EUt(VA[UIV]);
    }

    private void drive(GTRecipeBuilder builder) {
        builder.inputItems(cableGtDouble, SCANDIUM_STARWEAVE, 4)
            .inputFluids(SolderingAlloy, 32 * L)
            .inputFluids(PFPE, 6000)
            .save(provider);
    }

    private void instrument(boolean sensor) {
        component(sensor ? SENSORS : EMITTERS)
            .inputItems(frameGt, ECLIPSE_STEEL)
            .inputItems(ELECTRIC_MOTOR_UIV)
            .inputItems(sensor ? plate : rodLong, ASTERIUM, 8)
            .inputItems(GRAVI_STAR, 4)
            .inputItems(CustomTags.UIV_CIRCUITS, 2)
            .inputItems(plate, ZINC_SELENIDE, 8)
            .inputItems(foil, MU_METAL, 16)
            .inputItems(sensor ? GRATING_COUPLER : PHASE_MATCHING_GRATING, 4)
            .inputItems(PHOTONIC_INTERPOSER, 4)
            .inputItems(ACTIVE_PHOTONIC_CHIP, 8)
            .inputItems(sensor ? PRINTED_SMD_DIODE : PRINTED_SMD_TRANSISTOR, 32)
            .inputItems(cableGtDouble, SCANDIUM_STARWEAVE, 4)
            .inputFluids(sensor ? ANISOTROPIC_CONDUCTIVE_ADHESIVE : NANOSILVER_PASTE, 2000)
            .inputFluids(INDEX_MATCHING_GEL, 1000)
            .save(provider);
    }
}
