package org.leodreamer.sftcore.mixin.jei;

import org.leodreamer.sftcore.integration.jei.multiblock.MultiblockCategory;

import net.minecraft.MethodsReturnNonnullByDefault;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import mezz.jei.api.gui.IRecipeLayoutDrawable;
import mezz.jei.gui.input.ClickableIngredientInternal;
import mezz.jei.gui.input.IClickableIngredientInternal;
import mezz.jei.gui.overlay.elements.IngredientElement;
import mezz.jei.gui.recipes.RecipeSlotClickTargetFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(value = RecipeSlotClickTargetFactory.class, remap = false)
public abstract class RecipeSlotClickTargetFactoryMixin {

    @ModifyReturnValue(
        method = "create(Lmezz/jei/api/gui/IRecipeLayoutDrawable;DD)Ljava/util/Optional;",
        at = @At("RETURN")
    )
    private Optional<IClickableIngredientInternal<?>> sftcore$previewIngredient(
        Optional<IClickableIngredientInternal<?>> original, IRecipeLayoutDrawable<?> recipeLayout,
        double mouseX, double mouseY
    ) {
        if (original.isPresent() || !(recipeLayout.getRecipeCategory() instanceof MultiblockCategory)) {
            return original;
        }
        var ingredient = MultiblockCategory.ingredientUnderMouse(recipeLayout, mouseX, mouseY);
        if (ingredient == null) {
            return original;
        }
        // Let JEI handle ingredient shortcuts, while ordinary mouse buttons still select and rotate the preview.
        return Optional.of(
            new ClickableIngredientInternal<>(
                new IngredientElement<>(ingredient),
                (x, y) -> MultiblockCategory.ingredientUnderMouse(recipeLayout, x, y) == ingredient, false, false
            )
        );
    }
}
