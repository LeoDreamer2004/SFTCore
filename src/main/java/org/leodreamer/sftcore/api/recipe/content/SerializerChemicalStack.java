package org.leodreamer.sftcore.api.recipe.content;

import com.gregtechceu.gtceu.api.recipe.content.IContentSerializer;

import com.mojang.serialization.Codec;
import mekanism.api.chemical.ChemicalStack;

public class SerializerChemicalStack implements IContentSerializer<ChemicalStack> {

    public static final SerializerChemicalStack INSTANCE = new SerializerChemicalStack();

    @Override
    public ChemicalStack of(Object o) {
        if (o instanceof ChemicalStack stack) {
            return stack.copy();
        }
        throw new IllegalArgumentException("Cannot convert object to ChemicalStack: " + o);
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
