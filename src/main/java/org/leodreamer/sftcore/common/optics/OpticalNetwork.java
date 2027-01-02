package org.leodreamer.sftcore.common.optics;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.common.machine.multiblock.part.OpticalPortMachine;
import org.leodreamer.sftcore.common.machine.simple.CreativeLightSourceMachine;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Objects;

/**
 * Coalesce edits until block entities and their neighbours have finished loading. Only a changed
 * signal invalidates the next axial neighbours. A broken line therefore clears its downstream
 * cache even when its source has already disappeared. No chunk tickets or idle pipe tickers.
 */
@EventBusSubscriber(modid = SFTCore.MOD_ID)
public final class OpticalNetwork {

    private static final Map<ServerLevel, LinkedHashSet<BlockPos>> PENDING = new IdentityHashMap<>();

    private OpticalNetwork() {}

    public static void changed(@Nullable Level level, BlockPos pos, Direction.Axis axis) {
        if (level instanceof ServerLevel server) {
            var pending = PENDING.computeIfAbsent(server, ignored -> new LinkedHashSet<>());
            pending.add(pos.immutable());
            pending.add(pos.relative(axis, -1));
            pending.add(pos.relative(axis, 1));
        }
    }

    @SubscribeEvent
    public static void unload(LevelEvent.Unload event) {
        if (event.getLevel() instanceof ServerLevel server) {
            PENDING.remove(server);
        }
    }

    @SubscribeEvent
    public static void flush(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        var pending = PENDING.get(level);
        if (pending == null) {
            return;
        }
        // Keep a feedback inlet dark until this wave settles. Two powered mergers feeding one
        // another could otherwise keep alternating between their local and combined beams.
        var feedback = new HashSet<BlockPos>();
        while (!pending.isEmpty()) {
            var pos = pending.removeFirst();
            if (!level.isLoaded(pos)) {
                continue;
            }
            var node = level.getBlockEntity(pos);
            if (node == null || node.isRemoved()) {
                continue;
            }
            if (node instanceof OpticalConduit conduit) {
                var axis = conduit.axis();
                var positive = Direction.fromAxisAndDirection(axis, Direction.AxisDirection.POSITIVE);
                var beam = incoming(level, pos, positive);
                if (beam == null || beam.remaining() == 0) {
                    beam = incoming(level, pos, positive.getOpposite());
                }
                var next = beam == null ? null : beam.advance();
                if (!Objects.equals(conduit.beam(), next)) {
                    conduit.accept(next);
                    pending.add(pos.relative(axis, -1));
                    pending.add(pos.relative(axis, 1));
                }
            } else if (node instanceof OpticalPortMachine port && port.isInput() && !feedback.contains(pos)) {
                var beam = incoming(level, pos, port.getFrontFacing().getOpposite());
                if (beam != null && beam.visited().stream().anyMatch(port::hasController)) {
                    feedback.add(pos);
                    beam = null;
                }
                port.receive(beam);
            }
        }
        PENDING.remove(level);
    }

    private static @Nullable OpticalBeam incoming(ServerLevel level, BlockPos pos, Direction direction) {
        var previous = pos.relative(direction.getOpposite());
        if (!level.isLoaded(previous)) {
            return null;
        }
        var node = level.getBlockEntity(previous);
        if (node == null || node.isRemoved()) {
            return null;
        }
        var beam = switch (node) {
            case OpticalConduit conduit -> conduit.beam();
            case CreativeLightSourceMachine source -> source.beam();
            case OpticalPortMachine port when !port.isInput() -> port.beam();
            default -> null;
        };
        return beam != null && beam.direction() == direction ? beam : null;
    }
}
