package org.leodreamer.sftcore.api.recipe.content;

import org.leodreamer.sftcore.api.optics.OpticalBand;
import org.leodreamer.sftcore.api.optics.OpticalFlux;

import com.gregtechceu.gtceu.api.recipe.lookup.ingredient.AbstractMapIngredient;

import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/** Index by band, just as GT indexes an item independently of its stack size. */
public final class MapOpticalIngredient extends AbstractMapIngredient {

    private final OpticalBand band;

    private MapOpticalIngredient(OpticalBand band) {
        this.band = band;
    }

    public static List<AbstractMapIngredient> keys(OpticalFlux light) {
        var result = new ArrayList<AbstractMapIngredient>();
        for (var band : OpticalBand.values()) {
            if (light.accepts(band)) {
                result.add(new MapOpticalIngredient(band));
            }
        }
        return result;
    }

    @Override
    protected int hash() {
        return band.hashCode();
    }

    @Override
    public boolean equals(@Nullable Object other) {
        return other instanceof MapOpticalIngredient key && key.band == band;
    }
}
