package org.leodreamer.sftcore.common.machine.multiblock.space;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.api.optics.OpticalFlux;
import org.leodreamer.sftcore.common.data.machine.misc.SpaceLayout;
import org.leodreamer.sftcore.common.machine.multiblock.magnetic.MagneticField;
import org.leodreamer.sftcore.common.machine.multiblock.magnetic.MagneticFields;
import org.leodreamer.sftcore.common.optics.OpticalDevice;
import org.leodreamer.sftcore.common.optics.OpticalPorts;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.machine.TickableSubscription;
import com.gregtechceu.gtceu.api.machine.feature.IMuiMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.api.widget.IWidget;
import brachy.modularui.factory.PosGuiData;
import brachy.modularui.screen.UISettings;
import brachy.modularui.value.sync.BooleanSyncValue;
import brachy.modularui.value.sync.IntSyncValue;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widget.ParentWidget;
import lombok.Getter;
import org.jetbrains.annotations.Nullable;

import java.util.List;

@DataGenScanned
public final class MagnetoOpticModulatorMachine extends MultiblockControllerMachine
    implements OpticalDevice, IMuiMachine {

    @RegisterLanguage("Optical cavity: %s T")
    private static final String FIELD = "gui.sftcore.space.link.field";
    @RegisterLanguage("Requires a ground magnetic hall")
    private static final String NO_HALL = "gui.sftcore.space.link.hall";
    @RegisterLanguage("Wireless power (%s T): %s")
    private static final String POWER_STATUS = "gui.sftcore.space.link.power";
    @RegisterLanguage("Optical relay (%s T): %s")
    private static final String LIGHT_STATUS = "gui.sftcore.space.link.light";
    @RegisterLanguage("Teleportation (%s T): %s")
    private static final String TRAVEL_STATUS = "gui.sftcore.space.link.travel";
    @RegisterLanguage("Unlocked")
    private static final String UNLOCKED = "gui.sftcore.space.link.unlocked";
    @RegisterLanguage("Locked")
    private static final String LOCKED = "gui.sftcore.space.link.locked";

    static final int POWER = 2;
    static final int LIGHT = 3;
    static final int TRAVEL = 6;

    private final ModulationLink modulation = ModulationLink.attach(this);
    @Getter
    private final OpticalPorts opticalPorts = new OpticalPorts();
    private @Nullable OpticalFlux input;
    private @Nullable OrbitalReceiverMachine receiver;
    private @Nullable Cavity cavity;
    private @Nullable TickableSubscription monitoring;

    public MagnetoOpticModulatorMachine(BlockEntityCreationInfo info) {
        super(info);
    }

    float strength() {
        var level = getLevel();
        if (
            level == null || cavity == null || isRemoved() || !isFormed() || !SpaceNetwork.GROUND.accepts(level) ||
                opticalPorts.getInputs().size() != 1 || opticalPorts.getInputs().getFirst().isRemoved()
        ) {
            return -1;
        }
        var hall = MagneticFields.controllerAt(level, cavity.focus());
        if (hall == null) {
            return -1;
        }
        var field = hall.field();
        // The hall volume is axis-aligned. Both opposite corners must fit; no uniformity test is needed.
        return field.contains(cavity.min()) && field.contains(cavity.max()) ? field.strength(cavity.focus()) : -1;
    }

    private boolean hasUplink() {
        return modulation.partner() instanceof CoherentUplinkMachine uplink && uplink.ready();
    }

    private void monitor() {
        if (getOffsetTimer() % 5 == 0) {
            float field = hasUplink() ? strength() : -1;
            if (field < LIGHT) {
                release();
            }
            SpaceNetwork.setActive(this, field >= POWER);
        }
    }

    @Override
    public void formStructure(String name) {
        super.formStructure(name);
        if (isFormed() && getLevel() instanceof ServerLevel serverLevel) {
            SpaceLayout.align(this);
            SpaceRoutes.invalidatePower(serverLevel);
            var positions = getDefaultPatternState().getCache().keySet().longStream().mapToObj(BlockPos::of).toList();
            cavity = BoundingBox.encapsulatingPositions(positions).map(Cavity::new).orElse(null);
            opticalPorts.refresh(this);
            opticsChanged();
            monitoring = subscribeServerTick(monitoring, this::monitor);
        }
    }

    @Override
    public void invalidateStructure(String name) {
        disconnect();
        super.invalidateStructure(name);
    }

    @Override
    public void onPartUnload() {
        disconnect();
        super.onPartUnload();
    }

    @Override
    public void onUnload() {
        disconnect();
        super.onUnload();
    }

    private void disconnect() {
        unsubscribe(monitoring);
        monitoring = null;
        cavity = null;
        input = null;
        release();
        opticalPorts.clear();
        if (getLevel() instanceof ServerLevel serverLevel) {
            SpaceRoutes.invalidatePower(serverLevel);
            SpaceNetwork.setActive(this, false);
        }
    }

    @Override
    public void opticsChanged() {
        var inputs = opticalPorts.getInputs();
        var beam = inputs.isEmpty() ? null : inputs.getFirst().beam();
        input = beam == null ? null : beam.light();
        release();
    }

    @Nullable
    OpticalFlux input() {
        return input;
    }

    // Break the old route before exposing the same light to another station, even during a mid-tick handover.
    void connect(OrbitalReceiverMachine target) {
        if (receiver != target) {
            release();
            receiver = target;
        }
    }

    void release() {
        if (receiver != null) {
            var previous = receiver;
            receiver = null;
            previous.clearLight();
        }
    }

    private record Cavity(BlockPos min, BlockPos max, BlockPos focus) {

        Cavity(BoundingBox bounds) {
            this(
                new BlockPos(bounds.minX(), bounds.minY(), bounds.minZ()),
                new BlockPos(bounds.maxX(), bounds.maxY(), bounds.maxZ()), bounds.getCenter()
            );
        }
    }

    @Override
    public void buildMainUI(
        ParentWidget<?> mainWidget, PosGuiData guiData, PanelSyncManager syncManager, UISettings settings
    ) {
        mainWidget.child(getMainTextPanel(syncManager, MULTI_UI_TEXT_PANEL_WIDTH, 64).margin(4, 2));
    }

    @Override
    public List<IWidget> getWidgetsForDisplay(PanelSyncManager syncManager) {
        var field = new IntSyncValue(() -> (int) Math.floor(strength() * 100.0));
        var uplink = new BooleanSyncValue(this::hasUplink);
        syncManager.syncValue("cavityField", field);
        syncManager.syncValue("uplinkReady", uplink);
        return List.of(
            modulation.display(syncManager),
            Text.dynamic(
                () -> field.getIntValue() < 0 ? Component.translatable(NO_HALL) :
                    Component.translatable(FIELD, MagneticField.formatTesla(field.getIntValue()))
            )
                .asWidget().setEnabledIf(widget -> isFormed()),
            linkStatus(field, uplink, POWER_STATUS, POWER),
            linkStatus(field, uplink, LIGHT_STATUS, LIGHT),
            linkStatus(field, uplink, TRAVEL_STATUS, TRAVEL)
        );
    }

    private static IWidget linkStatus(IntSyncValue field, BooleanSyncValue uplink, String key, int threshold) {
        int required = MagneticField.fieldUnits(threshold);
        var unlocked = Component
            .translatable(key, threshold, Component.translatable(UNLOCKED).withStyle(ChatFormatting.GREEN));
        var locked = Component
            .translatable(key, threshold, Component.translatable(LOCKED).withStyle(ChatFormatting.RED));
        return Text.dynamic(() -> uplink.getBoolValue() && field.getIntValue() >= required ? unlocked : locked)
            .asWidget();
    }
}
