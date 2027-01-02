package org.leodreamer.sftcore.common.machine.multiblock.space;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.common.data.SFTBlocks;
import org.leodreamer.sftcore.common.dimension.space.SpaceDestination;
import org.leodreamer.sftcore.common.dimension.space.SpaceLanding;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.simibubi.create.api.contraption.ContraptionType;
import com.simibubi.create.api.registry.CreateRegistries;
import com.simibubi.create.content.contraptions.ControlledContraptionEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.event.entity.EntityMountEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.util.List;

/** A single flight, never a recoverable Create assembly. The passenger owns the pending destination. */
@DataGenScanned
@EventBusSubscriber(modid = SFTCore.MOD_ID)
public final class CrewRocketEntity extends ControlledContraptionEntity {

    @RegisterLanguage("Crew Rocket")
    private static final String NAME = "entity.sftcore.crew_rocket";
    @RegisterLanguage(
        "Sneak and right-click the landing floor with multilayer insulating gold foil to collect solar wind."
    )
    private static final String SAMPLE_HINT = "gui.sftcore.launch.sample_hint";
    private static final String ID = "crew_rocket";
    public static final DeferredHolder<EntityType<?>, EntityType<CrewRocketEntity>> TYPE = DeferredHolder
        .create(Registries.ENTITY_TYPE, SFTCore.id(ID));
    static final DeferredHolder<ContraptionType, ContraptionType> CONTRAPTION = DeferredHolder
        .create(CreateRegistries.CONTRAPTION_TYPE, SFTCore.id(ID));
    private static final AttachmentType<Flight> FLIGHT = AttachmentType
        .builder(() -> new Flight(SpaceDestination.ORBIT, GlobalPos.of(Level.OVERWORLD, BlockPos.ZERO), 0))
        .serialize(Flight.CODEC).build();

    private static final int IGNITION = 22;
    private static final int ASCENT = 180;
    private int elapsed;
    private List<BlockPos> nozzles = List.of();
    private boolean releasing;

    @SubscribeEvent
    public static void register(RegisterEvent event) {
        event.register(
            CreateRegistries.CONTRAPTION_TYPE, SFTCore.id(ID), () -> new ContraptionType(RocketContraption::new)
        );
        event.register(
            Registries.ENTITY_TYPE, SFTCore.id(ID),
            () -> EntityType.Builder.<CrewRocketEntity>of(CrewRocketEntity::new, MobCategory.MISC)
                .sized(1, 1).clientTrackingRange(12).updateInterval(3).noSave().noSummon()
                .build(SFTCore.id(ID).toString())
        );
        event.register(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, SFTCore.id("crew_flight"), () -> FLIGHT);
    }

    private CrewRocketEntity(EntityType<?> type, Level level) {
        super(type, level);
    }

    static boolean launch(
        ServerPlayer player, BlockPos controller, RocketContraption rocket, SpaceDestination destination
    ) {
        var level = player.serverLevel();
        var vehicle = new CrewRocketEntity(TYPE.get(), level);
        vehicle.controllerPos = controller;
        vehicle.rotationAxis = Direction.Axis.Y;
        var origin = player.position();
        var flight = new Flight(
            destination, GlobalPos.of(level.dimension(), player.blockPosition()),
            level.getGameTime() + IGNITION + ASCENT
        );
        rocket.startMoving(level);
        rocket.getSeatMapping().put(player.getUUID(), 0);
        vehicle.setContraption(rocket);
        vehicle.setPos(Vec3.atLowerCornerOf(rocket.anchor));
        if (!level.addFreshEntity(vehicle)) {
            return false;
        }
        player.closeContainer();
        player.setDeltaMovement(Vec3.ZERO);
        if (!player.startRiding(vehicle, true) || !rocket.release(level)) {
            vehicle.releasing = true;
            player.stopRiding();
            vehicle.discard();
            player.teleportTo(origin.x, origin.y, origin.z);
            return false;
        }
        player.setData(FLIGHT, flight);
        level.playSound(null, rocket.anchor, SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.BLOCKS, 3, 0.5f);
        return true;
    }

    @Override
    protected void tickContraption() {
        // Both sides follow the same curve. Late trackers start at the current flight tick.
        elapsed++;
        double t = Math.clamp((elapsed - IGNITION) / (double) ASCENT, 0, 1);
        // ControlledContraptionEntity.setPos moves client riders immediately. Vanilla then saves that NEW
        // position as the previous camera position, losing interpolation. Let rideTick move them exactly once.
        int start = contraption.anchor.getY();
        int rise = Math.max(224, level().getMaxBuildHeight() + 64 - start);
        double y = start + rise * t * t;
        setPosRaw(getX(), y, getZ());
        setBoundingBox(contraption.bounds.move(getAnchorVec()));
        if (level().isClientSide()) {
            exhaust();
        } else if (elapsed == IGNITION) {
            level().playSound(null, blockPosition(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS, 2, 0.55f);
        } else if (t >= 1) {
            releasing = true;
            discard();
        }
    }

    private void exhaust() {
        if (nozzles.isEmpty()) {
            nozzles = contraption.getBlocks().values().stream()
                .filter(part -> part.state().is(SFTBlocks.ENGINE_BELL.get())).map(part -> part.pos()).toList();
        }
        for (var nozzle : nozzles) {
            var center = Vec3.atBottomCenterOf(nozzle).add(position());
            for (int i = 0; i < 4; i++) {
                double dx = random.nextGaussian() * .11;
                double dz = random.nextGaussian() * .11;
                level().addParticle(ParticleTypes.FLAME, center.x + dx, center.y, center.z + dz, dx, -0.65, dz);
                level().addParticle(ParticleTypes.CLOUD, center.x, center.y - 1, center.z, 2 * dx, -.25, 2 * dz);
            }
        }
    }

    @Override
    protected void writeAdditional(CompoundTag tag, HolderLookup.Provider registries, boolean spawnPacket) {
        super.writeAdditional(tag, registries, spawnPacket);
        tag.putInt("FlightTicks", elapsed);
    }

    @Override
    protected void readAdditional(CompoundTag tag, boolean spawnData) {
        super.readAdditional(tag, spawnData);
        elapsed = tag.getInt("FlightTicks");
    }

    @Override
    public boolean handlePlayerInteraction(Player player, BlockPos localPos, Direction side, InteractionHand hand) {
        return false;
    }

    @Override
    public void disassemble() {
        // There is no docking controller, and the booster must never place its blocks back into the world.
    }

    @SubscribeEvent
    public static void lockSeat(EntityMountEvent event) {
        if (
            event.isDismounting() && event.getEntityBeingMounted() instanceof CrewRocketEntity rocket &&
                !rocket.releasing && !rocket.isRemoved() && event.getEntityMounting() instanceof ServerPlayer pilot &&
                pilot.isAlive() && pilot.isShiftKeyDown()
        ) {
            event.setCanceled(true);
        }
    }

    private record Flight(SpaceDestination destination, GlobalPos origin, long arrival) {

        private static final Codec<Flight> CODEC = RecordCodecBuilder.create(
            i -> i.group(
                StringRepresentable.fromEnum(SpaceDestination::values).fieldOf("destination")
                    .forGetter(Flight::destination),
                GlobalPos.CODEC.fieldOf("origin").forGetter(Flight::origin),
                Codec.LONG.fieldOf("arrival").forGetter(Flight::arrival)
            ).apply(i, Flight::new)
        );
    }

    static boolean inFlight(ServerPlayer player) {
        return player.hasData(FLIGHT);
    }

    /** Spectating or unloading the rocket cannot cancel a paid flight. */
    @SubscribeEvent
    public static void arrive(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        var flight = player.getExistingDataOrNull(FLIGHT);
        if (
            flight == null || player.level().getGameTime() < flight.arrival() || !player.isAlive() ||
                player.hasDisconnected()
        ) {
            return;
        }
        var level = player.serverLevel();
        player.removeData(FLIGHT);
        if (player.getVehicle() instanceof CrewRocketEntity rocket) {
            rocket.releasing = true;
            player.stopRiding();
            rocket.discard();
        }
        var destination = flight.destination();
        var target = level.getServer().getLevel(destination.dimension());
        if (
            target != null && CelestialGateMachine.teleport(
                player, target, SpaceRoutes.landing(player, target),
                destination.yaw(), destination.pitch()
            )
        ) {
            SpaceRoutes.landed(player, destination);
            if (destination == SpaceDestination.ORBIT) {
                player.sendSystemMessage(Component.translatable(SAMPLE_HINT));
            }
            return;
        }
        // The landing pad may disappear during ascent. Abort at the launch site instead of in midair.
        if (level.dimension() == flight.origin().dimension()) {
            for (var pos : BlockPos.withinManhattan(flight.origin().pos(), 5, 4, 5)) {
                var fallback = SpaceLanding.safePosition(level, pos);
                if (fallback != null) {
                    CelestialGateMachine.teleport(player, level, fallback, player.getYRot(), 0);
                    break;
                }
            }
        }
        player.displayClientMessage(Component.translatable(CelestialGateMachine.NO_LANDING), true);
    }
}
