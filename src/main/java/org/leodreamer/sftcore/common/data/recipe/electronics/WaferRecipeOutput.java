package org.leodreamer.sftcore.common.data.recipe.electronics;

import org.leodreamer.sftcore.SFTCore;

import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.content.Content;
import com.gregtechceu.gtceu.api.recipe.content.ContentModifier;
import com.gregtechceu.gtceu.data.recipe.builder.GTRecipeBuilder;

import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;

import net.neoforged.neoforge.common.conditions.ICondition;
import org.jetbrains.annotations.Nullable;

import java.util.List;

import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.*;
import static org.leodreamer.sftcore.common.data.SFTMaterials.PHOTORESIST;
import static org.leodreamer.sftcore.common.data.recipe.SFTRecipeTypes.WAFER_FABRICATION_RECIPES;

/** Only wraps wafer registration, after GTM has expanded the three cutter coolants. */
public record WaferRecipeOutput(RecipeOutput delegate) implements RecipeOutput {

    static final int RESIST_PER_BATCH = 10;
    static final ContentModifier CHIP_YIELD = ContentModifier.multiplier(1.5);

    @Override
    public Advancement.Builder advancement() {
        return delegate.advancement();
    }

    @Override
    public void accept(
        ResourceLocation id, Recipe<?> recipe, @Nullable AdvancementHolder advancement, ICondition... conditions
    ) {
        delegate.accept(id, recipe, advancement, conditions);
        if (!(recipe instanceof GTRecipe source)) {
            return;
        }
        // Leave crystal growth in the blast furnace and skip the large reactor's duplicate.
        var type = source.recipeType;
        if (type != CUTTER_RECIPES.get() && type != LASER_ENGRAVER_RECIPES.get() && type != CHEMICAL_RECIPES.get()) {
            return;
        }

        var items = ItemRecipeCapability.CAP;
        boolean etching = type == LASER_ENGRAVER_RECIPES.get() && isWaferStack(source.getOutputContents(items));
        var copy = new GTRecipeBuilder(source, WAFER_FABRICATION_RECIPES.get())
            .id(SFTCore.id(id.getPath()))
            .category(WAFER_FABRICATION_RECIPES.getCategory())
            .inputFluids(PHOTORESIST, RESIST_PER_BATCH)
            .duration(etching ? Math.ceilDiv(source.duration, 2) : source.duration + Math.ceilDiv(source.duration, 4));

        // Apply the bonus once, at dicing. Slicing a boule must not multiply the intermediate wafers.
        if (type == CUTTER_RECIPES.get() && isWaferStack(source.getInputContents(items))) {
            copy.output.get(items).replaceAll(entry -> entry.copy(items, CHIP_YIELD));
        }
        var result = copy.build();
        delegate.accept(result.id, result, null, conditions);
    }

    private static boolean isWaferStack(List<Content> contents) {
        if (contents.size() != 1) {
            return false;
        }
        var stacks = ItemRecipeCapability.CAP.of(contents.getFirst().content()).getItems();
        return stacks.length == 1 && BuiltInRegistries.ITEM.getKey(stacks[0].getItem()).getPath().endsWith("_wafer");
    }
}
