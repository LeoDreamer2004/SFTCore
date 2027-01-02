package org.leodreamer.sftcore.common.machine.multiblock.space;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.common.dimension.space.SpaceDestination;
import org.leodreamer.sftcore.util.TeamUtils;

import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/** An address survives chunk unload. Only the actual controllers can authorize a trip. */
@EventBusSubscriber(modid = SFTCore.MOD_ID)
record GateAddress(GlobalPos gate, BlockPos uplink, UUID gateOwner, UUID uplinkOwner) {

    private static final Codec<GateAddress> CODEC = RecordCodecBuilder.create(
        instance -> instance.group(
            GlobalPos.CODEC.fieldOf("gate").forGetter(GateAddress::gate),
            BlockPos.CODEC.fieldOf("uplink").forGetter(GateAddress::uplink),
            UUIDUtil.CODEC.fieldOf("gate_owner").forGetter(GateAddress::gateOwner),
            UUIDUtil.CODEC.fieldOf("uplink_owner").forGetter(GateAddress::uplinkOwner)
        ).apply(instance, GateAddress::new)
    );
    private static final AttachmentType<List<GateAddress>> ADDRESSES = AttachmentType
        .builder(() -> List.<GateAddress>of()).serialize(CODEC.listOf()).build();

    @SubscribeEvent
    public static void register(RegisterEvent event) {
        event.register(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, SFTCore.id("gate_addresses"), () -> ADDRESSES);
    }

    static @Nullable GateAddress of(CelestialGateMachine machine) {
        var host = machine.getHost();
        var owner = machine.getOwnerUUID();
        var hostOwner = host == null ? null : host.getOwnerUUID();
        if (host == null || owner == null || hostOwner == null) {
            return null;
        }
        return new GateAddress(
            GlobalPos.of(machine.getLevel().dimension(), machine.getBlockPos()), host.getBlockPos(), owner, hostOwner
        );
    }

    void remember(ServerLevel destination) {
        var saved = destination.getData(ADDRESSES);
        if (saved.contains(this)) {
            return;
        }
        var updated = new ArrayList<>(saved);
        updated.removeIf(address -> gate.equals(address.gate));
        updated.add(this);
        updated.sort(
            Comparator.comparing((GateAddress address) -> address.gate.dimension().location())
                .thenComparing(address -> address.gate.pos())
        );
        destination.setData(ADDRESSES, List.copyOf(updated));
    }

    static void forget(ServerLevel level, BlockPos pos) {
        for (var target : SpaceDestination.values()) {
            var destination = level.getServer().getLevel(target.dimension());
            if (destination == null) {
                continue;
            }
            var saved = destination.getData(ADDRESSES);
            var remaining = saved.stream().filter(
                address -> address.gate.dimension() != level.dimension() ||
                    !pos.equals(address.gate.pos()) && !pos.equals(address.uplink)
            ).toList();
            if (saved.size() != remaining.size()) {
                destination.setData(ADDRESSES, remaining);
            }
        }
    }

    static List<GateAddress> returns(ServerPlayer player) {
        var team = TeamUtils.getTeamUUID(player.getUUID());
        return player.serverLevel().getData(ADDRESSES).stream()
            .filter(address -> address.belongsTo(team)).toList();
    }

    boolean belongsTo(UUID team) {
        return team.equals(TeamUtils.getTeamUUID(gateOwner)) && team.equals(TeamUtils.getTeamUUID(uplinkOwner));
    }

    boolean loaded(ServerLevel level) {
        return level.isLoaded(gate.pos()) && level.isLoaded(uplink);
    }

    /** Only call on resident chunks or after the player has approved bringing them back. */
    @Nullable
    CelestialGateMachine resolve(ServerLevel level) {
        if (
            !(level.getBlockEntity(gate.pos()) instanceof CelestialGateMachine machine) ||
                !(level.getBlockEntity(uplink) instanceof CoherentUplinkMachine host) ||
                !gateOwner.equals(machine.getOwnerUUID()) || !uplinkOwner.equals(host.getOwnerUUID())
        ) {
            return null;
        }
        // GT can still be waiting for its first structure check after loading a chunk.
        host.checkAndFormStructure();
        machine.checkAndFormStructure();
        return machine.getHost() == host && machine.isFormed() && SpaceRoutes.connected(machine) ? machine : null;
    }
}
