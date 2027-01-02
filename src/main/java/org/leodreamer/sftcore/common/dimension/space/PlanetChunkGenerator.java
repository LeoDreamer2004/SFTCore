package org.leodreamer.sftcore.common.dimension.space;

import org.leodreamer.sftcore.SFTCore;

import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.world.level.levelgen.structure.StructureSet;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import java.util.stream.Stream;

@EventBusSubscriber(modid = SFTCore.MOD_ID)
public final class PlanetChunkGenerator extends ChunkGenerator {

    private static final MapCodec<PlanetChunkGenerator> PLANET_CODEC = RecordCodecBuilder.mapCodec(
        instance -> instance.group(
            StringRepresentable.fromEnum(SpaceDestination::values).fieldOf("planet")
                .forGetter(generator -> generator.planet),
            BiomeSource.CODEC.fieldOf("biome_source").forGetter(ChunkGenerator::getBiomeSource)
        ).apply(instance, PlanetChunkGenerator::new)
    );

    private final SpaceDestination planet;
    private final Function<RandomState, PlanetTerrain> terrain;

    private PlanetChunkGenerator(SpaceDestination planet, BiomeSource biomes) {
        super(biomes);
        this.planet = planet;
        // One immutable noise field per world, shared by chunk workers and height queries.
        terrain = Util.memoize(
            random -> planet.terrain(
                random.getOrCreateRandomFactory(planet.dimension().location()).at(0, 0, 0).nextLong()
            )
        );
    }

    @SubscribeEvent
    public static void register(RegisterEvent event) {
        event.register(Registries.CHUNK_GENERATOR, SFTCore.id("planet"), () -> PLANET_CODEC);
        event.register(Registries.BIOME_SOURCE, SFTCore.id("mercury"), () -> MercuryBiomeSource.MERCURY_CODEC);
    }

    @Override
    protected MapCodec<PlanetChunkGenerator> codec() {
        return PLANET_CODEC;
    }

    @Override
    public ChunkGeneratorStructureState createState(HolderLookup<StructureSet> lookup, RandomState random, long seed) {
        return ChunkGeneratorStructureState.createForFlat(random, seed, biomeSource, Stream.empty());
    }

    @Override
    public CompletableFuture<ChunkAccess> fillFromNoise(
        Blender blender, RandomState random, StructureManager structures, ChunkAccess chunk
    ) {
        var origin = chunk.getPos();
        if (planet == SpaceDestination.ORBIT && !OrbitPlatform.intersects(origin)) {
            return CompletableFuture.completedFuture(chunk);
        }
        var field = terrain.apply(random);
        var column = new BlockState[getGenDepth()];
        var floor = chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.OCEAN_FLOOR_WG);
        var surface = chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.WORLD_SURFACE_WG);
        var pos = new BlockPos.MutableBlockPos();
        for (int z = 0; z < 16; z++) {
            for (int x = 0; x < 16; x++) {
                int worldX = origin.getBlockX(x);
                int worldZ = origin.getBlockZ(z);
                int top = field.fill(worldX, worldZ, column);
                if (top < 0) {
                    continue;
                }
                for (int y = 0; y <= top; y++) {
                    var state = column[y];
                    if (!state.isAir()) {
                        chunk.setBlockState(pos.set(worldX, y, worldZ), state, false);
                    }
                }
                surface.update(x, top, z, column[top]);
                int bottom = highest(column, top, Heightmap.Types.OCEAN_FLOOR_WG);
                if (bottom >= 0) {
                    floor.update(x, bottom, z, column[bottom]);
                }
            }
        }
        return CompletableFuture.completedFuture(chunk);
    }

    private static int highest(BlockState[] column, int top, Heightmap.Types type) {
        while (top >= 0 && !type.isOpaque().test(column[top])) {
            top--;
        }
        return top;
    }

    @Override
    public int getBaseHeight(int x, int z, Heightmap.Types type, LevelHeightAccessor level, RandomState random) {
        var column = new BlockState[getGenDepth()];
        int top = terrain.apply(random).fill(x, z, column);
        return highest(column, top, type) + 1;
    }

    @Override
    public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor level, RandomState random) {
        var column = new BlockState[getGenDepth()];
        int top = terrain.apply(random).fill(x, z, column);
        return new NoiseColumn(0, Arrays.copyOf(column, top + 1));
    }

    @Override
    public int getSpawnHeight(LevelHeightAccessor level) {
        return PlanetTerrain.LANDING_Y + 1;
    }

    @Override
    public int getMinY() {
        return 0;
    }

    @Override
    public int getGenDepth() {
        return 384;
    }

    @Override
    public int getSeaLevel() {
        return 0;
    }

    // Geology, lakes and decorations are resolved from the same column, never across chunk boundaries.
    @Override
    public void applyCarvers(
        WorldGenRegion level, long seed, RandomState random, BiomeManager biomes, StructureManager structures,
        ChunkAccess chunk, GenerationStep.Carving step
    ) {}

    @Override
    public void buildSurface(
        WorldGenRegion level, StructureManager structures, RandomState random, ChunkAccess chunk
    ) {}

    @Override
    public void applyBiomeDecoration(WorldGenLevel level, ChunkAccess chunk, StructureManager structures) {}

    @Override
    public void spawnOriginalMobs(WorldGenRegion level) {}

    @Override
    public void addDebugScreenInfo(List<String> info, RandomState random, BlockPos pos) {}
}
