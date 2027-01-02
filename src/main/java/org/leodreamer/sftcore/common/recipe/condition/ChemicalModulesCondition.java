package org.leodreamer.sftcore.common.recipe.condition;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.common.data.SFTRecipeConditions;
import org.leodreamer.sftcore.common.machine.multiblock.chemical.IntegratedChemicalModuleMachine;

import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.RecipeCondition;
import com.gregtechceu.gtceu.api.recipe.condition.RecipeConditionType;
import com.gregtechceu.gtceu.api.recipe.gui.RecipeUIModifier;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MachineEntry;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import brachy.modularui.api.drawable.IDrawable;
import brachy.modularui.api.drawable.Text;
import brachy.modularui.integration.recipeviewer.RecipeSlotRole;
import brachy.modularui.integration.recipeviewer.RecipeViewerSlotWidget;
import brachy.modularui.widgets.layout.Flow;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

@DataGenScanned
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class ChemicalModulesCondition extends RecipeCondition<ChemicalModulesCondition> {

    public static final MapCodec<ChemicalModulesCondition> CODEC = RecordCodecBuilder.mapCodec(
        instance -> RecipeCondition.isReverse(instance)
            .and(MultiblockMachineDefinition.CODEC.listOf().fieldOf("modules").forGetter(val -> val.modules))
            .apply(instance, ChemicalModulesCondition::new)
    );

    @RegisterLanguage("Requires: %s")
    private static final String REQUIRED = "recipe_condition.sftcore.chemical_modules";
    @RegisterLanguage("Link")
    private static final String LINK = "recipe_condition.sftcore.chemical_link";

    private final List<MultiblockMachineDefinition> modules;

    @SafeVarargs
    public ChemicalModulesCondition(MachineEntry<MultiblockMachineDefinition>... entries) {
        var required = new ArrayList<MultiblockMachineDefinition>(entries.length);
        for (var entry : entries) {
            required.add(entry.get());
        }
        modules = List.copyOf(required);
    }

    private ChemicalModulesCondition(boolean reverse, List<MultiblockMachineDefinition> modules) {
        super(reverse);
        this.modules = List.copyOf(modules);
    }

    public List<MultiblockMachineDefinition> modules() {
        return modules;
    }

    public ChemicalModulesCondition withModule(MultiblockMachineDefinition module) {
        var required = new ArrayList<>(modules);
        required.add(module);
        return new ChemicalModulesCondition(isReverse(), required);
    }

    @Override
    public RecipeConditionType<ChemicalModulesCondition> getType() {
        return SFTRecipeConditions.CHEMICAL_MODULES.get();
    }

    @Override
    public ChemicalModulesCondition createTemplate() {
        return new ChemicalModulesCondition();
    }

    @Override
    public boolean testCondition(GTRecipe recipe, RecipeLogic recipeLogic) {
        return recipeLogic.getMachine() instanceof IntegratedChemicalModuleMachine machine &&
            machine.getModularNetwork().enabled() && machine.getConnectedModules().keySet().containsAll(modules);
    }

    @Override
    public Component getTooltips() {
        var names = Component.empty();
        for (var module : modules) {
            if (!names.getSiblings().isEmpty()) {
                names.append(", ");
            }
            names.append(Component.translatable(module.getDescriptionId()));
        }
        return Component.translatable(REQUIRED, names);
    }

    @Override
    public RecipeUIModifier modifyUI() {
        return (recipe, widget) -> {
            var row = Flow.row().coverChildrenHeight().child(Text.lang(LINK).asWidget());
            for (var module : modules) {
                row.child(
                    RecipeViewerSlotWidget.create(ItemStack.class)
                        .recipeSlotRole(RecipeSlotRole.RENDER_ONLY)
                        .value(module.asStack())
                        .background(IDrawable.EMPTY)
                );
            }
            widget.textComponents.child(row);
        };
    }
}
