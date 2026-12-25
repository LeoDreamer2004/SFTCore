package org.leodreamer.sftcore.integration.ae2.logic;

import org.leodreamer.sftcore.api.recipe.cache.RecipeHandlerCache;
import org.leodreamer.sftcore.integration.gregtech.MachineRecipeIO;

import com.gregtechceu.gtceu.api.capability.recipe.*;
import com.gregtechceu.gtceu.api.machine.feature.IVoidable;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableItemStackHandler;
import com.gregtechceu.gtceu.api.misc.LockableFluidTank;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.content.Content;
import com.gregtechceu.gtceu.common.machine.trait.ProgrammableCircuitSlotTrait;

import net.minecraft.MethodsReturnNonnullByDefault;

import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;

import javax.annotation.ParametersAreNonnullByDefault;

/** Shortcuts for fixed outputs that can be handled in full by an undyed ME buffer. */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class MEOutputRouting {

    private MEOutputRouting() {}

    public static boolean tryTransfer(
        IRecipeCapabilityHolder holder, GTRecipe recipe, Map<RecipeCapability<?>, List<Content>> contents,
        boolean isTick, boolean simulate
    ) {
        if (contents.size() != 1) {
            return false;
        }
        var cap = contents.containsKey(ItemRecipeCapability.CAP) ? ItemRecipeCapability.CAP : FluidRecipeCapability.CAP;
        var outputs = contents.get(cap);
        return outputs != null && tryTransfer(holder, recipe, cap, outputs, 1, simulate, !isTick) == 1;
    }

    /** Zero leaves the whole operation to GTM, including its parallel search and overflow handling. */
    public static int tryParallel(
        IRecipeCapabilityHolder holder, GTRecipe recipe, RecipeCapability<?> cap, int multiplier, boolean tick
    ) {
        var outputs = (tick ? recipe.tickOutputs : recipe.outputs).get(cap);
        return outputs == null ? 0 : tryTransfer(holder, recipe, cap, outputs, multiplier, true, false);
    }

    private static int tryTransfer(
        IRecipeCapabilityHolder holder, GTRecipe recipe, RecipeCapability<?> cap, List<Content> outputs,
        int multiplier, boolean simulate, boolean sort
    ) {
        if (outputs.size() != 1 || multiplier <= 0 || !recipe.ingredientActions.isEmpty()) {
            return 0;
        }
        var entry = outputs.getFirst();
        if (entry.chance() != entry.maxChance() || MachineRecipeIO.isRanged(entry)) {
            return 0;
        }
        var destination = findBuffer(holder, cap, simulate, sort);
        if (destination == null || holder instanceof IVoidable voidable && voidable.canVoidRecipeOutputs(cap)) {
            return 0;
        }
        return destination.transferSingle(recipe, entry.content(), multiplier, simulate);
    }

    @Nullable
    private static MERecipeOutput findBuffer(
        IRecipeCapabilityHolder holder, RecipeCapability<?> cap, boolean simulate, boolean sort
    ) {
        if (!hasBuffer(holder.getCapabilitiesFlat(IO.OUT, cap))) {
            return null;
        }
        var routes = RecipeHandlerCache.getRoutes(holder, IO.OUT, sort);
        var ports = routes == null ? null : routes.get(cap);
        if (ports == null) {
            return null;
        }
        for (int i = 0; i < ports.size(); i++) {
            var handler = ports.get(i);
            if (handler instanceof MERecipeOutput.Handler me) {
                return me.sftcore$getRecipeOutput();
            }
            // An earlier port may have gained space since the last operation.
            if (!simulate && mayAccept(handler)) {
                return null;
            }
        }
        return null;
    }

    private static boolean hasBuffer(List<IRecipeHandler<?>> ports) {
        for (int i = 0; i < ports.size(); i++) {
            if (ports.get(i) instanceof MERecipeOutput.Handler) {
                return true;
            }
        }
        return false;
    }

    private static boolean mayAccept(IRecipeHandler<?> handler) {
        if (handler.getClass() == ProgrammableCircuitSlotTrait.class) {
            return false;
        }
        if (handler.getClass() == NotifiableItemStackHandler.class) {
            var bus = (NotifiableItemStackHandler) handler;
            for (int i = 0; i < bus.getSlots(); i++) {
                var stack = bus.getStackInSlot(i);
                if (stack.isEmpty() || stack.getCount() < Math.min(stack.getMaxStackSize(), bus.getSlotLimit(i))) {
                    return true;
                }
            }
            return false;
        }
        if (handler.getClass() == LockableFluidTank.class) {
            var tank = (LockableFluidTank) handler;
            for (int i = 0; i < tank.getTanks(); i++) {
                if (tank.getFluidInTank(i).getAmount() < tank.getTankCapacity(i)) {
                    return true;
                }
            }
            return false;
        }
        return true;
    }
}
