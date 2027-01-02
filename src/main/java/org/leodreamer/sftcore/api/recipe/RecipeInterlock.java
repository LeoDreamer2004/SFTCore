package org.leodreamer.sftcore.api.recipe;

import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.chat.Component;

import org.jetbrains.annotations.Nullable;

import javax.annotation.ParametersAreNonnullByDefault;

/** Temporary infrastructure failures must not turn a pending stop-after-batch into an immediate suspension. */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class RecipeInterlock {

    private RecipeInterlock() {}

    public static void pause(RecipeLogic logic, @Nullable Component reason) {
        boolean stopAfterBatch = logic.isSuspendAfterFinish();
        logic.setSuspendAfterFinish(false);
        try {
            if (reason == null) {
                logic.setStatus(RecipeLogic.Status.WAITING);
            } else {
                logic.setWaiting(reason);
            }
        } finally {
            logic.setSuspendAfterFinish(stopAfterBatch);
        }
    }
}
