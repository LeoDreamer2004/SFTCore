package org.leodreamer.sftcore.common.machine.multiblock.space;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.api.machine.modular.ModularCoreMachine;
import org.leodreamer.sftcore.api.machine.modular.ModularLink;
import org.leodreamer.sftcore.common.data.SFTBlocks;
import org.leodreamer.sftcore.common.data.SFTDimensions;
import org.leodreamer.sftcore.common.data.SFTItems;
import org.leodreamer.sftcore.common.data.machine.misc.SpaceLayout;
import org.leodreamer.sftcore.common.dimension.space.SpaceDestination;
import org.leodreamer.sftcore.common.dimension.space.SpaceLanding;
import org.leodreamer.sftcore.util.TeamUtils;

import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.api.multiblock.util.PatternOrientation;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Stream;

/** Ownership is checked on use so that changing teams needs no world rescan. */
@EventBusSubscriber(modid = SFTCore.MOD_ID)
public final class SpaceRoutes {

    /** Only controllers with a remote address participate in the cross-dimensional index. */
    interface Endpoint {}

    private static final AttachmentType<SpaceRoutes> ROUTES = AttachmentType.builder(SpaceRoutes::new).build();
    static final AttachmentType<BlockPos> ORBITAL_SAMPLE_SITE = AttachmentType.builder(() -> BlockPos.ZERO)
        .serialize(BlockPos.CODEC)
        .sync((holder, player) -> holder == player, BlockPos.STREAM_CODEC)
        .build();
    private static final AttachmentType<List<LandingSite>> LANDINGS = AttachmentType
        .builder(() -> List.<LandingSite>of()).serialize(LandingSite.CODEC.listOf()).build();
    private static final Comparator<MultiblockControllerMachine> ORDER = Comparator
        .comparing((MultiblockControllerMachine machine) -> machine.getLevel().dimension().location())
        .thenComparing(MultiblockControllerMachine::getBlockPos);

    private final Map<Class<?>, List<MultiblockControllerMachine>> endpoints = new HashMap<>();
    private final Map<PowerLink, Boolean> power = new HashMap<>();
    private long tick = Long.MIN_VALUE;

    private record PowerLink(UUID team, ResourceKey<Level> from, ResourceKey<Level> to) {}

    /** Only the address survives chunk unload. A saved address never grants access on its own. */
    private record LandingSite(BlockPos pos, UUID owner) {

        private static final Codec<LandingSite> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                BlockPos.CODEC.fieldOf("pos").forGetter(LandingSite::pos),
                UUIDUtil.CODEC.fieldOf("owner").forGetter(LandingSite::owner)
            ).apply(instance, LandingSite::new)
        );
    }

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
            .filter(gate -> gate.targetDimension() == target.dimension())
            .map(CelestialGateMachine::getHost)
            .filter(Objects::nonNull)
            .distinct();
    }

    @SubscribeEvent
    public static void register(RegisterEvent event) {
        event.register(
            NeoForgeRegistries.Keys.ATTACHMENT_TYPES, SFTCore.id("orbital_sample_site"), () -> ORBITAL_SAMPLE_SITE
        );
        event.register(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, SFTCore.id("space_routes"), () -> ROUTES);
        event.register(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, SFTCore.id("landing_sites"), () -> LANDINGS);
    }

    @SubscribeEvent
    public static void onDimensionChange(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getFrom() == SFTDimensions.LOW_EARTH_ORBIT) {
            event.getEntity().removeData(ORBITAL_SAMPLE_SITE);
        }
    }

    @SubscribeEvent
    public static void sampleSolarWind(PlayerInteractEvent.RightClickBlock event) {
        var level = event.getLevel();
        var player = event.getEntity();
        var pos = event.getPos();
        if (
            level.dimension() != SFTDimensions.LOW_EARTH_ORBIT || event.getHand() != InteractionHand.MAIN_HAND ||
                !player.isShiftKeyDown() || !player.getMainHandItem().is(SFTBlocks.MLI_FOIL.asItem()) ||
                !player.getOffhandItem().isEmpty() || !player.isAlive() || player.isSpectator() ||
                player.isPassenger() || player.isVehicle() || event.getFace() != Direction.UP ||
                !player.canInteractWithBlock(pos, 0) || level.getBlockEntity(pos) != null ||
                !pos.equals(player.getExistingDataOrNull(ORBITAL_SAMPLE_SITE)) &&
                    !SpaceLanding.isAnchorFloor(level, pos)
        ) {
            return;
        }
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide()));
        if (player instanceof ServerPlayer serverPlayer) {
            if (!hasLanded(serverPlayer, SpaceDestination.ORBIT)) {
                serverPlayer.displayClientMessage(Component.translatable(CelestialGateMachine.FIRST_FLIGHT), true);
                return;
            }
            serverPlayer.getMainHandItem().consume(1, serverPlayer);
            serverPlayer.getInventory().placeItemBackInInventory(SFTItems.SOLAR_WIND_FOIL.asStack());
        }
    }

    // Only a successful rocket arrival grants access. Dimension changes and gate trips never award it.
    static void landed(ServerPlayer player, SpaceDestination destination) {
        var advancement = player.serverLevel().getServer().getAdvancements()
            .get(SFTCore.id(destination.landingAdvancement()));
        if (advancement != null) {
            player.getAdvancements().award(advancement, SpaceDestination.LANDING_CRITERION);
        }
    }

    static boolean hasLanded(ServerPlayer player, SpaceDestination destination) {
        var advancement = player.serverLevel().getServer().getAdvancements()
            .get(SFTCore.id(destination.landingAdvancement()));
        return advancement != null && player.getAdvancements().getOrStartProgress(advancement).isDone();
    }

    static void invalidatePower(ServerLevel level) {
        level.getServer().overworld().getData(ROUTES).power.clear();
    }

    static void track(ServerLevel level, MultiblockControllerMachine machine, boolean enabled) {
        if (machine instanceof ModularCoreMachine && !machine.isRemoved()) {
            updateSite(level, machine.getBlockPos(), enabled ? machine.getOwnerUUID() : null);
        }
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

    static void updateSite(ServerLevel level, BlockPos pos, @Nullable UUID owner) {
        var sites = level.getData(LANDINGS);
        var site = owner == null ? null : new LandingSite(pos, owner);
        if (site != null && sites.contains(site)) {
            return;
        }
        var updated = new ArrayList<>(sites);
        boolean removed = updated.removeIf(entry -> entry.pos().equals(pos));
        if (!removed && site == null) {
            return;
        }
        if (site != null) {
            updated.add(site);
            updated.sort(Comparator.comparing(LandingSite::pos));
        }
        level.setData(LANDINGS, List.copyOf(updated));
    }

    public static @Nullable Vec3 landing(ServerPlayer player, ServerLevel target) {
        if (!SFTDimensions.isVacuum(target)) {
            return null;
        }
        var landing = teamLanding(player, target);
        return landing != null ? landing : SpaceLanding.atAnchor(target);
    }

    static @Nullable Vec3 teamLanding(ServerPlayer player, ServerLevel target) {
        var teamId = TeamUtils.getTeamUUID(player.getUUID());
        var type = target.dimension() == SFTDimensions.LOW_EARTH_ORBIT ? StationCoreMachine.class :
            OutpostCoreMachine.class;
        var cores = all(target, teamId, type).filter(core -> core.getLevel() == target).toList();
        for (var core : cores) {
            var landing = inside(target, core);
            if (landing != null) {
                return landing;
            }
        }
        // The immutable address list also covers loaded chunks waiting for GT's first structure check.
        for (var site : target.getData(LANDINGS)) {
            if (!teamId.equals(TeamUtils.getTeamUUID(site.owner()))) {
                continue;
            }
            var pos = site.pos();
            var blockEntity = target.getBlockEntity(pos);
            if (!type.isInstance(blockEntity)) {
                updateSite(target, pos, null);
                continue;
            }
            var core = type.cast(blockEntity);
            if (cores.contains(core)) {
                continue;
            }
            core.checkAndFormStructure();
            if (!core.isFormed() || !core.getModularNetwork().enabled()) {
                updateSite(target, pos, null);
                continue;
            }
            if (!teamId.equals(team(core))) {
                continue;
            }
            var landing = inside(target, core);
            if (landing != null) {
                return landing;
            }
        }
        return null;
    }

    private static @Nullable Vec3 inside(ServerLevel level, ModularCoreMachine core) {
        return SpaceLanding.insideCore(level, SpaceLayout.baseCenter(core), PatternOrientation.of(core).upwards());
    }

    private static @Nullable UUID team(MetaMachine machine) {
        var owner = machine.getOwnerUUID();
        if (owner == null) {
            return null;
        }
        var teamId = TeamUtils.getTeamUUID(owner);
        MultiblockControllerMachine core;
        if (machine instanceof CelestialGateMachine gate) {
            var uplink = gate.getHost();
            if (uplink == null || !uplink.ready() || !gate.isWorkingEnabled() || !gate.isRecipeLogicAvailable()) {
                return null;
            }
            core = uplink;
        } else {
            var link = machine.getTrait(ModularLink.class);
            if (link == null) {
                return teamId;
            }
            core = link.network().core();
        }
        var coreOwner = core == null ? null : core.getOwnerUUID();
        return coreOwner != null && teamId.equals(TeamUtils.getTeamUUID(coreOwner)) ? teamId : null;
    }

    static boolean connected(CelestialGateMachine gate) {
        return team(gate) != null;
    }

    static boolean canUse(MultiblockControllerMachine machine, ServerPlayer player) {
        return canUse(machine, player, machine.getBlockPos());
    }

    static boolean canUse(MultiblockControllerMachine machine, ServerPlayer player, BlockPos interactionPos) {
        var level = player.serverLevel();
        var pos = machine.getBlockPos();
        if (
            !player.isAlive() || player.isSpectator() || player.isPassenger() || player.isVehicle() ||
                level != machine.getLevel() || !level.isLoaded(pos) || level.getBlockEntity(pos) != machine ||
                !player.canInteractWithBlock(interactionPos, 0) || !machine.isFormed()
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
