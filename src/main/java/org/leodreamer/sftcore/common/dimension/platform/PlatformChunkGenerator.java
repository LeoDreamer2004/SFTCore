package org.leodreamer.sftcore.common.dimension.platform;

import org.leodreamer.sftcore.SFTCore;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.FlatLevelSource;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorSettings;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

import javax.annotation.ParametersAreNonnullByDefault;

/** Flat world without features or structures. Each chunk reads only its own 16 by 16 slice. */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@EventBusSubscriber(modid = SFTCore.MOD_ID)
public final class PlatformChunkGenerator extends FlatLevelSource {

    public static final int FLOOR_Y = 79;

    private static final MapCodec<PlatformChunkGenerator> PLATFORM_CODEC = RecordCodecBuilder.mapCodec(
        instance -> instance.group(
            Biome.CODEC.fieldOf("biome").forGetter(generator -> generator.settings().getBiome()),
            PlatformPreset.CODEC.fieldOf("platform").forGetter(generator -> generator.preset)
        ).apply(instance, PlatformChunkGenerator::new)
    );

    private final PlatformPreset preset;
    private final PlatformTile tile;

    public PlatformChunkGenerator(Holder<Biome> biome, PlatformPreset preset) {
        super(new FlatLevelGeneratorSettings(Optional.of(HolderSet.direct()), biome, List.of()));
        this.preset = preset;
        this.tile = preset.tile();
    }

    @SubscribeEvent
    public static void register(RegisterEvent event) {
        event.register(Registries.CHUNK_GENERATOR, SFTCore.id("platform"), () -> PLATFORM_CODEC);
    }

    @Override
    protected MapCodec<? extends ChunkGenerator> codec() {
        return PLATFORM_CODEC;
    }

    @Override
    public int getGenDepth() {
        return 512;
    }

    @Override
    public int getSpawnHeight(LevelHeightAccessor level) {
        return FLOOR_Y + 1;
    }

    private boolean outsidePlatform(int x, int z) {
        return preset == PlatformPreset.VOID && (x < 0 || z < 0 || x >= tile.size() || z >= tile.size());
    }

    @Override
    public CompletableFuture<ChunkAccess> fillFromNoise(
        Blender blender, RandomState randomState, StructureManager structureManager, ChunkAccess chunk
    ) {
        int x0 = chunk.getPos().getMinBlockX();
        int z0 = chunk.getPos().getMinBlockZ();
        if (outsidePlatform(x0, z0)) {
            return CompletableFuture.completedFuture(chunk);
        }

        // Tile edges coincide with chunk edges, so wrap just once, including for negative chunks.
        int startX = Math.floorMod(x0, tile.size());
        int startZ = Math.floorMod(z0, tile.size());
        var floor = chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.OCEAN_FLOOR_WG);
        var surface = chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.WORLD_SURFACE_WG);
        var pos = new BlockPos.MutableBlockPos();
        for (int y = tile.minY(); y <= tile.maxY(); y++) {
            int worldY = FLOOR_Y + y;
            for (int z = 0; z < 16; z++) {
                for (int x = 0; x < 16; x++) {
                    var state = tile.stateAt(startX + x, y, startZ + z);
                    if (!state.isAir()) {
                        chunk.setBlockState(pos.set(x0 + x, worldY, z0 + z), state, false);
                        floor.update(x, worldY, z, state);
                        surface.update(x, worldY, z, state);
                    }
                }
            }
        }
        return CompletableFuture.completedFuture(chunk);
    }

    @Override
    public int getBaseHeight(int x, int z, Heightmap.Types type, LevelHeightAccessor level, RandomState random) {
        if (!outsidePlatform(x, z)) {
            int localX = Math.floorMod(x, tile.size());
            int localZ = Math.floorMod(z, tile.size());
            for (int y = tile.maxY(); y >= tile.minY(); y--) {
                if (type.isOpaque().test(tile.stateAt(localX, y, localZ))) {
                    return FLOOR_Y + y + 1;
                }
            }
        }
        return level.getMinBuildHeight();
    }

    @Override
    public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor level, RandomState random) {
        if (outsidePlatform(x, z)) {
            return new NoiseColumn(level.getMinBuildHeight(), new BlockState[0]);
        }
        int localX = Math.floorMod(x, tile.size());
        int localZ = Math.floorMod(z, tile.size());
        var column = new BlockState[tile.maxY() - tile.minY() + 1];
        for (int i = 0; i < column.length; i++) {
            column[i] = tile.stateAt(localX, i + tile.minY(), localZ);
        }
        return new NoiseColumn(FLOOR_Y + tile.minY(), column);
    }
}
