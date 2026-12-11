package org.leodreamer.sftcore.util;

import com.gregtechceu.gtceu.GTCEu;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import dev.ftb.mods.ftbteams.api.FTBTeamsAPI;
import dev.ftb.mods.ftbteams.api.Team;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public final class TeamUtils {

    private TeamUtils() {}

    @Nullable
    public static UUID getTeamUUID(@Nullable UUID playerUUID) {
        if (playerUUID != null && GTCEu.Mods.isFTBTeamsLoaded()) {
            var api = FTBTeamsAPI.api();
            if (api.isManagerLoaded()) {
                var team = api.getManager().getTeamForPlayerID(playerUUID);
                return team.map(Team::getTeamId).orElse(playerUUID);
            }
        }
        return playerUUID;
    }

    public static Component getName(Player player) {
        if (GTCEu.Mods.isFTBTeamsLoaded()) {
            var api = FTBTeamsAPI.api();
            if (api.isManagerLoaded()) {
                var team = api.getManager().getTeamForPlayerID(player.getUUID());
                if (team.isPresent()) {
                    return team.get().getName();
                }
            }
        }
        return player.getName();
    }

    public static Component getName(@Nullable Level level, @Nullable UUID playerUUID) {
        if (playerUUID != null && GTCEu.Mods.isFTBTeamsLoaded()) {
            var api = FTBTeamsAPI.api();
            if (api.isManagerLoaded()) {
                var team = api.getManager().getTeamForPlayerID(playerUUID);
                if (team.isPresent()) {
                    return team.get().getName();
                }
            }
        }
        var player = level != null && playerUUID != null ? level.getPlayerByUUID(playerUUID) : null;
        return player == null ? Component.literal(String.valueOf(playerUUID)) : player.getName();
    }

    public static boolean hasOwner(Level level, UUID playerUUID) {
        if (GTCEu.Mods.isFTBTeamsLoaded()) {
            var api = FTBTeamsAPI.api();
            if (api.isManagerLoaded() && api.getManager().getTeamForPlayerID(playerUUID).isPresent()) {
                return true;
            }
        }
        return level.getPlayerByUUID(playerUUID) != null;
    }
}
