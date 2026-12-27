package org.leodreamer.sftcore.common.item.mekterminal.api;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;

public record BuildContext(
    ServerLevel level,
    Player player,
    BlockPos origin
) {}
