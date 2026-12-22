package org.leodreamer.sftcore.mixin.gregtech.xei;

import org.leodreamer.sftcore.integration.jei.multiblock.MultiblockCategory;

import com.gregtechceu.gtceu.integration.recipeviewer.jei.GTJEIPlugin;
import com.gregtechceu.gtceu.integration.recipeviewer.jei.MultiblockInfoJeiCategory;

import net.minecraft.MethodsReturnNonnullByDefault;

import mezz.jei.api.recipe.category.IRecipeCategory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(value = GTJEIPlugin.class, remap = false)
public abstract class GTJEIPluginMixin {

    // Keep GTM's recipe type, registration and controller lookups. The terminal still owns its editable UI.
    @ModifyArg(
        method = "registerCategories",
        at = @At(
            value = "INVOKE",
            target = "Lmezz/jei/api/registration/IRecipeCategoryRegistration;addRecipeCategories([Lmezz/jei/api/recipe/category/IRecipeCategory;)V"
        )
    )
    private IRecipeCategory<?>[] sftcore$useStructurePreview(IRecipeCategory<?>[] categories) {
        for (int i = 0; i < categories.length; i++) {
            if (categories[i] instanceof MultiblockInfoJeiCategory original) {
                categories[i] = new MultiblockCategory(original);
            }
        }
        return categories;
    }
}
