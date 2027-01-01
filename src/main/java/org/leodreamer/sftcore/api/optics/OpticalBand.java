package org.leodreamer.sftcore.api.optics;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;

import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;

@DataGenScanned
@Getter
@RequiredArgsConstructor
public enum OpticalBand implements StringRepresentable {

    IR(1064, 0xD93838, 0xB91C1C),
    VIS(532, 0x2EE67A, 0x15803D),
    NUV(355, 0xA855F7, 0x7E22CE),
    DUV(193, 0x6366F1, 0x4338CA),
    EUV(13.5, 0x7DD3FC, 0x0369A1),
    SXR(1, 0xE2E8F0, 0x475569);

    @RegisterLanguage("Infrared")
    private static final String INFRARED = "sftcore.optics.band.ir";
    @RegisterLanguage("Visible green")
    private static final String GREEN = "sftcore.optics.band.vis";
    @RegisterLanguage("Near ultraviolet")
    private static final String NEAR_UV = "sftcore.optics.band.nuv";
    @RegisterLanguage("Deep ultraviolet")
    private static final String DEEP_UV = "sftcore.optics.band.duv";
    @RegisterLanguage("Extreme ultraviolet")
    private static final String EXTREME_UV = "sftcore.optics.band.euv";
    @RegisterLanguage("Soft X-rays")
    private static final String SOFT_X_RAYS = "sftcore.optics.band.sxr";
    @RegisterLanguage("%1$s (%2$s nm)")
    private static final String WAVELENGTH = "sftcore.optics.wavelength";

    private final double wavelengthNm;
    private final int color;
    private final int panelColor;

    public Component label() {
        return Component.literal(name()).withColor(color);
    }

    public Component panelLabel() {
        return Component.literal(name()).withColor(panelColor);
    }

    public Component description() {
        String key = switch (this) {
            case IR -> INFRARED;
            case VIS -> GREEN;
            case NUV -> NEAR_UV;
            case DUV -> DEEP_UV;
            case EUV -> EXTREME_UV;
            case SXR -> SOFT_X_RAYS;
        };
        String nm = BigDecimal.valueOf(wavelengthNm).stripTrailingZeros().toPlainString();
        return Component.translatable(
            WAVELENGTH, Component.translatable(key).withColor(color), this == SXR ? "~" + nm : nm
        );
    }

    public int maxRange() {
        return 32 << ordinal();
    }

    public long wattsPerFlux() {
        return 16_000L << (2 * ordinal());
    }

    @Override
    public String getSerializedName() {
        return name();
    }
}
