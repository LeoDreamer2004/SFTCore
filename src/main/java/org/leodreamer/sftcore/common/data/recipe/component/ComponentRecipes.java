package org.leodreamer.sftcore.common.data.recipe.component;

import org.leodreamer.sftcore.SFTCore;

import com.gregtechceu.gtceu.api.item.ComponentItem;
import com.gregtechceu.gtceu.api.recipe.content.ContentModifier;
import com.gregtechceu.gtceu.data.recipe.builder.GTRecipeBuilder;

import net.minecraft.data.recipes.RecipeOutput;

import com.tterrag.registrate.util.entry.ItemEntry;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTItems.FLUID_REGULATOR_UHV;
import static com.gregtechceu.gtceu.common.data.GTItems.SHAPE_EXTRUDER_WIRE;
import static com.gregtechceu.gtceu.common.data.GTMaterials.Platinum;
import static com.gregtechceu.gtceu.common.data.GTMaterials.SamariumMagnetic;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.ASSEMBLER_RECIPES;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.SPOOLING_RECIPES;
import static com.gregtechceu.gtceu.data.recipe.GTCraftingComponents.CIRCUIT;
import static com.gregtechceu.gtceu.data.recipe.GTCraftingComponents.PUMP;
import static org.leodreamer.sftcore.common.data.SFTItems.*;
import static org.leodreamer.sftcore.common.data.SFTMaterials.*;
import static org.leodreamer.sftcore.common.data.recipe.SFTRecipeTypes.COMPONENT_WORKSHOP_RECIPES;

public final class ComponentRecipes {

    // Material per component before batch scaling, shared by LuV through UHV.
    static final int MOTOR_SHAFT_MELT = L + L / 4 + 2 * (L / 9); // Long rod, ring and two rounds.
    static final int PUMP_HOUSING_MELT = 2 * L + 8 * (L / 9); // Two plates and eight screws.
    static final int CONVEYOR_MELT = 3 * L + 20 * (L / 9); // Two plates, four rings, sixteen rounds and four screws.
    static final int PISTON_MELT = 5 * L + 16 * (L / 9); // Four plates, four rings and sixteen rounds.

    private static final ContentModifier BATCH_INPUTS = ContentModifier.multiplier(16);

    private ComponentRecipes() {}

    public static void init(RecipeOutput provider) {
        voltageCoils(provider);
        fluidRegulators(provider);
        polymerParts(provider);

        StandardComponentBatches.init(provider);
        AdvancedComponentBatches.init(provider);
        new PolymerComponentRecipes(provider, false).register();
        new PolymerComponentRecipes(provider, true).register();
    }

    // Recipes list the cost of one component. Scale only the material inputs, not the EU/t or recycling values.
    static GTRecipeBuilder batch(ItemEntry<ComponentItem> output, int voltage, int duration) {
        return COMPONENT_WORKSHOP_RECIPES.recipeBuilder(SFTCore.id(output.getId().getPath()))
            .outputItems(output, 24)
            .onSave((recipe, provider) -> recipe.input.putAll(BATCH_INPUTS.applyContents(recipe.input)))
            .removePreviousMaterialInfo()
            .duration(duration)
            .EUt(VA[voltage]);
    }

    private static void voltageCoils(RecipeOutput provider) {
        SPOOLING_RECIPES.recipeBuilder(VOLTAGE_COIL_UHV.getId())
            .inputItems(rod, SamariumMagnetic)
            .inputItems(wireFine, STARWEAVE, 16)
            .inputItems(wireFine, POLYIMIDE, 8)
            .outputItems(VOLTAGE_COIL_UHV)
            .duration(200).EUt(VA[UHV])
            .save(provider);
    }

    private static void fluidRegulators(RecipeOutput provider) {
        ASSEMBLER_RECIPES.recipeBuilder(SFTCore.id(FLUID_REGULATOR_UHV.getId().getPath()))
            .inputItems(PUMP.get(UHV))
            .inputItems(CIRCUIT.get(UHV), 2)
            .circuitMeta(1)
            .outputItems(FLUID_REGULATOR_UHV)
            .duration(50)
            .EUt(VA[UHV])
            .save(provider);
    }

    private static void polymerParts(RecipeOutput provider) {
        SPOOLING_RECIPES.recipeBuilder(SFTCore.id("aramid_fiber"))
            .notConsumable(SHAPE_EXTRUDER_WIRE)
            .inputFluids(ARAMID, L * 4)
            .outputItems(ARAMID_FIBER, 16)
            .duration(200).EUt(VA[UV])
            .save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(SFTCore.id("piezoelectric_film"))
            .inputItems(foil, POLYIMIDE, 16)
            .inputItems(foil, Platinum, 8)
            .inputItems(wireFine, SILVER_ZIRCONIUM_COPPER, 16)
            .inputFluids(FERROELECTRIC_POLYMER, L * 4)
            .outputItems(PIEZOELECTRIC_FILM, 16)
            .duration(320).EUt(VA[UV])
            .save(provider);
    }
}
