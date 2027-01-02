package org.leodreamer.sftcore.common.machine.multiblock.space;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.api.machine.modular.ModularNetwork;
import org.leodreamer.sftcore.api.machine.modular.ModularUnitMachine;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.api.widget.IWidget;
import brachy.modularui.value.sync.BooleanSyncValue;
import brachy.modularui.value.sync.PanelSyncManager;
import it.unimi.dsi.fastutil.longs.Long2ObjectMaps;

import java.util.ArrayList;
import java.util.List;

import static org.leodreamer.sftcore.common.data.SFTBlocks.HEAT_RADIATOR;

@DataGenScanned
public final class RadiatorWingMachine extends ModularUnitMachine implements SpaceNetwork.Member {

    @RegisterLanguage("Cooling: +%s")
    private static final String COOLING = "gui.sftcore.station.cooling";
    @RegisterLanguage("Clear both radiator faces")
    private static final String BLOCKED = "gui.sftcore.station.blocked";

    private static final int COOLING_PER_WING = 20;
    private boolean blocked;

    public RadiatorWingMachine(BlockEntityCreationInfo info) {
        super(info, SpaceNetwork.ORBIT.link());
    }

    @Override
    public void onNetworkChanged(ModularNetwork network) {
        if (!network.enabled()) {
            blocked = false;
        }
        // The core may already have checked this wing before its own connection callback runs.
        SpaceNetwork.setActive(this, network.enabled() && !blocked);
    }

    int cooling() {
        blocked = !facesClear();
        SpaceNetwork.setActive(this, !blocked);
        return blocked ? 0 : COOLING_PER_WING;
    }

    private boolean facesClear() {
        var cache = getDefaultPatternState().getCache();
        var front = getFrontFacing();
        boolean found = false;
        // The formed cache already includes roll, pitch and mirroring. Ignore the wing's own struts.
        for (var entry : Long2ObjectMaps.fastIterable(cache)) {
            if (!entry.getValue().getBlockState().is(HEAT_RADIATOR.get())) {
                continue;
            }
            found = true;
            var panel = BlockPos.of(entry.getLongKey());
            if (obstructed(panel.relative(front)) || obstructed(panel.relative(front.getOpposite()))) {
                return false;
            }
        }
        return found;
    }

    private boolean obstructed(BlockPos pos) {
        if (getDefaultPatternState().getCache().containsKey(pos.asLong())) {
            return false;
        }
        var level = getLevel();
        return !level.isLoaded(pos) || level.getBlockState(pos).isCollisionShapeFullBlock(level, pos);
    }

    @Override
    public List<IWidget> getWidgetsForDisplay(PanelSyncManager syncManager) {
        var widgets = new ArrayList<>(super.getWidgetsForDisplay(syncManager));
        var obstruction = new BooleanSyncValue(() -> blocked);
        var online = new BooleanSyncValue(() -> getModularNetwork().enabled());
        syncManager.syncValue("radiatorBlocked", obstruction);
        syncManager.syncValue("radiatorOnline", online);
        widgets.add(
            Text.dynamic(
                () -> obstruction.getBoolValue() ? Component.translatable(BLOCKED).withStyle(ChatFormatting.RED) :
                    Component.translatable(COOLING, COOLING_PER_WING).withStyle(ChatFormatting.AQUA)
            ).asWidget().setEnabledIf(widget -> online.getBoolValue())
        );
        return widgets;
    }
}
