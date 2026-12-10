package org.leodreamer.sftcore.mixin.create;

import com.simibubi.create.compat.jei.category.ItemDrainCategory;
import com.simibubi.create.compat.jei.category.SpoutCategory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = { SpoutCategory.class, ItemDrainCategory.class }, remap = false)
public abstract class FluidContainerJEIRecipesMixin {

    // Keep datapack processing recipes, without enumerating every item/fluid container combination.
    @Inject(method = "consumeRecipes", at = @At("HEAD"), cancellable = true)
    private static void sftcore$skipSyntheticContainerRecipes(CallbackInfo ci) {
        ci.cancel();
    }
}
