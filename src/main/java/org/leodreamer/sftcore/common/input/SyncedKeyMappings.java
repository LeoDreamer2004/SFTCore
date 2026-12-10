package org.leodreamer.sftcore.common.input;

import org.leodreamer.sftcore.SFTCore;

import com.gregtechceu.gtceu.utils.input.SyncedKeyMapping;

import com.mojang.blaze3d.platform.InputConstants;
import net.neoforged.neoforge.client.settings.KeyConflictContext;

public final class SyncedKeyMappings {

    public static final SyncedKeyMapping OPEN_WET = SyncedKeyMapping
        .createConfigurable("sftcore.key", KeyConflictContext.IN_GAME, InputConstants.UNKNOWN.getValue(), SFTCore.NAME);

    private SyncedKeyMappings() {}

    public static void init() {}
}
