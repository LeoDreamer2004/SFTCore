package org.leodreamer.sftcore.common.machine.multiblock;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.api.machine.expandable.ExpandableMultiblockMachine;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.modifier.ModifierFunction;
import com.gregtechceu.gtceu.api.recipe.modifier.RecipeModifier;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

import javax.annotation.ParametersAreNonnullByDefault;

import static com.gregtechceu.gtceu.common.data.GTRecipeModifiers.OC_NON_PERFECT;
import static com.gregtechceu.gtceu.common.data.GTRecipeModifiers.OC_PERFECT_SUBTICK;
import static com.gregtechceu.gtceu.common.data.GTRecipeModifiers.PARALLEL_HATCH;
import static org.leodreamer.sftcore.common.data.recipe.SFTRecipeTypes.ELECTRIC_IMPLOSION_RECIPES;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
public final class LargeImplosionCompressorMachine extends ExpandableMultiblockMachine {

    public static final IntegerProperty FRONT = IntegerProperty.create("implosion_front", 1, 3);

    @RegisterLanguage("Electric implosion requires module II")
    private static final String PULSE_REQUIRED = "gui.sftcore.implosion.pulse_required";

    public LargeImplosionCompressorMachine(BlockEntityCreationInfo info) {
        super(info);
    }

    @Override
    public void setActiveRecipeType(int activeRecipeType) {
        super.setActiveRecipeType(activeRecipeType);
        // Finish the current batch, then retry even if the previous mode found no recipe for these inputs.
        recipeLogic.markLastRecipeDirty();
        recipeVersions.inputVersion++;
    }

    public static ModifierFunction parallel(MetaMachine machine, GTRecipe recipe) {
        if (!(machine instanceof LargeImplosionCompressorMachine compressor)) {
            return RecipeModifier.nullWrongType(LargeImplosionCompressorMachine.class, machine);
        }
        if (compressor.getExpansionTier() < 2) {
            if (recipe.recipeType == ELECTRIC_IMPLOSION_RECIPES.get()) {
                var reason = Component.translatable(PULSE_REQUIRED);
                RecipeLogic.putFailureReason(compressor, recipe, reason);
                return ModifierFunction.cancel(reason);
            }
            return ModifierFunction.IDENTITY;
        }
        var parallel = PARALLEL_HATCH.getModifier(machine, recipe);
        if (parallel == ModifierFunction.NULL) {
            // ParallelLogic records the limiting input or output on the machine, not on the modifier.
            var reason = compressor.recipeLogic.getBestFailureReason();
            if (reason != null) {
                return ModifierFunction.cancel(reason);
            }
        }
        return parallel;
    }

    public static ModifierFunction overclock(MetaMachine machine, GTRecipe recipe) {
        var oc = machine instanceof LargeImplosionCompressorMachine compressor && compressor.getExpansionTier() == 3 ?
            OC_PERFECT_SUBTICK : OC_NON_PERFECT;
        return oc.getModifier(machine, recipe);
    }

    @Override
    protected void onExpansionTierChanged(int tier) {
        setActiveRecipeType(tier >= 2 ? 1 : 0);
        // The unformed controller has the same face as the base chamber.
        setRenderState(getRenderState().setValue(FRONT, Math.max(1, tier)));
    }
}
