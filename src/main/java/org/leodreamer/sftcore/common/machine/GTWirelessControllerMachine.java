package org.leodreamer.sftcore.common.machine;

import org.leodreamer.sftcore.common.machine.trait.WirelessGridHolder;
import org.leodreamer.sftcore.common.save.WirelessSavedData;
import org.leodreamer.sftcore.integration.ae2.gui.WirelessMEPanel;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.feature.IMuiMachine;
import com.gregtechceu.gtceu.api.machine.mui.MachineUIPanelBuilder;
import com.gregtechceu.gtceu.api.sync_system.annotations.SaveField;
import com.gregtechceu.gtceu.integration.ae2.machine.feature.IGridConnectedMachine;
import com.gregtechceu.gtceu.integration.ae2.machine.trait.GridNodeHolder;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;

import appeng.api.networking.IManagedGridNode;
import brachy.modularui.factory.PosGuiData;
import brachy.modularui.screen.UISettings;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widget.ParentWidget;
import lombok.Getter;
import lombok.Setter;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;
import java.util.UUID;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class GTWirelessControllerMachine extends MetaMachine implements IGridConnectedMachine, IMuiMachine {

    public static final int NAME_LIMIT = 24;

    @SaveField
    private final GridNodeHolder nodeHolder;

    @SaveField
    @Getter
    private @Nullable UUID networkId;

    @Getter
    @Setter
    private boolean isOnline;

    public GTWirelessControllerMachine(BlockEntityCreationInfo info) {
        super(info);
        nodeHolder = attachTrait(new GridNodeHolder(this));
    }

    @Override
    public IManagedGridNode getMainNode() {
        return nodeHolder.getMainNode();
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (getLevel() instanceof ServerLevel serverLevel) {
            WirelessSavedData.get(serverLevel).track(this);
        }
    }

    @Override
    public void onUnload() {
        if (getLevel() instanceof ServerLevel serverLevel) {
            WirelessSavedData.get(serverLevel).untrack(this);
        }
        super.onUnload();
    }

    public void select(Player player, @Nullable UUID id) {
        if (
            !(getLevel() instanceof ServerLevel serverLevel) || !WirelessSavedData.mayConfigure(this, player) ||
                Objects.equals(networkId, id)
        ) {
            return;
        }
        var data = WirelessSavedData.get(serverLevel);
        if (id != null && !data.owns(id, this)) {
            return;
        }
        WirelessGridHolder.detachFrom(this);
        data.untrack(this);
        networkId = id;
        data.track(this);
        setChanged();
    }

    public void rename(Player player, @Nullable UUID expected, String name) {
        var trimmed = name.strip();
        if (
            !(getLevel() instanceof ServerLevel serverLevel) || !WirelessSavedData.mayConfigure(this, player) ||
                !Objects.equals(expected, networkId) || trimmed.isEmpty() || trimmed.length() > NAME_LIMIT ||
                trimmed.indexOf('§') >= 0 || trimmed.codePoints().anyMatch(Character::isISOControl)
        ) {
            return;
        }
        var id = WirelessSavedData.get(serverLevel).name(player, networkId, trimmed);
        if (id != null) {
            select(player, id);
        }
    }

    @Override
    public MachineUIPanelBuilder getPanelBuilder(PosGuiData data, PanelSyncManager syncManager, UISettings settings) {
        return IMuiMachine.super.getPanelBuilder(data, syncManager, settings)
            .attachInventory(false).addDefaultConfigurators(false);
    }

    @Override
    public void buildMainUI(
        ParentWidget<?> mainWidget, PosGuiData guiData, PanelSyncManager syncManager, UISettings settings
    ) {
        mainWidget.child(WirelessMEPanel.controller(this, syncManager));
    }
}
