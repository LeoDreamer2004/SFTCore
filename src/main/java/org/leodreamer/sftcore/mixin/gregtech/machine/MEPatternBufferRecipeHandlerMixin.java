package org.leodreamer.sftcore.mixin.gregtech.machine;

import org.leodreamer.sftcore.common.machine.simple.me.PatternBufferCatalysts;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.capability.recipe.RecipeCapability;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.common.machine.trait.ProgrammableCircuitSlotTrait;
import com.gregtechceu.gtceu.integration.ae2.machine.MEPatternBufferPartMachine;

import net.minecraft.MethodsReturnNonnullByDefault;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.Map;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(
    targets = "com.gregtechceu.gtceu.integration.ae2.machine.MEPatternBufferPartMachine$BufferRecipeHandlerList",
    remap = false
)
public abstract class MEPatternBufferRecipeHandlerMixin {

    @Unique
    private ProgrammableCircuitSlotTrait sftcore$circuit;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void sftcore$bindCircuit(MEPatternBufferPartMachine this$0, CallbackInfo ci) {
        sftcore$circuit = this$0.getCircuitSlot();
    }

    @WrapOperation(
        method = "handleRecipe",
        at = @At(
            value = "INVOKE",
            target = "Lcom/gregtechceu/gtceu/integration/ae2/machine/MEPatternBufferPartMachine$BufferRecipeHandlerList;consumeWorker(Lcom/gregtechceu/gtceu/integration/ae2/machine/MEPatternBufferPartMachine$Worker;Lcom/gregtechceu/gtceu/api/capability/recipe/IO;Lcom/gregtechceu/gtceu/api/recipe/GTRecipe;Ljava/util/Map;Z)Ljava/util/Map;"
        )
    )
    private Map<RecipeCapability<?>, List<Object>> sftcore$matchWorker(
        @Coerce Object instance, @Coerce Object worker, IO io, GTRecipe recipe,
        Map<RecipeCapability<?>, List<Object>> contents, boolean simulate,
        Operation<Map<RecipeCapability<?>, List<Object>>> original,
        @Local(name = "slot") MEPatternBufferPartMachine.InternalSlot slot,
        @Local(argsOnly = true) boolean simulateRecipe
    ) {
        if (simulate) {
            var catalysts = ((PatternBufferCatalysts.Slot) slot).sftcore$getCatalysts();
            var selection = simulateRecipe ? contents : PatternBufferCatalysts.selectionInputs(recipe, contents);
            var remaining = catalysts.match(recipe, selection, sftcore$circuit);
            if (remaining == null) {
                return contents;
            }
            contents = remaining;
        }
        return original.call(instance, worker, io, recipe, contents, simulate);
    }
}
