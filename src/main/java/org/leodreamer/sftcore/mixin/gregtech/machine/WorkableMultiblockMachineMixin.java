package org.leodreamer.sftcore.mixin.gregtech.machine;

import org.leodreamer.sftcore.common.machine.trait.SFTRecipeLogic;
import org.leodreamer.sftcore.integration.gregtech.MultiblockRecipeParts;

import com.gregtechceu.gtceu.api.machine.feature.IRecipeLogicMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.part.MultiblockPartMachine;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeHandlerList;
import com.gregtechceu.gtceu.utils.ISubscription;

import net.minecraft.MethodsReturnNonnullByDefault;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(value = WorkableMultiblockMachine.class, remap = false)
public abstract class WorkableMultiblockMachineMixin implements MultiblockRecipeParts.Source {

    @Unique
    private static final String SFTCORE_GET_PARTS = "Lcom/gregtechceu/gtceu/api/machine/multiblock/WorkableMultiblockMachine;getParts()Ljava/util/List;";

    @Unique
    @Nullable
    private MultiblockRecipeParts sftcore$recipeParts;

    @Override
    public @Nullable MultiblockRecipeParts sftcore$getRecipeParts() {
        return sftcore$recipeParts;
    }

    @WrapOperation(
        method = "formStructure", at = @At(
            value = "INVOKE",
            target = "Lcom/gregtechceu/gtceu/api/machine/trait/recipe/RecipeHandlerList;subscribe(Ljava/lang/Runnable;)Lcom/gregtechceu/gtceu/utils/ISubscription;"
        )
    )
    private ISubscription sftcore$bindEnergyListener(
        RecipeHandlerList handlers, Runnable listener, Operation<ISubscription> original
    ) {
        var machine = (IRecipeLogicMachine) this;
        return original.call(handlers, SFTRecipeLogic.energyHandlerListener(machine, handlers, listener));
    }

    @Inject(method = "formStructure", at = @At("RETURN"))
    private void sftcore$collectRecipeParts(String substructureName, CallbackInfo ci) {
        var machine = (WorkableMultiblockMachine) (Object) this;
        sftcore$recipeParts = machine.isFormed() ? MultiblockRecipeParts.collect(machine) : null;
    }

    @Inject(method = { "invalidateStructure", "onPartUnload", "onUnload" }, at = @At("HEAD"))
    private void sftcore$releaseRecipeParts(CallbackInfo ci) {
        sftcore$recipeParts = null;
    }

    @ModifyExpressionValue(method = "beforeWorking", at = @At(value = "INVOKE", target = SFTCORE_GET_PARTS))
    private List<MultiblockPartMachine> sftcore$beforeWorkingParts(List<MultiblockPartMachine> parts) {
        return sftcore$recipeParts == null ? parts : sftcore$recipeParts.beforeWorking();
    }

    @ModifyExpressionValue(method = "onWorking", at = @At(value = "INVOKE", target = SFTCORE_GET_PARTS))
    private List<MultiblockPartMachine> sftcore$workingParts(List<MultiblockPartMachine> parts) {
        return sftcore$recipeParts == null ? parts : sftcore$recipeParts.onWorking();
    }

    @ModifyExpressionValue(method = "afterWorking", at = @At(value = "INVOKE", target = SFTCORE_GET_PARTS))
    private List<MultiblockPartMachine> sftcore$afterWorkingParts(List<MultiblockPartMachine> parts) {
        return sftcore$recipeParts == null ? parts : sftcore$recipeParts.afterWorking();
    }

    @ModifyExpressionValue(method = "doModifyRecipe", at = @At(value = "INVOKE", target = SFTCORE_GET_PARTS))
    private List<MultiblockPartMachine> sftcore$modifierParts(List<MultiblockPartMachine> parts) {
        return sftcore$recipeParts == null ? parts : sftcore$recipeParts.modifiers();
    }
}
