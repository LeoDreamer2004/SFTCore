package org.leodreamer.sftcore.common.machine.multiblock.space;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.api.machine.modular.ModularCoreMachine;
import org.leodreamer.sftcore.api.machine.modular.ModularNetwork;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.machine.TickableSubscription;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableEnergyContainer;
import com.gregtechceu.gtceu.utils.lang.GTCommonComponents;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.api.widget.IWidget;
import brachy.modularui.value.sync.IntSyncValue;
import brachy.modularui.value.sync.LongSyncValue;
import brachy.modularui.value.sync.PanelSyncManager;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

import static com.gregtechceu.gtceu.api.GTValues.EV;
import static com.gregtechceu.gtceu.api.GTValues.SECONDS;
import static com.gregtechceu.gtceu.api.GTValues.V;

@DataGenScanned
public final class StationCoreMachine extends ModularCoreMachine implements SpaceNetwork.Member, SpaceRoutes.Endpoint {

    @RegisterLanguage("Heat: %s / %s")
    private static final String HEAT = "gui.sftcore.station.heat";
    @RegisterLanguage("Demand: %s (cooling limited)")
    private static final String DEMAND = "gui.sftcore.station.demand";
    @RegisterLanguage("Backup limit: %s")
    private static final String BACKUP = "gui.sftcore.station.backup";

    private static final int PASSIVE_COOLING = 4;
    private final StationHeat heat = new StationHeat();
    private @Nullable TickableSubscription stationTick;
    private @Nullable NotifiableEnergyContainer dynamo;
    private long nextRefresh;
    private long backupPower;

    public StationCoreMachine(BlockEntityCreationInfo info) {
        super(info, SpaceNetwork.ORBIT.link());
    }

    @Override
    public void onNetworkChanged(ModularNetwork network) {
        SpaceNetwork.setActive(this, network.enabled());
        heat.reconnect(network);
        if (!network.enabled()) {
            unsubscribe(stationTick);
            stationTick = null;
            dynamo = null;
            backupPower = 0;
            nextRefresh = 0;
            heat.refresh(0, getLevel().getGameTime());
            return;
        }
        dynamo = getTraitFromParts(NotifiableEnergyContainer.class);
        backupPower = dynamo == null ? 0 : Math.min(V[EV], dynamo.getOutputVoltage() * dynamo.getOutputAmperage());
        refreshCooling(getLevel().getGameTime());
        stationTick = subscribeServerTick(stationTick, this::tickStation);
    }

    @Override
    public void onPartUnload() {
        dynamo = null;
        backupPower = 0;
        super.onPartUnload();
    }

    private void tickStation() {
        long now = getLevel().getGameTime();
        if (now >= nextRefresh) {
            refreshCooling(now);
        }
        // The emergency bus is independent of the receiver and its ground link.
        if (dynamo != null) {
            dynamo.addEnergy(backupPower);
        }
    }

    boolean reserveHeat(MultiblockControllerMachine machine, int amount) {
        long now = getLevel().getGameTime();
        // A module can tick before the core. Never change slices halfway through a server tick.
        if (now >= nextRefresh) {
            refreshCooling(now);
        }
        return heat.reserve(machine, amount, now);
    }

    private void refreshCooling(long now) {
        int cooling = PASSIVE_COOLING;
        for (var member : getModularNetwork().members()) {
            if (member instanceof RadiatorWingMachine wing && wing.isFormed() && !wing.isRemoved()) {
                cooling += wing.cooling();
            }
        }
        heat.refresh(cooling, now);
        nextRefresh = now + SECONDS;
    }

    @Override
    public List<IWidget> getWidgetsForDisplay(PanelSyncManager syncManager) {
        var widgets = new ArrayList<IWidget>();
        var allocated = new IntSyncValue(heat::allocated);
        var capacity = new IntSyncValue(heat::capacity);
        var demand = new IntSyncValue(heat::demand);
        var backup = new LongSyncValue(() -> backupPower);
        syncManager.syncValue("stationHeat", allocated);
        syncManager.syncValue("stationCooling", capacity);
        syncManager.syncValue("stationDemand", demand);
        syncManager.syncValue("stationBackup", backup);
        widgets.add(CelestialGateMachine.returnButton(this, syncManager));
        widgets.add(
            Text.dynamic(
                () -> Component.translatable(HEAT, allocated.getIntValue(), capacity.getIntValue())
                    .withStyle(ChatFormatting.AQUA)
            ).asWidget().setEnabledIf(widget -> capacity.getIntValue() > 0)
        );
        widgets.add(
            Text.dynamic(() -> Component.translatable(DEMAND, demand.getIntValue()).withStyle(ChatFormatting.GOLD))
                .asWidget().setEnabledIf(widget -> demand.getIntValue() > capacity.getIntValue())
        );
        widgets.add(
            Text.dynamic(() -> Component.translatable(BACKUP, GTCommonComponents.euPerTick(backup.getLongValue())))
                .asWidget().setEnabledIf(widget -> backup.getLongValue() > 0)
        );
        widgets.addAll(super.getWidgetsForDisplay(syncManager));
        return widgets;
    }
}
