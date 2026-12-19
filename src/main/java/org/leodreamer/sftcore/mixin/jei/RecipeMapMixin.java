package org.leodreamer.sftcore.mixin.jei;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import mezz.jei.api.ingredients.IIngredientSupplier;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.ingredients.subtypes.UidContext;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.runtime.IIngredientManager;
import mezz.jei.library.recipes.collect.RecipeIngredientTable;
import mezz.jei.library.recipes.collect.RecipeMap;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Set;

@Mixin(value = RecipeMap.class, remap = false)
public abstract class RecipeMapMixin {

    @Shadow
    @Final
    private RecipeIngredientTable recipeTable;
    @Shadow
    @Final
    private IIngredientManager ingredientManager;
    @Shadow
    @Final
    private RecipeIngredientRole role;

    @Unique
    private IngredientUidIndexInvoker<Set<RecipeType<?>>> sftcore$categories;

    // JEI's index class is package-private. Capture the recipe index, excluding the separate catalyst index.
    @ModifyExpressionValue(
        method = "<init>",
        at = @At(value = "NEW", target = "mezz/jei/library/recipes/collect/IngredientUidIndex"),
        slice = @Slice(
            to = @At(
                value = "FIELD",
                opcode = Opcodes.PUTFIELD,
                target = "Lmezz/jei/library/recipes/collect/RecipeMap;ingredientUidToCategoryMap:Lmezz/jei/library/recipes/collect/IngredientUidIndex;"
            )
        ),
        allow = 1
    )
    @Coerce
    @SuppressWarnings("unchecked")
    private Object sftcore$captureCategories(@Coerce Object index) {
        sftcore$categories = (IngredientUidIndexInvoker<Set<RecipeType<?>>>) index;
        return index;
    }

    @Inject(method = "addRecipe", at = @At("HEAD"), cancellable = true)
    private <T> void sftcore$skipRedundantDeduplication(
        RecipeType<T> recipeType, T recipe, IIngredientSupplier ingredientSupplier, CallbackInfo ci
    ) {
        var ingredients = ingredientSupplier.getIngredients(role);
        if (ingredients.size() > 1) {
            return;
        }
        if (!ingredients.isEmpty()) {
            sftcore$indexSingle(recipeType, recipe, ingredients.getFirst());
        }
        ci.cancel();
    }

    @Unique
    private <T, I> void sftcore$indexSingle(RecipeType<T> recipeType, T recipe, ITypedIngredient<I> ingredient) {
        var ingredientType = ingredient.getType();
        var uid = ingredientManager.getIngredientHelper(ingredientType).getUid(ingredient, UidContext.Recipe);
        sftcore$categories.sftcore$computeExactIfAbsent(ingredientType, uid, () -> new ObjectOpenHashSet<>(2))
            .add(recipeType);
        recipeTable.addExact(recipe, recipeType, ingredientType, uid);
    }
}
