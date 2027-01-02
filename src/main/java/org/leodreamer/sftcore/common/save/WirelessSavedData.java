package org.leodreamer.sftcore.common.save;

import org.leodreamer.sftcore.common.machine.simple.GTWirelessControllerMachine;
import org.leodreamer.sftcore.util.TeamUtils;

import com.gregtechceu.gtceu.api.machine.MetaMachine;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.saveddata.SavedData;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ReferenceLinkedOpenHashSet;
import org.jetbrains.annotations.Nullable;

import java.util.*;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class WirelessSavedData extends SavedData {

    public record Network(UUID team, String name) {

        private static final Codec<Network> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                UUIDUtil.CODEC.fieldOf("team").forGetter(Network::team),
                Codec.STRING.fieldOf("name").forGetter(Network::name)
            ).apply(instance, Network::new)
        );
    }

    public enum State {
        AVAILABLE,
        MISSING,
        CONFLICT
    }

    private static final Codec<Map<UUID, Network>> CODEC = Codec.unboundedMap(UUIDUtil.STRING_CODEC, Network.CODEC);
    private static final Factory<WirelessSavedData> FACTORY = new Factory<>(
        WirelessSavedData::new, WirelessSavedData::load
    );

    private final Map<UUID, Network> networks = new HashMap<>();
    // Never persist positions or machine references. Removing the last endpoint must not retire the name.
    // Preserve the first live endpoint and untrack only the exact machine instance that unloaded.
    private final Map<UUID, ReferenceLinkedOpenHashSet<GTWirelessControllerMachine>> loaded = new HashMap<>();

    public static WirelessSavedData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(FACTORY, "sftcore_me_networks");
    }

    private static WirelessSavedData load(CompoundTag tag, HolderLookup.Provider provider) {
        var data = new WirelessSavedData();
        data.networks.putAll(CODEC.parse(NbtOps.INSTANCE, tag).getOrThrow());
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider provider) {
        return (CompoundTag) CODEC.encodeStart(NbtOps.INSTANCE, networks).getOrThrow();
    }

    public static boolean mayConfigure(MetaMachine machine, Player player) {
        var owner = machine.getOwnerUUID();
        return owner != null && !machine.isRemoved() && machine.getLevel() == player.level() &&
            TeamUtils.getTeamUUID(player.getUUID()).equals(TeamUtils.getTeamUUID(owner));
    }

    public boolean owns(UUID id, MetaMachine machine) {
        var owner = machine.getOwnerUUID();
        var network = networks.get(id);
        return owner != null && network != null && network.team().equals(TeamUtils.getTeamUUID(owner));
    }

    public Map<UUID, Network> forTeam(Player player) {
        var team = TeamUtils.getTeamUUID(player.getUUID());
        var result = new HashMap<UUID, Network>();
        networks.forEach((id, network) -> {
            if (network.team().equals(team)) {
                result.put(id, network);
            }
        });
        return result;
    }

    public @Nullable UUID name(Player player, @Nullable UUID current, String name) {
        var team = TeamUtils.getTeamUUID(player.getUUID());
        var previous = networks.get(current);
        if (current != null && (previous == null || !team.equals(previous.team()))) {
            return null;
        }
        for (var entry : networks.entrySet()) {
            var network = entry.getValue();
            if (
                team.equals(network.team()) && network.name().equalsIgnoreCase(name) && !entry.getKey().equals(current)
            ) {
                return null;
            }
        }
        var id = current == null ? UUID.randomUUID() : current;
        networks.put(id, new Network(team, name));
        setDirty();
        return id;
    }

    public void track(GTWirelessControllerMachine controller) {
        var id = controller.getNetworkId();
        if (id != null && networks.containsKey(id)) {
            loaded.computeIfAbsent(id, key -> new ReferenceLinkedOpenHashSet<>()).add(controller);
        }
    }

    public void untrack(GTWirelessControllerMachine controller) {
        var id = controller.getNetworkId();
        var endpoints = loaded.get(id);
        if (endpoints != null && endpoints.remove(controller) && endpoints.isEmpty()) {
            loaded.remove(id);
        }
    }

    public State state(UUID id) {
        var endpoints = loaded.get(id);
        if (endpoints == null) {
            return State.MISSING;
        }
        var first = endpoints.first();
        var grid = first.getMainNode().getGrid();
        if (grid == null) {
            return State.MISSING;
        }
        // One name cannot bridge independent grids, nor can a single grid advertise two names.
        for (var controller : endpoints) {
            if (controller.getMainNode().getGrid() != grid || !owns(id, controller)) {
                return State.CONFLICT;
            }
        }
        for (var controller : grid.getMachines(GTWirelessControllerMachine.class)) {
            if (controller.getNetworkId() != null && !id.equals(controller.getNetworkId())) {
                return State.CONFLICT;
            }
        }
        return State.AVAILABLE;
    }

    public @Nullable GTWirelessControllerMachine resolve(UUID id, MetaMachine port) {
        return owns(id, port) && state(id) == State.AVAILABLE ? loaded.get(id).first() : null;
    }
}
