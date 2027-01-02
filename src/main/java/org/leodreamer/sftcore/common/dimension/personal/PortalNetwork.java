package org.leodreamer.sftcore.common.dimension.personal;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.common.data.SFTDimensions;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.Minecraft;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

import java.util.UUID;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@EventBusSubscriber(modid = SFTCore.MOD_ID)
public final class PortalNetwork {

    private PortalNetwork() {}

    @SubscribeEvent
    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        // Login already advertises all existing dimension keys.
        event.registrar("1").playToClient(
            LevelAdded.TYPE, UUIDUtil.STREAM_CODEC.map(LevelAdded::new, LevelAdded::owner),
            (packet, context) -> {
                var connection = Minecraft.getInstance().getConnection();
                if (connection != null) {
                    connection.levels().add(SFTDimensions.personal(packet.owner()));
                }
            }
        );
    }

    static void announce(UUID owner) {
        PacketDistributor.sendToAllPlayers(new LevelAdded(owner));
    }

    private record LevelAdded(UUID owner) implements CustomPacketPayload {

        private static final Type<LevelAdded> TYPE = new Type<>(SFTCore.id("personal_dimension_added"));

        @Override
        public Type<LevelAdded> type() {
            return TYPE;
        }
    }
}
