package org.leodreamer.sftcore.mixin.gregtech.recipe;

import org.leodreamer.sftcore.SFTConfig;

import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.ingredient.EnergyStack;
import com.gregtechceu.gtceu.data.recipe.builder.GTRecipeBuilder;

import net.minecraft.MethodsReturnNonnullByDefault;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(value = GTRecipeBuilder.class, remap = false)
public abstract class GTRecipeBuilderMixin {

    @Shadow
    public int duration;

    @Shadow
    public abstract EnergyStack EUt();

    @Inject(method = "build", at = @At("HEAD"), remap = false)
    private void modifyDuration(CallbackInfoReturnable<GTRecipe> cir) {
        if (EUt().isEmpty()) {
            return;
        }
        // EUt is not empty means this recipe consumes EU
        this.duration = (int) (this.duration * SFTConfig.durationMultiplier);
        this.duration = Math.max(this.duration, 1);
    }
}
