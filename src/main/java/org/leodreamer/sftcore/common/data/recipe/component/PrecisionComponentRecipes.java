package org.leodreamer.sftcore.common.data.recipe.component;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.common.data.recipe.builder.SFTRecipeBuilder;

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
import static com.gregtechceu.gtceu.data.recipe.GTCraftingComponents.VOLTAGE_COIL;
import static org.leodreamer.sftcore.common.data.SFTItems.*;
import static org.leodreamer.sftcore.common.data.SFTMaterials.*;
import static org.leodreamer.sftcore.common.data.recipe.component.ComponentRecipes.*;

/** Seven components bootstrap optics and magnetics. The field generator follows superconductor production. */
record PrecisionComponentRecipes(RecipeOutput provider, boolean workshop) {

    void register() {
        motor();
        pump();
        conveyor();
        piston();
        arm();
        instrument(true);
        instrument(false);
        fieldGenerator();
    }

    private GTRecipeBuilder component(ItemEntry<ComponentItem>[] parts, int computation) {
        var output = parts[UEV];
        if (workshop) {
            // Two 2 A UEV hatches reach UIV without any UIV components.
            return batch(output, UIV, 1800);
        }

        var sample = parts[UHV];
        String id = output.getId().getPath();
        // The cryogenic recovery station and component workshop already research these two samples.
        var line = sample == ELECTRIC_PUMP_UHV || sample == SENSOR_UHV ?
            SFTRecipeBuilder.assemblyLineWithExistingResearch(id, sample.asStack(), computation) :
            ASSEMBLY_LINE_RECIPES.recipeBuilder(SFTCore.id(id))
                .stationResearch(b -> b.researchStack(sample.asStack()).CWUt(computation).EUt(VA[UHV]));
        return line.outputItems(output).duration(900).EUt(VA[UEV]);
    }

    private void drive(GTRecipeBuilder recipe) {
        recipe.inputItems(cableGtSingle, SCANDIUM_STARWEAVE, 2)
            .inputFluids(SolderingAlloy, 16 * L)
            .inputFluids(PFPE, 4000)
            .save(provider);
    }

    private void motor() {
        // The coils supply eight of the 24 winding ingots and four ingots of insulation.
        var motor = component(ELECTRIC_MOTORS, 128)
            .inputItems(VOLTAGE_COIL.get(UEV), 4);
        if (workshop) {
            motor.inputItems(plate, POLYIMIDE, 4)
                .inputItems(wireFine, MAGNETARIUM, 16)
                .inputFluids(HASTELLOY_E_20, 8 * MOTOR_SHAFT_MELT)
                .inputFluids(SCANDIUM_STARWEAVE, 16 * L);
        } else {
            motor.inputItems(rodLong, HASTELLOY_E_20, 8)
                .inputItems(ring, HASTELLOY_E_20, 8)
                .inputItems(round, HASTELLOY_E_20, 16)
                .inputItems(wireGtSingle, SCANDIUM_STARWEAVE, 32)
                .inputFluids(POLYIMIDE, 4 * L);
        }
        drive(motor.inputItems(plate, ALUMINIUM_SCANDIUM, 4));
    }

    private void pump() {
        var pump = component(ELECTRIC_PUMPS, 128)
            .inputItems(ELECTRIC_MOTOR_UEV)
            .inputItems(pipeHugeFluid, Neutronium)
            .inputItems(plate, BISMUTH_TELLURIDE, 4)
            .inputItems(spring, EVERBURN_ALLOY, 4);
        if (workshop) {
            pump.inputItems(plate, PEEK, 12)
                .inputItems(rodLong, MAGNETARIUM, 2)
                .inputFluids(HASTELLOY_E_20, PUMP_HOUSING_MELT + 17 * L / 4)
                .inputFluids(FLUORORUBBER, 8 * L);
        } else {
            pump.inputItems(plate, HASTELLOY_E_20, 2)
                .inputItems(screw, HASTELLOY_E_20, 8)
                .inputItems(ring, FLUORORUBBER, 32)
                .inputItems(rotor, HASTELLOY_E_20)
                .inputFluids(PEEK, 12 * L);
        }
        drive(pump);
    }

    private void conveyor() {
        var conveyor = component(CONVEYOR_MODULES, 128)
            .inputItems(ELECTRIC_MOTOR_UEV, 2)
            .inputItems(gear, ALUMINIUM_SCANDIUM, 4)
            .inputItems(spring, SCANDIUM_STARWEAVE, 4);
        if (workshop) {
            conveyor.inputItems(plate, PEEK, 16)
                .inputItems(foil, MAGNETARIUM, 8)
                .inputFluids(HASTELLOY_E_20, CONVEYOR_MELT);
        } else {
            conveyor.inputItems(plate, HASTELLOY_E_20, 2)
                .inputItems(ring, HASTELLOY_E_20, 4)
                .inputItems(round, HASTELLOY_E_20, 16)
                .inputItems(screw, HASTELLOY_E_20, 4)
                .inputFluids(PEEK, 16 * L);
        }
        drive(conveyor.inputItems(ARAMID_FIBER, 32).inputFluids(FLUORORUBBER, 32 * L));
    }

    private void piston() {
        var piston = component(ELECTRIC_PISTONS, 160)
            .inputItems(ELECTRIC_MOTOR_UEV);
        if (workshop) {
            piston.inputItems(plate, PEEK, 8)
                .inputItems(rodLong, MAGNETARIUM, 2)
                .inputFluids(HASTELLOY_E_20, PISTON_MELT + 2 * L)
                .inputFluids(FLUORORUBBER, 2 * L);
        } else {
            piston.inputItems(plate, HASTELLOY_E_20, 4)
                .inputItems(ring, HASTELLOY_E_20, 4)
                .inputItems(round, HASTELLOY_E_20, 16)
                .inputItems(rod, HASTELLOY_E_20, 4)
                .inputItems(ring, FLUORORUBBER, 8)
                .inputFluids(PEEK, 8 * L);
        }
        drive(
            piston.inputItems(gear, ECLIPSE_STEEL)
                .inputItems(gearSmall, ALUMINIUM_SCANDIUM, 2)
                .inputItems(plate, ALUMINIUM_SCANDIUM_NITRIDE, 4)
                .inputItems(PIEZOELECTRIC_FILM, 16)
                .inputItems(FLEXIBLE_PRINTED_CIRCUIT_BOARD, 2)
                .inputItems(PRINTED_SMD_TRANSISTOR, 16)
        );
    }

    private void arm() {
        var arm = component(ROBOT_ARMS, 192)
            .inputItems(rodLong, HASTELLOY_E_20, 4)
            .inputItems(gear, HASTELLOY_E_20)
            .inputItems(gearSmall, HASTELLOY_E_20, 3)
            .inputItems(ELECTRIC_MOTOR_UEV, 2)
            .inputItems(ELECTRIC_PISTON_UEV)
            .inputItems(CustomTags.UEV_CIRCUITS)
            .inputItems(CustomTags.UHV_CIRCUITS, 2)
            .inputItems(CustomTags.UV_CIRCUITS, 4)
            .inputItems(frameGt, ALUMINIUM_SCANDIUM);
        if (workshop) {
            arm.inputItems(ACTIVE_PHOTONIC_CHIP, 2).inputFluids(ARAMID, 16 * L);
        } else {
            arm.inputItems(OPTICAL_INTERCONNECT_CHIP, 8).inputItems(ARAMID_FIBER, 64);
        }
        arm.inputItems(SENSOR_UEV)
            .inputItems(MEMORY_CONTROLLER_CHIP, 4)
            .inputItems(foil, GERMANIUM_ANTIMONY_TELLURIUM, 16)
            .inputItems(cableGtSingle, SCANDIUM_STARWEAVE, 4)
            .inputFluids(SolderingAlloy, 32 * L)
            .inputFluids(PFPE, 4000)
            .inputFluids(FLUORORUBBER, 8 * L)
            .save(provider);
    }

    private void instrument(boolean sensor) {
        var instrument = component(sensor ? SENSORS : EMITTERS, 160)
            .inputItems(frameGt, HASTELLOY_E_20)
            .inputItems(ELECTRIC_MOTOR_UEV)
            .inputItems(sensor ? plate : rodLong, ASTERIUM, 4)
            .inputItems(GRAVI_STAR, 2)
            .inputItems(CustomTags.UEV_CIRCUITS, 2)
            .inputItems(GLASS_TUBE, 2)
            .inputItems(dust, sensor ? Rubidium : Caesium)
            .inputItems(foil, MU_METAL, 8)
            .inputItems(plate, ZINC_SELENIDE, 4);
        if (workshop) {
            instrument.inputItems(gem, HIGH_PURITY_MAGNETARIUM)
                .inputItems(ACTIVE_PHOTONIC_CHIP, 2)
                .inputFluids(PHASE_SILICIDE, 24 * L);
        } else {
            instrument.inputItems(OPTICAL_INTERCONNECT_CHIP, 8)
                .inputItems(foil, PHASE_SILICIDE, 64)
                .inputItems(plate, PHASE_SILICIDE, 8);
        }
        instrument.inputItems(PIEZOELECTRIC_FILM, 16)
            .inputItems(sensor ? PRINTED_SMD_RESISTOR : PRINTED_SMD_INDUCTOR, 16)
            .inputItems(sensor ? PRINTED_SMD_DIODE : PRINTED_SMD_TRANSISTOR, 16)
            .inputItems(cableGtSingle, SCANDIUM_STARWEAVE, 4)
            .inputFluids(sensor ? ANISOTROPIC_CONDUCTIVE_ADHESIVE : NANOSILVER_PASTE, 1000)
            .inputFluids(INDEX_MATCHING_GEL, 500)
            .save(provider);
    }

    private void fieldGenerator() {
        var field = component(FIELD_GENERATORS, 192)
            .inputItems(frameGt, HASTELLOY_E_20)
            .inputItems(plate, HASTELLOY_E_20, 6)
            .inputItems(plate, MU_METAL, 4)
            .inputItems(GRAVI_STAR, 2)
            .inputItems(EMITTER_UEV, 2)
            .inputItems(CustomTags.UEV_CIRCUITS, 2);
        if (workshop) {
            field.inputItems(gem, HIGH_PURITY_MAGNETARIUM, 2)
                .inputFluids(ASTERIUM_GADOLINIUM_CUPRATE, 16 * L);
        } else {
            field.inputItems(wireFine, ASTERIUM_GADOLINIUM_CUPRATE, 64)
                .inputItems(wireFine, ASTERIUM_GADOLINIUM_CUPRATE, 64);
        }
        field.inputItems(SENSOR_UEV)
            .inputItems(plate, GADOLINIUM_GALLIUM_GARNET, 8)
            .inputItems(PRINTED_SMD_CAPACITOR, 64)
            .inputItems(wireFine, SCANDIUM_STARWEAVE, 64)
            .inputItems(cableGtSingle, SCANDIUM_STARWEAVE, 4)
            .inputFluids(SolderingAlloy, 32 * L)
            .inputFluids(FERROELECTRIC_POLYMER, 16 * L)
            .inputFluids(PolychlorinatedBiphenyl, 2000)
            .save(provider);
    }
}
