package org.leodreamer.sftcore.common.dimension.space;

import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Arrays;

import static org.leodreamer.sftcore.common.data.SFTBlocks.*;
import static org.leodreamer.sftcore.common.dimension.space.EuropaPlumes.VENT_Y;
import static org.leodreamer.sftcore.common.dimension.space.TerrainNoise.ramp;

/** A folded ice shelf cut by long tidal faults and local pressure vents. */
final class EuropaTerrain implements PlanetTerrain {

    private static final int FAULT_SPACING = 189;

    private final TerrainNoise noise;
    private final double firstFault;

    EuropaTerrain(long seed) {
        noise = new TerrainNoise(seed);
        firstFault = faultCoordinate(0, 56);
    }

    private double faultCoordinate(int x, int z) {
        return z - 0.28 * x + 12 * noise.sample(x, z, 151) + 2.7 * noise.sample(x, z, 34);
    }

    @Override
    public int fill(int x, int z, BlockState[] column) {
        double broad = noise.sample(x, z, 104);
        double rubble = noise.sample(x, z, 18);
        double detail = noise.sample(x, z, 6);
        double relief = TerrainNoise.relief(x, z);
        double fault = faultCoordinate(x, z) - firstFault;
        double distance = Math.abs(fault - FAULT_SPACING * Math.rint(fault / FAULT_SPACING));
        double width = 6 + 2.6 * broad + rubble;
        double edge = distance - width;
        double ridge = 1 - ramp(6, 23, edge);
        double shelf = LANDING_Y + 1.6 * broad + 0.65 * rubble + ridge * (6 + 4 * rubble + 2 * detail);
        double floor = 49 + 2.6 * broad + 1.5 * detail;
        double ground = Mth.lerp(ramp(0, 7, edge), floor, shelf);

        var field = EuropaPlumes.fieldAt(x, z);
        double vent = Double.POSITIVE_INFINITY;
        if (field != null) {
            double radius = Math.sqrt(field.mainVent().distToLowCornerSqr(x, VENT_Y, z));
            for (var pos : field.vents()) {
                vent = Math.min(vent, pos.distToLowCornerSqr(x, VENT_Y, z));
            }
            vent = Math.sqrt(vent);
            // Fade completely before reaching the outer edge of the 48-block pressure unit.
            double basin = VENT_Y + Math.max(0, radius - 11) + 0.9 * rubble;
            ground = Mth.lerp(ramp(15, 23, radius), basin, ground);
            ground = Mth.lerp(ramp(2.5, 5, vent), VENT_Y + (vent < 1.5 ? 0 : 1), ground);
        }

        int y = (int) Math.round(Mth.lerp(relief, LANDING_Y, ground));
        fillShelf(column, y, distance, broad, rubble);
        if (relief < 0.1) {
            column[y] = PRESSURE_ICE.get().defaultBlockState();
            return y;
        }
        if (vent < 2.5) {
            if (vent == 0) {
                column[y] = OCEAN_FISSURE.get().defaultBlockState();
            } else {
                column[y] = (vent < 1.5 ? DEEP_ICE : FROZEN_SALT).get().defaultBlockState();
            }
            return y;
        }
        if (y < 56) {
            column[y] = (distance < 1.5 + detail ? OCEAN_FISSURE : DEEP_ICE).get().defaultBlockState();
            return y;
        }
        if (y < 66) {
            return y;
        }

        // Hairline mineral seams cross the ice plain. The broken shoulders carry most of the breccia.
        double seam = Math.abs(noise.sample(x, z, 84) + 0.12 * rubble);
        if (seam < 0.045 && detail > -0.45) {
            column[y] = LINEA_ICE.get().defaultBlockState();
        } else if (detail + 0.48 * rubble > 0.94 || vent < 3.7) {
            column[y] = FROZEN_SALT.get().defaultBlockState();
        } else if (rubble + 0.75 * ridge > 0.66 || y < 75) {
            column[y] = ICE_BRECCIA.get().defaultBlockState();
        }

        if (detail > 0.52 && (seam < 0.08 || vent < 5)) {
            column[++y] = SALT_BLOOM.get().defaultBlockState();
        } else if (detail < -0.67 && (ridge > 0.28 || rubble > 0.41)) {
            column[++y] = ICE_SPIRES.get().defaultBlockState();
        }
        return y;
    }

    private static void fillShelf(BlockState[] column, int top, double distance, double broad, double rubble) {
        column[0] = Blocks.BEDROCK.defaultBlockState();
        Arrays.fill(column, 1, top + 1, PRESSURE_ICE.get().defaultBlockState());

        // Sediments follow the folds rather than the eroded surface, exposing continuous bands in the walls.
        int fold = (int) Math.round(2.5 * broad + rubble);
        if (distance < 30 + 4 * rubble) {
            Arrays.fill(column, 40, Math.min(top + 1, 66 + fold), DEEP_ICE.get().defaultBlockState());
        }
        if (top >= 57 + fold) {
            Arrays.fill(column, 57 + fold, Math.min(top + 1, 61 + fold), BRINE_STRATA.get().defaultBlockState());
        }
        if (top >= 69 + fold) {
            Arrays.fill(column, 69 + fold, Math.min(top + 1, 72 + fold), ICE_BRECCIA.get().defaultBlockState());
        }
    }
}
