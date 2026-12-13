package org.leodreamer.sftcore.integration.ponder.scene.gregtech.iv;

import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderGTRecipePanel;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.gregtechceu.gtceu.integration.ae2.machine.MEPatternBufferPartMachine;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.world.item.ItemStack;

import appeng.api.crafting.PatternDetailsHelper;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.GenericStack;
import appeng.api.stacks.KeyCounter;
import appeng.crafting.pattern.AEProcessingPattern;
import net.createmod.ponder.api.level.PonderLevel;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
record MixerBatch(List<SizedIngredient> ingredients, List<ItemStack> powders, ItemStack result) {

    enum Alloy {

        BRONZE("bronze"),
        INVAR("invar"),
        CUPRONICKEL("cupronickel");

        private final PonderGTRecipePanel panel;

        Alloy(String id) {
            panel = new PonderGTRecipePanel(GTRecipeTypes.MIXER_RECIPES, GTCEu.id(id));
        }

        @Nullable
        MixerBatch read(PonderLevel level) {
            var recipe = panel.recipe(level);
            if (recipe == null) {
                return null;
            }
            var cap = ItemRecipeCapability.CAP;
            // Circuit 1 is provided by the machine. Only encode the two consumed powders.
            var inputs = recipe.getInputContents(cap).stream().filter(c -> c.chance() != 0).toList();
            var outputs = recipe.getOutputContents(cap);
            var powders = inputs.stream().map(PonderGTRecipePanel::item).toList();
            if (powders.size() != 2 || powders.stream().anyMatch(ItemStack::isEmpty) || outputs.isEmpty()) {
                return null;
            }
            var result = PonderGTRecipePanel.item(outputs.getFirst());
            return result.isEmpty() ? null : new MixerBatch(
                inputs.stream().map(c -> cap.of(c.content())).toList(), powders, result
            );
        }
    }

    ItemStack encode() {
        return PatternDetailsHelper.encodeProcessingPattern(
            powders.stream().map(GenericStack::fromItemStack).toList(), List.of(GenericStack.fromItemStack(result))
        );
    }

    // Replay the installed processing pattern in a scratch slot. Ponder has no server-side crafting CPU.
    static MEPatternBufferPartMachine.@Nullable InternalSlot deliver(MEPatternBufferPartMachine part, int index) {
        var key = AEItemKey.of(part.getTerminalPatternInventory().getStackInSlot(index));
        if (key == null) {
            return null;
        }
        var pattern = new AEProcessingPattern(key);
        var inputs = pattern.getSparseInputs();
        var counters = new KeyCounter[inputs.size()];
        for (int i = 0; i < inputs.size(); i++) {
            var stack = inputs.get(i);
            counters[i] = new KeyCounter();
            counters[i].add(stack.what(), stack.amount());
        }
        var slot = part.new InternalSlot();
        slot.pushPattern(pattern, counters);
        return slot;
    }

    boolean matches(MEPatternBufferPartMachine.InternalSlot slot) {
        return slot.handleItemInternal(new ArrayList<>(ingredients), true).isEmpty();
    }
}
