package org.leodreamer.sftcore.mixin.gregtech.recipe;

import org.leodreamer.sftcore.common.machine.trait.SFTRecipeLogic;

import com.gregtechceu.gtceu.api.machine.SimpleTieredMachine;
import com.gregtechceu.gtceu.api.machine.WorkableTieredMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;

import net.minecraft.MethodsReturnNonnullByDefault;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(
    value = { WorkableMultiblockMachine.class, WorkableTieredMachine.class, SimpleTieredMachine.class },
    remap = false
)
public abstract class DefaultRecipeLogicMixin {

    // Only replace the default construction. Explicit logic instances belong to the supplying machine.
    @Redirect(
        method = "<init>*",
        at = @At(value = "NEW", target = "()Lcom/gregtechceu/gtceu/api/machine/trait/recipe/RecipeLogic;"),
        require = 1, allow = 1
    )
    private static RecipeLogic sftcore$createRecipeLogic() {
        return new SFTRecipeLogic();
    }
}
