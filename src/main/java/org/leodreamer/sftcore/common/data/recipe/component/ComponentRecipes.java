package org.leodreamer.sftcore.common.data.recipe.component;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.common.data.recipe.builder.SFTRecipeBuilder;

import com.gregtechceu.gtceu.api.item.ComponentItem;
import com.gregtechceu.gtceu.api.recipe.content.ContentModifier;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MaterialRegistryEntry;
import com.gregtechceu.gtceu.data.recipe.builder.GTRecipeBuilder;

import net.minecraft.data.recipes.RecipeOutput;

import com.tterrag.registrate.util.entry.ItemEntry;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTItems.FLUID_REGULATORS;
import static com.gregtechceu.gtceu.common.data.GTItems.SHAPE_EXTRUDER_WIRE;
import static com.gregtechceu.gtceu.common.data.GTMaterials.Graphene;
import static com.gregtechceu.gtceu.common.data.GTMaterials.Platinum;
import static com.gregtechceu.gtceu.common.data.GTMaterials.SamariumMagnetic;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.ASSEMBLER_RECIPES;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.SPOOLING_RECIPES;
import static com.gregtechceu.gtceu.data.recipe.GTCraftingComponents.CIRCUIT;
import static com.gregtechceu.gtceu.data.recipe.GTCraftingComponents.PUMP;
import static org.leodreamer.sftcore.common.data.SFTItems.*;
import static org.leodreamer.sftcore.common.data.SFTMaterials.*;
import static org.leodreamer.sftcore.common.data.recipe.SFTRecipeTypes.COMPONENT_WORKSHOP_RECIPES;
import static org.leodreamer.sftcore.common.data.recipe.SFTRecipeTypes.ROLL_TO_ROLL_RECIPES;

public final class ComponentRecipes {

    // Material per component before batch scaling, shared by LuV through UEV.
    static final int MOTOR_SHAFT_MELT = L + L / 4 + 2 * (L / 9); // Long rod, ring and two rounds.
    static final int PUMP_HOUSING_MELT = 2 * L + 8 * (L / 9); // Two plates and eight screws.
    static final int CONVEYOR_MELT = 3 * L + 20 * (L / 9); // Two plates, four rings, sixteen rounds and four screws.
    static final int PISTON_MELT = 5 * L + 16 * (L / 9); // Four plates, four rings and sixteen rounds.

    private static final ContentModifier BATCH_INPUTS = ContentModifier.multiplier(16);

    private ComponentRecipes() {}

    public static void init(RecipeOutput provider) {
        voltageCoil(provider, UHV, STARWEAVE, VOLTAGE_COIL_UHV);
        voltageCoil(provider, UEV, SCANDIUM_STARWEAVE, VOLTAGE_COIL_UEV);
        fluidRegulators(provider);
        polymerParts(provider);

        StandardComponentBatches.init(provider);
        AdvancedComponentBatches.init(provider);
        new PolymerComponentRecipes(provider, false).register();
        new PolymerComponentRecipes(provider, true).register();
        new PrecisionComponentRecipes(provider, false).register();
        new PrecisionComponentRecipes(provider, true).register();
    }

    // Recipes list the cost of one component. Scale only the material inputs, not the EU/t or recycling values.
    static GTRecipeBuilder batch(ItemEntry<ComponentItem> output, int voltage, int duration) {
        return COMPONENT_WORKSHOP_RECIPES.recipeBuilder(SFTCore.id(output.getId().getPath()))
            .outputItems(output, 24)
            .onSave(
                (recipe, provider) -> recipe.input.forEach(
                    (cap, entries) -> entries
                        .replaceAll(entry -> SFTRecipeBuilder.scaleIngredient(cap, entry, BATCH_INPUTS))
                )
            )
            .removePreviousMaterialInfo()
            .duration(duration)
            .EUt(VA[voltage]);
    }

    private static void voltageCoil(
        RecipeOutput provider, int tier, MaterialRegistryEntry conductor, ItemEntry<ComponentItem> coil
    ) {
        SPOOLING_RECIPES.recipeBuilder(coil.getId())
            .inputItems(rod, SamariumMagnetic)
            .inputItems(wireFine, conductor, 16)
            .inputItems(wireFine, POLYIMIDE, 8)
            .outputItems(coil)
            .duration(200).EUt(VA[tier])
            .save(provider);
    }

    private static void fluidRegulators(RecipeOutput provider) {
        for (int tier : tiersBetween(UHV, UEV)) {
            var regulator = FLUID_REGULATORS[tier];
            ASSEMBLER_RECIPES.recipeBuilder(SFTCore.id(regulator.getId().getPath()))
                .inputItems(PUMP.get(tier))
                .inputItems(CIRCUIT.get(tier), 2)
                .circuitMeta(1)
                .outputItems(regulator)
                .duration(50).EUt(VA[tier])
                .save(provider);
        }
    }

    private static void polymerParts(RecipeOutput provider) {
        SPOOLING_RECIPES.recipeBuilder(SFTCore.id("aramid_fiber"))
            .notConsumable(SHAPE_EXTRUDER_WIRE)
            .inputFluids(ARAMID, L * 4)
            .outputItems(ARAMID_FIBER, 16)
            .duration(200).EUt(VA[UV])
            .save(provider);

        ROLL_TO_ROLL_RECIPES.recipeBuilder(SFTCore.id("aramid_reinforced_peek_plate"))
            .inputItems(ARAMID_FIBER, 4)
            .inputItems(foil, Graphene)
            .inputItems(foil, POLYIMIDE, 2)
            .inputFluids(PEEK, L)
            .inputFluids(DIELECTRIC_INK, 125)
            .outputItems(plate, ARAMID_REINFORCED_PEEK)
            .duration(240).EUt(VA[UHV])
            .save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(SFTCore.id("piezoelectric_film"))
            .inputItems(foil, POLYIMIDE, 16)
            .inputItems(foil, Platinum, 8)
            .inputItems(wireFine, SILVER_ZIRCONIUM_COPPER, 16)
            .inputFluids(FERROELECTRIC_POLYMER, L * 4)
            .outputItems(PIEZOELECTRIC_FILM, 16)
            .duration(320).EUt(VA[UV])
            .save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(SFTCore.id("piezoelectric_film_alscn"))
            .inputItems(foil, POLYIMIDE, 16)
            .inputItems(plate, ALUMINIUM_SCANDIUM_NITRIDE, 4)
            .inputItems(wireFine, SILVER_ZIRCONIUM_COPPER, 16)
            .inputFluids(FERROELECTRIC_POLYMER, L * 4)
            .outputItems(PIEZOELECTRIC_FILM, 32)
            .duration(240).EUt(VA[UHV])
            .save(provider);
    }
}
