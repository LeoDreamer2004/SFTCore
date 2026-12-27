package org.leodreamer.sftcore.mixin.jei;

import org.leodreamer.sftcore.integration.jei.MEInputTransfer;

import net.minecraft.MethodsReturnNonnullByDefault;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import mezz.jei.api.recipe.transfer.IRecipeTransferError;
import mezz.jei.gui.recipes.RecipeTransferButtonController;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(value = RecipeTransferButtonController.class, remap = false)
public abstract class RecipeTransferButtonControllerMixin {

    @Shadow
    private @Nullable IRecipeTransferError recipeTransferError;

    // JEI's generic craft once/all shortcuts contradict the buffer's stock targets.
    @ModifyExpressionValue(
        method = "getTooltips(Lmezz/jei/api/gui/builder/ITooltipBuilder;)V",
        at = @At(value = "FIELD", target = "Lmezz/jei/gui/recipes/RecipeTransferButtonController;showButtonShortcuts:Z")
    )
    private boolean sftcore$showCraftingShortcuts(boolean show) {
        return show && !(recipeTransferError instanceof MEInputTransfer.Hint);
    }
}
