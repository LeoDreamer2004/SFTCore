package org.leodreamer.sftcore.common.machine.multiblock.space;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.api.machine.expandable.ExpandableMultiblockMachine;
import org.leodreamer.sftcore.common.data.machine.misc.SpaceLayout;
import org.leodreamer.sftcore.common.dimension.space.SpaceDestination;
import org.leodreamer.sftcore.common.dimension.space.SpaceLanding;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableFluidTank;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;
import com.gregtechceu.gtceu.api.sync_system.annotations.SaveField;

import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.api.widget.IWidget;
import brachy.modularui.value.sync.PanelSyncManager;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import org.jetbrains.annotations.Nullable;

import java.util.List;

import static com.gregtechceu.gtceu.api.GTValues.UEV;
import static com.gregtechceu.gtceu.api.GTValues.VA;
import static com.gregtechceu.gtceu.common.data.GTMaterials.RocketFuel;

@DataGenScanned
public final class LaunchComplexMachine extends ExpandableMultiblockMachine implements CargoLogic.Endpoint {

    @RegisterLanguage("Launch to %s")
    private static final String LAUNCH = "gui.sftcore.launch.depart";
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
    private final boolean crew;
    @SaveField
    private int reservedFuel;

    public LaunchComplexMachine(BlockEntityCreationInfo info, boolean crew) {
        super(info, new CargoLogic());
        this.crew = crew;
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
    public @Nullable String runCargoCycle() {
        if (!SpaceNetwork.GROUND.accepts(getLevel())) {
            return GROUND;
        }
        var reason = prepare(false);
        if (reason != null || crew) {
            return reason == null ? "" : reason;
        }
        var result = CargoTransfer.dispatch(this, scale(), () -> prepare(true));
        if (result == null) {
            commit();
        }
        return result;
    }

    private void depart(ServerPlayer player, SpaceDestination destination) {
        var level = player.serverLevel();
        if (
            !crew || !SpaceRoutes.canUse(this, player) || !isRecipeLogicAvailable() ||
                !recipeLogic.isWorkingEnabled() || !SpaceNetwork.GROUND.accepts(level) ||
                destination != SpaceDestination.ORBIT && getExpansionTier() < 2
        ) {
            player.displayClientMessage(Component.translatable(BLOCKED), true);
            return;
        }
        var reason = prepare(false);
        if (reason != null) {
            player.displayClientMessage(Component.translatable(reason), true);
            return;
        }
        var target = level.getServer().getLevel(destination.dimension());
        var landing = target == null ? null : SpaceLanding.find(target);
        if (target == null || landing == null) {
            player.displayClientMessage(Component.translatable(CelestialGateMachine.NO_LANDING), true);
            return;
        }
        reason = prepare(true);
        if (reason != null) {
            player.displayClientMessage(Component.translatable(reason), true);
            return;
        }
        var origin = GlobalPos.of(level.dimension(), player.blockPosition());
        if (!CelestialGateMachine.teleport(player, target, landing, destination.yaw(), destination.pitch())) {
            player.displayClientMessage(Component.translatable(CelestialGateMachine.NO_LANDING), true);
            return;
        }
        commit();
        CrewReturn.issue(player, origin);
        recipeLogic.setStatus(RecipeLogic.Status.WORKING);
    }

    /** Keep partial network withdrawals or a cancelled dimension change credited to the next launch. */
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

    private void commit() {
        reservedFuel -= FUEL * scale();
        ((CargoLogic) recipeLogic).commit(POWER * scale());
    }

    @Override
    public List<IWidget> getWidgetsForDisplay(PanelSyncManager syncManager) {
        var widgets = CargoLogic.display(this, syncManager);
        widgets.addFirst(expansionTierLine());
        widgets.add(CargoLogic.launchCost(this, () -> POWER * scale()));
        widgets.add(
            Text.dynamic(() -> Component.translatable(COST, FUEL * scale())).asWidget().setEnabledIf(w -> isFormed())
        );
        if (crew) {
            for (var destination : SpaceDestination.values()) {
                var name = Component.translatable(destination.dimension().location().toLanguageKey("dimension"));
                int required = destination == SpaceDestination.ORBIT ? 1 : 2;
                widgets.add(
                    CelestialGateMachine.button(
                        this, syncManager, LAUNCH + "." + destination.getSerializedName(),
                        Component.translatable(LAUNCH, name), player -> depart(player, destination)
                    ).setEnabledIf(w -> getExpansionTier() >= required)
                );
            }
        }
        return widgets;
    }
}
