package org.leodreamer.sftcore.common.machine.multiblock.space;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.api.machine.expandable.ExpandableMultiblockMachine;
import org.leodreamer.sftcore.common.data.machine.misc.SpaceLayout;
import org.leodreamer.sftcore.common.dimension.space.SpaceDestination;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableFluidTank;
import com.gregtechceu.gtceu.api.sync_system.annotations.SaveField;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.api.widget.IWidget;
import brachy.modularui.drawable.GuiTextures;
import brachy.modularui.value.sync.BooleanSyncValue;
import brachy.modularui.value.sync.IntSyncValue;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widgets.ButtonWidget;
import com.mojang.blaze3d.platform.InputConstants;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Supplier;

import static com.gregtechceu.gtceu.api.GTValues.UEV;
import static com.gregtechceu.gtceu.api.GTValues.VA;
import static com.gregtechceu.gtceu.common.data.GTMaterials.RocketFuel;

@DataGenScanned
public final class LaunchComplexMachine extends ExpandableMultiblockMachine implements CargoLogic.Endpoint {

    @RegisterLanguage("Launch to %s")
    private static final String LAUNCH = "gui.sftcore.launch.depart";
    @RegisterLanguage("Destination: %s")
    private static final String DESTINATION = "gui.sftcore.launch.destination";
    @RegisterLanguage("Landing only")
    private static final String DIRECT = "gui.sftcore.launch.direct";
    @RegisterLanguage("Deploy station core")
    private static final String STATION = "gui.sftcore.launch.station";
    @RegisterLanguage("Deploy outpost core")
    private static final String OUTPOST = "gui.sftcore.launch.outpost";
    @RegisterLanguage("Confirm ignition")
    private static final String CONFIRM = "gui.sftcore.launch.confirm";
    @RegisterLanguage("Rocket or flight path blocked")
    private static final String OBSTRUCTED = "gui.sftcore.launch.obstructed";
    @RegisterLanguage("Ground launch required")
    private static final String GROUND = "gui.sftcore.launch.ground";
    @RegisterLanguage("Insufficient rocket fuel")
    private static final String NO_FUEL = "gui.sftcore.launch.fuel";
    @RegisterLanguage("Launch unavailable")
    private static final String BLOCKED = "gui.sftcore.launch.blocked";
    @RegisterLanguage("Rocket fuel: %s mB")
    private static final String COST = "gui.sftcore.launch.cost";

    private static final int FUEL = 1_000;
    private static final long POWER = 4L * VA[UEV];
    @SaveField
    private int reservedFuel;

    public LaunchComplexMachine(BlockEntityCreationInfo info) {
        super(info, new CargoLogic());
    }

    @Override
    public void formStructure(String name) {
        super.formStructure(name);
        SpaceLayout.align(this);
    }

    private int scale() {
        return getExpansionTier() >= 2 ? 4 : 1;
    }

    @Override
    public String runCargoCycle() {
        if (!SpaceNetwork.isGround(getLevel())) {
            return GROUND;
        }
        return Objects.requireNonNullElse(prepare(false), "");
    }

    private @Nullable Component depart(ServerPlayer player, SpaceDestination destination, boolean deploy) {
        var level = player.serverLevel();
        if (
            !SpaceRoutes.canUse(this, player) || CrewRocketEntity.inFlight(player) || !isRecipeLogicAvailable() ||
                !recipeLogic.isWorkingEnabled() || !SpaceNetwork.isGround(level) ||
                destination != SpaceDestination.ORBIT && getExpansionTier() < 2
        ) {
            return Component.translatable(BLOCKED);
        }
        var reason = prepare(false);
        if (reason != null) {
            return Component.translatable(reason);
        }
        var target = level.getServer().getLevel(destination.dimension());
        if (target == null || !deploy && SpaceRoutes.landing(player, target) == null) {
            return Component.translatable(CelestialGateMachine.NO_LANDING);
        }
        var rocket = new RocketContraption();
        if (!rocket.assemble(level, getBlockPos()) || !rocket.canLaunch(player)) {
            return Component.translatable(OBSTRUCTED);
        }
        // Liftoff unforms the multiblock and clears the expansion tier. Freeze the price before release.
        int factor = scale();
        try (var payload = new CoreDeployment(this)) {
            if (deploy) {
                var error = payload.deploy(player, target);
                if (error != null) {
                    return error;
                }
            }
            reason = prepare(true);
            if (reason != null) {
                return Component.translatable(reason);
            }
            if (!CrewRocketEntity.launch(player, getBlockPos(), rocket, destination)) {
                return Component.translatable(BLOCKED);
            }
            payload.commit();
            reservedFuel -= FUEL * factor;
            ((CargoLogic) recipeLogic).commit(POWER * factor);
            return null;
        }
    }

    /** Keep partial network withdrawals or a cancelled boarding credited to the next launch. */
    @Nullable
    private String prepare(boolean reserve) {
        int fuel = FUEL * scale() - reservedFuel;
        var cargo = (CargoLogic) recipeLogic;
        long cost = POWER * scale();
        if (!cargo.canPay(energyContainer, cost)) {
            return CargoLogic.NO_POWER;
        }
        for (var handler : getCapabilitiesFlat(IO.IN, FluidRecipeCapability.CAP)) {
            if (fuel > 0 && handler instanceof NotifiableFluidTank tank) {
                int taken = tank.drainInternal(
                    RocketFuel.getFluid(fuel), reserve ? FluidAction.EXECUTE : FluidAction.SIMULATE
                ).getAmount();
                fuel -= taken;
                if (reserve && taken > 0) {
                    reservedFuel += taken;
                    setChanged();
                }
            }
        }
        if (fuel > 0) {
            return NO_FUEL;
        }
        return reserve && !cargo.reserve(energyContainer, cost) ? CargoLogic.NO_POWER : null;
    }

    @Override
    public List<IWidget> getWidgetsForDisplay(PanelSyncManager syncManager) {
        var widgets = CargoLogic.display(this, syncManager);
        widgets.addFirst(expansionTierLine());
        widgets.add(CargoLogic.launchCost(this, () -> POWER * scale()));
        widgets.add(
            Text.dynamic(() -> Component.translatable(COST, FUEL * scale())).asWidget().setEnabledIf(w -> isFormed())
        );
        new Controls().addTo(widgets, syncManager);
        return widgets;
    }

    /** Per open menu: another player's choices can never redirect or confirm this flight. */
    private final class Controls {

        private int selected;
        private boolean build;
        private long armedUntil;
        private int armedTier;

        private boolean armed() {
            return armedTier == getExpansionTier() && armedUntil > getLevel().getGameTime();
        }

        private void addTo(List<IWidget> widgets, PanelSyncManager sync) {
            var route = new IntSyncValue(() -> selected);
            var deploy = new BooleanSyncValue(() -> build);
            var ready = new BooleanSyncValue(this::armed);
            sync.syncValue("destination", route);
            sync.syncValue("payload", deploy);
            sync.syncValue("armed", ready);
            widgets.add(
                button(
                    sync, DESTINATION, () -> Component.translatable(DESTINATION, name(route.getIntValue())),
                    player -> {
                        selected = getExpansionTier() == 1 ? 0 : (selected + 1) % SpaceDestination.values().length;
                        armedUntil = 0;
                    }
                )
            );
            widgets.add(
                button(
                    sync, DIRECT,
                    () -> Component
                        .translatable(!deploy.getBoolValue() ? DIRECT : route.getIntValue() == 0 ? STATION : OUTPOST),
                    player -> {
                        build = !build;
                        armedUntil = 0;
                    }
                )
            );
            widgets.add(
                button(
                    sync, LAUNCH, () -> ready.getBoolValue() ?
                        Component.translatable(CONFIRM).withStyle(ChatFormatting.GOLD) :
                        Component.translatable(LAUNCH, name(route.getIntValue())),
                    this::confirm
                )
            );
        }

        private ButtonWidget<?> button(
            PanelSyncManager sync, String key, Supplier<Component> label,
            Consumer<ServerPlayer> action
        ) {
            sync.registerServerSyncedAction(key, packet -> {
                if (sync.getPlayer() instanceof ServerPlayer player) {
                    action.accept(player);
                }
            });
            return new ButtonWidget<>().widthRel(1).height(18).background(GuiTextures.MC_BUTTON)
                .overlay(Text.dynamic(label)).setEnabledIf(widget -> isFormed())
                .onMousePressed((context, button) -> {
                    if (button != InputConstants.MOUSE_BUTTON_LEFT) {
                        return false;
                    }
                    sync.callSyncedAction(key);
                    return true;
                });
        }

        private Component name(int index) {
            return Component
                .translatable(SpaceDestination.values()[index].dimension().location().toLanguageKey("dimension"));
        }

        private void confirm(ServerPlayer player) {
            if (!armed()) {
                armedTier = getExpansionTier();
                armedUntil = getLevel().getGameTime() + 160;
                return;
            }
            if (armedUntil - getLevel().getGameTime() > 150) {
                return;
            }
            armedUntil = 0;
            var failure = depart(player, SpaceDestination.values()[selected], build);
            if (failure != null) {
                player.sendSystemMessage(failure);
            }
        }
    }
}
