package org.leodreamer.sftcore.integration.gregtech;

import org.leodreamer.sftcore.api.feature.IMEPatternBufferCache;

import com.gregtechceu.gtceu.api.capability.recipe.EURecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.capability.recipe.IRecipeCapabilityHolder;
import com.gregtechceu.gtceu.api.capability.recipe.IRecipeHandler;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.part.MultiblockPartMachine;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeHandlerList;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;

import net.minecraft.MethodsReturnNonnullByDefault;

import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

/** Per-formation index in controller order. It never stores energy balances or inventory contents. */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public record MultiblockRecipeParts(
    List<MultiblockPartMachine> beforeWorking,
    List<MultiblockPartMachine> onWorking,
    List<MultiblockPartMachine> afterWorking,
    List<MultiblockPartMachine> modifiers,
    List<IRecipeHandler<?>> energyInputs,
    @Nullable PatternRecipeSearch patterns
) {

    public interface Source {

        @Nullable
        MultiblockRecipeParts sftcore$getRecipeParts();
    }

    private record Hooks(boolean before, boolean working, boolean after, boolean modify) {}

    // Resolve inherited callbacks once per part class, including parts supplied by other addons.
    private static final ClassValue<Hooks> HOOKS = new ClassValue<>() {

        @Override
        protected Hooks computeValue(Class<?> type) {
            return new Hooks(
                overrides(type, "beforeWorking", WorkableMultiblockMachine.class),
                overrides(type, "onWorking", WorkableMultiblockMachine.class),
                overrides(type, "afterWorking", WorkableMultiblockMachine.class),
                overrides(type, "modifyRecipe", GTRecipe.class)
            );
        }

        private static boolean overrides(Class<?> type, String method, Class<?> parameter) {
            try {
                return type.getMethod(method, parameter).getDeclaringClass() != MultiblockPartMachine.class;
            } catch (NoSuchMethodException | SecurityException ignored) {
                return true;
            }
        }
    };

    public static MultiblockRecipeParts collect(WorkableMultiblockMachine machine) {
        var before = new ArrayList<MultiblockPartMachine>();
        var working = new ArrayList<MultiblockPartMachine>();
        var after = new ArrayList<MultiblockPartMachine>();
        var modifiers = new ArrayList<MultiblockPartMachine>();
        var buffers = new ArrayList<IMEPatternBufferCache>();
        for (var part : machine.getParts()) {
            var hooks = HOOKS.get(part.getClass());
            if (hooks.before) {
                before.add(part);
            }
            if (hooks.working) {
                working.add(part);
            }
            if (hooks.after) {
                after.add(part);
            }
            if (hooks.modify) {
                modifiers.add(part);
            }
            if (part instanceof IMEPatternBufferCache buffer) {
                buffers.add(buffer);
            }
        }
        return new MultiblockRecipeParts(
            List.copyOf(before), List.copyOf(working), List.copyOf(after), List.copyOf(modifiers),
            collectEnergyInputs(machine), buffers.isEmpty() ? null : new PatternRecipeSearch(buffers)
        );
    }

    private static List<IRecipeHandler<?>> collectEnergyInputs(WorkableMultiblockMachine machine) {
        // EU bypasses colored and distinct item buses. Preserve the order of the actual EU ports.
        var cap = EURecipeCapability.CAP;
        var inputs = machine.getCapabilitiesFlat(IO.IN, cap);
        if (inputs.isEmpty() || !cap.shouldBypassDistinct()) {
            return List.of();
        }
        var seen = Collections.newSetFromMap(new IdentityHashMap<IRecipeHandler<?>, Boolean>());
        int index = 0;
        for (var port : machine.getCapabilitiesForIO(IO.IN)) {
            if (!port.hasCapability(cap)) {
                continue;
            }
            if (port.getClass() != RecipeHandlerList.class) {
                return List.of();
            }
            for (var handler : port.getCapability(cap)) {
                if (index >= inputs.size() || inputs.get(index++) != handler || !seen.add(handler)) {
                    return List.of();
                }
            }
        }
        return index == inputs.size() ? List.copyOf(inputs) : List.of();
    }

    public boolean hasEnergyInputs(IRecipeCapabilityHolder holder) {
        if (energyInputs.isEmpty()) {
            return false;
        }
        var current = holder.getCapabilitiesFlat(IO.IN, EURecipeCapability.CAP);
        if (current.size() != energyInputs.size()) {
            return false;
        }
        for (int i = 0; i < current.size(); i++) {
            if (current.get(i) != energyInputs.get(i)) {
                return false;
            }
        }
        return true;
    }
}
