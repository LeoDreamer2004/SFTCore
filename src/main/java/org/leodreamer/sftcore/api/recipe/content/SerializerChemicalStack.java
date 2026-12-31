package org.leodreamer.sftcore.api.recipe.content;

import com.gregtechceu.gtceu.api.recipe.content.Content;
import com.gregtechceu.gtceu.api.recipe.content.IContentSerializer;

import com.mojang.serialization.Codec;
import mekanism.api.chemical.ChemicalStack;

public class SerializerChemicalStack implements IContentSerializer<ChemicalStack> {

    public static final SerializerChemicalStack INSTANCE = new SerializerChemicalStack();

    @Override
    public ChemicalStack of(Object value) {
        // GTM's recipe viewer passes the whole entry, while recipe builders pass the stack itself.
        var ingredient = value instanceof Content entry ? entry.content() : value;
        if (ingredient instanceof ChemicalStack stack) {
            return stack.copy();
        }
        throw new IllegalArgumentException("Cannot convert object to ChemicalStack: " + ingredient);
    }

    @Override
    public ChemicalStack defaultValue() {
        return ChemicalStack.EMPTY;
    }

    @Override
    public Class<ChemicalStack> contentClass() {
        return ChemicalStack.class;
    }

    @Override
    public Codec<ChemicalStack> codec() {
        return ChemicalStack.OPTIONAL_CODEC;
    }
}
