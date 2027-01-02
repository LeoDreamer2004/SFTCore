package org.leodreamer.sftcore.common.machine.multiblock.space;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.api.machine.modular.ModularNetwork;
import org.leodreamer.sftcore.api.machine.modular.ModularUnitMachine;
import org.leodreamer.sftcore.api.machine.wireless.WirelessNetworks;
import org.leodreamer.sftcore.common.optics.OpticalBeam;
import org.leodreamer.sftcore.common.optics.OpticalDevice;
import org.leodreamer.sftcore.common.optics.OpticalPorts;
import org.leodreamer.sftcore.util.TeamUtils;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.machine.TickableSubscription;
import com.gregtechceu.gtceu.utils.lang.GTCommonComponents;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.api.widget.IWidget;
import brachy.modularui.value.sync.BooleanSyncValue;
import brachy.modularui.value.sync.LongSyncValue;
import brachy.modularui.value.sync.PanelSyncManager;
import lombok.Getter;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

@DataGenScanned
public final class OrbitalReceiverMachine extends ModularUnitMachine
    implements SpaceNetwork.Member, SpaceRoutes.Endpoint, OpticalDevice {

    @RegisterLanguage("Grid input: %s")
    private static final String POWER = "gui.sftcore.space.receiver.power";

    @Getter
    private final OpticalPorts opticalPorts = new OpticalPorts();
    private @Nullable MagnetoOpticModulatorMachine source;
    private @Nullable TickableSubscription reception;
    private long received;
    private boolean limited;

    public OrbitalReceiverMachine(BlockEntityCreationInfo info) {
        super(info, SpaceNetwork.ORBIT.link());
    }

    @Override
    public void onNetworkChanged(ModularNetwork network) {
        if (!network.enabled()) {
            disconnect();
            return;
        }
        opticalPorts.refresh(this);
        reception = subscribeServerTick(reception, this::receive);
    }

    @Override
    public void onPartUnload() {
        disconnect();
        super.onPartUnload();
    }

    private void disconnect() {
        unsubscribe(reception);
        reception = null;
        received = 0;
        opticsChanged();
        opticalPorts.clear();
        limited = false;
        SpaceNetwork.setActive(this, false);
    }

    @Override
    public void opticsChanged() {
        if (source != null) {
            source.release();
        }
    }

    void clearLight() {
        source = null;
        opticalPorts.stopOutputs();
        SpaceNetwork.setActive(this, received > 0);
    }

    private boolean ready() {
        return reception != null && getModularNetwork().enabled() && opticalPorts.getOutputs().size() == 1 &&
            !opticalPorts.getOutputs().getFirst().isRemoved();
    }

    private void receive() {
        var owner = getOwnerUUID();
        if (
            owner == null || !(getLevel() instanceof ServerLevel serverLevel) ||
                SpaceRoutes.all(this, OrbitalReceiverMachine.class).filter(OrbitalReceiverMachine::ready)
                    .findFirst().orElse(null) != this
        ) {
            stop();
            return;
        }
        // Exactly one team receiver owns the downlink, irrespective of station count or tick order.
        var grid = WirelessNetworks.get(serverLevel.getServer()).energy(owner);
        var links = SpaceRoutes.uplinks(serverLevel, TeamUtils.getTeamUUID(owner)).iterator();
        CoherentUplinkMachine.Signal supply = null;
        MagnetoOpticModulatorMachine relay = null;
        boolean optical = opticalPorts.getOutputs().getFirst().isWorkingEnabled();
        long power = 0;
        while (links.hasNext()) {
            var uplink = links.next();
            var signal = uplink.signal();
            if (signal == null) {
                continue;
            }
            if (optical && relay == null) {
                relay = signal.source();
            }
            if (supply == null && grid.home() == uplink.getLevel().dimension()) {
                power = signal.available(grid);
                if (power > 0) {
                    supply = signal;
                }
            }
            if ((relay != null || !optical) && supply != null) {
                break;
            }
        }
        if (supply == null && relay == null) {
            stop();
            return;
        }
        limited = !StationHeat.request(this, 2);
        if (limited) {
            publish(0, null);
        } else {
            publish(supply == null ? 0 : supply.transfer(power, grid, this), relay);
        }
    }

    private void stop() {
        limited = false;
        publish(0, null);
    }

    private void publish(long power, @Nullable MagnetoOpticModulatorMachine relay) {
        received = power;
        if (source != relay && source != null) {
            source.release();
        }
        var light = relay == null ? null : relay.input();
        if (relay != null && light != null) {
            relay.connect(this);
            source = relay;
            var output = opticalPorts.getOutputs().getFirst();
            if (output.getFlux() != light.flux() || output.getBand() != light.band()) {
                // Loop detection uses dimension-local positions. Start a fresh path, preserving band and flux.
                output.emit(OpticalBeam.source(light, getBlockPos(), output.getFrontFacing()));
            }
        }
        SpaceNetwork.setActive(this, power > 0 || opticalPorts.isEmitting());
    }

    @Override
    public List<IWidget> getWidgetsForDisplay(PanelSyncManager syncManager) {
        var widgets = new ArrayList<>(super.getWidgetsForDisplay(syncManager));
        var power = new LongSyncValue(() -> received);
        var waiting = new BooleanSyncValue(() -> limited);
        syncManager.syncValue("downlinkPower", power);
        syncManager.syncValue("coolingLimited", waiting);
        widgets.add(
            Text.dynamic(() -> Component.translatable(POWER, GTCommonComponents.euPerTick(power.getLongValue())))
                .asWidget().setEnabledIf(widget -> isFormed())
        );
        widgets.add(Text.lang(StationHeat.OVERLOAD).asWidget().setEnabledIf(widget -> waiting.getBoolValue()));
        return widgets;
    }
}
