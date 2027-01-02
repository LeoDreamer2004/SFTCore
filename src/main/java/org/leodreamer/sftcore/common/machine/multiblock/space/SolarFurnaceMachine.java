package org.leodreamer.sftcore.common.machine.multiblock.space;

import org.leodreamer.sftcore.common.machine.trait.SFTRecipeLogic;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.OverclockingLogic;
import com.gregtechceu.gtceu.api.recipe.RecipeHelper;
import com.gregtechceu.gtceu.api.recipe.modifier.ModifierFunction;
import com.gregtechceu.gtceu.api.recipe.modifier.RecipeModifier;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.api.widget.IWidget;
import brachy.modularui.value.sync.PanelSyncManager;
import com.google.common.collect.Iterators;
import org.jetbrains.annotations.Nullable;

import java.util.Iterator;
import java.util.List;

import static org.leodreamer.sftcore.common.data.recipe.SFTRecipeTypes.SOLAR_FURNACE_RECIPES;

public final class SolarFurnaceMachine extends MercuryMachine {

    public static final int MAX_TEMPERATURE = 12_600;

    public SolarFurnaceMachine(BlockEntityCreationInfo info) {
        super(info, true, new SolarLogic());
    }

    @Override
    public void cycleActiveRecipeType() {
        // Native solar recipes are available in either mode, not a third switch position.
        var types = getRecipeTypes();
        int next = (getActiveRecipeType() + 1) % types.length;
        if (types[next] == SOLAR_FURNACE_RECIPES.get()) {
            next = (next + 1) % types.length;
        }
        setActiveRecipeType(next);
        recipeLogic.markLastRecipeDirty();
        recipeVersions.inputVersion++;
        recipeLogic.updateTickSubscription();
    }

    @Override
    public @Nullable GTRecipe doModifyRecipe(GTRecipe recipe) {
        // ME pattern slots may retain a candidate from before the mode change.
        if (recipe.recipeType != getRecipeType() && recipe.recipeType != SOLAR_FURNACE_RECIPES.get()) {
            return null;
        }
        return super.doModifyRecipe(recipe);
    }

    /** GT's EBF modifier requires a coil controller. Here the mirrors provide a fixed thermal ceiling instead. */
    public static ModifierFunction solarOverclock(MetaMachine machine, GTRecipe recipe) {
        if (!(machine instanceof SolarFurnaceMachine furnace)) {
            return RecipeModifier.nullWrongType(SolarFurnaceMachine.class, machine);
        }
        int required = recipe.data.getInt("ebf_temp");
        if (required <= 0 || required > MAX_TEMPERATURE) {
            return ModifierFunction
                .cancel(Component.translatable("gui.gtceu.recipe_modifier.coil_temperature_too_low"));
        }
        if (RecipeHelper.getRecipeEUtTier(recipe) > furnace.getTier()) {
            return ModifierFunction.cancel(Component.translatable("gui.gtceu.recipe_modifier.insufficient_voltage"));
        }
        var discount = ModifierFunction.builder()
            .eutMultiplier(OverclockingLogic.getCoilEUtDiscount(required, MAX_TEMPERATURE)).build();
        OverclockingLogic logic = (params, voltage) -> OverclockingLogic
            .heatingCoilOC(params, voltage, required, MAX_TEMPERATURE);
        return logic.getModifier(furnace, recipe, furnace.getOverclockVoltage()).compose(discount);
    }

    @Override
    public List<IWidget> getWidgetsForDisplay(PanelSyncManager syncManager) {
        var widgets = super.getWidgetsForDisplay(syncManager);
        widgets.add(
            Text.lang(
                "gui.gtceu.machine.electric_blast_furnace.max_temp",
                Component.literal(MAX_TEMPERATURE + " K").withStyle(ChatFormatting.RED)
            ).asWidget().setEnabledIf(widget -> isFormed())
        );
        return widgets;
    }

    private static final class SolarLogic extends SFTRecipeLogic {

        @Override
        public Iterator<GTRecipe> searchRecipe() {
            return Iterators.concat(
                SOLAR_FURNACE_RECIPES.get().searchRecipe(getRLMachine(), recipe -> true), super.searchRecipe()
            );
        }
    }
}
