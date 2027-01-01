package org.leodreamer.sftcore.api.optics;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.StringRepresentable;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.Locale;

/** A beam has one exact band. Only a recipe input may specify a lower bound instead. */
@DataGenScanned
public record OpticalFlux(OpticalBand band, int flux, boolean minimum) {

    public static final int SOURCE_FLUX = 64;

    public static final Codec<OpticalFlux> CODEC = RecordCodecBuilder.create(
        instance -> instance.group(
            StringRepresentable.fromEnum(OpticalBand::values).fieldOf("band").forGetter(OpticalFlux::band),
            Codec.intRange(1, Integer.MAX_VALUE).fieldOf("flux").forGetter(OpticalFlux::flux),
            Codec.BOOL.optionalFieldOf("minimum", false).forGetter(OpticalFlux::minimum)
        ).apply(instance, OpticalFlux::new)
    );

    @RegisterLanguage("Optical input: %s")
    public static final String INPUT = "sftcore.optics.input";
    @RegisterLanguage("Optical output: %s")
    public static final String OUTPUT = "sftcore.optics.output";
    @RegisterLanguage("%1$s Φ %2$s (%3$s)")
    private static final String DISPLAY = "sftcore.optics.flux";
    @RegisterLanguage("%1$s Φ ≥ %2$s (%3$s)")
    private static final String MINIMUM = "sftcore.optics.minimum";

    public OpticalFlux {
        if (flux < 1) {
            throw new IllegalArgumentException("Optical flux must be positive");
        }
    }

    public OpticalFlux(OpticalBand band, int flux) {
        this(band, flux, false);
    }

    public boolean accepts(OpticalBand supplied) {
        return band == supplied || minimum && supplied.ordinal() > band.ordinal();
    }

    public long watts() {
        return band.wattsPerFlux() * flux;
    }

    public OpticalFlux withFlux(int amount) {
        return new OpticalFlux(band, amount, minimum);
    }

    public String power() {
        long watts = watts();
        return watts < 1_000_000 ? watts / 1_000 + " kW" :
            String.format(Locale.ROOT, "%.2f MW", watts / 1_000_000.0);
    }

    public MutableComponent display() {
        return Component.translatable(minimum ? MINIMUM : DISPLAY, flux, band.label(), power());
    }

    public MutableComponent displayForPanel() {
        return Component.translatable(minimum ? MINIMUM : DISPLAY, flux, band.panelLabel(), power());
    }
}
