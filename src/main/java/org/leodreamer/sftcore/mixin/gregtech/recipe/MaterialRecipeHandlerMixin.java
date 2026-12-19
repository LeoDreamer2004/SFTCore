package org.leodreamer.sftcore.mixin.gregtech.recipe;

import com.gregtechceu.gtceu.data.recipe.generated.MaterialRecipeHandler;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.world.item.ItemStack;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(value = MaterialRecipeHandler.class, remap = false)
public abstract class MaterialRecipeHandlerMixin {

    // Minecraft trims both padded patterns to 1x1. Keep one recipe per output for Polymorph.
    @WrapWithCondition(
        method = { "processSmallDust", "processTinyDust" },
        at = @At(
            value = "INVOKE",
            target = "Lcom/gregtechceu/gtceu/data/recipe/VanillaRecipeHelper;addStrictSizeShapedRecipe(Lnet/minecraft/data/recipes/RecipeOutput;Ljava/lang/String;Lnet/minecraft/world/item/ItemStack;[Ljava/lang/Object;)V"
        )
    )
    private static boolean sftcore$keepDustDisassembly(
        RecipeOutput provider, String regName, ItemStack result, Object[] recipe
    ) {
        return !regName.startsWith("small_dust_disassembling_3x3_") &&
            !regName.startsWith("tiny_dust_disassembling_3x3_");
    }
}
