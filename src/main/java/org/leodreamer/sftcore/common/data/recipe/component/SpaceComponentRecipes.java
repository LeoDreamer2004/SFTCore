package org.leodreamer.sftcore.common.data.recipe.component;

import org.leodreamer.sftcore.SFTCore;

import com.gregtechceu.gtceu.api.item.ComponentItem;
import com.gregtechceu.gtceu.data.recipe.builder.GTRecipeBuilder;

import net.minecraft.data.recipes.RecipeOutput;

import com.tterrag.registrate.util.entry.ItemEntry;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTItems.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.ASSEMBLY_LINE_RECIPES;
import static com.gregtechceu.gtceu.data.recipe.GTCraftingComponents.*;
import static org.leodreamer.sftcore.common.data.SFTBlocks.*;
import static org.leodreamer.sftcore.common.data.SFTItems.*;
import static org.leodreamer.sftcore.common.data.SFTMaterials.*;
import static org.leodreamer.sftcore.common.data.recipe.component.ComponentRecipes.*;

/** The ground launch chain uses UEV drives. UIV drives start with the first orbital sample. */
record SpaceComponentRecipes(RecipeOutput provider, boolean workshop) {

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

    private void motor() {
        var motor = component(ELECTRIC_MOTORS)
            .inputItems(ROD_ELECTROMAGNETIC.get(UIV), 4)
            .inputItems(VOLTAGE_COIL.get(UIV), 8)
            .inputItems(wireGtSingle, ASTERIUM_GADOLINIUM_CUPRATE, 32)
            .inputItems(MAGNETIC_TUNNEL_JUNCTION_ARRAY, 4)
            .inputItems(SOLAR_WIND_FOIL);
        if (workshop) {
            motor.inputFluids(IRIDIUM_ECLIPSE_STEEL, 8 * MOTOR_SHAFT_MELT);
        } else {
            motor.inputItems(rodLong, IRIDIUM_ECLIPSE_STEEL, 8)
                .inputItems(ring, IRIDIUM_ECLIPSE_STEEL, 8)
                .inputItems(round, IRIDIUM_ECLIPSE_STEEL, 16);
        }
        drive(motor.inputFluids(POLYIMIDE, 8 * L));
    }

    private void pump() {
        var pump = component(ELECTRIC_PUMPS)
            .inputItems(MOTOR.get(UIV))
            .inputItems(pipeHugeFluid, Neutronium, 2)
            .inputItems(ring, FLUORORUBBER, 32)
            .inputItems(MICROCHANNEL_COLD_PLATE, 8);
        if (workshop) {
            pump.inputFluids(IRIDIUM_ECLIPSE_STEEL, 2 * PUMP_HOUSING_MELT + 17 * L / 4);
        } else {
            pump.inputItems(plateDouble, IRIDIUM_ECLIPSE_STEEL, 2)
                .inputItems(screw, IRIDIUM_ECLIPSE_STEEL, 16)
                .inputItems(ROTOR.get(UIV));
        }
        drive(pump.inputFluids(PEEK, 16 * L));
    }

    private void conveyor() {
        var conveyor = component(CONVEYOR_MODULES)
            .inputItems(MOTOR.get(UIV), 2)
            .inputItems(gear, IRIDIUM_ECLIPSE_STEEL, 4)
            .inputItems(SPRING.get(UIV), 8)
            .inputItems(ARAMID_FIBER, 64)
            .inputItems(PIEZOELECTRIC_FILM, 16);
        if (workshop) {
            conveyor.inputFluids(IRIDIUM_ECLIPSE_STEEL, 2 * CONVEYOR_MELT);
        } else {
            conveyor.inputItems(plateDouble, IRIDIUM_ECLIPSE_STEEL, 2)
                .inputItems(ring, IRIDIUM_ECLIPSE_STEEL, 8)
                .inputItems(round, IRIDIUM_ECLIPSE_STEEL, 32)
                .inputItems(screw, IRIDIUM_ECLIPSE_STEEL, 8);
        }
        drive(conveyor.inputFluids(FLUORORUBBER, 16 * L));
    }

    private void piston() {
        var piston = component(ELECTRIC_PISTONS)
            .inputItems(MOTOR.get(UIV))
            .inputItems(rodLong, IRIDIUM_ECLIPSE_STEEL, 4)
            .inputItems(gear, IRIDIUM_ECLIPSE_STEEL, 2)
            .inputItems(gearSmall, IRIDIUM_ECLIPSE_STEEL, 4)
            .inputItems(PIEZOELECTRIC_FILM, 32)
            .inputItems(plate, ALUMINIUM_SCANDIUM_NITRIDE, 8);
        if (workshop) {
            piston.inputFluids(IRIDIUM_ECLIPSE_STEEL, 2 * PISTON_MELT);
        } else {
            piston.inputItems(plateDouble, IRIDIUM_ECLIPSE_STEEL, 4)
                .inputItems(ring, IRIDIUM_ECLIPSE_STEEL, 8)
                .inputItems(round, IRIDIUM_ECLIPSE_STEEL, 32);
        }
        drive(piston.inputFluids(PEEK, 16 * L));
    }

    private void arm() {
        var arm = component(ROBOT_ARMS)
            .inputItems(MOTOR.get(UIV), 2)
            .inputItems(PISTON.get(UIV))
            .inputItems(SENSOR.get(UIV))
            .inputItems(rodLong, IRIDIUM_ECLIPSE_STEEL, 8)
            .inputItems(gear, IRIDIUM_ECLIPSE_STEEL, 2)
            .inputItems(gearSmall, IRIDIUM_ECLIPSE_STEEL, 6)
            .inputItems(CIRCUIT.get(UIV))
            .inputItems(CIRCUIT.get(UEV), 2)
            .inputItems(CIRCUIT.get(UHV), 4)
            .inputItems(PHOTONIC_INTERPOSER, 4)
            .inputItems(FERROELECTRIC_MEMORY, 16);
        drive(arm.inputFluids(FLUORORUBBER, 16 * L));
    }

    private void fieldGenerator() {
        component(FIELD_GENERATORS)
            .inputItems(FRAME.get(UIV), 2)
            .inputItems(plateDouble, IRIDIUM_ECLIPSE_STEEL, 6)
            .inputItems(GRAVI_STAR, 4)
            .inputItems(EMITTER.get(UIV), 2)
            .inputItems(SENSOR.get(UIV))
            .inputItems(CIRCUIT.get(UIV), 2)
            .inputItems(FLUX_COIL, 8)
            .inputItems(CAPTURE_FIELD, 4)
            .inputItems(ICE_SPIRES, 4)
            .inputItems(MANTLE_ORE, 4)
            .inputItems(wireGtQuadruple, ASTERIUM_GADOLINIUM_CUPRATE, 16)
            .inputItems(PRINTED_SMD_CAPACITOR, 64)
            .inputItems(CABLE_DOUBLE.get(UIV), 8)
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
        builder.inputItems(CABLE.get(UIV), 4)
            .inputFluids(SolderingAlloy, 32 * L)
            .inputFluids(PFPE, 6000)
            .save(provider);
    }

    private void instrument(boolean sensor) {
        component(sensor ? SENSORS : EMITTERS)
            .inputItems(FRAME.get(UIV))
            .inputItems(MOTOR.get(UIV))
            .inputItems(sensor ? plate : rodLong, ASTERIUM, 8)
            .inputItems(GRAVI_STAR, 4)
            .inputItems(CIRCUIT.get(UIV), 2)
            .inputItems(plate, ZINC_SELENIDE, 8)
            .inputItems(foil, MU_METAL, 16)
            .inputItems(sensor ? GRATING_COUPLER : PHASE_MATCHING_GRATING, 4)
            .inputItems(PHOTONIC_INTERPOSER, 4)
            .inputItems(ACTIVE_PHOTONIC_CHIP, 8)
            .inputItems(sensor ? PRINTED_SMD_DIODE : PRINTED_SMD_TRANSISTOR, 32)
            .inputItems(CABLE.get(UIV), 4)
            .inputFluids(sensor ? ANISOTROPIC_CONDUCTIVE_ADHESIVE : NANOSILVER_PASTE, 2000)
            .inputFluids(INDEX_MATCHING_GEL, 1000)
            .save(provider);
    }
}
