package org.leodreamer.sftcore.common.machine.multiblock.space;

import org.leodreamer.sftcore.common.data.SFTBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;

import org.jetbrains.annotations.Nullable;

import static org.leodreamer.sftcore.common.machine.multiblock.space.CelestialGateMachine.*;

/** The gate fixes the ground endpoint. A return trip also pins the exact BACK display in space. */
record GateTravel(GateAddress address, ResourceKey<Level> destination, @Nullable BlockPos display, GateChunks chunks) {

    static void depart(ServerPlayer player, CelestialGateMachine gate) {
        var address = GateAddress.of(gate);
        if (address == null || !SpaceRoutes.canUse(gate, player)) {
            player.displayClientMessage(Component.translatable(NO_GATE), true);
            return;
        }
        if (!gate.checkTravel(player, true)) {
            return;
        }
        var data = GateChunks.teamData(player);
        if (data == null || !address.belongsTo(data.getTeam().getId())) {
            player.displayClientMessage(Component.translatable(GateChunks.UNAVAILABLE), true);
            return;
        }
        var chunks = GateChunks.inspect(data, address);
        if (chunks.denial() != null) {
            player.displayClientMessage(Component.translatable(chunks.denial()), true);
        } else if (chunks.loads().isEmpty()) {
            gate.travelToSpace(player, address);
        } else {
            GateConfirmation.ask(player, new GateTravel(address, gate.targetDimension(), null, chunks));
        }
    }

    static void returnToGround(ServerPlayer player, BlockPos display) {
        if (!validDisplay(player, display)) {
            player.displayClientMessage(Component.translatable(NO_GATE), true);
            return;
        }
        var target = player.level().dimension();
        var data = GateChunks.teamData(player);
        if (data == null) {
            player.displayClientMessage(Component.translatable(GateChunks.UNAVAILABLE), true);
            return;
        }

        // An online, already force-loaded gate always wins, even if another gate was found first.
        String failure = NO_GATE;
        GateTravel candidate = null;
        boolean candidateLoaded = false;
        for (var address : GateAddress.returns(player)) {
            var level = player.serverLevel().getServer().getLevel(address.gate().dimension());
            if (level == null) {
                continue;
            }
            var chunks = GateChunks.inspect(data, address);
            if (chunks.denial() != null) {
                failure = chunks.denial();
                continue;
            }
            boolean resident = address.loaded(level);
            if (resident || chunks.loads().isEmpty()) {
                var gate = address.resolve(level);
                if (gate == null || gate.targetDimension() != target) {
                    continue;
                }
                if (!gate.online()) {
                    if (NO_GATE.equals(failure)) {
                        failure = NO_FIELD;
                    }
                    continue;
                }
                if (chunks.loads().isEmpty()) {
                    if (gate.arrive(player)) {
                        return;
                    }
                    failure = NO_LANDING;
                    continue;
                }
            }
            if (
                candidate == null || resident && !candidateLoaded ||
                    resident == candidateLoaded && chunks.costsLessThan(candidate.chunks)
            ) {
                candidate = new GateTravel(address, target, display.immutable(), chunks);
                candidateLoaded = resident;
            }
        }
        if (candidate != null) {
            GateConfirmation.ask(player, candidate);
        } else {
            player.displayClientMessage(Component.translatable(failure), true);
        }
    }

    private boolean stillAtEntry(ServerPlayer player) {
        var level = player.serverLevel();
        if (display != null) {
            return level.dimension() == destination && validDisplay(player, display);
        }
        var origin = address.gate();
        return level.dimension() == origin.dimension() && level.isLoaded(origin.pos()) &&
            player.getInBlockState().is(SFTBlocks.CAPTURE_FIELD.get()) && !CrewRocketEntity.inFlight(player) &&
            level.getBlockEntity(origin.pos()) instanceof CelestialGateMachine gate &&
            gate.getDefaultPatternState().getCache().containsKey(player.blockPosition().asLong()) &&
            SpaceRoutes.canUse(gate, player);
    }

    void resume(ServerPlayer player) {
        var data = GateChunks.teamData(player);
        if (
            data == null || !chunks.team().equals(data.getTeam().getId()) ||
                !address.belongsTo(chunks.team()) || !stillAtEntry(player)
        ) {
            player.displayClientMessage(Component.translatable(GateConfirmation.EXPIRED), true);
            return;
        }
        var current = GateChunks.inspect(data, address);
        if (current.denial() != null || !chunks.covers(current)) {
            String reason = current.denial() == null ? GateConfirmation.EXPIRED : current.denial();
            player.displayClientMessage(Component.translatable(reason), true);
            return;
        }

        // Only now may a return trip read unloaded ground chunks. Verify the saved address before spending quota.
        var level = player.serverLevel().getServer().getLevel(address.gate().dimension());
        var gate = level == null ? null : address.resolve(level);
        if (gate == null || gate.targetDimension() != destination) {
            player.displayClientMessage(Component.translatable(NO_GATE), true);
            return;
        }
        if (!gate.checkTravel(player, display == null)) {
            return;
        }
        if (!current.loads().isEmpty()) {
            var failure = current.apply(player, data);
            if (failure != null) {
                player.displayClientMessage(failure, true);
                return;
            }
        }
        if (display == null) {
            gate.travelToSpace(player, address);
        } else if (!gate.arrive(player)) {
            player.displayClientMessage(Component.translatable(NO_LANDING), true);
        }
    }
}
