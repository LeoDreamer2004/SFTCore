package org.leodreamer.sftcore.common.machine.multiblock.chemical;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.api.recipe.cache.RecipeSearchCache;
import org.leodreamer.sftcore.common.recipe.condition.ChemicalModulesCondition;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.lookup.ingredient.AbstractMapIngredient;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import org.jetbrains.annotations.Nullable;

import java.util.List;

import static org.leodreamer.sftcore.common.data.machine.misc.SFTChemicalMachines.AUTOMATED_CATALYST_MODULE;

@DataGenScanned
public final class IntegratedChemicalModuleMachine extends ChemicalProcessMachine
    implements RecipeSearchCache.AdditionalInputs {

    @RegisterLanguage("Missing: %s")
    private static final String MISSING_MODULE = "gui.sftcore.chemical.missing_module";

    public IntegratedChemicalModuleMachine(BlockEntityCreationInfo info) {
        super(info);
    }

    private boolean hasAutomatedCatalysis() {
        return getConnectedModules().containsKey(AUTOMATED_CATALYST_MODULE.get());
    }

    @Override
    public void addSearchInputs(List<List<AbstractMapIngredient>> inputs) {
        if (hasAutomatedCatalysis()) {
            inputs.addAll(AutomatedCatalysis.lookupKeys());
        }
    }

    @Override
    public @Nullable GTRecipe fullModifyRecipe(GTRecipe recipe) {
        if (!isRecipeLogicAvailable()) {
            return null;
        }
        // Apply before output limits, parallels and batching, including on an ME buffer cache hit.
        return super.fullModifyRecipe(hasAutomatedCatalysis() ? AutomatedCatalysis.prepare(recipe) : recipe);
    }

    @Override
    protected void appendModuleRequirements(MutableComponent display, GTRecipe recipe) {
        for (var condition : recipe.conditions) {
            if (!(condition instanceof ChemicalModulesCondition required) || required.isReverse()) {
                continue;
            }
            for (var module : required.modules()) {
                if (!getConnectedModules().containsKey(module)) {
                    var name = Component.translatable(module.getDescriptionId());
                    display.append("\n")
                        .append(Component.translatable(MISSING_MODULE, name).withStyle(ChatFormatting.RED));
                }
            }
        }
    }
}
