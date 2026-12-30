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
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.*;
import static org.leodreamer.sftcore.common.data.SFTItems.*;
import static org.leodreamer.sftcore.common.data.SFTMaterials.*;
import static org.leodreamer.sftcore.common.data.recipe.component.ComponentRecipes.*;

record PolymerComponentRecipes(RecipeOutput provider, boolean workshop) {

    void register() {
        drives();
        piston();
        arm();
        instrument(true);
        instrument(false);
        fieldGenerator();
    }

    private GTRecipeBuilder component(ItemEntry<ComponentItem>[] parts, int computation, int duration) {
        var output = parts[UHV];
        if (workshop) {
            return batch(output, UIV, duration * 2);
        }
        return ASSEMBLY_LINE_RECIPES.recipeBuilder(SFTCore.id(output.getId().getPath()))
            .stationResearch(b -> b.researchStack(parts[UV].asStack()).CWUt(computation).EUt(VA[UV]))
            .outputItems(output)
            .duration(duration)
            .EUt(VA[UHV]);
    }

    // Keep the initial drives independent of printed electronics and the new heating coil.
    private void drives() {
        var motor = component(ELECTRIC_MOTORS, 64, 600)
            .inputItems(rodLong, SamariumMagnetic, 2);
        if (workshop) {
            motor.inputItems(plate, POLYIMIDE, 8)
                .inputFluids(ECLIPSIUM, 8 * MOTOR_SHAFT_MELT)
                .inputFluids(STARWEAVE, 20 * L);
        } else {
            motor.inputItems(rodLong, ECLIPSIUM, 8)
                .inputItems(ring, ECLIPSIUM, 8)
                .inputItems(round, ECLIPSIUM, 16)
                .inputItems(wireFine, STARWEAVE, 64)
                .inputItems(wireFine, STARWEAVE, 64)
                .inputItems(wireFine, STARWEAVE, 32)
                .inputItems(foil, POLYIMIDE, 16);
        }
        motor.inputItems(wireGtDouble, RutheniumTriniumAmericiumNeutronate, 4)
            .inputItems(cableGtSingle, STARWEAVE, 2)
            .inputFluids(SolderingAlloy, 8 * L)
            .inputFluids(PFPE, 2000);
        if (!workshop) {
            motor.inputFluids(POLYIMIDE, 4 * L);
        }
        motor.save(provider);

        var pump = component(ELECTRIC_PUMPS, 64, 600)
            .inputItems(ELECTRIC_MOTOR_UHV)
            .inputItems(pipeHugeFluid, Neutronium);
        if (workshop) {
            pump.inputItems(plate, PEEK, 12)
                .inputItems(plateDouble, EVERBURN_ALLOY, 2)
                .inputFluids(ECLIPSIUM, PUMP_HOUSING_MELT + 17 * L / 4) // Includes the rotor.
                .inputFluids(FLUORORUBBER, 8 * L);
        } else {
            pump.inputItems(plate, ECLIPSIUM, 2)
                .inputItems(screw, ECLIPSIUM, 8)
                .inputItems(gear, PEEK, 2)
                .inputItems(ring, FLUORORUBBER, 32)
                .inputItems(rotor, ECLIPSIUM)
                .inputItems(spring, EVERBURN_ALLOY, 4)
                .inputFluids(PEEK, 4 * L);
        }
        pump.inputItems(cableGtSingle, STARWEAVE, 2)
            .inputFluids(SolderingAlloy, 8 * L)
            .inputFluids(PFPE, 2000)
            .save(provider);

        var conveyor = component(CONVEYOR_MODULES, 64, 600)
            .inputItems(ELECTRIC_MOTOR_UHV, 2);
        if (workshop) {
            conveyor.inputItems(plateDouble, STARWEAVE, 2)
                .inputItems(plate, PEEK, 16)
                .inputItems(ingot, SolderingAlloy, 8) // All four fluid slots are occupied.
                .inputFluids(ECLIPSIUM, CONVEYOR_MELT)
                .inputFluids(ARAMID, 8 * L);
        } else {
            conveyor.inputItems(plate, ECLIPSIUM, 2)
                .inputItems(ring, ECLIPSIUM, 4)
                .inputItems(round, ECLIPSIUM, 16)
                .inputItems(screw, ECLIPSIUM, 4)
                .inputItems(spring, STARWEAVE, 4)
                .inputItems(gear, PEEK, 4)
                .inputItems(ARAMID_FIBER, 32)
                .inputFluids(SolderingAlloy, 8 * L);
        }
        conveyor.inputItems(cableGtSingle, STARWEAVE, 2)
            .inputFluids(PFPE, 2000)
            .inputFluids(FLUORORUBBER, 32 * L)
            .save(provider);
    }

    private void piston() {
        var piston = component(ELECTRIC_PISTONS, 96, 800)
            .inputItems(ELECTRIC_MOTOR_UHV);
        if (workshop) {
            piston.inputItems(plate, PEEK, 8)
                .inputItems(plateDouble, ECLIPSE_STEEL, 3)
                .inputItems(plateDouble, EVERBURN_ALLOY, 2)
                .inputFluids(ECLIPSIUM, PISTON_MELT + 2 * L) // Includes four rods.
                .inputFluids(FLUORORUBBER, 2 * L);
        } else {
            piston.inputItems(plate, ECLIPSIUM, 4)
                .inputItems(ring, ECLIPSIUM, 4)
                .inputItems(round, ECLIPSIUM, 16)
                .inputItems(gear, PEEK, 2)
                .inputItems(rod, ECLIPSIUM, 4)
                .inputItems(gear, ECLIPSE_STEEL)
                .inputItems(gearSmall, ECLIPSE_STEEL, 2)
                .inputItems(spring, EVERBURN_ALLOY, 4)
                .inputItems(ring, FLUORORUBBER, 8);
        }
        piston.inputItems(PIEZOELECTRIC_FILM, 16)
            .inputItems(FLEXIBLE_PRINTED_CIRCUIT_BOARD, 2)
            .inputItems(PRINTED_SMD_TRANSISTOR, 8)
            .inputItems(cableGtSingle, STARWEAVE, 2)
            .inputFluids(SolderingAlloy, 8 * L)
            .inputFluids(PFPE, 2000)
            .save(provider);
    }

    private void arm() {
        var arm = component(ROBOT_ARMS, 128, 1000)
            .inputItems(rodLong, ECLIPSIUM, 4)
            .inputItems(gear, ECLIPSIUM)
            .inputItems(gearSmall, ECLIPSIUM, 3)
            .inputItems(ELECTRIC_MOTOR_UHV, 2)
            .inputItems(ELECTRIC_PISTON_UHV)
            .inputItems(CustomTags.UHV_CIRCUITS)
            .inputItems(CustomTags.UV_CIRCUITS, 2)
            .inputItems(CustomTags.ZPM_CIRCUITS, 4)
            .inputItems(gear, PEEK, 4);
        if (workshop) {
            arm.inputFluids(ARAMID, 16 * L);
        } else {
            arm.inputItems(ARAMID_FIBER, 64);
        }
        arm.inputItems(SENSOR_UHV)
            .inputItems(FLEXIBLE_PRINTED_CIRCUIT_BOARD, 4)
            .inputItems(FERROELECTRIC_MEMORY, 4)
            .inputItems(cableGtSingle, STARWEAVE, 4)
            .inputFluids(SolderingAlloy, 16 * L)
            .inputFluids(PFPE, 2000)
            .inputFluids(FLUORORUBBER, 8 * L)
            .save(provider);
    }

    private void instrument(boolean sensor) {
        var instrument = component(sensor ? SENSORS : EMITTERS, 96, 600)
            .inputItems(frameGt, ECLIPSE_STEEL)
            .inputItems(ELECTRIC_MOTOR_UHV)
            .inputItems(sensor ? plate : rodLong, ASTERIUM, 4)
            .inputItems(GRAVI_STAR, 2)
            .inputItems(CustomTags.UHV_CIRCUITS, 2);
        if (workshop) {
            instrument.inputFluids(PHASE_SILICIDE, 24 * L);
        } else {
            instrument.inputItems(foil, PHASE_SILICIDE, 64)
                .inputItems(foil, PHASE_SILICIDE, 32);
        }
        instrument.inputItems(PIEZOELECTRIC_FILM, 16)
            .inputItems(FLEXIBLE_PRINTED_CIRCUIT_BOARD, 2)
            .inputItems(sensor ? PRINTED_SMD_RESISTOR : PRINTED_SMD_INDUCTOR, 16)
            .inputItems(sensor ? PRINTED_SMD_DIODE : PRINTED_SMD_TRANSISTOR, 16)
            .inputItems(cableGtSingle, STARWEAVE, 4)
            .inputFluids(SolderingAlloy, 16 * L)
            .inputFluids(sensor ? CONDUCTIVE_INK : DIELECTRIC_INK, 2 * L)
            .save(provider);
    }

    private void fieldGenerator() {
        var field = component(FIELD_GENERATORS, 144, 1200)
            .inputItems(frameGt, ECLIPSE_STEEL)
            .inputItems(plate, ECLIPSE_STEEL, 6)
            .inputItems(GRAVI_STAR, 2)
            .inputItems(EMITTER_UHV, 2)
            .inputItems(CustomTags.UHV_CIRCUITS, 2);
        if (workshop) {
            field.inputFluids(RutheniumTriniumAmericiumNeutronate, 16 * L);
        } else {
            field.inputItems(wireFine, RutheniumTriniumAmericiumNeutronate, 64)
                .inputItems(wireFine, RutheniumTriniumAmericiumNeutronate, 64);
        }
        field.inputItems(SENSOR_UHV)
            .inputItems(PIEZOELECTRIC_FILM, 32)
            .inputItems(PRINTED_SMD_CAPACITOR, 64)
            .inputItems(wireFine, ASTERIUM, 64)
            .inputItems(cableGtSingle, STARWEAVE, 4)
            .inputFluids(SolderingAlloy, 16 * L)
            .inputFluids(FERROELECTRIC_POLYMER, 16 * L)
            .inputFluids(CROWN_ETHER, 1000)
            .save(provider);
    }
}
