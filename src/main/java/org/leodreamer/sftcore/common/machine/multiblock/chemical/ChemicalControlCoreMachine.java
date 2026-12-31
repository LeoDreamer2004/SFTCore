package org.leodreamer.sftcore.common.machine.multiblock.chemical;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.common.recipe.condition.ChemicalModulesCondition;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

@DataGenScanned
public final class ChemicalControlCoreMachine extends ChemicalProcessMachine {

    @RegisterLanguage("Missing: %s")
    private static final String MISSING_MODULE = "gui.sftcore.chemical.missing_module";

    public ChemicalControlCoreMachine(BlockEntityCreationInfo info) {
        super(info);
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
