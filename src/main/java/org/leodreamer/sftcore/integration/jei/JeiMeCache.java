package org.leodreamer.sftcore.integration.jei;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.integration.ae2.sync.JeiNetwork;
import org.leodreamer.sftcore.integration.ae2.sync.SFTPacketHandler;
import org.leodreamer.sftcore.integration.ae2.utils.WirelessTerminalAccess;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.Minecraft;
import net.minecraft.world.inventory.AbstractContainerMenu;

import appeng.api.stacks.AEKey;
import appeng.menu.me.common.MEStorageMenu;
import mezz.jei.common.Internal;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@EventBusSubscriber(modid = SFTCore.MOD_ID, value = Dist.CLIENT)
public final class JeiMeCache {

    private static final int REFRESH_TICKS = 20;
    private static final Map<AEKey, Cached> CACHE = new HashMap<>();
    private static final LinkedHashSet<AEKey> VISIBLE = new LinkedHashSet<>();
    private static @Nullable JeiNetwork.Query pending;
    private static boolean inspectFirst;
    private static @Nullable AbstractContainerMenu menu;
    private static int tick;
    private static int sequence;
    private static int sentAt;
    private static int retryAt;

    private JeiMeCache() {}

    static boolean isInactive() {
        var player = Minecraft.getInstance().player;
        return player == null || player.containerMenu != menu;
    }

    static @Nullable Cached lookup(AEKey key, boolean hovered) {
        var cached = CACHE.get(key);
        if (
            pending == null && tick >= retryAt &&
                (cached == null || tick >= cached.expires || hovered && cached.amount < 0)
        ) {
            if (hovered) {
                VISIBLE.addFirst(key);
                inspectFirst = true;
            } else if (VISIBLE.size() < JeiNetwork.BATCH_SIZE) {
                VISIBLE.add(key);
            }
        }
        return cached;
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        var minecraft = Minecraft.getInstance();
        var player = minecraft.player;
        if (
            player == null || minecraft.screen == null || player.isSpectator() ||
                SFTJeiPlugin.getRuntime() == null || Internal.getClientToggleState().isEditModeEnabled()
        ) {
            clear();
            return;
        }
        tick++;
        if (menu != player.containerMenu) {
            clear();
            if (tick < retryAt) {
                return;
            }
            if (!(player.containerMenu instanceof MEStorageMenu) && !WirelessTerminalAccess.isPresent(player)) {
                retryAt = tick + 10;
                return;
            }
            menu = player.containerMenu;
        }
        if (tick % REFRESH_TICKS == 0) {
            CACHE.values().removeIf(entry -> tick >= entry.expires + REFRESH_TICKS);
        }
        if (pending != null && tick - sentAt >= 2 * REFRESH_TICKS) {
            pending = null;
        }
        if (VISIBLE.isEmpty()) {
            return;
        }
        var keys = VISIBLE.stream().limit(JeiNetwork.BATCH_SIZE).toList();
        pending = new JeiNetwork.Query(menu.containerId, ++sequence, inspectFirst, keys);
        inspectFirst = false;
        VISIBLE.clear();
        sentAt = tick;
        SFTPacketHandler.sendToServer(pending);
    }

    public static void receive(JeiNetwork.Reply reply) {
        if (pending == null || reply.sequence() != pending.sequence() || isInactive()) {
            return;
        }
        if (!reply.connected()) {
            CACHE.clear();
            retryAt = tick + REFRESH_TICKS;
        } else {
            for (int i = 0; i < pending.keys().size(); i++) {
                long amount = i == 0 && pending.inspectFirst() ? reply.amount() : -1;
                CACHE.put(pending.keys().get(i), new Cached(reply.craftable().get(i), amount, tick + REFRESH_TICKS));
            }
        }
        pending = null;
    }

    @SubscribeEvent
    public static void logout(ClientPlayerNetworkEvent.LoggingOut event) {
        clear();
    }

    static void clear() {
        if (menu != null) {
            menu = null;
            CACHE.clear();
            VISIBLE.clear();
            pending = null;
            inspectFirst = false;
            retryAt = 0;
        }
    }

    record Cached(boolean craftable, long amount, int expires) {}
}
