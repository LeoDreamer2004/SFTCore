package org.leodreamer.sftcore.common.dimension.space;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.common.data.SFTBlocks;
import org.leodreamer.sftcore.common.data.SFTDimensions;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;
import java.util.function.Consumer;

@EventBusSubscriber(modid = SFTCore.MOD_ID)
public final class EuropaPlumes {

    public static final SimpleParticleType ICE_PLUME = new SimpleParticleType(false);
    public static final int VENT_Y = 68;

    private static final int REGION_CHUNKS = 13;
    private static final int JITTER = REGION_CHUNKS / 2 - 2;
    private static final int JET_HEIGHT = 5;
    private static final LoadingCache<Long, Field> FIELDS = CacheBuilder.newBuilder().maximumSize(64)
        .build(CacheLoader.from(EuropaPlumes::createField));

    private EuropaPlumes() {}

    @SubscribeEvent
    public static void register(RegisterEvent event) {
        event.register(Registries.PARTICLE_TYPE, SFTCore.id("ice_plume"), () -> ICE_PLUME);
    }

    private static int region(int block) {
        return Math.floorDiv((block >> 4) + REGION_CHUNKS / 2, REGION_CHUNKS);
    }

    // The layout is independent of chunk load order and can be reconstructed without sending the world seed.
    private static Field createField(long key) {
        var cell = new ChunkPos(key);
        var random = new SplittableRandom(key);
        var center = key == 0 ? new ChunkPos(2, 0) : new ChunkPos(
            cell.x * REGION_CHUNKS + random.nextInt(-JITTER, JITTER + 1),
            cell.z * REGION_CHUNKS + random.nextInt(-JITTER, JITTER + 1)
        );
        var main = center.getMiddleBlockPosition(VENT_Y);
        var vents = new ArrayList<BlockPos>(4);
        vents.add(main);
        int count = random.nextInt(2, 4);
        double rotation = random.nextDouble(Math.TAU);
        for (int i = 0; i < count; i++) {
            double angle = rotation + i * Math.TAU / count + random.nextDouble(-0.4, 0.4);
            double radius = random.nextDouble(9.5, 12.5);
            int dx = (int) Math.round(Math.cos(angle) * radius);
            int dz = (int) Math.round(Math.sin(angle) * radius);
            vents.add(main.offset(dx, 0, dz));
        }
        return new Field(center, vents);
    }

    /** Exactly the nine chunks centered on the main vent share one pressure unit. */
    @Nullable
    public static Field fieldAt(int x, int z) {
        var field = FIELDS.getUnchecked(ChunkPos.asLong(region(x), region(z)));
        return field.center().getChessboardDistance(x >> 4, z >> 4) <= 1 ? field : null;
    }

    /** Visits candidate fields without consulting the world or loading their chunks. */
    public static void forEachNearby(BlockPos pos, int radius, Consumer<Field> visitor) {
        int endX = region(pos.getX() + radius);
        int endZ = region(pos.getZ() + radius);
        for (int x = region(pos.getX() - radius); x <= endX; x++) {
            for (int z = region(pos.getZ() - radius); z <= endZ; z++) {
                visitor.accept(FIELDS.getUnchecked(ChunkPos.asLong(x, z)));
            }
        }
    }

    public enum VentStatus {
        UNLOADED,
        MISSING,
        BLOCKED,
        ACTIVE
    }

    /** Use center as the persistent key for a collector, not the individual vent position. */
    public record Field(ChunkPos center, List<BlockPos> vents) {

        public Field {
            vents = List.copyOf(vents);
        }

        public BlockPos mainVent() {
            return vents.getFirst();
        }

        /** All vents breathe together, with a different phase for each field. */
        public float pressure(long gameTime) {
            return 0.9F + 0.1F * Mth.sin(Math.floorMod(gameTime + center.hashCode(), 200) * Mth.TWO_PI / 200);
        }

        public VentStatus status(Level level, BlockPos vent) {
            if (level.dimension() != SFTDimensions.EUROPA || !vents.contains(vent)) {
                return VentStatus.MISSING;
            }
            if (!level.isLoaded(vent)) {
                return VentStatus.UNLOADED;
            }
            if (!level.getBlockState(vent).is(SFTBlocks.OCEAN_FISSURE.get())) {
                return VentStatus.MISSING;
            }
            var pos = vent.mutable();
            for (int i = 1; i <= JET_HEIGHT; i++) {
                if (!level.isEmptyBlock(pos.setY(VENT_Y + i))) {
                    return VentStatus.BLOCKED;
                }
            }
            return VentStatus.ACTIVE;
        }
    }

    @SubscribeEvent
    public static void liftPlayer(PlayerTickEvent.Post event) {
        if (
            !(event.getEntity() instanceof ServerPlayer player) || player.level().dimension() != SFTDimensions.EUROPA ||
                player.getY() < VENT_Y + 1 || player.getY() > VENT_Y + JET_HEIGHT ||
                player.isSpectator() || player.isPassenger() || player.getAbilities().flying
        ) {
            return;
        }
        var field = fieldAt(player.getBlockX(), player.getBlockZ());
        if (field == null) {
            return;
        }
        for (var vent : field.vents()) {
            double dx = player.getX() - (vent.getX() + 0.5);
            double dz = player.getZ() - (vent.getZ() + 0.5);
            if (dx * dx + dz * dz > 1 || field.status(player.level(), vent) != VentStatus.ACTIVE) {
                continue;
            }
            player.resetFallDistance();
            var velocity = player.getDeltaMovement();
            if (velocity.y < 0.8) {
                // Match the ice plume's height under Europa's reduced gravity.
                double boost = vent.equals(field.mainVent()) ? 1.28 : 1.05;
                player.setDeltaMovement(velocity.x, boost * field.pressure(player.level().getGameTime()), velocity.z);
                player.hurtMarked = true;
            }
            return;
        }
    }
}
