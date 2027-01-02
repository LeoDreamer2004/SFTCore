package org.leodreamer.sftcore.api.machine.rack;

import com.gregtechceu.gtceu.api.capability.IControllable;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.feature.IRecipeLogicMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.api.machine.trait.feature.IRecipeLogicModifierTrait;
import com.gregtechceu.gtceu.api.machine.trait.multiblock.MultiblockMachineTrait;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;
import com.gregtechceu.gtceu.api.multiblock.MultiPredicate;
import com.gregtechceu.gtceu.api.multiblock.pattern.PatternState;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;

import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;

import java.util.List;
import java.util.Set;

import static com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine.DEFAULT_STRUCTURE;
import static com.gregtechceu.gtceu.api.multiblock.Predicates.builder;
import static com.gregtechceu.gtceu.api.multiblock.Predicates.machines;

/**
 * Extend {@link RackControllerMachine} or attach one rack with {@code attachTrait(new ModuleRack())}.
 * Allow module controllers only at sockets in its main pattern, e.g.
 * {@code .where('M', ModuleRack.socket(blocks(casing), moduleA, moduleB))}.
 * The module's own structure and hatches are independent of the host.
 */
public final class ModuleRack extends MultiblockMachineTrait implements IRecipeLogicModifierTrait {

    private final Set<RackModuleMachine<?>> modules = new ReferenceOpenHashSet<>();
    private boolean enabled = true;

    /** Use an air or casing predicate for an empty socket, never a wildcard. */
    public static MultiPredicate socket(MultiPredicate vacant, MultiblockMachineDefinition... allowed) {
        if (vacant.isAny()) {
            throw new IllegalArgumentException("A wildcard would bypass the socket's module restrictions");
        }
        return vacant.or(machines(allowed));
    }

    /** The host's material list and automatic builder must leave optional slots empty. */
    public static MultiPredicate socket(Class<? extends RackModuleMachine<?>> moduleType) {
        return builder("RackSocket")
            .predicate(ctx -> ctx.state().isAir() || moduleType.isInstance(ctx.blockEntity()))
            .blocks(Blocks.AIR)
            .toMultiPredicate();
    }

    /** Installed modules with an unambiguous owner, including those not yet formed. */
    public List<RackModuleMachine<?>> getModules() {
        return modules.stream().filter(module -> module.getHost() == getMachine()).toList();
    }

    public boolean isEnabled() {
        return enabled;
    }

    /** Hosts with a custom switch can forward changes here. Recipe controllers do this automatically. */
    public void setEnabled(boolean enabled) {
        if (this.enabled != enabled) {
            this.enabled = enabled;
            modules.forEach(RackModuleMachine::refreshConnection);
        }
    }

    @Override
    public void recipeLogicStatusChanged(RecipeLogic.Status oldStatus, RecipeLogic.Status newStatus) {
        // GT notifies traits before it updates the status on the recipe logic.
        if (oldStatus == RecipeLogic.Status.SUSPEND || newStatus == RecipeLogic.Status.SUSPEND) {
            setEnabled(newStatus != RecipeLogic.Status.SUSPEND);
        }
    }

    @Override
    public void onStructureFormed(String substructureName) {
        if (!DEFAULT_STRUCTURE.equals(substructureName) || !(getLevel() instanceof ServerLevel)) {
            return;
        }
        if (getMachine() instanceof IRecipeLogicMachine host) {
            setEnabled(!host.getRecipeLogic().isSuspend());
        } else if (getMachine() instanceof IControllable host) {
            setEnabled(host.isWorkingEnabled());
        }
        // A valid socket swap can re-form the pattern without an intervening invalidation.
        for (var module : List.copyOf(modules)) {
            if (!contains(module)) {
                detach(module);
            }
        }
        for (var info : getMachine().getDefaultPatternState().getCache().values()) {
            if (info.getBlockEntity() instanceof RackModuleMachine<?> module) {
                attach(module);
            }
        }
    }

    boolean contains(RackModuleMachine<?> module) {
        var host = getMachine();
        if (!host.isFormed() || host.isRemoved() || module.isRemoved() || host.getLevel() != module.getLevel()) {
            return false;
        }
        var pattern = host.getDefaultPatternState();
        var info = pattern.getCache().get(module.getBlockPos().asLong());
        // The cached block entity may predate a module-only chunk reload. Match the block at the validated position.
        return pattern.isFormed() && pattern.getState().isValid() && !pattern.hasErrors() && info != null &&
            info.getBlockState().is(module.getBlockState().getBlock());
    }

    void attach(RackModuleMachine<?> module) {
        if (module.accepts(getMachine()) && contains(module) && modules.add(module)) {
            module.mount(this);
        }
    }

    void detach(RackModuleMachine<?> module) {
        if (modules.remove(module)) {
            module.unmount(this);
        }
    }

    private void clear() {
        for (var module : List.copyOf(modules)) {
            detach(module);
        }
    }

    /** Call after GT's onRotated if the host does not already rebuild its pattern on rotation. */
    public static void recheckAfterRotation(MultiblockControllerMachine machine) {
        if (machine.getLevel() instanceof ServerLevel) {
            // GT clears the cache before the block entity receives the new facing but keeps the valid result.
            machine.invalidateStructure();
            machine.getDefaultPatternState().setState(PatternState.CheckState.UNINITIALIZED);
            machine.scheduleForNextServerTick(machine::checkAndFormStructure);
        }
    }

    @Override
    public void onStructureInvalid(String substructureName) {
        if (DEFAULT_STRUCTURE.equals(substructureName)) {
            clear();
        }
    }

    @Override
    public void onMachineUnload() {
        clear();
    }

    @Override
    public void onMachineDestroyed() {
        clear();
    }
}
