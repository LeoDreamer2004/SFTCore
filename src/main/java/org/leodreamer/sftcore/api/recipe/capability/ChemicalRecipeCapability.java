package org.leodreamer.sftcore.api.recipe.capability;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.api.recipe.content.SerializerChemicalStack;

import com.gregtechceu.gtceu.api.capability.recipe.RecipeCapability;
import com.gregtechceu.gtceu.api.recipe.content.ContentModifier;

import net.minecraft.MethodsReturnNonnullByDefault;

import mekanism.api.chemical.ChemicalStack;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
public class ChemicalRecipeCapability extends RecipeCapability<ChemicalStack> {

    @RegisterLanguage("Chemical")
    private static final String NAME = "recipe_capability.sftcore.chemical";

    public static final ChemicalRecipeCapability CAP = new ChemicalRecipeCapability();

    protected ChemicalRecipeCapability() {
        super(SFTCore.id("chemical"), 0xFF00D7C8, true, 20, SerializerChemicalStack.INSTANCE);
    }

    @Override
    public ChemicalStack copyInner(ChemicalStack content) {
        return content.copy();
    }

    @Override
    public ChemicalStack copyWithModifier(ChemicalStack content, ContentModifier modifier) {
        if (content.isEmpty()) {
            return ChemicalStack.EMPTY;
        }

        long amount = modifier.apply(content.getAmount());
        return amount <= 0 ? ChemicalStack.EMPTY : content.copyWithAmount(amount);
    }

    @Override
    public boolean isRecipeSearchFilter() {
        return true;
    }

    @Override
    public boolean shouldBypassDistinct() {
        return false;
    }
}
