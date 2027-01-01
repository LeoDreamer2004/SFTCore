package org.leodreamer.sftcore.api.recipe.content;

import org.leodreamer.sftcore.api.optics.OpticalBand;
import org.leodreamer.sftcore.api.optics.OpticalFlux;

import com.gregtechceu.gtceu.api.recipe.content.IContentSerializer;

import com.mojang.serialization.Codec;

public enum SerializerOpticalFlux implements IContentSerializer<OpticalFlux> {

    INSTANCE;

    @Override
    public OpticalFlux of(Object object) {
        return (OpticalFlux) object;
    }

    @Override
    public OpticalFlux defaultValue() {
        return new OpticalFlux(OpticalBand.IR, 1);
    }

    @Override
    public Class<OpticalFlux> contentClass() {
        return OpticalFlux.class;
    }

    @Override
    public Codec<OpticalFlux> codec() {
        return OpticalFlux.CODEC;
    }
}
