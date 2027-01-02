package org.leodreamer.sftcore.common.machine.multiblock.space;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;

import brachy.modularui.api.widget.IWidget;
import brachy.modularui.value.sync.PanelSyncManager;
import org.jetbrains.annotations.Nullable;

import java.util.List;

import static com.gregtechceu.gtceu.api.GTValues.UEV;
import static com.gregtechceu.gtceu.api.GTValues.VA;

/** Magnetic launch requires no sunlight; all three longitude zones are usable. */
public final class MassDriverMachine extends MercuryMachine implements CargoLogic.Endpoint {

    private static final int STACKS = 8;
    private static final long PULSE = VA[UEV] * 8L;

    public MassDriverMachine(BlockEntityCreationInfo info) {
        super(info, false, new CargoLogic());
    }

    @Override
    public @Nullable String runCargoCycle() {
        var cargo = (CargoLogic) recipeLogic;
        if (!cargo.canPay(energyContainer, PULSE)) {
            return CargoLogic.NO_POWER;
        }
        var result = CargoTransfer.dispatch(
            this, STACKS, () -> cargo.reserve(energyContainer, PULSE) ? null : CargoLogic.NO_POWER
        );
        if (result == null) {
            cargo.commit(PULSE);
        }
        return result;
    }

    @Override
    public List<IWidget> getWidgetsForDisplay(PanelSyncManager syncManager) {
        var widgets = super.getWidgetsForDisplay(syncManager);
        widgets.add(CargoLogic.launchCost(this, () -> PULSE));
        widgets.add(CargoLogic.message(syncManager, ((CargoLogic) recipeLogic)::reason));
        return widgets;
    }
}
