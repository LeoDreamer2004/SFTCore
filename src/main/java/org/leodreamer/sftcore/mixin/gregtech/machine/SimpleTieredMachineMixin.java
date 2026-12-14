package org.leodreamer.sftcore.mixin.gregtech.machine;

import org.leodreamer.sftcore.common.machine.trait.ProgrammableCircuitHandler;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.machine.SimpleTieredMachine;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;
import com.gregtechceu.gtceu.common.machine.trait.ProgrammableCircuitSlotTrait;

import net.minecraft.MethodsReturnNonnullByDefault;

import it.unimi.dsi.fastutil.ints.Int2IntFunction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(SimpleTieredMachine.class)
public abstract class SimpleTieredMachineMixin {

    @Inject(
        method = "<init>(Lcom/gregtechceu/gtceu/api/blockentity/BlockEntityCreationInfo;ILcom/gregtechceu/gtceu/api/machine/trait/recipe/RecipeLogic;Lit/unimi/dsi/fastutil/ints/Int2IntFunction;)V",
        at = @At("RETURN"), remap = false
    )
    private void sftcore$configureVirtualCircuitSlot(
        BlockEntityCreationInfo info, int tier, RecipeLogic recipeLogic, Int2IntFunction tankScalingFunction,
        CallbackInfo ci
    ) {
        var machine = (SimpleTieredMachine) (Object) this;
        var circuit = machine.getTrait(ProgrammableCircuitSlotTrait.class);
        if (circuit != null) {
            machine.attachTrait(new ProgrammableCircuitHandler(circuit, machine.importItems));
        }
    }
}
