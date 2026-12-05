package org.leodreamer.sftcore.integration.ae2.sync;

import org.leodreamer.sftcore.SFTCore;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.function.Function;

public final class SFTPacketHandler {

    private static final String PROTOCOL_VERSION = "1";
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
        SFTCore.id("network"), () -> PROTOCOL_VERSION, PROTOCOL_VERSION::equals, PROTOCOL_VERSION::equals
    );

    private SFTPacketHandler() {}

    public static void init() {
        register(0, AvailableGTMachinesPacket.class, AvailableGTMachinesPacket::new, NetworkDirection.PLAY_TO_CLIENT);
        register(1, PromptSyncPacket.class, PromptSyncPacket::new, NetworkDirection.PLAY_TO_CLIENT);
        register(2, PickBlockAERequestPacket.class, PickBlockAERequestPacket::new, NetworkDirection.PLAY_TO_SERVER);
    }

    private static <T extends Packet> void register(
        int id, Class<T> type, Function<FriendlyByteBuf, T> decoder, NetworkDirection direction
    ) {
        CHANNEL.messageBuilder(type, id, direction)
            .encoder(Packet::encode)
            .decoder(decoder)
            .consumerMainThread((packet, context) -> packet.handle(context.get()))
            .add();
    }

    public static void sendToPlayer(Player player, Packet packet) {
        if (player instanceof ServerPlayer serverPlayer) {
            CHANNEL.send(PacketDistributor.PLAYER.with(() -> serverPlayer), packet);
        }
    }

    public static void sendToServer(Packet packet) {
        CHANNEL.sendToServer(packet);
    }

    public interface Packet {

        void encode(FriendlyByteBuf stream);

        void handle(NetworkEvent.Context context);
    }
}
