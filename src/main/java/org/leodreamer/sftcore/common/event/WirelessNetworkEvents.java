package org.leodreamer.sftcore.common.event;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.api.gui.monitor.WirelessMonitorText;
import org.leodreamer.sftcore.api.machine.wireless.WirelessNetworks;
import org.leodreamer.sftcore.api.machine.wireless.energy.WirelessEnergyContainer;
import org.leodreamer.sftcore.client.gui.WirelessHudOverlay;
import org.leodreamer.sftcore.common.config.SFTServerConfig;
import org.leodreamer.sftcore.common.data.SFTItems;
import org.leodreamer.sftcore.util.SearchUtils;

import com.gregtechceu.gtceu.GTCEu;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

import dev.ftb.mods.ftbteams.api.FTBTeamsAPI;
import dev.ftb.mods.ftbteams.api.Team;
import dev.ftb.mods.ftbteams.api.event.TeamEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@EventBusSubscriber(modid = SFTCore.MOD_ID)
public final class WirelessNetworkEvents {

    private static final Map<ServerPlayer, Snapshot> HUD = new WeakHashMap<>();

    private WirelessNetworkEvents() {}

    @SubscribeEvent
    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(
            Snapshot.TYPE, Snapshot.CODEC,
            (packet, context) -> WirelessHudOverlay.update(packet.lines())
        );
    }

    private record Snapshot(List<Component> lines) implements CustomPacketPayload {

        private static final Type<Snapshot> TYPE = new Type<>(SFTCore.id("wireless_hud"));
        private static final StreamCodec<RegistryFriendlyByteBuf, Snapshot> CODEC = ComponentSerialization.STREAM_CODEC
            .apply(ByteBufCodecs.list(4)).map(Snapshot::new, Snapshot::lines);

        @Override
        public Type<Snapshot> type() {
            return TYPE;
        }
    }

    @SubscribeEvent
    public static void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(WirelessNetworkEvents::setup);
    }

    private static void setup() {
        WirelessEnergyContainer.configureRateLimit(SFTServerConfig.WIRELESS_RATE_LIMIT);
        if (GTCEu.Mods.isFTBTeamsLoaded()) {
            TeamEvent.PLAYER_CHANGED.register(event -> {
                var owner = event.getPlayerId();
                var previous = event.getPreviousTeam().map(Team::getTeamId).orElse(owner);
                WirelessNetworks.get(FTBTeamsAPI.api().getManager().getServer())
                    .changeTeam(owner, previous, event.getTeam().getTeamId());
            });
        }
    }

    @SubscribeEvent
    public static void tick(ServerTickEvent.Post event) {
        var server = event.getServer();
        if (server.getTickCount() % 20 != 0) {
            return;
        }
        var networks = WirelessNetworks.get(server);
        networks.tick(server);
        for (var player : server.getPlayerList().getPlayers()) {
            if (SearchUtils.hasItem(player, SFTItems.WIRELESS_ENERGY_TERMINAL.asItem())) {
                var grid = networks.energyAt(player.serverLevel(), player.getUUID());
                var snapshot = new Snapshot(
                    grid == null ? List.of(Component.translatable(WirelessMonitorText.OFFLINE)) :
                        WirelessMonitorText.hud(grid)
                );
                if (!snapshot.equals(HUD.put(player, snapshot))) {
                    PacketDistributor.sendToPlayer(player, snapshot);
                }
            } else if (HUD.remove(player) != null) {
                PacketDistributor.sendToPlayer(player, new Snapshot(List.of()));
            }
        }
    }
}
