package org.leodreamer.sftcore.common.machine.multiblock.space;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.api.machine.modular.ModularLink;
import org.leodreamer.sftcore.common.data.SFTDimensions;
import org.leodreamer.sftcore.util.TeamUtils;

import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;

import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Stream;

/** Only live endpoints. Ownership is checked on use so that changing teams needs no world rescan. */
@EventBusSubscriber(modid = SFTCore.MOD_ID)
public final class SpaceRoutes {

    /** Only controllers with a remote address participate in the cross-dimensional index. */
    interface Endpoint {}

    private static final AttachmentType<SpaceRoutes> ROUTES = AttachmentType.builder(SpaceRoutes::new).build();
    private static final Comparator<MultiblockControllerMachine> ORDER = Comparator
        .comparing((MultiblockControllerMachine machine) -> machine.getLevel().dimension().location())
        .thenComparing(MultiblockControllerMachine::getBlockPos);

    private final Map<Class<?>, List<MultiblockControllerMachine>> endpoints = new HashMap<>();
    private final Map<PowerLink, Boolean> power = new HashMap<>();
    private long tick = Long.MIN_VALUE;

    private record PowerLink(UUID team, ResourceKey<Level> from, ResourceKey<Level> to) {}

    private SpaceRoutes() {}

    /** Share a field and gate check among all hatches on the same route for one server tick. */
    public static boolean supplies(ServerLevel target, UUID team, ResourceKey<Level> home) {
        if (!SFTDimensions.isVacuum(target)) {
            return false;
        }
        var root = target.getServer().overworld();
        var routes = root.getData(ROUTES);
        if (routes.tick != root.getGameTime()) {
            routes.tick = root.getGameTime();
            routes.power.clear();
        }
        var link = new PowerLink(team, home, target.dimension());
        return routes.power.computeIfAbsent(
            link, path -> uplinks(target, path.team())
                .anyMatch(
                    uplink -> uplink.getLevel().dimension() == path.from() &&
                        uplink.supports(MagnetoOpticModulatorMachine.POWER)
                )
        );
    }

    static Stream<CoherentUplinkMachine> uplinks(ServerLevel target, UUID team) {
        return all(target, team, CelestialGateMachine.class)
            .filter(gate -> gate.targets(target.dimension()))
            .map(gate -> gate.getModularNetwork().core())
            .filter(CoherentUplinkMachine.class::isInstance)
            .map(CoherentUplinkMachine.class::cast);
    }

    @SubscribeEvent
    public static void register(RegisterEvent event) {
        event.register(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, SFTCore.id("space_routes"), () -> ROUTES);
    }

    static void track(ServerLevel level, MultiblockControllerMachine machine, boolean enabled) {
        var routes = level.getServer().overworld().getData(ROUTES);
        routes.power.clear();
        var group = routes.endpoints.computeIfAbsent(machine.getClass(), key -> new ArrayList<>());
        if (!enabled) {
            group.remove(machine);
        } else if (!group.contains(machine)) {
            group.add(machine);
            group.sort(ORDER);
        }
    }

    private static @Nullable UUID team(MetaMachine machine) {
        var owner = machine.getOwnerUUID();
        if (owner == null) {
            return null;
        }
        var teamId = TeamUtils.getTeamUUID(owner);
        var link = machine.getTrait(ModularLink.class);
        if (link != null) {
            var core = link.network().core();
            var coreOwner = core == null ? null : core.getOwnerUUID();
            if (coreOwner == null || !teamId.equals(TeamUtils.getTeamUUID(coreOwner))) {
                return null;
            }
        }
        return teamId;
    }

    static boolean canUse(MultiblockControllerMachine machine, ServerPlayer player) {
        var level = player.serverLevel();
        var pos = machine.getBlockPos();
        if (
            !player.isAlive() || player.isSpectator() || player.isPassenger() || player.isVehicle() ||
                level != machine.getLevel() || !level.isLoaded(pos) || level.getBlockEntity(pos) != machine ||
                !player.canInteractWithBlock(pos, 0) || !machine.isFormed()
        ) {
            return false;
        }
        var link = machine.getTrait(ModularLink.class);
        if (link != null && !link.network().enabled()) {
            return false;
        }
        var owner = team(machine);
        return owner != null && owner.equals(TeamUtils.getTeamUUID(player.getUUID()));
    }

    static <T extends Endpoint> @Nullable T find(MetaMachine origin, Class<T> type) {
        return all(origin, type).findFirst().orElse(null);
    }

    static <T extends Endpoint> Stream<T> all(MetaMachine origin, Class<T> type) {
        return origin.getLevel() instanceof ServerLevel level ? all(level, team(origin), type) : Stream.empty();
    }

    static <T extends Endpoint> Stream<T> all(ServerPlayer player, Class<T> type) {
        return all(player.serverLevel(), TeamUtils.getTeamUUID(player.getUUID()), type);
    }

    private static <T extends Endpoint> Stream<T> all(ServerLevel level, @Nullable UUID owner, Class<T> type) {
        if (owner == null) {
            return Stream.empty();
        }
        var index = level.getServer().overworld().getData(ROUTES).endpoints;
        return index.getOrDefault(type, List.of()).stream()
            .filter(machine -> !machine.isRemoved() && machine.isFormed() && owner.equals(team(machine)))
            .map(type::cast);
    }
}
