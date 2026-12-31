package org.leodreamer.sftcore.common.machine.trait;

import org.leodreamer.sftcore.api.machine.wireless.cwu.WirelessCWUContainer;

import com.gregtechceu.gtceu.api.capability.IOpticalComputationProvider;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.feature.IRecipeLogicMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.part.MultiblockPartMachine;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableComputationContainer;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;

import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

public final class WirelessCWUReceiver extends NotifiableComputationContainer {

    private final Supplier<@Nullable IOpticalComputationProvider> source;

    public WirelessCWUReceiver(Supplier<@Nullable IOpticalComputationProvider> source) {
        super(IO.IN, false);
        this.source = source;
    }

    @Override
    public IOpticalComputationProvider getComputationProvider() {
        return this;
    }

    @Override
    public int requestCWUt(
        int cwut, boolean simulate, Set<IOpticalComputationProvider> seen,
        Map<IOpticalComputationProvider, Object> simulationState
    ) {
        seen.add(this);
        var provider = source.get();
        if (provider == null || seen.contains(provider)) {
            return 0;
        }
        return provider instanceof WirelessCWUContainer team ?
            team.requestCWUt(cwut, simulate, seen, simulationState, getMachine()) :
            provider.requestCWUt(cwut, simulate, seen, simulationState);
    }

    @Override
    public int getMaxCWUt(
        Set<IOpticalComputationProvider> seen, Map<IOpticalComputationProvider, Object> simulationState
    ) {
        seen.add(this);
        var provider = source.get();
        return provider == null || seen.contains(provider) ? 0 : provider.getMaxCWUt(seen, simulationState);
    }

    @Override
    public boolean canBridge(
        Set<IOpticalComputationProvider> seen, Map<IOpticalComputationProvider, Object> simulationState
    ) {
        seen.add(this);
        var provider = source.get();
        return provider == null || !seen.contains(provider) && provider.canBridge(seen, simulationState);
    }

    // GTM's base implementation looks for an adjacent optical pipe even for wireless receivers.
    @Override
    public List<Integer> handleRecipeInner(IO io, @Nullable GTRecipe recipe, List<Integer> left, boolean simulate) {
        if (io != IO.IN) {
            return left;
        }
        long required = left.stream().mapToLong(Integer::longValue).sum();
        if (required <= 0) {
            return List.of();
        }
        boolean total = recipe != null && recipe.data.getBoolean("duration_is_total_cwu");
        int available = requestCWUt(total ? Integer.MAX_VALUE : (int) Math.min(required, Integer.MAX_VALUE), true);
        if (available < required) {
            return left;
        }
        if (simulate) {
            return List.of();
        }
        int drawn = requestCWUt(available, false);
        if (total && drawn >= required && getMachine() instanceof MultiblockPartMachine part) {
            for (var controller : part.getControllers()) {
                if (controller instanceof IRecipeLogicMachine machine) {
                    machine.getRecipeLogic().setProgressDelta(drawn - 1);
                }
            }
        }
        return drawn >= required ? List.of() : List.of((int) required - drawn);
    }
}
