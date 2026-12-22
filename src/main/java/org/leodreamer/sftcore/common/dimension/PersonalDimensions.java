package org.leodreamer.sftcore.common.dimension;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.common.data.SFTDimensions;
import org.leodreamer.sftcore.common.dimension.platform.PlatformChunkGenerator;
import org.leodreamer.sftcore.mixin.vanilla.MinecraftServerAccessor;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.progress.LoggerChunkProgressListener;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.border.BorderChangeListener;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.saveddata.SavedData;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.LevelEvent;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@EventBusSubscriber(modid = SFTCore.MOD_ID)
public final class PersonalDimensions extends SavedData {

    static final BlockPos ARRIVAL = new BlockPos(8, PlatformChunkGenerator.FLOOR_Y + 1, 8);
    private static final Codec<PersonalDimensions> CODEC = RecordCodecBuilder.create(
        instance -> instance.group(
            Codec.unboundedMap(UUIDUtil.STRING_CODEC, PersonalDimensionSettings.CODEC).fieldOf("worlds")
                .forGetter(data -> data.worlds),
            Codec.unboundedMap(UUIDUtil.STRING_CODEC, BlockPos.CODEC).fieldOf("entrances")
                .forGetter(data -> data.entrances)
        ).apply(instance, PersonalDimensions::new)
    );
    private static final Factory<PersonalDimensions> FACTORY = new Factory<>(
        () -> new PersonalDimensions(Map.of(), Map.of()),
        (tag, provider) -> CODEC.parse(NbtOps.INSTANCE, tag).getOrThrow()
    );

    private final Map<UUID, PersonalDimensionSettings> worlds;
    private final Map<UUID, BlockPos> entrances;

    private PersonalDimensions(Map<UUID, PersonalDimensionSettings> worlds, Map<UUID, BlockPos> entrances) {
        this.worlds = new HashMap<>(worlds);
        this.entrances = new HashMap<>(entrances);
    }

    static PersonalDimensions get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(FACTORY, "sftcore_personal_dimensions");
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider provider) {
        return (CompoundTag) CODEC.encodeStart(NbtOps.INSTANCE, this).getOrThrow();
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void restore(LevelEvent.Load event) {
        // Before prepareLevels restores forced chunks and before players can reconnect.
        if (event.getLevel() instanceof ServerLevel level && level.dimension() == Level.OVERWORLD) {
            var server = level.getServer();
            var data = get(server);
            data.worlds.keySet().forEach(owner -> data.getOrLoadLevel(server, owner));
        }
    }

    @Nullable
    PersonalDimensionSettings settings(UUID owner) {
        return worlds.get(owner);
    }

    void rememberEntrance(UUID visitor, BlockPos pos) {
        entrances.put(visitor, pos.immutable());
        setDirty();
    }

    @Nullable
    BlockPos entrance(UUID visitor) {
        return entrances.get(visitor);
    }

    void forgetEntrance(UUID visitor) {
        if (entrances.remove(visitor) != null) {
            setDirty();
        }
    }

    ServerLevel configure(ServerPlayer player, PersonalDimensionSettings settings) {
        var server = player.serverLevel().getServer();
        var owner = player.getUUID();
        var previous = worlds.put(owner, settings);
        var level = getOrLoadLevel(server, owner);
        if (settings.equals(previous)) {
            return level;
        }
        setDirty();
        if (previous == null) {
            PortalNetwork.announce(owner);
        } else {
            settings.sky().sync(level);
            level.updateSkyBrightness();
            ((MinecraftServerAccessor) server).sftcore$synchronizeTime(level);
        }
        return level;
    }

    @SuppressWarnings("deprecation")
    ServerLevel getOrLoadLevel(MinecraftServer server, UUID owner) {
        var key = SFTDimensions.personal(owner);
        var existing = server.getLevel(key);
        if (existing != null) {
            return existing;
        }
        var settings = worlds.get(owner);
        if (settings == null) {
            throw new IllegalStateException("Unknown personal dimension: " + owner);
        }

        var access = (MinecraftServerAccessor) server;
        var registries = server.registryAccess();
        var plains = registries.registryOrThrow(Registries.BIOME).getHolderOrThrow(Biomes.PLAINS);
        var type = registries.registryOrThrow(Registries.DIMENSION_TYPE).getHolderOrThrow(SFTDimensions.PERSONAL_TYPE);
        var stem = new LevelStem(type, new PlatformChunkGenerator(plains, settings.platform()));
        var world = server.getWorldData();
        var level = new ServerLevel(
            server, access.sftcore$executor(), access.sftcore$storageSource(),
            new PersonalLevelData(world, () -> worlds.get(owner).sky()), key, stem,
            LoggerChunkProgressListener.create(0),
            world.isDebugWorld(), BiomeManager.obfuscateSeed(world.worldGenOptions().seed()), List.of(), false,
            server.overworld().getRandomSequences()
        );
        var border = server.overworld().getWorldBorder();
        level.getWorldBorder().applySettings(border.createSettings());
        border.addListener(new BorderChangeListener.DelegateBorderChangeListener(level.getWorldBorder()));
        settings.sky().sync(level);

        // Like vanilla secondary levels, but without modifying the frozen data pack registry.
        server.forgeGetWorldMap().put(key, level);
        server.markWorldsDirty();
        NeoForge.EVENT_BUS.post(new LevelEvent.Load(level));
        return level;
    }
}
