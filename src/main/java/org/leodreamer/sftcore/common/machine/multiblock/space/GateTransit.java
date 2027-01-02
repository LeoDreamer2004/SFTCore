package org.leodreamer.sftcore.common.machine.multiblock.space;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.common.data.SFTBlocks;

import com.gregtechceu.gtceu.api.multiblock.MultiblockWorldSavedData;

import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Portal;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;
import org.jetbrains.annotations.Nullable;

/** One uninterrupted stay in a gate's field. Only the traveller needs the visual cue. */
@EventBusSubscriber(modid = SFTCore.MOD_ID)
record GateTransit(BlockPos controller, int startTick) {

    private static final int DURATION = 80;
    // The client needs only the presence of this attachment, not the controller or timer.
    private static final GateTransit CHARGING = new GateTransit(BlockPos.ZERO, 0);
    private static final AttachmentType<GateTransit> TRANSIT = AttachmentType
        .builder(() -> CHARGING)
        .sync((holder, player) -> holder == player, StreamCodec.of((buf, transit) -> {}, buf -> CHARGING))
        .build();

    @SubscribeEvent
    public static void register(RegisterEvent event) {
        event.register(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, SFTCore.id("gate_transit"), () -> TRANSIT);
    }

    @SubscribeEvent
    public static void onDimensionChange(PlayerEvent.PlayerChangedDimensionEvent event) {
        event.getEntity().removeData(TRANSIT);
    }

    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post event) {
        var player = event.getEntity();
        if (!(player instanceof ServerPlayer serverPlayer)) {
            // Reuse the vanilla screen effect without entering a Nether portal on the server.
            if (
                player.isLocalPlayer() && player.hasData(TRANSIT) &&
                    player.getInBlockState().is(SFTBlocks.CAPTURE_FIELD.get())
            ) {
                player.setAsInsidePortal((Portal) Blocks.NETHER_PORTAL, player.blockPosition());
            }
            return;
        }
        var transit = player.getExistingDataOrNull(TRANSIT);
        var gate = gateAt(serverPlayer, transit);
        if (gate == null || !SpaceRoutes.canUse(gate, serverPlayer) || !gate.online()) {
            if (transit != null) {
                player.removeData(TRANSIT);
            }
            return;
        }
        if (transit == null || !transit.controller.equals(gate.getBlockPos())) {
            player.setData(TRANSIT, new GateTransit(gate.getBlockPos(), player.tickCount));
        } else if (player.tickCount - transit.startTick >= DURATION) {
            player.removeData(TRANSIT);
            player.setPortalCooldown();
            GateTravel.depart(serverPlayer, gate);
        }
    }

    @Nullable
    private static CelestialGateMachine gateAt(ServerPlayer player, @Nullable GateTransit transit) {
        var level = player.serverLevel();
        if (
            !player.getInBlockState().is(SFTBlocks.CAPTURE_FIELD.get()) ||
                !SpaceNetwork.isGround(level) || CrewRocketEntity.inFlight(player)
        ) {
            return null;
        }
        if (player.isOnPortalCooldown()) {
            // Leaving the field rearms it after a cancellation or a failed trip.
            player.setPortalCooldown();
            return null;
        }
        long pos = player.blockPosition().asLong();
        if (
            transit != null && level.isLoaded(transit.controller) &&
                level.getBlockEntity(transit.controller) instanceof CelestialGateMachine gate &&
                gate.getDefaultPatternState().getCache().containsKey(pos)
        ) {
            return gate;
        }
        // The orbital capture ring also uses this block. Only a formed gate owns a portal.
        for (var pattern : MultiblockWorldSavedData.getOrCreate(level).getPatternsInChunk(player.chunkPosition())) {
            if (
                pattern.isFormed() && pattern.getController() instanceof CelestialGateMachine gate &&
                    pattern.getCache().containsKey(pos)
            ) {
                return gate;
            }
        }
        return null;
    }
}
