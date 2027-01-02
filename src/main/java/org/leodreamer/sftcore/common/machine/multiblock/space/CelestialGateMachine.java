package org.leodreamer.sftcore.common.machine.multiblock.space;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.api.machine.rack.RackModuleMachine;
import org.leodreamer.sftcore.common.block.SpacePanelBlock.FlightDisplay;
import org.leodreamer.sftcore.common.data.SFTDimensions;
import org.leodreamer.sftcore.common.data.machine.misc.SpaceLayout;
import org.leodreamer.sftcore.common.dimension.space.SpaceDestination;
import org.leodreamer.sftcore.common.dimension.space.SpaceLanding;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.Vec3;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.api.widget.IWidget;
import brachy.modularui.value.sync.BooleanSyncValue;
import brachy.modularui.value.sync.PanelSyncManager;
import org.jetbrains.annotations.Nullable;

import java.util.List;

@DataGenScanned
public final class CelestialGateMachine extends RackModuleMachine<CoherentUplinkMachine>
    implements SpaceRoutes.Endpoint {

    @RegisterLanguage("Reach this destination by crewed rocket first.")
    static final String FIRST_FLIGHT = "gui.sftcore.space.gate.first_flight";
    @RegisterLanguage("No active team gate for this destination")
    static final String NO_GATE = "gui.sftcore.space.gate.missing";
    @RegisterLanguage("Uplink connected")
    private static final String CONNECTED = "gui.sftcore.space.gate.connected";
    @RegisterLanguage("No active uplink")
    private static final String DISCONNECTED = "gui.sftcore.space.gate.disconnected";
    @RegisterLanguage("A 6 T magneto-optic link is required")
    static final String NO_FIELD = "gui.sftcore.space.gate.field";
    @RegisterLanguage("No safe landing site")
    static final String NO_LANDING = "gui.sftcore.space.gate.landing";

    private final SpaceDestination destination;

    public CelestialGateMachine(BlockEntityCreationInfo info, SpaceDestination destination) {
        super(info, CoherentUplinkMachine.class);
        this.destination = destination;
    }

    @Override
    public void formStructure(String name) {
        super.formStructure(name);
        SpaceLayout.align(this);
        onRackChanged();
    }

    @Override
    public void invalidateStructure(String name) {
        super.invalidateStructure(name);
        onRackChanged();
    }

    @Override
    public void onMachineDestroyed() {
        if (getLevel() instanceof ServerLevel level) {
            GateAddress.forget(level, getBlockPos());
        }
        super.onMachineDestroyed();
    }

    @Override
    public void onUnload() {
        if (getLevel() instanceof ServerLevel level) {
            SpaceRoutes.track(level, this, false);
        }
        super.onUnload();
    }

    @Override
    public void recipeLogicStatusChanged(RecipeLogic.Status oldStatus, RecipeLogic.Status newStatus) {
        super.recipeLogicStatusChanged(oldStatus, newStatus);
        scheduleForNextServerTick(this::onRackChanged);
    }

    @Override
    protected void onRackChanged() {
        if (!isRemoved() && getLevel() instanceof ServerLevel level) {
            boolean active = isRecipeLogicAvailable() && isWorkingEnabled() && SpaceNetwork.isGround(level);
            if (active) {
                var address = GateAddress.of(this);
                var target = level.getServer().getLevel(destination.dimension());
                if (address != null && target != null) {
                    address.remember(target);
                }
            }
            SpaceRoutes.track(level, this, active);
            SpaceNetwork.setActive(this, active);
        }
    }

    @Override
    public List<IWidget> getWidgetsForDisplay(PanelSyncManager syncManager) {
        var connected = new BooleanSyncValue(() -> SpaceRoutes.connected(this));
        syncManager.syncValue("gateConnected", connected);
        return List.of(
            Text.dynamic(
                () -> connected.getBoolValue() ?
                    Component.translatable(CONNECTED).withStyle(ChatFormatting.AQUA) :
                    Component.translatable(DISCONNECTED).withStyle(ChatFormatting.YELLOW)
            ).asWidget()
        );
    }

    ResourceKey<Level> targetDimension() {
        return destination.dimension();
    }

    boolean online() {
        // Field entry and remote route lookup both verify ownership of this gate and its core.
        var uplink = getHost();
        return uplink != null && uplink.supports(MagnetoOpticModulatorMachine.TRAVEL);
    }

    boolean checkTravel(ServerPlayer player, boolean outbound) {
        if (outbound && !SpaceRoutes.hasLanded(player, destination)) {
            player.displayClientMessage(Component.translatable(FIRST_FLIGHT), true);
            return false;
        }
        if (!online()) {
            player.displayClientMessage(Component.translatable(NO_FIELD), true);
            return false;
        }
        return true;
    }

    void travelToSpace(ServerPlayer player, GateAddress address) {
        var target = player.serverLevel().getServer().getLevel(targetDimension());
        if (target == null) {
            player.displayClientMessage(Component.translatable(NO_LANDING), true);
            return;
        }
        address.remember(target);
        if (!teleport(player, target, SpaceRoutes.landing(player, target), destination.yaw(), destination.pitch())) {
            player.displayClientMessage(Component.translatable(NO_LANDING), true);
        }
    }

    public static void returnFromDisplay(ServerPlayer player, BlockPos pos) {
        GateTravel.returnToGround(player, pos);
    }

    static boolean validDisplay(ServerPlayer player, BlockPos pos) {
        var level = player.serverLevel();
        if (
            !SFTDimensions.isVacuum(level) || !level.isLoaded(pos) ||
                !level.getBlockState(pos).getOptionalValue(FlightDisplay.BACK).orElse(false)
        ) {
            return false;
        }
        var type = level.dimension() == SFTDimensions.LOW_EARTH_ORBIT ? StationCoreMachine.class :
            OutpostCoreMachine.class;
        return SpaceRoutes.all(player, type).anyMatch(
            core -> core.getLevel() == level && pos.equals(SpaceLayout.returnDisplay(core)) &&
                SpaceRoutes.canUse(core, player, pos)
        );
    }

    boolean arrive(ServerPlayer player) {
        if (!(getLevel() instanceof ServerLevel serverLevel)) {
            return false;
        }
        // Use only the mandated air cells, independent of gate variant, rotation and mirroring.
        var air = getDefaultPatternState().getCache().long2ObjectEntrySet().stream()
            .filter(entry -> entry.getValue().getBlockState().isAir())
            .map(entry -> BlockPos.of(entry.getLongKey())).toList();
        var aperture = BoundingBox.encapsulatingPositions(air).orElse(null);
        if (aperture == null) {
            return false;
        }
        var center = aperture.getCenter();
        var feet = new BlockPos(center.getX(), aperture.minY(), center.getZ());
        return serverLevel.isLoaded(feet) &&
            teleport(player, serverLevel, SpaceLanding.safePosition(serverLevel, feet), getFrontFacing().toYRot(), 0);
    }

    static boolean teleport(
        ServerPlayer player, ServerLevel target, @Nullable Vec3 landing, float yaw, float pitch
    ) {
        if (landing == null) {
            return false;
        }
        player.closeContainer();
        player.teleportTo(target, landing.x, landing.y, landing.z, yaw, pitch);
        if (player.level() != target) {
            return false;
        }
        player.setDeltaMovement(Vec3.ZERO);
        player.resetFallDistance();
        if (target.dimension() == SFTDimensions.LOW_EARTH_ORBIT) {
            player.setData(
                SpaceRoutes.ORBITAL_SAMPLE_SITE,
                BlockPos.containing(player.getX(), Math.nextDown(player.getY()), player.getZ())
            );
        }
        return true;
    }
}
