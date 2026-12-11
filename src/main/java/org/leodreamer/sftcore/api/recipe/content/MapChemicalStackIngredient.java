package org.leodreamer.sftcore.api.recipe.content;

import com.gregtechceu.gtceu.api.recipe.lookup.ingredient.AbstractMapIngredient;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.resources.ResourceLocation;

import mekanism.api.MekanismAPI;
import mekanism.api.chemical.Chemical;
import org.jetbrains.annotations.Nullable;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class MapChemicalStackIngredient extends AbstractMapIngredient {

    private final ResourceLocation chemicalId;

    public MapChemicalStackIngredient(Chemical chemical) {
        this.chemicalId = MekanismAPI.CHEMICAL_REGISTRY.getKey(chemical);
    }

    @Override
    protected int hash() {
        return chemicalId.hashCode();
    }

    @Override
    public boolean equals(@Nullable Object obj) {
        if (!super.equals(obj)) {
            return false;
        }
        return obj instanceof MapChemicalStackIngredient other && chemicalId.equals(other.chemicalId);
    }

    @Override
    public String toString() {
        return "MapChemicalStackIngredient{" + chemicalId + "}";
    }
}
