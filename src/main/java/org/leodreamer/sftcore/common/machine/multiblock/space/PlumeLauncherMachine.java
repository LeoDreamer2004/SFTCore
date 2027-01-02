package org.leodreamer.sftcore.common.machine.multiblock.space;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.api.machine.expandable.ExpandableMultiblockMachine;
import org.leodreamer.sftcore.api.machine.modular.ModularLink;
import org.leodreamer.sftcore.api.machine.modular.ModularNetwork;
import org.leodreamer.sftcore.api.optics.OpticalBand;
import org.leodreamer.sftcore.common.data.SFTBlocks;
import org.leodreamer.sftcore.common.data.machine.misc.SpaceLayout;
import org.leodreamer.sftcore.common.dimension.space.EuropaPlumes;
import org.leodreamer.sftcore.common.dimension.space.EuropaStorm;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;
import com.gregtechceu.gtceu.utils.lang.FormattingUtil;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.api.widget.IWidget;
import brachy.modularui.value.sync.PanelSyncManager;
import org.jetbrains.annotations.Nullable;

import java.util.List;

import static com.gregtechceu.gtceu.api.GTValues.UEV;
import static com.gregtechceu.gtceu.api.GTValues.UHV;
import static com.gregtechceu.gtceu.api.GTValues.VA;

@DataGenScanned
public final class PlumeLauncherMachine extends ExpandableMultiblockMachine
    implements SpaceNetwork.Member, CargoLogic.Endpoint {

    @RegisterLanguage("Center the base six blocks above an active Europa vent")
    private static final String NO_VENT = "gui.sftcore.plume.no_vent";
    @RegisterLanguage("Vent pressure: %s%%")
    private static final String PRESSURE = "gui.sftcore.plume.pressure";
    @RegisterLanguage("DUV launch window open")
    private static final String STORM = "gui.sftcore.plume.storm";
    @RegisterLanguage("Harvest: %s EU")
    private static final String COST = "gui.sftcore.plume.cost";

    private static final long HARVEST = VA[UHV] * 4L;
    private static final long LAUNCH = VA[UEV] * 4L;
    private final ModularLink link;

    public PlumeLauncherMachine(BlockEntityCreationInfo info) {
        super(info, new CargoLogic());
        link = attachTrait(SpaceNetwork.OUTPOST.link());
    }

    @Override
    public void onNetworkChanged(ModularNetwork network) {
        if (!network.enabled() && recipeLogic.isWorking()) {
            recipeLogic.setStatus(RecipeLogic.Status.IDLE);
        }
    }

    private BlockPos intake() {
        // Keep all five cells between the natural fissure and the base clear.
        return SpaceLayout.baseCenter(this).below(6);
    }

    @Nullable
    private EuropaPlumes.Field ventField() {
        var vent = intake();
        var field = EuropaPlumes.fieldAt(vent.getX(), vent.getZ());
        return field != null && field.status(getLevel(), vent) == EuropaPlumes.VentStatus.ACTIVE ? field : null;
    }

    private boolean launchWindow() {
        return getExpansionTier() >= 2 && EuropaStorm.isPeak(getLevel().getGameTime());
    }

    @Override
    public @Nullable String runCargoCycle() {
        var field = ventField();
        if (field == null) {
            return NO_VENT;
        }
        if (!link.network().enabled()) {
            return CargoLogic.OFFLINE;
        }
        var cargo = (CargoLogic) recipeLogic;
        if (!cargo.canPay(energyContainer, HARVEST)) {
            return CargoLogic.NO_POWER;
        }
        float pressure = field.pressure(getLevel().getGameTime());
        if (launchWindow() && cargo.canPay(energyContainer, LAUNCH)) {
            var payload = SFTBlocks.ICE_SPIRES.asStack(Math.round(16 * pressure));
            var ring = SpaceRoutes.all(this, OrbitalCaptureRingMachine.class)
                .filter(receiver -> receiver.accepts(OpticalBand.DUV) && receiver.reserve(payload))
                .findFirst().orElse(null);
            if (ring != null) {
                if (!cargo.reserve(energyContainer, LAUNCH)) {
                    return CargoLogic.NO_POWER;
                }
                CargoTransfer.produce(ring, payload);
                cargo.commit(LAUNCH);
                return null;
            }
        }
        // With no receiver the lower tower still operates, but never produces a second copy of a launch.
        var ice = SFTBlocks.ICE_SPIRES.asStack(Math.round(4 * pressure));
        if (!CargoTransfer.insert(this, ice, true).isEmpty()) {
            return CargoLogic.FULL;
        }
        if (!cargo.reserve(energyContainer, HARVEST)) {
            return CargoLogic.NO_POWER;
        }
        CargoTransfer.produce(this, ice);
        cargo.commit(HARVEST);
        return null;
    }

    @Override
    public List<IWidget> getWidgetsForDisplay(PanelSyncManager syncManager) {
        var widgets = CargoLogic.display(this, syncManager);
        widgets.addFirst(expansionTierLine());
        widgets.add(
            Text.lang(COST, FormattingUtil.formatNumbers(HARVEST)).asWidget().setEnabledIf(widget -> isFormed())
        );
        widgets.add(CargoLogic.launchCost(this, () -> getExpansionTier() >= 2 ? LAUNCH : 0));
        widgets.add(
            Text.dynamic(() -> {
                var field = ventField();
                return field == null ? Component.empty() :
                    Component.translatable(PRESSURE, Math.round(100 * field.pressure(getLevel().getGameTime())));
            }).asWidget().setEnabledIf(widget -> isFormed())
        );
        widgets.add(Text.lang(STORM).asWidget().setEnabledIf(widget -> launchWindow()));
        return widgets;
    }
}
