package org.leodreamer.sftcore.common.machine.multiblock.space;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.api.machine.modular.ModularCoreMachine;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.api.widget.IWidget;
import brachy.modularui.value.sync.BooleanSyncValue;
import brachy.modularui.value.sync.PanelSyncManager;

import java.util.ArrayList;
import java.util.List;

@DataGenScanned
public final class OutpostCoreMachine extends ModularCoreMachine implements SpaceRoutes.Endpoint {

    @RegisterLanguage("Orbital station online")
    private static final String STATION = "gui.sftcore.space.station_online";

    public OutpostCoreMachine(BlockEntityCreationInfo info) {
        super(info, SpaceNetwork.OUTPOST.link());
    }

    @Override
    public List<IWidget> getWidgetsForDisplay(PanelSyncManager syncManager) {
        var widgets = new ArrayList<IWidget>();
        var online = new BooleanSyncValue(
            () -> getModularNetwork().enabled() &&
                SpaceRoutes.find(this, StationCoreMachine.class) != null
        );
        syncManager.syncValue("stationOnline", online);
        widgets.add(CelestialGateMachine.returnButton(this, syncManager));
        widgets.add(Text.lang(STATION).asWidget().setEnabledIf(widget -> online.getBoolValue()));
        widgets.addAll(super.getWidgetsForDisplay(syncManager));
        return widgets;
    }
}
