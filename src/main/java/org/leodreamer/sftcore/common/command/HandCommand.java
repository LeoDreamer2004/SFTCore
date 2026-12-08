package org.leodreamer.sftcore.common.command;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.network.chat.Component;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.JsonOps;

@DataGenScanned
public class HandCommand {

    @RegisterLanguage("Hand item: ")
    private static final String ITEM = "commands.sftcore.hand.item";

    @RegisterLanguage("Components: ")
    private static final String COMPONENTS = "commands.sftcore.hand.components";

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public static LiteralArgumentBuilder<CommandSourceStack> builder() {
        return Commands.literal("hand")
            .then(
                Commands.argument("prettyPrint", BoolArgumentType.bool()).executes(
                    context -> {
                        boolean prettyPrint = BoolArgumentType.getBool(context, "prettyPrint");
                        return executeHandCommand(context.getSource(), prettyPrint);
                    }
                )
            )
            .executes(
                context -> executeHandCommand(context.getSource(), true)
            );
    }

    private static int executeHandCommand(CommandSourceStack context, boolean pretty) throws CommandSyntaxException {
        var player = context.getPlayerOrException();
        var itemStack = player.getMainHandItem();
        context.sendSystemMessage(Component.translatable(ITEM).append(itemStack.getHoverName().getString()));

        context.sendSystemMessage(Component.translatable(COMPONENTS));
        var ops = player.registryAccess().createSerializationContext(JsonOps.INSTANCE);
        var data = DataComponentPatch.CODEC.encodeStart(ops, itemStack.getComponentsPatch()).getOrThrow();
        context.sendSystemMessage(Component.literal(pretty ? GSON.toJson(data) : data.toString()));
        return 1;
    }
}
