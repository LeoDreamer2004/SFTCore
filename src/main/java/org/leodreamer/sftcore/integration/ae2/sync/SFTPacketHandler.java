package org.leodreamer.sftcore.integration.ae2.sync;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public final class SFTPacketHandler {

    private static final String PROTOCOL_VERSION = "1";

    private SFTPacketHandler() {}

    public static void register(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar(PROTOCOL_VERSION);
        registrar.playToClient(
            AvailableGTMachinesPacket.TYPE, AvailableGTMachinesPacket.STREAM_CODEC,
            (packet, context) -> SFTClientPacketHandler.handle(packet)
        );
        registrar.playToClient(
            PromptSyncPacket.TYPE, PromptSyncPacket.STREAM_CODEC,
            (packet, context) -> SFTClientPacketHandler.handle(packet)
        );
        registrar.playToServer(
            PickBlockAERequestPacket.TYPE, PickBlockAERequestPacket.STREAM_CODEC,
            PickBlockAERequestPacket::handle
        );
    }

    public static void sendToPlayer(Player player, CustomPacketPayload packet) {
        if (player instanceof ServerPlayer serverPlayer) {
            PacketDistributor.sendToPlayer(serverPlayer, packet);
        }
    }

    public static void sendToServer(CustomPacketPayload packet) {
        PacketDistributor.sendToServer(packet);
    }
}
