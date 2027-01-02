package org.leodreamer.sftcore.common.machine.multiblock.magnetic;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;

/** Excitation and recipe windows use hundredths of a tesla. Only the spatial field is floating point. */
public record MagneticField(BlockPos center, int excitation, boolean shim, boolean bypass) {

    public static final int RADIUS = 12;
    public static final int HALF_HEIGHT = 7;
    public static final int MAX_TESLA = 12;
    static final int UNITS_PER_TESLA = 100;
    public static final int FULL = MAX_TESLA * UNITS_PER_TESLA;
    private static final int SAMPLE_OFFSET = 2;
    private static final double MIN_GRADIENT = 0.57; // T/block, reached at radius 7 on direct helium
    private static final float[][] RADIAL = { profile(1), profile(3) };

    public static int toUnits(double tesla) {
        return fieldUnits(Mth.clamp(tesla, 0, MAX_TESLA));
    }

    /** Recipe bounds and natural fields are not limited by a magnetic hall's rated current. */
    public static int fieldUnits(double tesla) {
        return Math.toIntExact(Math.round(tesla * UNITS_PER_TESLA));
    }

    public static double toTesla(int units) {
        return (double) units / UNITS_PER_TESLA;
    }

    public static String formatTesla(int units) {
        return units % UNITS_PER_TESLA == 0 ? Integer.toString(units / UNITS_PER_TESLA) :
            Double.toString(toTesla(units));
    }

    public float tesla() {
        return (float) toTesla(excitation);
    }

    // Smooth the transition from the flat core to the return yoke. Only two winding geometries exist.
    private static float[] profile(int coreRadius) {
        var values = new float[2 * RADIUS * RADIUS + 1];
        for (int i = 0; i < values.length; i++) {
            double t = Mth.clamp((Math.sqrt(i) - coreRadius) / RADIUS, 0, 1);
            values[i] = (float) (1 - 0.8 * t * t * (3 - 2 * t));
        }
        return values;
    }

    public boolean contains(BlockPos pos) {
        return Math.abs(pos.getX() - center.getX()) <= RADIUS && Math.abs(pos.getZ() - center.getZ()) <= RADIUS &&
            Math.abs(pos.getY() - center.getY()) <= HALF_HEIGHT;
    }

    public float strength(BlockPos pos) {
        if (!contains(pos)) {
            return 0;
        }
        return strength(pos.getX() - center.getX(), pos.getY() - center.getY(), pos.getZ() - center.getZ(), tesla());
    }

    private float strength(int x, int y, int z, float excitation) {
        return excitation * RADIAL[shim ? 1 : 0][x * x + z * z] * (1 - 0.0006f * y * y);
    }

    /** The recipe window applies to the excitation. Six probes around the workpiece determine local quality. */
    public boolean qualifies(BlockPos focus, FieldProfile profile, int min, int max) {
        if (!contains(focus)) {
            return false;
        }
        return bypass ||
            excitation > 0 && excitation >= min && excitation <= max && matchesProfile(focus, profile, excitation);
    }

    /** Minimum excitation in the requested window, or zero when the recipe cannot run here. */
    int minimumExcitation(BlockPos focus, FieldProfile profile, int min, int max) {
        int low = Math.max(1, min);
        int high = Math.min(max, FULL);
        if (low > high || !contains(focus)) {
            return 0;
        }
        if (matchesProfile(focus, profile, low)) {
            return low;
        }
        // Uniformity is scale invariant. The gradient grows monotonically with excitation.
        if (profile == FieldProfile.UNIFORM || !matchesProfile(focus, profile, high)) {
            return 0;
        }
        while (low + 1 < high) {
            int mid = (low + high) / 2;
            if (matchesProfile(focus, profile, mid)) {
                high = mid;
            } else {
                low = mid;
            }
        }
        return high;
    }

    private boolean matchesProfile(BlockPos focus, FieldProfile profile, int units) {
        if (profile == FieldProfile.ANY) {
            return true;
        }
        int x = focus.getX() - center.getX();
        int y = focus.getY() - center.getY();
        int z = focus.getZ() - center.getZ();
        int d = SAMPLE_OFFSET;
        if (Math.abs(x) + d > RADIUS || Math.abs(z) + d > RADIUS || Math.abs(y) + d > HALF_HEIGHT) {
            return false;
        }
        float scale = profile == FieldProfile.UNIFORM ? 1 : (float) toTesla(units);
        float east = strength(x + d, y, z, scale);
        float west = strength(x - d, y, z, scale);
        float top = strength(x, y + d, z, scale);
        float bottom = strength(x, y - d, z, scale);
        float south = strength(x, y, z + d, scale);
        float north = strength(x, y, z - d, scale);
        if (profile == FieldProfile.GRADIENT) {
            float dx = east - west;
            float dy = top - bottom;
            float dz = south - north;
            return dx * dx + dy * dy + dz * dz >= Mth.square(2 * d * MIN_GRADIENT);
        }
        float high = Math.max(Math.max(east, west), Math.max(Math.max(top, bottom), Math.max(south, north)));
        float low = Math.min(Math.min(east, west), Math.min(Math.min(top, bottom), Math.min(south, north)));
        return high - low <= (east + west + top + bottom + south + north) * (0.15f / 6);
    }
}
