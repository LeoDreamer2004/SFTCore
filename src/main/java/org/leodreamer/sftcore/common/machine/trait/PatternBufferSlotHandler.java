package org.leodreamer.sftcore.common.machine.trait;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.capability.recipe.IRecipeHandler;
import com.gregtechceu.gtceu.api.capability.recipe.RecipeCapability;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeHandlerGroupDistinctness;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeHandlerList;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.common.machine.trait.ProgrammableCircuitSlotTrait;

import net.minecraft.MethodsReturnNonnullByDefault;

import java.util.List;
import java.util.Map;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class PatternBufferSlotHandler extends RecipeHandlerList {

    private final PatternBufferCatalysts catalysts;
    private final ProgrammableCircuitSlotTrait circuit;

    public PatternBufferSlotHandler(
        PatternBufferCatalysts catalysts,
        ProgrammableCircuitSlotTrait circuit,
        IRecipeHandler<?>... handlers
    ) {
        super(IO.IN);
        this.catalysts = catalysts;
        this.circuit = circuit;
        addHandler(circuit);
        addHandlers(handlers);
        setGroup(RecipeHandlerGroupDistinctness.BUS_DISTINCT);
    }

    @Override
    public Map<RecipeCapability<?>, List<Object>> handleRecipe(
        IO io, GTRecipe recipe, Map<RecipeCapability<?>, List<Object>> contents, boolean simulate
    ) {
        var remaining = simulate ? catalysts.match(recipe, contents, circuit) : contents;
        return remaining == null ? contents : super.handleRecipe(io, recipe, remaining, simulate);
    }

    @Override
    public void setDistinct(boolean ignored, boolean notify) {}
}
