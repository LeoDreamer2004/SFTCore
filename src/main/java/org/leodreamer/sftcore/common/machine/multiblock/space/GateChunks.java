package org.leodreamer.sftcore.common.machine.multiblock.space;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;

import com.gregtechceu.gtceu.utils.GTUtil;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;

import dev.ftb.mods.ftbchunks.api.ChunkTeamData;
import dev.ftb.mods.ftbchunks.api.FTBChunksAPI;
import dev.ftb.mods.ftbchunks.net.SendGeneralDataPacket;
import dev.ftb.mods.ftblibrary.math.ChunkDimPos;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/** Only the ground controllers count. A claim and a force-load use separate team allowances. */
@DataGenScanned
record GateChunks(UUID team, List<ChunkDimPos> claims, List<ChunkDimPos> loads, @Nullable String denial) {

    @RegisterLanguage("Unable to check your team's claimed chunks")
    static final String UNAVAILABLE = "gui.sftcore.space.gate.chunks.unavailable";
    @RegisterLanguage("Another team owns a required chunk")
    private static final String FOREIGN = "gui.sftcore.space.gate.chunks.foreign";
    @RegisterLanguage("Your team has too few claims left")
    private static final String CLAIM_LIMIT = "gui.sftcore.space.gate.chunks.claim_limit";
    @RegisterLanguage("Your team has too few force loads left")
    private static final String LOAD_LIMIT = "gui.sftcore.space.gate.chunks.load_limit";
    @RegisterLanguage(
        "Both the uplink and the gate must stay loaded for the round trip.\n%s  %s\nNew team claims: %s    New force loads: %s"
    )
    private static final String MESSAGE = "gui.sftcore.space.gate.chunks.message";

    static @Nullable ChunkTeamData teamData(ServerPlayer player) {
        var api = FTBChunksAPI.api();
        if (!api.isManagerLoaded()) {
            return null;
        }
        var data = api.getManager().getOrCreateData(player);
        return data != null && data.isTeamMember(player.getUUID()) ? data : null;
    }

    static GateChunks inspect(ChunkTeamData data, GateAddress address) {
        var team = data.getTeam().getId();
        var dimension = address.gate().dimension();
        var gate = new ChunkDimPos(dimension, new ChunkPos(address.gate().pos()));
        var uplink = new ChunkDimPos(dimension, new ChunkPos(address.uplink()));
        var claims = new ArrayList<ChunkDimPos>(2);
        var loads = new ArrayList<ChunkDimPos>(2);
        for (var pos : gate.equals(uplink) ? List.of(gate) : List.of(gate, uplink)) {
            var chunk = data.getManager().getChunk(pos);
            if (chunk == null) {
                claims.add(pos);
            } else if (chunk.getTeamData() != data) {
                // FTB also permits cross-team edits in singleplayer. Never take over another team's chunk.
                return new GateChunks(team, List.of(), List.of(), FOREIGN);
            } else if (chunk.isForceLoaded()) {
                continue;
            }
            loads.add(pos);
        }
        String denial = null;
        if (!data.getTeam().isServerTeam()) {
            if (!claims.isEmpty() && claims.size() + data.getClaimedChunks().size() > data.getMaxClaimChunks()) {
                denial = CLAIM_LIMIT;
            } else if (
                !loads.isEmpty() && loads.size() + data.getForceLoadedChunks().size() > data.getMaxForceLoadChunks()
            ) {
                denial = LOAD_LIMIT;
            }
        }
        return new GateChunks(team, List.copyOf(claims), List.copyOf(loads), denial);
    }

    Component message() {
        String positions = loads.stream().map(pos -> pos.chunkPos().toString()).collect(Collectors.joining("  "));
        var dimension = loads.getFirst().dimension();
        var world = dimension == Level.OVERWORLD ? Component.translatable("flat_world_preset.minecraft.overworld") :
            GTUtil.getDimensionName(dimension);
        return Component.translatable(MESSAGE, world, positions, claims.size(), loads.size());
    }

    boolean costsLessThan(GateChunks other) {
        return loads.size() < other.loads.size() ||
            loads.size() == other.loads.size() && claims.size() < other.claims.size();
    }

    boolean covers(GateChunks current) {
        return team.equals(current.team) && claims.containsAll(current.claims) && loads.containsAll(current.loads);
    }

    /** Use the player's normal FTB operations so that dimension rules and event vetoes still apply. */
    @Nullable
    Component apply(ServerPlayer player, ChunkTeamData data) {
        if (denial != null || !team.equals(data.getTeam().getId())) {
            return Component.translatable(denial == null ? UNAVAILABLE : denial);
        }
        var source = player.createCommandSourceStack();
        var claimed = new ArrayList<ChunkDimPos>(2);
        var loaded = new ArrayList<ChunkDimPos>(2);
        boolean completed = false;
        try {
            for (var pos : claims) {
                var result = data.claim(source, pos, false);
                if (!result.isSuccess()) {
                    return result.getMessage();
                }
                claimed.add(pos);
            }
            for (var pos : loads) {
                var chunk = data.getManager().getChunk(pos);
                if (chunk == null || chunk.getTeamData() != data) {
                    return Component.translatable(FOREIGN);
                }
                var result = data.forceLoad(source, pos, false, false);
                if (!result.isSuccess()) {
                    return result.getMessage();
                }
                loaded.add(pos);
            }
            completed = true;
            return null;
        } finally {
            if (!completed) {
                // A veto on the second chunk must not undo an existing team claim or leave half the route loaded.
                for (var pos : loaded.reversed()) {
                    data.unForceLoad(source, pos, false, false);
                }
                for (var pos : claimed.reversed()) {
                    data.unclaim(source, pos, false, false);
                }
            }
            SendGeneralDataPacket.send(data, data.getTeam().getOnlineMembers());
        }
    }
}
