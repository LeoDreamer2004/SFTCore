package org.leodreamer.sftcore.client.gui.dimension;

import org.leodreamer.sftcore.common.data.SFTDimensions;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.language.I18n;

import dev.ftb.mods.ftbteams.api.FTBTeamsAPI;
import dev.ftb.mods.ftbteams.api.client.KnownClientPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public final class PersonalDimensionNames {

    private static final String PREFIX = SFTDimensions.PERSONAL_DIMENSION_NAME;

    private PersonalDimensionNames() {}

    /** ResourceLocation.toLanguageKey keeps the slash, Util.makeDescriptionId replaces it with a dot. */
    public static @Nullable UUID owner(String key) {
        if (key.length() != PREFIX.length() + 1 + 36 || !key.startsWith(PREFIX)) {
            return null;
        }
        char separator = key.charAt(PREFIX.length());
        if (separator != '/' && separator != '.') {
            return null;
        }
        try {
            return UUID.fromString(key.substring(PREFIX.length() + 1));
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    public static String translate(UUID owner) {
        String name = playerName(owner);
        return I18n.get(
            SFTDimensions.OWNED_DIMENSION_NAME, name.isBlank() ? I18n.get(SFTDimensions.UNKNOWN_OWNER) : name
        );
    }

    private static String playerName(UUID owner) {
        var connection = Minecraft.getInstance().getConnection();
        if (connection == null) {
            return "";
        }
        var info = connection.getPlayerInfo(owner);
        if (info != null) {
            return info.getProfile().getName();
        }
        // FTB Teams syncs the last known player names, including offline owners in a party.
        var teams = FTBTeamsAPI.api();
        return teams.isClientManagerLoaded() ?
            teams.getClientManager().getKnownPlayer(owner).map(KnownClientPlayer::name).orElse("") : "";
    }
}
