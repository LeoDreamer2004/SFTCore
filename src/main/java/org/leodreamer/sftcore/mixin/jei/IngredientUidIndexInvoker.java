package org.leodreamer.sftcore.mixin.jei;

import mezz.jei.api.ingredients.IIngredientType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.util.function.Supplier;

@Mixin(targets = "mezz.jei.library.recipes.collect.IngredientUidIndex", remap = false)
public interface IngredientUidIndexInvoker<V> {

    @Invoker("computeExactIfAbsent")
    V sftcore$computeExactIfAbsent(IIngredientType<?> ingredientType, Object uid, Supplier<V> valueSupplier);
}
