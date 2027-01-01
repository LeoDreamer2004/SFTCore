package org.leodreamer.sftcore.common.machine.trait;

import org.leodreamer.sftcore.api.optics.OpticalFlux;
import org.leodreamer.sftcore.api.recipe.capability.OpticalRecipeCapability;
import org.leodreamer.sftcore.common.machine.multiblock.part.OpticalPortMachine;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.capability.recipe.RecipeCapability;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableRecipeHandlerTrait;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.List;

@RequiredArgsConstructor
public final class NotifiableOpticalTrait extends NotifiableRecipeHandlerTrait<OpticalFlux> {

    private static final Comparator<OpticalFlux> PRIORITY = Comparator.comparing(OpticalFlux::minimum)
        .thenComparing(OpticalFlux::band, Comparator.reverseOrder());

    private final OpticalPortMachine port;
    @Getter
    private final IO handlerIO;

    // Light is a rate. Only the controller publishes output after a successful working tick.
    @Override
    public List<OpticalFlux> handleRecipeInner(
        IO io, @Nullable GTRecipe recipe, List<OpticalFlux> left,
        boolean simulate
    ) {
        if (io != handlerIO || !port.isWorkingEnabled() || left.isEmpty()) {
            return left;
        }
        if (io == IO.OUT) {
            return left.size() == 1 ? List.of() : left;
        }
        var beam = port.beam();
        if (beam != null) {
            supply(beam.light(), left);
        }
        return left;
    }

    // GT provides a private, mutable copy. Exact requests only compete with minimum-band requests.
    private static void supply(OpticalFlux light, List<OpticalFlux> left) {
        if (left.size() > 1) {
            for (var demand : left) {
                if (demand.minimum()) {
                    left.sort(PRIORITY);
                    break;
                }
            }
        }
        int available = light.flux();
        for (int i = 0; i < left.size() && available > 0;) {
            var required = left.get(i);
            if (!required.accepts(light.band())) {
                i++;
            } else if (available < required.flux()) {
                left.set(i, required.withFlux(required.flux() - available));
                return;
            } else {
                available -= required.flux();
                left.remove(i);
            }
        }
    }

    @Override
    public List<Object> getContents() {
        var beam = port.beam();
        return beam == null ? List.of() : List.of(beam.light());
    }

    @Override
    public double getTotalContentAmount() {
        var beam = port.beam();
        return beam == null ? 0 : beam.light().flux();
    }

    @Override
    public RecipeCapability<OpticalFlux> getCapability() {
        return OpticalRecipeCapability.CAP;
    }
}
