package org.leodreamer.sftcore.common.dimension.space;

import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.stream.Stream;

final class MercuryBiomeSource extends BiomeSource {

    static final MapCodec<MercuryBiomeSource> MERCURY_CODEC = RecordCodecBuilder.mapCodec(
        instance -> instance.group(
            Biome.CODEC.fieldOf("day").forGetter(source -> source.day),
            Biome.CODEC.fieldOf("twilight").forGetter(source -> source.twilight),
            Biome.CODEC.fieldOf("night").forGetter(source -> source.night)
        ).apply(instance, MercuryBiomeSource::new)
    );

    private final Holder<Biome> day;
    private final Holder<Biome> twilight;
    private final Holder<Biome> night;

    private MercuryBiomeSource(Holder<Biome> day, Holder<Biome> twilight, Holder<Biome> night) {
        this.day = day;
        this.twilight = twilight;
        this.night = night;
    }

    @Override
    protected MapCodec<MercuryBiomeSource> codec() {
        return MERCURY_CODEC;
    }

    @Override
    protected Stream<Holder<Biome>> collectPossibleBiomes() {
        return Stream.of(day, twilight, night);
    }

    @Override
    public Holder<Biome> getNoiseBiome(int x, int y, int z, Climate.Sampler sampler) {
        return switch (MercuryEnvironment.zone(QuartPos.toBlock(x))) {
            case DAY -> day;
            case TWILIGHT -> twilight;
            case NIGHT -> night;
        };
    }
}
