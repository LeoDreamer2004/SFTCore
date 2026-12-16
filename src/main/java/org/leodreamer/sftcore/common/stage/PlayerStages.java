package org.leodreamer.sftcore.common.stage;

import org.leodreamer.sftcore.SFTCore;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

import java.util.HashMap;
import java.util.Map;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@EventBusSubscriber(modid = SFTCore.MOD_ID)
public final class PlayerStages {

    private static final Map<String, PlayerStage> ONLINE = new HashMap<>();
    private static boolean refreshPending;

    private PlayerStages() {}

    public static void onQuestProgressChanged(long questId) {
        // Resolve once after FTB Quests finishes all changes for this tick.
        if (!refreshPending && PlayerStage.isMilestone(questId)) {
            refreshPending = true;
        }
    }

    public static PlayerStage get(Player player) {
        String name = player.getGameProfile().getName();
        if (player.level().isClientSide) {
            return ClientStages.get(name);
        }
        var stage = ONLINE.get(name);
        if (stage == null && player instanceof ServerPlayer serverPlayer) {
            // Join messages are sent before PlayerLoggedInEvent.
            return PlayerStage.resolve(serverPlayer);
        }
        return stage == null ? PlayerStage.PRIMITIVE : stage;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void login(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ONLINE.put(player.getGameProfile().getName(), PlayerStage.resolve(player));
            sync();
        }
    }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        ONLINE.remove(event.getEntity().getGameProfile().getName());
        sync();
    }

    @SubscribeEvent
    public static void refresh(ServerTickEvent.Post event) {
        if (!refreshPending && event.getServer().getTickCount() % 600 != 0) {
            return;
        }
        refreshPending = false;
        boolean changed = false;
        for (var player : event.getServer().getPlayerList().getPlayers()) {
            var stage = PlayerStage.resolve(player);
            changed |= ONLINE.put(player.getGameProfile().getName(), stage) != stage;
        }
        if (changed) {
            sync();
        }
    }

    @SubscribeEvent
    public static void stop(ServerStoppedEvent event) {
        refreshPending = false;
        ONLINE.clear();
    }

    private static void sync() {
        PacketDistributor.sendToAllPlayers(new Snapshot(Map.copyOf(ONLINE)));
    }

    @SubscribeEvent
    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(
            Snapshot.TYPE, Snapshot.CODEC,
            (packet, context) -> ClientStages.update(packet.stages, context.player().getGameProfile().getName())
        );
    }

    private record Snapshot(Map<String, PlayerStage> stages) implements CustomPacketPayload {

        private static final Type<Snapshot> TYPE = new Type<>(SFTCore.id("player_stages"));
        private static final StreamCodec<RegistryFriendlyByteBuf, Snapshot> CODEC = StreamCodec.of(
            (buf, packet) -> buf.writeMap(packet.stages, FriendlyByteBuf::writeUtf, FriendlyByteBuf::writeEnum),
            buf -> new Snapshot(buf.readMap(FriendlyByteBuf::readUtf, b -> b.readEnum(PlayerStage.class)))
        );

        @Override
        public Type<Snapshot> type() {
            return TYPE;
        }
    }
}
