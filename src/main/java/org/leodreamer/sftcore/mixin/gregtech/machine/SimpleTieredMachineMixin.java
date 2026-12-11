package org.leodreamer.sftcore.mixin.gregtech.machine;

import org.leodreamer.sftcore.common.data.SFTItems;
import org.leodreamer.sftcore.common.item.VirtualItemProviderBehavior;
import org.leodreamer.sftcore.common.machine.trait.ProgrammableCircuitHandler;

import com.gregtechceu.gtceu.GTCEu;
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
        if (GTCEu.Mods.isAE2Loaded()) {
            var machine = (SimpleTieredMachine) (Object) this;
            var circuitSlot = machine.getTrait(ProgrammableCircuitSlotTrait.class);
            if (circuitSlot != null) {
                ProgrammableCircuitHandler.configure(circuitSlot);
                machine.attachTrait(ProgrammableCircuitHandler.createInput(circuitSlot));
            }
            machine.importItems.setFilter(
                i -> !i.is(SFTItems.VIRTUAL_ITEM_PROVIDER.get()) ||
                    VirtualItemProviderBehavior.getVirtualItem(i).isEmpty()
            );
        }
    }
}
