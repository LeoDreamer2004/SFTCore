package org.leodreamer.sftcore.common.machine.multiblock.space;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.api.machine.modular.ModularCoreMachine;
import org.leodreamer.sftcore.api.machine.modular.ModularNetwork;
import org.leodreamer.sftcore.common.block.SpacePanelBlock.FlightDisplay;
import org.leodreamer.sftcore.common.data.machine.misc.SpaceLayout;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;

import net.minecraft.world.level.block.Block;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.api.widget.IWidget;
import brachy.modularui.value.sync.BooleanSyncValue;
import brachy.modularui.value.sync.PanelSyncManager;

import java.util.ArrayList;
import java.util.List;

@DataGenScanned
public final class OutpostCoreMachine extends ModularCoreMachine implements SpaceNetwork.Member, SpaceRoutes.Endpoint {

    @RegisterLanguage("Orbital station online")
    private static final String STATION = "gui.sftcore.space.station_online";

    public OutpostCoreMachine(BlockEntityCreationInfo info) {
        super(info, SpaceNetwork.OUTPOST.link());
    }

    @Override
    public void onNetworkChanged(ModularNetwork network) {
        SpaceNetwork.setActive(this, network.enabled());
        var display = SpaceLayout.returnDisplay(this);
        var level = getLevel();
        if (display == null || !level.isLoaded(display)) {
            return;
        }
        var state = level.getBlockState(display);
        if (state.getBlock() instanceof FlightDisplay && state.getValue(FlightDisplay.BACK) != network.enabled()) {
            level.setBlock(
                display, state.setValue(FlightDisplay.BACK, network.enabled()),
                Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE
            );
        }
    }

    @Override
    public List<IWidget> getWidgetsForDisplay(PanelSyncManager syncManager) {
        var widgets = new ArrayList<IWidget>();
        var online = new BooleanSyncValue(
            () -> getModularNetwork().enabled() &&
                SpaceRoutes.find(this, StationCoreMachine.class) != null
        );
        syncManager.syncValue("stationOnline", online);
        widgets.add(Text.lang(STATION).asWidget().setEnabledIf(widget -> online.getBoolValue()));
        widgets.addAll(super.getWidgetsForDisplay(syncManager));
        return widgets;
    }
}
