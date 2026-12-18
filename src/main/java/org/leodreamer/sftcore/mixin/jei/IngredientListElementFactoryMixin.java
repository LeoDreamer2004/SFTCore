package org.leodreamer.sftcore.mixin.jei;

import org.leodreamer.sftcore.integration.IntegrateMods;

import net.minecraft.world.item.ItemStack;

import appeng.core.AEConfig;
import appeng.core.definitions.AEItems;
import com.google.common.collect.Collections2;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.runtime.IIngredientManager;
import mezz.jei.gui.ingredients.IngredientListElementFactory;
import net.neoforged.fml.ModList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Collection;

@Mixin(value = IngredientListElementFactory.class, remap = false)
public abstract class IngredientListElementFactoryMixin {

    // We hide facades after indexing. Skip only their search entries, leaving recipes intact.
    @WrapOperation(
        method = "addToBaseList",
        at = @At(
            value = "INVOKE",
            target = "Lmezz/jei/api/runtime/IIngredientManager;getAllTypedIngredients(Lmezz/jei/api/ingredients/IIngredientType;)Ljava/util/Collection;"
        )
    )
    private static <V> Collection<ITypedIngredient<V>> sftcore$skipHiddenFacades(
        IIngredientManager ingredientManager, IIngredientType<V> ingredientType,
        Operation<Collection<ITypedIngredient<V>>> original
    ) {
        var ingredients = original.call(ingredientManager, ingredientType);
        if (
            ingredientType != VanillaTypes.ITEM_STACK || !ModList.get().isLoaded(IntegrateMods.AE2_JEI) ||
                AEConfig.instance().isEnableFacadesInRecipeViewer()
        ) {
            return ingredients;
        }
        return Collections2.filter(
            ingredients, entry -> !(entry.getIngredient() instanceof ItemStack stack && AEItems.FACADE.is(stack))
        );
    }
}
