package org.leodreamer.sftcore.common.data.recipe.component;

import com.gregtechceu.gtceu.api.item.ComponentItem;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MaterialRegistryEntry;
import com.gregtechceu.gtceu.api.registry.registrate.entry.TagPrefixEntry;
import com.gregtechceu.gtceu.data.recipe.CustomTags;
import com.gregtechceu.gtceu.data.recipe.builder.GTRecipeBuilder;

import net.minecraft.data.recipes.RecipeOutput;

import com.tterrag.registrate.util.entry.ItemEntry;

import java.util.List;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTItems.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static org.leodreamer.sftcore.common.data.recipe.component.ComponentRecipes.*;

record AdvancedComponentBatches(
    RecipeOutput provider, int tier, MaterialRegistryEntry body, MaterialRegistryEntry cable, int fluidScale
) {

    static void init(RecipeOutput provider) {
        var luv = new AdvancedComponentBatches(provider, LuV, HSSS, NiobiumTitanium, 1);
        luv.drives(Ruridit, pipeSmallFluid, NiobiumTitanium, HSSS);
        luv.instruments(HSSS, Ruridit, Palladium, IndiumTinBariumTitaniumCuprate);

        var zpm = new AdvancedComponentBatches(provider, ZPM, Osmiridium, VanadiumGallium, 2);
        zpm.drives(Europium, pipeNormalFluid, Polybenzimidazole, Osmiridium);
        zpm.instruments(NaquadahAlloy, Osmiridium, Trinium, UraniumRhodiumDinaquadide);

        var uv = new AdvancedComponentBatches(provider, UV, Tritanium, YttriumBariumCuprate, 4);
        uv.drives(Americium, pipeLargeFluid, Naquadah, NaquadahAlloy);
        uv.instruments(Tritanium, Tritanium, Naquadria, EnrichedNaquadahTriniumEuropiumDuranide);
    }

    private GTRecipeBuilder drive(ItemEntry<ComponentItem> output, int solderIngots) {
        var builder = batch(output, tier + 2, 600)
            .inputFluids(SolderingAlloy, solderIngots * L)
            .inputFluids(Lubricant, 250 * fluidScale);
        if (tier == UV) {
            // Leave two fluid slots for the drive's own materials.
            builder.inputItems(plateDouble, Naquadria, 2);
        }
        return builder;
    }

    private void drives(
        MaterialRegistryEntry winding, TagPrefixEntry pipeSize, MaterialRegistryEntry pipe,
        MaterialRegistryEntry gearing
    ) {
        var motor = ELECTRIC_MOTORS[tier];
        var piston = ELECTRIC_PISTONS[tier];
        int grade = tier - LuV + 1;
        int shaftCount = tier == LuV ? 2 : 4;

        drive(motor, fluidScale)
            .inputItems(rodLong, SamariumMagnetic)
            .inputItems(cableGtSingle, cable, 2)
            .inputFluids(body, shaftCount * MOTOR_SHAFT_MELT)
            .inputFluids(winding, (grade + 1) * 4 * L) // 64, 96 or 128 fine wires per motor, eight per ingot.
            .save(provider);

        drive(ELECTRIC_PUMPS[tier], fluidScale)
            .inputItems(motor)
            .inputItems(pipeSize, pipe)
            .inputItems(rotor, gearing)
            .inputItems(cableGtSingle, cable, 2)
            .inputFluids(body, PUMP_HOUSING_MELT)
            .inputFluids(SiliconeRubber, fluidScale * L)
            .save(provider);

        drive(CONVEYOR_MODULES[tier], fluidScale)
            .inputItems(motor, 2)
            .inputItems(cableGtSingle, cable, 2)
            .inputFluids(body, CONVEYOR_MELT)
            .inputFluids(StyreneButadieneRubber, grade * 8 * L)
            .save(provider);

        // Keep the piston rods discrete so a large arm order cannot also match the piston recipe.
        drive(piston, fluidScale)
            .inputItems(motor)
            .inputItems(rod, body, 4)
            .inputItems(gear, gearing)
            .inputItems(gearSmall, gearing, 2)
            .inputItems(cableGtSingle, cable, 2)
            .inputFluids(body, PISTON_MELT)
            .save(provider);

        drive(ROBOT_ARMS[tier], grade * 4)
            .inputItems(gear, body)
            .inputItems(gearSmall, body, 3)
            .inputItems(motor, 2)
            .inputItems(piston)
            .inputItems(CustomTags.CIRCUITS_ARRAY[tier])
            .inputItems(CustomTags.CIRCUITS_ARRAY[tier - 1], 2)
            .inputItems(CustomTags.CIRCUITS_ARRAY[tier - 2], 4)
            .inputItems(cableGtSingle, cable, 4)
            .inputFluids(body, 4 * L)
            .save(provider);
    }

    private void instruments(
        MaterialRegistryEntry frame, MaterialRegistryEntry probe, MaterialRegistryEntry coating,
        MaterialRegistryEntry superconductor
    ) {
        var star = tier == UV ? GRAVI_STAR : QUANTUM_STAR;
        var sensor = SENSORS[tier];
        var emitter = EMITTERS[tier];
        var circuit = CustomTags.CIRCUITS_ARRAY[tier];

        // Each instrument uses 96 foils. At UV the coating and the additional melt are both Naquadria.
        for (var output : List.of(sensor, emitter)) {
            batch(output, tier + 2, 600)
                .inputItems(frameGt, frame)
                .inputItems(ELECTRIC_MOTORS[tier])
                .inputItems(output == sensor ? plate : rodLong, probe, 4)
                .inputItems(star, tier == ZPM ? 2 : 1)
                .inputItems(circuit, 2)
                .inputItems(cableGtSingle, cable, 4)
                .inputFluids(SolderingAlloy, 2 * fluidScale * L)
                .inputFluids(coating, (tier == UV ? 28 : 24) * L)
                .save(provider);
        }

        var field = batch(FIELD_GENERATORS[tier], tier + 2, 600)
            .inputItems(frameGt, frame)
            .inputItems(plate, frame, 6)
            .inputItems(star)
            .inputItems(emitter, 2)
            .inputItems(circuit, 2)
            .inputItems(cableGtSingle, cable, 4)
            .inputFluids(SolderingAlloy, (tier - LuV + 1) * 4 * L)
            .inputFluids(superconductor, 16 * L);
        if (tier == UV) {
            field.inputFluids(Naquadria, 4 * L);
        }
        field.save(provider);
    }
}
