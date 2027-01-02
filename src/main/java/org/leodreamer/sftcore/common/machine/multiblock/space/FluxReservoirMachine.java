package org.leodreamer.sftcore.common.machine.multiblock.space;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.api.machine.modular.ModularNetwork;
import org.leodreamer.sftcore.api.machine.modular.ModularUnitMachine;
import org.leodreamer.sftcore.common.data.SFTDimensions;
import org.leodreamer.sftcore.common.machine.multiblock.magnetic.MagneticFields;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.capability.IControllable;
import com.gregtechceu.gtceu.api.sync_system.annotations.SaveField;
import com.gregtechceu.gtceu.api.sync_system.annotations.SyncToClient;

import net.minecraft.ChatFormatting;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.api.widget.IWidget;
import brachy.modularui.value.sync.BooleanSyncValue;
import brachy.modularui.value.sync.PanelSyncManager;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

@DataGenScanned
public final class FluxReservoirMachine extends ModularUnitMachine implements SpaceNetwork.Member, IControllable {

    @RegisterLanguage("Habitat field locked: %s T")
    private static final String LOCKED = "gui.sftcore.habitat.locked";
    @RegisterLanguage("Requires Europa")
    private static final String EUROPA = "gui.sftcore.habitat.europa";

    static final int STRENGTH = MagneticFields.SUPERFIELD_TESLA;

    @Getter
    @SaveField
    @SyncToClient
    private boolean workingEnabled = true;

    public FluxReservoirMachine(BlockEntityCreationInfo info) {
        super(info, SpaceNetwork.OUTPOST.link());
    }

    @Override
    public void setWorkingEnabled(boolean enabled) {
        if (isRemote() || workingEnabled == enabled) {
            return;
        }
        workingEnabled = enabled;
        getSyncDataHolder().markClientSyncFieldDirty("workingEnabled");
        setChanged();
        var network = getModularNetwork();
        onNetworkChanged(network);
        for (var member : network.members()) {
            if (member instanceof HabitatMachine habitat) {
                habitat.updateField(network);
            }
        }
    }

    @Override
    public void onNetworkChanged(ModularNetwork network) {
        SpaceNetwork.setActive(this, stabilizing());
    }

    boolean stabilizing() {
        return workingEnabled && getModularNetwork().enabled() && isFormed() && !isRemoved() &&
            getLevel().dimension() == SFTDimensions.EUROPA;
    }

    @Override
    public List<IWidget> getWidgetsForDisplay(PanelSyncManager syncManager) {
        var widgets = new ArrayList<>(super.getWidgetsForDisplay(syncManager));
        if (getLevel().dimension() == SFTDimensions.EUROPA) {
            var locked = new BooleanSyncValue(this::stabilizing);
            syncManager.syncValue("fluxLocked", locked);
            widgets.add(
                Text.lang(LOCKED, STRENGTH).withStyle(ChatFormatting.AQUA).asWidget()
                    .setEnabledIf(w -> locked.getBoolValue())
            );
        } else {
            widgets.add(Text.lang(EUROPA).withStyle(ChatFormatting.RED).asWidget());
        }
        return widgets;
    }
}
