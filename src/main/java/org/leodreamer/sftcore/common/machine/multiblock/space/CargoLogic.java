package org.leodreamer.sftcore.common.machine.multiblock.space;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;

import com.gregtechceu.gtceu.api.capability.IEnergyContainer;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;
import com.gregtechceu.gtceu.api.sync_system.annotations.SaveField;
import com.gregtechceu.gtceu.common.mui.GTMultiblockTextUtil;
import com.gregtechceu.gtceu.utils.lang.FormattingUtil;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.api.widget.IWidget;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.value.sync.StringSyncValue;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.LongSupplier;
import java.util.function.Supplier;

import static com.gregtechceu.gtceu.api.GTValues.SECONDS;

/** Instant deliveries use GT's power switch and activity state, but never start a recipe. */
@DataGenScanned
final class CargoLogic extends RecipeLogic {

    @RegisterLanguage("Insufficient energy")
    static final String NO_POWER = "gui.sftcore.cargo.no_power";
    @RegisterLanguage("Waiting for cargo")
    static final String NO_CARGO = "gui.sftcore.cargo.no_cargo";
    @RegisterLanguage("No matching capture ring available")
    static final String NO_RING = "gui.sftcore.cargo.no_ring";
    @RegisterLanguage("Output bus full")
    static final String FULL = "gui.sftcore.cargo.full";
    @RegisterLanguage("Outpost offline")
    static final String OFFLINE = "gui.sftcore.cargo.offline";
    @RegisterLanguage("Launch: %s EU")
    private static final String COST = "gui.sftcore.cargo.cost";

    interface Endpoint {

        /** Return a localized reason for idling, or null if the cycle completed. */
        @Nullable
        String runCargoCycle();
    }

    private String reason = "";
    @SaveField
    private long reservedEnergy;

    boolean canPay(@Nullable IEnergyContainer supply, long cost) {
        return supply != null && supply.getEnergyStored() >= cost - reservedEnergy;
    }

    /** A partial draw, rejected transfer or cancelled teleport stays credited to the next shipment. */
    boolean reserve(@Nullable IEnergyContainer supply, long cost) {
        if (supply != null && reservedEnergy < cost) {
            reservedEnergy += supply.removeEnergy(cost - reservedEnergy);
            getMachine().setChanged();
        }
        return reservedEnergy >= cost;
    }

    void commit(long cost) {
        reservedEnergy -= cost;
        getMachine().setChanged();
    }

    @Override
    public void serverTick() {
        if (
            getMachine().getOffsetTimer() % SECONDS != 0 || !isWorkingEnabled() ||
                !getRLMachine().isRecipeLogicAvailable()
        ) {
            return;
        }
        var result = ((Endpoint) getMachine()).runCargoCycle();
        reason = Objects.requireNonNullElse(result, "");
        setStatus(result == null ? Status.WORKING : Status.IDLE);
    }

    @Override
    public void setWorkingEnabled(boolean enabled) {
        if (!isRemote()) {
            reason = "";
            setSuspendAfterFinish(false);
            setStatus(enabled ? Status.IDLE : Status.SUSPEND);
        }
    }

    static List<IWidget> display(WorkableElectricMultiblockMachine machine, PanelSyncManager syncManager) {
        var widgets = new ArrayList<IWidget>();
        widgets.add(GTMultiblockTextUtil.addWorkingStatusLine(machine, syncManager));
        var logic = (CargoLogic) machine.getRecipeLogic();
        widgets.add(message(syncManager, logic::reason));
        return widgets;
    }

    String reason() {
        return isWorkingEnabled() && getRLMachine().isRecipeLogicAvailable() ? reason : "";
    }

    static IWidget launchCost(WorkableElectricMultiblockMachine machine, LongSupplier eu) {
        return Text.dynamic(() -> Component.translatable(COST, FormattingUtil.formatNumbers(eu.getAsLong())))
            .asWidget().setEnabledIf(widget -> machine.isFormed() && eu.getAsLong() > 0);
    }

    static IWidget message(PanelSyncManager syncManager, Supplier<String> key) {
        var message = new StringSyncValue(key, value -> {});
        syncManager.syncValue("cargoStatus", message);
        return Text.dynamic(() -> Component.translatable(message.getStringValue()).withStyle(ChatFormatting.GOLD))
            .asWidget().widthRel(1).setEnabledIf(widget -> !message.getStringValue().isEmpty());
    }
}
