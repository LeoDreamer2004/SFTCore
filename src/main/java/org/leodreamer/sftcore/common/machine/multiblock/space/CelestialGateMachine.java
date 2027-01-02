package org.leodreamer.sftcore.common.machine.multiblock.space;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.api.machine.modular.ModularCoreMachine;
import org.leodreamer.sftcore.api.machine.rack.RackModuleMachine;
import org.leodreamer.sftcore.common.data.SFTBlocks;
import org.leodreamer.sftcore.common.data.SFTDimensions;
import org.leodreamer.sftcore.common.data.SFTItems;
import org.leodreamer.sftcore.common.data.machine.misc.SpaceLayout;
import org.leodreamer.sftcore.common.dimension.space.SpaceDestination;
import org.leodreamer.sftcore.common.dimension.space.SpaceLanding;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.Vec3;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.api.widget.IWidget;
import brachy.modularui.drawable.GuiTextures;
import brachy.modularui.value.sync.BooleanSyncValue;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widgets.ButtonWidget;
import com.mojang.blaze3d.platform.InputConstants;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

@DataGenScanned
@EventBusSubscriber(modid = SFTCore.MOD_ID)
public final class CelestialGateMachine extends RackModuleMachine<CoherentUplinkMachine>
    implements SpaceRoutes.Endpoint {

    @RegisterLanguage("Travel to %s")
    private static final String TRAVEL = "gui.sftcore.space.gate.travel";
    @RegisterLanguage("Return to ground")
    private static final String RETURN = "gui.sftcore.space.gate.return";
    @RegisterLanguage("With a live team gate, sneak and right-click the landing site empty-handed to return")
    static final String RETURN_HINT = "gui.sftcore.space.gate.return_hint";
    @RegisterLanguage("Land here by crewed rocket before using this gate.")
    private static final String FIRST_FLIGHT = "gui.sftcore.space.gate.first_flight";
    @RegisterLanguage("No active team gate for this destination")
    private static final String NO_GATE = "gui.sftcore.space.gate.missing";
    @RegisterLanguage("Uplink connected")
    private static final String CONNECTED = "gui.sftcore.space.gate.connected";
    @RegisterLanguage("No active uplink")
    private static final String DISCONNECTED = "gui.sftcore.space.gate.disconnected";
    @RegisterLanguage("A 6 T magneto-optic link is required")
    private static final String NO_FIELD = "gui.sftcore.space.gate.field";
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
            SpaceRoutes.track(level, this, active);
            SpaceNetwork.setActive(this, active);
        }
    }

    @Override
    public List<IWidget> getWidgetsForDisplay(PanelSyncManager syncManager) {
        var connected = new BooleanSyncValue(() -> SpaceRoutes.connected(this));
        syncManager.syncValue("gateConnected", connected);
        var name = Component.translatable(destination.dimension().location().toLanguageKey("dimension"));
        return List.of(
            Text.dynamic(
                () -> connected.getBoolValue() ?
                    Component.translatable(CONNECTED).withStyle(ChatFormatting.AQUA) :
                    Component.translatable(DISCONNECTED).withStyle(ChatFormatting.YELLOW)
            ).asWidget(),
            button(this, syncManager, TRAVEL, Component.translatable(TRAVEL, name), this::depart)
        );
    }

    static IWidget returnButton(ModularCoreMachine core, PanelSyncManager syncManager) {
        return button(
            core, syncManager, RETURN, Component.translatable(RETURN),
            player -> returnPlayer(player, core, core.getBlockPos())
        );
    }

    static ButtonWidget<?> button(
        MultiblockControllerMachine machine, PanelSyncManager syncManager, String key, Component label,
        Consumer<ServerPlayer> action
    ) {
        return button(machine, syncManager, key, () -> label, action);
    }

    static ButtonWidget<?> button(
        MultiblockControllerMachine machine, PanelSyncManager syncManager, String key, Supplier<Component> label,
        Consumer<ServerPlayer> action
    ) {
        syncManager.registerServerSyncedAction(key, packet -> {
            if (syncManager.getPlayer() instanceof ServerPlayer player) {
                action.accept(player);
            }
        });
        return new ButtonWidget<>().widthRel(1).height(18).background(GuiTextures.MC_BUTTON)
            .overlay(Text.dynamic(label)).setEnabledIf(widget -> machine.isFormed())
            .onMousePressed((context, button) -> {
                if (button != InputConstants.MOUSE_BUTTON_LEFT) {
                    return false;
                }
                syncManager.callSyncedAction(key);
                return true;
            });
    }

    boolean targets(ResourceKey<Level> dimension) {
        return destination.dimension() == dimension;
    }

    boolean online() {
        // Local UI actions and remote route lookup both verify ownership of this gate and its core.
        var uplink = getHost();
        return uplink != null && uplink.supports(MagnetoOpticModulatorMachine.TRAVEL);
    }

    void depart(ServerPlayer player) {
        if (!SpaceRoutes.canUse(this, player)) {
            player.displayClientMessage(Component.translatable(NO_GATE), true);
            return;
        }
        if (!SpaceRoutes.hasLanded(player, destination)) {
            player.displayClientMessage(Component.translatable(FIRST_FLIGHT), true);
            return;
        }
        if (!online()) {
            player.displayClientMessage(Component.translatable(NO_FIELD), true);
            return;
        }
        var target = player.serverLevel().getServer().getLevel(destination.dimension());
        if (
            target != null &&
                teleport(player, target, SpaceRoutes.landing(player, target), destination.yaw(), destination.pitch())
        ) {
            player.sendSystemMessage(Component.translatable(RETURN_HINT));
        } else {
            player.displayClientMessage(Component.translatable(NO_LANDING), true);
        }
    }

    public static void returnFromDisplay(ServerPlayer player, BlockPos pos) {
        var core = SpaceRoutes.all(player, OutpostCoreMachine.class)
            .filter(machine -> machine.getLevel() == player.level() && pos.equals(SpaceLayout.returnDisplay(machine)))
            .findFirst().orElse(null);
        returnPlayer(player, core, pos);
    }

    private static void returnPlayer(ServerPlayer player, @Nullable ModularCoreMachine core, BlockPos pos) {
        if (core == null || !SpaceRoutes.canUse(core, player, pos) || !SFTDimensions.isVacuum(player.level())) {
            player.displayClientMessage(Component.translatable(NO_GATE), true);
            return;
        }
        returnToGround(player);
    }

    // Reserve the gesture only at the original pad or on the block beneath this player's arrival.
    @SubscribeEvent
    public static void onLandingPadUse(PlayerInteractEvent.RightClickBlock event) {
        var player = event.getEntity();
        var pos = event.getPos();
        var level = event.getLevel();
        boolean sampling = level.dimension() == SFTDimensions.LOW_EARTH_ORBIT &&
            player.getMainHandItem().is(SFTBlocks.MLI_FOIL.asItem());
        if (
            event.getHand() != InteractionHand.MAIN_HAND || !player.isShiftKeyDown() ||
                (!sampling && !player.getMainHandItem().isEmpty()) || !player.getOffhandItem().isEmpty() ||
                !player.isAlive() || player.isSpectator() || player.isPassenger() || player.isVehicle() ||
                event.getFace() != Direction.UP || !SFTDimensions.isVacuum(level) ||
                !player.canInteractWithBlock(pos, 0) || level.getBlockEntity(pos) != null ||
                !pos.equals(player.getExistingDataOrNull(SpaceRoutes.LANDING_FLOOR)) &&
                    !SpaceLanding.isAnchorFloor(level, pos)
        ) {
            return;
        }
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide()));
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return;
        }
        if (sampling) {
            if (!SpaceRoutes.hasLanded(serverPlayer, SpaceDestination.ORBIT)) {
                serverPlayer.displayClientMessage(Component.translatable(FIRST_FLIGHT), true);
                return;
            }
            serverPlayer.getMainHandItem().consume(1, serverPlayer);
            serverPlayer.getInventory().placeItemBackInInventory(SFTItems.SOLAR_WIND_FOIL.asStack());
        } else {
            returnToGround(serverPlayer);
        }
    }

    static boolean returnToLaunch(ServerPlayer player, GlobalPos origin) {
        var level = player.serverLevel().getServer().getLevel(origin.dimension());
        if (level == null || !SpaceNetwork.isGround(level)) {
            return false;
        }
        for (var pos : BlockPos.withinManhattan(origin.pos(), 5, 4, 5)) {
            var landing = SpaceLanding.safePosition(level, pos);
            if (landing != null) {
                return teleport(player, level, landing, player.getYRot(), 0);
            }
        }
        return false;
    }

    private static void returnToGround(ServerPlayer player) {
        var origin = SpaceRoutes.returnSite(player);
        if (origin != null && returnToLaunch(player, origin)) {
            return;
        }
        var gates = SpaceRoutes.all(player, CelestialGateMachine.class)
            .filter(gate -> gate.targets(player.level().dimension())).toList();
        String failure = origin == null ? NO_GATE : NO_LANDING;
        for (var gate : gates) {
            if (!gate.online()) {
                if (NO_GATE.equals(failure)) {
                    failure = NO_FIELD;
                }
                continue;
            }
            if (gate.arrive(player)) {
                return;
            }
            failure = NO_LANDING;
        }
        player.displayClientMessage(Component.translatable(failure), true);
    }

    private boolean arrive(ServerPlayer player) {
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
        if (SFTDimensions.isVacuum(target)) {
            player.setData(
                SpaceRoutes.LANDING_FLOOR,
                BlockPos.containing(player.getX(), Math.nextDown(player.getY()), player.getZ())
            );
        }
        return true;
    }
}
