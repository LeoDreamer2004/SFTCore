package org.leodreamer.sftcore.integration.gregtech;

import com.gregtechceu.gtceu.common.blockentity.CableBlockEntity;
import com.gregtechceu.gtceu.common.data.GTSoundEntries;
import com.gregtechceu.gtceu.utils.GTUtil;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;

import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.WeakHashMap;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class BareWireEffects {

    // A long line starts conducting all at once. Limit effects per observer, not per network.
    private static final Map<ServerPlayer, BareWireEffects> OBSERVERS = new WeakHashMap<>();
    private long nextSpark;
    private long nextSound;

    private BareWireEffects() {}

    public static void play(ServerLevel level, CableBlockEntity cable, long now) {
        var pos = cable.getBlockPos();
        for (var player : level.players()) {
            double distanceSqr = pos.distToCenterSqr(player.position());
            if (distanceSqr > 16 * 16) {
                continue;
            }
            var effects = OBSERVERS.computeIfAbsent(player, ignored -> new BareWireEffects());
            boolean audible = distanceSqr <= 8 * 8 && now >= effects.nextSound;
            if (!audible && now < effects.nextSpark) {
                continue;
            }
            var face = exposedFace(cable, player);
            if (face == null) {
                continue;
            }
            effects.nextSpark = now + 5;
            double offset = cable.getPipeType().getThickness() / 2 + 0.04;
            double x = pos.getX() + 0.5 + face.getStepX() * offset;
            double y = pos.getY() + 0.5 + face.getStepY() * offset;
            double z = pos.getZ() + 0.5 + face.getStepZ() * offset;
            level.sendParticles(player, ParticleTypes.ELECTRIC_SPARK, false, x, y, z, 5, 0.05, 0.05, 0.05, 0.22);
            if (audible) {
                effects.nextSound = now + 80;
                var sound = GTSoundEntries.ARC.get().getMainEvent();
                player.connection.send(
                    new ClientboundSoundPacket(
                        BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound), SoundSource.BLOCKS, x, y, z,
                        0.3F, 1.7F + level.random.nextFloat() * 0.25F, level.random.nextLong()
                    )
                );
            }
        }
    }

    private static @Nullable Direction exposedFace(CableBlockEntity cable, ServerPlayer player) {
        var pos = cable.getBlockPos();
        double dx = player.getX() - pos.getX() - 0.5;
        double dy = player.getEyeY() - pos.getY() - 0.5;
        double dz = player.getZ() - pos.getZ() - 0.5;
        Direction best = null;
        double bestScore = Double.NEGATIVE_INFINITY;
        for (var side : GTUtil.DIRECTIONS) {
            double score = dx * side.getStepX() + dy * side.getStepY() + dz * side.getStepZ();
            if (
                score > bestScore && !cable.isConnected(side) && cable.getCoverContainer().getCoverAtSide(side) == null
            ) {
                bestScore = score;
                best = side;
            }
        }
        return best;
    }
}
