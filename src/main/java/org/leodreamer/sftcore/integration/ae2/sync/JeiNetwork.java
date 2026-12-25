package org.leodreamer.sftcore.integration.ae2.sync;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.integration.ae2.utils.WirelessTerminalAccess;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

import appeng.api.config.Actionable;
import appeng.api.networking.IGrid;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEKey;
import appeng.menu.locator.MenuHostLocator;
import appeng.menu.me.common.MEStorageMenu;
import appeng.menu.me.crafting.CraftAmountMenu;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.jetbrains.annotations.Nullable;

import java.util.BitSet;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class JeiNetwork {

    public static final int BATCH_SIZE = 256;
    private static final Map<ServerPlayer, Integer> LAST_QUERY = new WeakHashMap<>();

    private JeiNetwork() {}

    static void register(PayloadRegistrar registrar) {
        registrar.playToServer(Query.TYPE, Query.CODEC, Query::handle);
        registrar.playToServer(Order.TYPE, Order.CODEC, Order::handle);
        registrar.playToClient(Reply.TYPE, Reply.CODEC, (reply, context) -> SFTClientPacketHandler.handle(reply));
    }

    // When requested, only the first key (under the cursor) needs an inventory lookup.
    public record Query(int containerId, int sequence, boolean inspectFirst, List<AEKey> keys)
        implements CustomPacketPayload {

        static final Type<Query> TYPE = new Type<>(SFTCore.id("jei_me_query"));
        static final StreamCodec<RegistryFriendlyByteBuf, Query> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, Query::containerId,
            ByteBufCodecs.VAR_INT, Query::sequence,
            ByteBufCodecs.BOOL, Query::inspectFirst,
            AEKey.STREAM_CODEC.apply(ByteBufCodecs.list(BATCH_SIZE)), Query::keys,
            Query::new
        );

        @Override
        public Type<Query> type() {
            return TYPE;
        }

        private void handle(IPayloadContext context) {
            if (!(context.player() instanceof ServerPlayer player) || keys.isEmpty()) {
                return;
            }
            if (LAST_QUERY.getOrDefault(player, -1) == player.tickCount) {
                return;
            }
            LAST_QUERY.put(player, player.tickCount);
            var access = Access.resolve(player, containerId);
            if (access == null) {
                context.reply(new Reply(sequence, false, new BitSet(), 0));
                return;
            }
            var crafting = access.grid.getCraftingService();
            var craftable = new BitSet(keys.size());
            for (int i = 0; i < keys.size(); i++) {
                var key = keys.get(i);
                if (access.visible(key) && crafting.isCraftable(key)) {
                    craftable.set(i);
                }
            }
            long amount = 0;
            if (inspectFirst && access.visible(keys.getFirst())) {
                var storage = access.grid.getStorageService().getInventory();
                amount = storage
                    .extract(keys.getFirst(), Long.MAX_VALUE, Actionable.SIMULATE, IActionSource.ofPlayer(player));
            }
            context.reply(new Reply(sequence, true, craftable, amount));
        }
    }

    // Positions match the request, so no item components need to travel back to the client.
    public record Reply(int sequence, boolean connected, BitSet craftable, long amount) implements CustomPacketPayload {

        static final Type<Reply> TYPE = new Type<>(SFTCore.id("jei_me_reply"));
        static final StreamCodec<RegistryFriendlyByteBuf, Reply> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, Reply::sequence,
            ByteBufCodecs.BOOL, Reply::connected,
            ByteBufCodecs.byteArray(BATCH_SIZE / Byte.SIZE).map(BitSet::valueOf, BitSet::toByteArray), Reply::craftable,
            ByteBufCodecs.VAR_LONG, Reply::amount,
            Reply::new
        );

        @Override
        public Type<Reply> type() {
            return TYPE;
        }
    }

    public record Order(int containerId, AEKey key) implements CustomPacketPayload {

        static final Type<Order> TYPE = new Type<>(SFTCore.id("jei_me_order"));
        static final StreamCodec<RegistryFriendlyByteBuf, Order> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, Order::containerId,
            AEKey.STREAM_CODEC, Order::key,
            Order::new
        );

        @Override
        public Type<Order> type() {
            return TYPE;
        }

        private void handle(IPayloadContext context) {
            if (!(context.player() instanceof ServerPlayer player) || !player.containerMenu.getCarried().isEmpty()) {
                return;
            }
            var access = Access.resolve(player, containerId);
            if (access != null && access.visible(key) && access.grid.getCraftingService().isCraftable(key)) {
                CraftAmountMenu.open(player, access.locator, key, key.getAmountPerUnit());
            }
        }
    }

    private record Access(IGrid grid, MenuHostLocator locator, @Nullable MEStorageMenu menu) {

        static @Nullable Access resolve(ServerPlayer player, int containerId) {
            if (player.isSpectator() || player.containerMenu.containerId != containerId) {
                return null;
            }
            if (player.containerMenu instanceof MEStorageMenu menu) {
                var node = menu.getGridNode();
                if (
                    node == null || !node.isActive() || !menu.stillValid(player) ||
                        !menu.getLinkStatus().connected() || menu.getLocator() == null
                ) {
                    return null;
                }
                return new Access(node.getGrid(), menu.getLocator(), menu);
            }
            var terminal = WirelessTerminalAccess.connected(player);
            return terminal == null ? null : new Access(terminal.grid(), terminal.locator(), null);
        }

        boolean visible(@Nullable AEKey key) {
            return key != null && (menu == null || menu.isKeyVisible(key));
        }
    }
}
