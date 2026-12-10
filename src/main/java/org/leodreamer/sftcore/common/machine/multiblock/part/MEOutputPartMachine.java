package org.leodreamer.sftcore.common.machine.multiblock.part;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.api.feature.IWirelessAEMachine;
import org.leodreamer.sftcore.common.machine.trait.InaccessibleInfiniteHandler;
import org.leodreamer.sftcore.common.machine.trait.InaccessibleInfiniteTank;
import org.leodreamer.sftcore.common.machine.trait.WirelessGridHolder;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableFluidTank;
import com.gregtechceu.gtceu.api.sync_system.annotations.SaveField;
import com.gregtechceu.gtceu.api.sync_system.annotations.SyncToClient;
import com.gregtechceu.gtceu.common.machine.multiblock.part.ItemBusPartMachine;
import com.gregtechceu.gtceu.common.mui.GTGuiTextures;
import com.gregtechceu.gtceu.integration.ae2.machine.trait.GridNodeHolder;
import com.gregtechceu.gtceu.integration.ae2.utils.KeyStorage;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;

import appeng.api.config.Actionable;
import appeng.api.networking.IGridNodeListener;
import appeng.api.networking.IManagedGridNode;
import appeng.api.networking.security.IActionSource;
import brachy.modularui.api.drawable.Text;
import brachy.modularui.factory.PosGuiData;
import brachy.modularui.screen.UISettings;
import brachy.modularui.utils.Alignment;
import brachy.modularui.utils.Color;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.value.sync.StringSyncValue;
import brachy.modularui.widget.ParentWidget;
import brachy.modularui.widgets.ListWidget;
import brachy.modularui.widgets.TextWidget;
import brachy.modularui.widgets.layout.Flow;
import lombok.Getter;

import java.util.EnumSet;
import java.util.stream.Collectors;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
public class MEOutputPartMachine extends ItemBusPartMachine implements IWirelessAEMachine {

    private final WirelessGridHolder wirelessHolder;

    @RegisterLanguage("Item storage space is full.")
    public static final String ITEM_FULL = "gui.sftcore.me_export_buffer.item_status.full";

    @RegisterLanguage("Fluid storage space is full.")
    public static final String FLUID_FULL = "gui.sftcore.me_export_buffer.fluid_status.full";

    @SyncToClient
    @Getter
    protected boolean isOnline;

    @SaveField
    protected final GridNodeHolder nodeHolder;

    protected final IActionSource actionSource;

    @SaveField
    private final KeyStorage internalBuffer;

    @SaveField
    private final KeyStorage internalTankBuffer;

    @SaveField
    public final NotifiableFluidTank fluidTank;

    public MEOutputPartMachine(BlockEntityCreationInfo holder) {
        this(holder, new KeyStorage(), new KeyStorage());
    }

    private MEOutputPartMachine(
        BlockEntityCreationInfo holder,
        KeyStorage internalBuffer,
        KeyStorage internalTankBuffer
    ) {
        super(holder, GTValues.LuV, IO.OUT, new InaccessibleInfiniteHandler(internalBuffer));
        this.internalBuffer = internalBuffer;
        this.internalTankBuffer = internalTankBuffer;
        this.fluidTank = this.attachTrait(new InaccessibleInfiniteTank(internalTankBuffer));
        this.nodeHolder = this.attachTrait(new GridNodeHolder(this));
        this.actionSource = IActionSource.ofMachine(nodeHolder.getMainNode()::getNode);
        wirelessHolder = attachTrait(new WirelessGridHolder());
    }

    @Override
    public WirelessGridHolder sftcore$getWirelessHolder() {
        return wirelessHolder;
    }

    @Override
    public void setOnline(boolean online) {
        isOnline = online;
        syncDataHolder.markClientSyncFieldDirty("isOnline");
    }

    @Override
    public IManagedGridNode getMainNode() {
        return nodeHolder.getMainNode();
    }

    @Override
    public void onMainNodeStateChanged(IGridNodeListener.State reason) {
        IWirelessAEMachine.super.onMainNodeStateChanged(reason);
        this.updateInventorySubscription();
    }

    @Override
    protected void updateInventorySubscription() {
        if (shouldSubscribe()) {
            autoIOSubs = subscribeServerTick(autoIOSubs, this::autoIO);
        } else if (autoIOSubs != null) {
            autoIOSubs.unsubscribe();
            autoIOSubs = null;
        }
    }

    @Override
    public void onMachineDestroyed() {
        var grid = getMainNode().getGrid();
        if (grid != null) {
            if (!internalBuffer.isEmpty()) {
                for (var entry : internalBuffer) {
                    grid.getStorageService().getInventory()
                        .insert(entry.getKey(), entry.getLongValue(), Actionable.MODULATE, actionSource);
                }
            }
            if (!internalTankBuffer.isEmpty()) {
                for (var entry : internalTankBuffer) {
                    grid.getStorageService().getInventory()
                        .insert(entry.getKey(), entry.getLongValue(), Actionable.MODULATE, actionSource);
                }
            }
        }
    }

    // ********** Sync ME *********//
    protected boolean shouldSubscribe() {
        return isWorkingEnabled() && isOnline() &&
            (!internalBuffer.storage.isEmpty() || !internalTankBuffer.storage.isEmpty());
    }

    @Override
    protected void autoIO() {
        if (!this.shouldSyncME()) {
            return;
        }
        if (this.updateMEStatus()) {
            var grid = getMainNode().getGrid();
            if (grid != null) {
                if (!internalBuffer.isEmpty()) {
                    internalBuffer.insertInventory(grid.getStorageService().getInventory(), actionSource);
                }
                if (!internalTankBuffer.isEmpty()) {
                    internalTankBuffer.insertInventory(grid.getStorageService().getInventory(), actionSource);
                }
            }
            this.updateInventorySubscription();
        }
    }

    @Override
    public void onRotated(Direction oldFacing, Direction newFacing) {
        super.onRotated(oldFacing, newFacing);
        getMainNode().setExposedOnSides(EnumSet.of(newFacing));
    }

    @Override
    public boolean isWorkingEnabled() {
        return true;
    }

    @Override
    public void buildMainUI(
        ParentWidget<?> mainWidget, PosGuiData guiData, PanelSyncManager syncManager, UISettings settings
    ) {
        var display = new StringSyncValue(() -> "", this::buildDisplayString);
        syncManager.syncValue("me_output_display", display);
        mainWidget.child(
            Flow.column().width(178).height(116).child(
                new ListWidget<>().width(178).height(116).crossAxisAlignment(Alignment.CrossAxis.START)
                    .background(GTGuiTextures.DISPLAY).child(
                        new TextWidget<>(Text.dynamic(() -> Component.literal(display.getStringValue()))).width(170)
                            .maxWidth(170).color(Color.WHITE.main).margin(4)
                    )
            )
        );
    }

    private String buildDisplayString() {
        var builder = new StringBuilder();
        builder.append(
            Component.translatable(this.isOnline ? "gtceu.gui.me_network.online" : "gtceu.gui.me_network.offline")
                .getString()
        );
        appendStorage(builder, "gui.ae2.Items", internalBuffer);
        appendStorage(builder, "gui.ae2.Fluids", internalTankBuffer);
        return builder.toString();
    }

    private void appendStorage(StringBuilder builder, String title, KeyStorage storage) {
        builder.append('\n').append(Component.translatable(title).getString()).append(": ")
            .append(storage.storage.size());
        if (!storage.storage.isEmpty()) {
            builder.append('\n');
            builder.append(
                storage.storage.object2LongEntrySet().stream().limit(8)
                    .map(entry -> entry.getKey().getId() + " x" + entry.getLongValue())
                    .collect(Collectors.joining("\n"))
            );
        }
    }
}
