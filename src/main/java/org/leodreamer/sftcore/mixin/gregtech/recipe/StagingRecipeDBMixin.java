package org.leodreamer.sftcore.mixin.gregtech.recipe;

import com.gregtechceu.gtceu.api.recipe.lookup.StagingRecipeDB;

import net.minecraft.MethodsReturnNonnullByDefault;

import it.unimi.dsi.fastutil.ints.IntBinaryOperator;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(value = StagingRecipeDB.class, remap = false)
public abstract class StagingRecipeDBMixin {

    // Both regular and per-tick inputs increment an initially zero counter.
    @Redirect(
        method = { "lambda$inputFrequencies$1", "lambda$inputFrequencies$2" },
        at = @At(
            value = "INVOKE",
            target = "Lit/unimi/dsi/fastutil/objects/Object2IntOpenHashMap;mergeInt(Ljava/lang/Object;ILit/unimi/dsi/fastutil/ints/IntBinaryOperator;)I"
        ),
        require = 2
    )
    private static int sftcore$countInput(
        Object2IntOpenHashMap<Object> map, Object input, int increment, IntBinaryOperator operator
    ) {
        return map.addTo(input, increment) + increment;
    }
}
