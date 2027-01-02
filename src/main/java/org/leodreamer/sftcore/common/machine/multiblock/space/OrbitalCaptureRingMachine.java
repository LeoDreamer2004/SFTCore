package org.leodreamer.sftcore.common.machine.multiblock.space;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.api.machine.modular.ModularNetwork;
import org.leodreamer.sftcore.api.machine.modular.ModularUnitMachine;
import org.leodreamer.sftcore.api.optics.OpticalBand;
import org.leodreamer.sftcore.common.optics.OpticalDevice;
import org.leodreamer.sftcore.common.optics.OpticalPorts;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;

import net.minecraft.world.item.ItemStack;

import brachy.modularui.api.widget.IWidget;
import brachy.modularui.value.sync.PanelSyncManager;
import lombok.Getter;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

@DataGenScanned
public final class OrbitalCaptureRingMachine extends ModularUnitMachine
    implements SpaceNetwork.Member, SpaceRoutes.Endpoint, OpticalDevice {

    @RegisterLanguage("Supply NUV or DUV light")
    private static final String NO_LIGHT = "gui.sftcore.capture.no_light";
    @RegisterLanguage("NUV: cargo beacons")
    private static final String CARGO = "gui.sftcore.capture.cargo";
    @RegisterLanguage("DUV: Europa plumes")
    private static final String PLUME = "gui.sftcore.capture.plume";

    @Getter
    private final OpticalPorts opticalPorts = new OpticalPorts();
    private String issue = "";
    private long lastRequest;

    public OrbitalCaptureRingMachine(BlockEntityCreationInfo info) {
        super(info, SpaceNetwork.ORBIT.link());
    }

    @Override
    public void onNetworkChanged(ModularNetwork network) {
        if (network.enabled()) {
            opticalPorts.refresh(this);
        } else {
            opticalPorts.clear();
        }
        opticsChanged();
    }

    @Override
    public void onPartUnload() {
        opticalPorts.clear();
        super.onPartUnload();
        opticsChanged();
    }

    @Override
    public void opticsChanged() {
        issue = "";
        SpaceNetwork.setActive(this, band() != null);
    }

    @Nullable
    private OpticalBand band() {
        if (
            !isFormed() || getDefaultPatternState().hasErrors() || !getModularNetwork().enabled() ||
                opticalPorts.getInputs().size() != 1
        ) {
            return null;
        }
        var port = opticalPorts.getInputs().getFirst();
        var beam = port.beam();
        if (port.isRemoved() || !port.isWorkingEnabled() || beam == null || beam.light().flux() <= 0) {
            return null;
        }
        var band = beam.light().band();
        return band == OpticalBand.NUV || band == OpticalBand.DUV ? band : null;
    }

    boolean accepts(OpticalBand required) {
        return band() == required;
    }

    /** Check the destination before requesting station cooling or debiting the sender. */
    boolean reserve(ItemStack payload) {
        lastRequest = getLevel().getGameTime();
        if (!CargoTransfer.insert(this, payload, true).isEmpty()) {
            issue = CargoLogic.FULL;
        } else {
            issue = StationHeat.request(this, 8) ? "" : StationHeat.OVERLOAD;
        }
        return issue.isEmpty();
    }

    private String status() {
        if (!getModularNetwork().enabled()) {
            return "";
        }
        if (!issue.isEmpty() && getLevel().getGameTime() - lastRequest <= 20) {
            return issue;
        }
        return switch (band()) {
            case NUV -> CARGO;
            case DUV -> PLUME;
            case null, default -> NO_LIGHT;
        };
    }

    @Override
    public List<IWidget> getWidgetsForDisplay(PanelSyncManager syncManager) {
        var widgets = new ArrayList<>(super.getWidgetsForDisplay(syncManager));
        widgets.add(CargoLogic.message(syncManager, this::status));
        return widgets;
    }
}
