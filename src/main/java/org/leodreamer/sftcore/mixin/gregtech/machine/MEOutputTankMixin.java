package org.leodreamer.sftcore.mixin.gregtech.machine;

import org.leodreamer.sftcore.integration.ae2.logic.MERecipeOutput;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.integration.ae2.utils.KeyStorage;

import net.minecraft.MethodsReturnNonnullByDefault;

import com.llamalad7.mixinextras.injector.ModifyReceiver;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(
    targets = "com.gregtechceu.gtceu.integration.ae2.machine.MEOutputHatchPartMachine$InaccessibleInfiniteTank",
    remap = false
)
public abstract class MEOutputTankMixin implements MERecipeOutput.Handler {

    @Unique
    private MERecipeOutput sftcore$output;

    @ModifyReceiver(
        method = "<init>", at = @At(
            value = "INVOKE",
            target = "Lcom/gregtechceu/gtceu/integration/ae2/utils/KeyStorage;setOnContentsChanged(Ljava/lang/Runnable;)V"
        )
    )
    private KeyStorage sftcore$bindOutput(KeyStorage buffer, Runnable onContentsChanged) {
        sftcore$output = new MERecipeOutput(buffer, Integer.MAX_VALUE);
        return buffer;
    }

    @Override
    public MERecipeOutput sftcore$getRecipeOutput() {
        return sftcore$output;
    }

    @Inject(method = "handleRecipeInner", at = @At("HEAD"), cancellable = true)
    private void sftcore$handleFluids(
        IO io, @Nullable GTRecipe recipe, List<SizedFluidIngredient> left, boolean simulate,
        CallbackInfoReturnable<List<SizedFluidIngredient>> cir
    ) {
        if (io == IO.OUT) {
            cir.setReturnValue(sftcore$output.handleFluids(left, simulate));
        }
    }
}
