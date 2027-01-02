package org.leodreamer.sftcore.common.dimension.space;

import net.minecraft.util.Mth;

/** Solar longitude is fixed in world space. East is the day side, west is the night side. */
public final class MercuryEnvironment {

    public static final int DAY_X = 96;
    public static final int NIGHT_X = -DAY_X;

    private MercuryEnvironment() {}

    public static double nightFactor(double worldX) {
        return Mth.clamp((worldX - DAY_X) / (NIGHT_X - DAY_X), 0.0, 1.0);
    }

    public static Zone zone(double worldX) {
        double u = nightFactor(worldX);
        if (u < 0.25) {
            return Zone.DAY;
        }
        return u > 0.75 ? Zone.NIGHT : Zone.TWILIGHT;
    }

    public enum Zone {
        DAY,
        TWILIGHT,
        NIGHT
    }
}
