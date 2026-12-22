package org.leodreamer.sftcore.client.gui.dimension;

import org.leodreamer.sftcore.common.dimension.PersonalDimensionSettings;
import org.leodreamer.sftcore.common.dimension.SkySettings;
import org.leodreamer.sftcore.common.dimension.SkySettings.Daylight;
import org.leodreamer.sftcore.common.dimension.platform.PlatformPreset;
import org.leodreamer.sftcore.common.dimension.platform.PlatformTile;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.Util;
import net.minecraft.util.Mth;

import java.util.EnumMap;

import javax.annotation.ParametersAreNonnullByDefault;

/** Shared by the two viewports of one portal editor. Only the preset and sky settings leave the client. */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
final class PlatformView implements AutoCloseable {

    private static final long CYCLE_MILLIS = 36_000;
    private final EnumMap<PlatformPreset, PreviewCamera> cameras = new EnumMap<>(PlatformPreset.class);
    private final EnumMap<PlatformPreset, PreviewCamera> overviews = new EnumMap<>(PlatformPreset.class);
    final PlatformRenderer renderer = new PlatformRenderer();
    PlatformPreset preset = PersonalDimensionSettings.DEFAULT.platform();
    Daylight daylight = SkySettings.DEFAULT.daylight();
    int color = SkySettings.DEFAULT.color();
    boolean boundaries;
    boolean cutaway;
    private long start = Util.getMillis();
    private float phase = 0.17f;

    void select(PlatformPreset preset) {
        this.preset = preset;
        cutaway = false;
        if (preset == PlatformPreset.VOID) {
            boundaries = false;
        }
    }

    PlatformTile tile() {
        return preset.tile();
    }

    PreviewCamera camera() {
        return (boundaries ? overviews : cameras)
            .computeIfAbsent(preset, key -> PreviewCamera.initial(key, boundaries));
    }

    void reset() {
        (boundaries ? overviews : cameras).remove(preset);
    }

    float phase() {
        return switch (daylight) {
            case SUN -> 0.45f;
            case MOON -> Mth.PI + 0.45f;
            case CYCLE -> phase + Math.max(0L, Util.getMillis() - start) % CYCLE_MILLIS * Mth.TWO_PI / CYCLE_MILLIS;
        };
    }

    void scrub(float delta) {
        phase = Mth.positiveModulo(phase() + delta, Mth.TWO_PI);
        daylight = Daylight.CYCLE;
        start = Util.getMillis() + 1800;
    }

    @Override
    public void close() {
        renderer.close();
    }
}
