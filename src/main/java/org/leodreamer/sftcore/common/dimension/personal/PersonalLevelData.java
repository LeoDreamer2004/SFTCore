package org.leodreamer.sftcore.common.dimension.personal;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.storage.DerivedLevelData;
import net.minecraft.world.level.storage.WorldData;

import java.util.function.Supplier;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
final class PersonalLevelData extends DerivedLevelData {

    private final Supplier<SkySettings> sky;

    PersonalLevelData(WorldData worldData, Supplier<SkySettings> sky) {
        super(worldData, worldData.overworldData());
        this.sky = sky;
    }

    @Override
    public BlockPos getSpawnPos() {
        return PersonalDimensions.ARRIVAL;
    }

    @Override
    public long getDayTime() {
        return switch (sky.get().daylight()) {
            case SUN -> 6000L;
            case MOON -> 18000L;
            case CYCLE -> super.getDayTime();
        };
    }

    @Override
    public float getDayTimePerTick() {
        return sky.get().daylight() == SkySettings.Daylight.CYCLE ? super.getDayTimePerTick() : 0;
    }

    @Override
    public float getDayTimeFraction() {
        return sky.get().daylight() == SkySettings.Daylight.CYCLE ? super.getDayTimeFraction() : 0;
    }

    @Override
    public boolean isRaining() {
        return false;
    }

    @Override
    public boolean isThundering() {
        return false;
    }
}
