package org.leodreamer.sftcore.common.machine.multiblock.space;

import org.leodreamer.sftcore.api.machine.modular.ModularMultiblockMachine;
import org.leodreamer.sftcore.api.recipe.RecipeInterlock;
import org.leodreamer.sftcore.common.machine.trait.SFTRecipeLogic;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.recipe.ActionResult;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;

import net.minecraft.network.chat.Component;

public final class MicrogravityLabMachine extends ModularMultiblockMachine implements SpaceNetwork.Member {

    private static final int HEAT = 10;

    public MicrogravityLabMachine(BlockEntityCreationInfo info) {
        super(info, SpaceNetwork.ORBIT.link(), new LabLogic());
    }

    private static final class LabLogic extends SFTRecipeLogic {

        private static final Component OVERLOAD = Component.translatable(StationHeat.OVERLOAD);

        private boolean cooled() {
            return StationHeat.request((MicrogravityLabMachine) getMachine(), HEAT);
        }

        @Override
        protected ActionResult checkRecipe(GTRecipe recipe) {
            var result = super.checkRecipe(recipe);
            // Check cooling only for a viable batch, before GT consumes its inputs.
            return result.isSuccess() && !cooled() ? ActionResult.fail(OVERLOAD, null, IO.IN, 1) : result;
        }

        @Override
        public void handleRecipeWorking() {
            // Do not spend per-tick EU or regress the batch while its reservation belongs to another module.
            if (cooled()) {
                super.handleRecipeWorking();
            } else if (!isWaiting() || getBestFailureReason() != OVERLOAD) {
                RecipeInterlock.pause(this, OVERLOAD);
            }
        }
    }
}
