package org.leodreamer.sftcore.common.dimension.space;

import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Arrays;

import static org.leodreamer.sftcore.common.data.SFTBlocks.*;
import static org.leodreamer.sftcore.common.dimension.space.TerrainNoise.ramp;

/** Impact basins have a common spill level. The local insolation determines what fills them. */
final class MercuryTerrain implements PlanetTerrain {

    private static final int BASIN_Y = LANDING_Y - 5;
    private static final int CELL_SIZE = 160;

    private final TerrainNoise noise;

    MercuryTerrain(long seed) {
        noise = new TerrainNoise(seed);
    }

    @Override
    public int fill(int x, int z, BlockState[] column) {
        double night = MercuryEnvironment.nightFactor(x);
        double relief = TerrainNoise.relief(x, z);
        double extreme = ramp(0.25, 0.5, Math.abs(night - 0.5));
        double strata = noise.sample(x, z, 52);
        double rubble = noise.sample(x, z, 13);
        double detail = noise.sample(x, z, 5);
        double mesa = ramp(22, 64, Math.abs(x)) * ramp(0.21, 0.84, noise.sample(x, z, 124) + 0.19 * strata);
        double ground = LANDING_Y + relief * (2.1 * noise.sample(x, z, 177) + 0.8 * strata +
            extreme * (mesa * (17 + 3 * rubble) + 3 * strata + 1.4 * rubble + 0.6 * detail));

        // A rising ring separates each lake from the surrounding relief, including across chunk borders.
        double radius = craterRadius(x, z, strata, rubble);
        if (radius < 1.4) {
            double floor = BASIN_Y - 6 + 2 * rubble + detail;
            double rim = LANDING_Y + 7 + 3 * strata + 2 * rubble;
            double crater = Mth.lerp(ramp(0.36, 0.95, radius), floor, rim);
            ground = Mth.lerp(extreme * (1 - ramp(0.95, 1.4, radius)), ground, crater);
        }

        int y = (int) Math.round(ground);
        // Weathering breaks up the biome edges, but never cuts through a lake.
        double drift = ramp(0.86, 1.4, radius) * (5 * strata + 2.5 * rubble + detail);
        var zone = MercuryEnvironment.zone(x + drift);
        var rock = switch (zone) {
            case DAY -> VITRIFIED_BASALT;
            case TWILIGHT -> TWILIGHT_BASALT;
            case NIGHT -> MIDNIGHT_BASALT;
        };
        column[0] = Blocks.BEDROCK.defaultBlockState();
        Arrays.fill(column, 1, y + 1, rock.get().defaultBlockState());

        if (zone == MercuryEnvironment.Zone.DAY) {
            double vein = noise.sample(x, z, 31) + 0.25 * detail;
            if (vein > 0.35) {
                int seam = 52 + (int) (7 * strata + 3 * rubble);
                Arrays.fill(column, seam, seam + (vein > 0.75 ? 2 : 1), MANTLE_ORE.get().defaultBlockState());
            }
            if (radius < 0.86 && y <= BASIN_Y) {
                Arrays.fill(column, y, BASIN_Y + 1, MELT_CRUST.get().defaultBlockState());
                return BASIN_Y;
            }
            if (vein > 0.68 && radius < 1.2) {
                column[y] = MANTLE_ORE.get().defaultBlockState();
            } else if (rubble + detail * 0.33 < 0.18 && radius > 0.82) {
                Arrays.fill(column, y - 1, y + 1, SCORCHED_REGOLITH.get().defaultBlockState());
            }
        } else if (zone == MercuryEnvironment.Zone.NIGHT) {
            if (radius < 0.86 && y <= BASIN_Y) {
                Arrays.fill(column, y - 1, y + 1, POLAR_WATER_ICE.get().defaultBlockState());
                Arrays.fill(
                    column, y + 1, BASIN_Y + 1, LIQUID_NITROGEN.getSource().defaultFluidState().createLegacyBlock()
                );
                return BASIN_Y;
            }
            // Let the shore ice taper into patches of hoarfrost instead of striping every ledge in white.
            double frost = strata + 0.3 * rubble + 0.16 * detail;
            if ((y <= BASIN_Y + 2 && radius < 0.86) || frost > 0.82) {
                Arrays.fill(column, y - 1, y + 1, POLAR_WATER_ICE.get().defaultBlockState());
            } else if (radius < 0.83 || rubble + 0.25 * detail > 0.16 || frost > 0.55) {
                column[y] = RIMED_BASALT.get().defaultBlockState();
            }
        }
        return y;
    }

    private double craterRadius(int x, int z, double strata, double rubble) {
        int cx = Math.floorDiv(x, CELL_SIZE) * CELL_SIZE + CELL_SIZE / 2;
        int cz = Math.floorDiv(z + CELL_SIZE / 2, CELL_SIZE) * CELL_SIZE;
        // The first two polar basins lie on the east-west approach from the landing site.
        boolean first = Math.abs(cx) == CELL_SIZE / 2 && cz == 0;
        double dx = x - cx - (first ? 0 : noise.sample(cx, cz, 83) * 21);
        double dz = z - cz - (first ? 0 : noise.sample(cx, cz, 67) * 21);
        double width = first ? 37 : 26 + 11 * noise.sample(cx, cz, 89);
        return (Math.sqrt(dx * dx + dz * dz) + 3 * strata + rubble) / width;
    }
}
