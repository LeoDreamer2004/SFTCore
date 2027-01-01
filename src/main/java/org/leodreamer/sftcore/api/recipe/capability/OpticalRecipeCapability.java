package org.leodreamer.sftcore.api.recipe.capability;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.api.optics.OpticalBand;
import org.leodreamer.sftcore.api.optics.OpticalFlux;
import org.leodreamer.sftcore.api.recipe.content.SerializerOpticalFlux;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.capability.recipe.IRecipeCapabilityHolder;
import com.gregtechceu.gtceu.api.capability.recipe.RecipeCapability;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.content.ContentModifier;

@DataGenScanned
public final class OpticalRecipeCapability extends RecipeCapability<OpticalFlux> {

    @RegisterLanguage("Optical Flux")
    private static final String NAME = "recipe_capability.sftcore.optical_flux";

    public static final OpticalRecipeCapability CAP = new OpticalRecipeCapability();

    private OpticalRecipeCapability() {
        super(SFTCore.id("optical_flux"), 0xFF7DD3FC, false, 5, SerializerOpticalFlux.INSTANCE);
    }

    @Override
    public OpticalFlux copyInner(OpticalFlux content) {
        return content;
    }

    @Override
    public OpticalFlux copyWithModifier(OpticalFlux content, ContentModifier modifier) {
        return content.withFlux(modifier.apply(content.flux()));
    }

    @Override
    public boolean isRecipeSearchFilter() {
        return true;
    }

    @Override
    public int getMaxParallelByInput(IRecipeCapabilityHolder holder, GTRecipe recipe, int limit, boolean tick) {
        var demands = tick ? recipe.getTickInputContents(this) : recipe.getInputContents(this);
        int bands = OpticalBand.values().length;
        var available = new long[bands];
        var exact = new long[bands];
        var minimum = new long[bands];
        for (var handler : holder.getCapabilitiesFlat(IO.IN, this)) {
            for (var object : handler.getContents()) {
                var light = of(object);
                available[light.band().ordinal()] += light.flux();
            }
        }
        for (var entry : demands) {
            var light = of(entry.content());
            var target = light.minimum() ? minimum : exact;
            target[light.band().ordinal()] += light.flux();
        }
        // Exact requests reserve their own band. Every suffix must also cover all minimum
        // requests at or above that frequency, without spending the same beam twice.
        long total = 0;
        long required = 0;
        for (int i = bands - 1; i >= 0; i--) {
            if (exact[i] > 0) {
                limit = (int) Math.min(limit, available[i] / exact[i]);
            }
            total += available[i];
            required += exact[i] + minimum[i];
            if (required > 0) {
                limit = (int) Math.min(limit, total / required);
            }
        }
        return limit;
    }
}
