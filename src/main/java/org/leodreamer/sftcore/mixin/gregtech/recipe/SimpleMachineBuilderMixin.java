package org.leodreamer.sftcore.mixin.gregtech.recipe;

import org.leodreamer.sftcore.common.machine.trait.SFTRecipeLogic;

import com.gregtechceu.gtceu.common.data.machines.GTMachineUtils;

import net.minecraft.MethodsReturnNonnullByDefault;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(value = GTMachineUtils.SimpleMachineBuilder.class, remap = false)
public abstract class SimpleMachineBuilderMixin {

    @Inject(method = "<init>", at = @At("RETURN"))
    private void sftcore$setDefaultRecipeLogic(CallbackInfo ci) {
        // Explicit builder calls, including the lathe's lubrication logic, still take precedence.
        ((GTMachineUtils.SimpleMachineBuilder) (Object) this).recipeLogic(SFTRecipeLogic::new);
    }
}
