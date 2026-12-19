package org.leodreamer.sftcore.mixin.gregtech.recipe;

import org.leodreamer.sftcore.common.config.SFTStartupConfig;

import com.gregtechceu.gtceu.data.recipe.VanillaRecipeHelper;

import net.minecraft.MethodsReturnNonnullByDefault;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(value = VanillaRecipeHelper.class, remap = false)
public abstract class VanillaRecipeHelperMixin {

    // Only the first boolean controls material inference. Leave strictness and charge transfer untouched.
    @ModifyVariable(
        method = {
            "addShapedRecipe(Lnet/minecraft/data/recipes/RecipeOutput;ZZLnet/minecraft/resources/ResourceLocation;Lnet/minecraft/world/item/ItemStack;[Ljava/lang/Object;)V",
            "addShapedEnergyTransferRecipe(Lnet/minecraft/data/recipes/RecipeOutput;ZZZLnet/minecraft/resources/ResourceLocation;Lnet/minecraft/world/item/crafting/Ingredient;Lnet/minecraft/world/item/ItemStack;[Ljava/lang/Object;)V",
            "addShapedFluidContainerRecipe(Lnet/minecraft/data/recipes/RecipeOutput;ZZLnet/minecraft/resources/ResourceLocation;Lnet/minecraft/world/item/ItemStack;[Ljava/lang/Object;)V"
        },
        at = @At("HEAD"),
        argsOnly = true,
        ordinal = 0,
        require = 3
    )
    private static boolean sftcore$inferCraftingMaterials(boolean setMaterialInfoData) {
        return setMaterialInfoData && !SFTStartupConfig.DISABLE_INFERRED_RECYCLING.getAsBoolean();
    }
}
