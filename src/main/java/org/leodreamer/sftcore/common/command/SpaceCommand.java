package org.leodreamer.sftcore.common.command;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.common.dimension.space.SpaceDestination;
import org.leodreamer.sftcore.common.machine.multiblock.space.SpaceRoutes;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import java.util.Locale;

@DataGenScanned
final class SpaceCommand {

    @RegisterLanguage("No safe landing site")
    private static final String NO_LANDING = "commands.sftcore.space.no_landing";

    private SpaceCommand() {}

    static LiteralArgumentBuilder<CommandSourceStack> builder() {
        var command = Commands.literal("space").requires(source -> source.hasPermission(2));
        for (var destination : SpaceDestination.values()) {
            command.then(
                Commands.literal(destination.name().toLowerCase(Locale.ROOT))
                    .executes(context -> travel(context.getSource(), destination))
            );
        }
        return command;
    }

    private static int travel(CommandSourceStack source, SpaceDestination destination) throws CommandSyntaxException {
        var player = source.getPlayerOrException();
        var level = source.getServer().getLevel(destination.dimension());
        if (level == null) {
            source
                .sendFailure(Component.translatable("argument.dimension.invalid", destination.dimension().location()));
            return 0;
        }
        var target = SpaceRoutes.landing(player, level);
        if (target == null) {
            source.sendFailure(Component.translatable(NO_LANDING));
            return 0;
        }
        player.teleportTo(level, target.x, target.y, target.z, destination.yaw(), destination.pitch());
        player.setDeltaMovement(Vec3.ZERO);
        player.resetFallDistance();
        return 1;
    }
}
