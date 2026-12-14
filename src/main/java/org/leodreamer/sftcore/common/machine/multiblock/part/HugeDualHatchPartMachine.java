package org.leodreamer.sftcore.common.machine.multiblock.part;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.common.machine.trait.CatalystFluidStackHandler;
import org.leodreamer.sftcore.util.NumberFormatting;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableFluidTank;
import com.gregtechceu.gtceu.api.sync_system.annotations.SaveField;
import com.gregtechceu.gtceu.common.mui.GTGuiTextures;
import com.gregtechceu.gtceu.common.mui.widgets.PopupPanel;
import com.gregtechceu.gtceu.utils.GTTransferUtils;
import com.gregtechceu.gtceu.utils.ISubscription;

import net.minecraft.ChatFormatting;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.screen.RichTooltip;
import brachy.modularui.value.sync.FluidSlotSyncHandler;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widgets.ButtonWidget;
import brachy.modularui.widgets.layout.Flow;
import brachy.modularui.widgets.layout.Grid;
import brachy.modularui.widgets.slot.FluidSlot;
import com.mojang.blaze3d.platform.InputConstants;
import lombok.Getter;
import org.jetbrains.annotations.UnknownNullability;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
public class HugeDualHatchPartMachine extends HugeBusPartMachine {

    @RegisterLanguage("Fluid slots: %s/%s")
    public static final String HUGE_DUAL_HATCH_TOOLTIP_2 = "sftcore.machine.huge_dual_hatch.tooltip.2";

    @RegisterLanguage("Catalyst Fluids")
    public static final String SHARE_TANK_TITLE = "gui.sftcore.share_tank.title";

    @RegisterLanguage("Open Catalyst Fluid Slots")
    public static final String SHARE_TANK_DESC_0 = "gui.sftcore.share_tank.desc.0";

    @RegisterLanguage("In the catalyst fluid slots, only non-consumable fluids can participate in the synthesis")
    public static final String SHARE_TANK_DESC_1 = "gui.sftcore.share_tank.desc.1";

    @SaveField
    protected final NotifiableFluidTank tank;

    protected ISubscription tankSubs;

    @SaveField
    @Getter
    protected final CatalystFluidStackHandler shareTank;

    private boolean hasFluidTransfer;

    private boolean hasItemTransfer;

    public HugeDualHatchPartMachine(@UnknownNullability BlockEntityCreationInfo holder, int tier, IO io) {
        super(holder, tier, io, 9);
        this.tank = attachTrait(createTank());
        this.shareTank = attachTrait(new CatalystFluidStackHandler(9, 16000, IO.IN, IO.NONE));
    }

    protected NotifiableFluidTank createTank() {
        return new NotifiableFluidTank(getTankInventorySize(), Integer.MAX_VALUE, io) {

            @Override
            public boolean canCapOutput() {
                return true;
            }
        };
    }

    protected int getTankInventorySize() {
        return getTankInventorySize(getTier());
    }

    public static int getTankInventorySize(int tier) {
        return tier + 1;
    }

    @Override
    public void onLoad() {
        super.onLoad();
        tankSubs = tank.addChangedListener(this::updateInventorySubscription);
    }

    @Override
    public void onUnload() {
        super.onUnload();
        if (tankSubs != null) {
            tankSubs.unsubscribe();
            tankSubs = null;
        }
    }

    @Override
    protected void refundAll() {
        super.refundAll();
        if (hasFluidTransfer) {
            tank.exportToNearby(getFrontFacing());
        }
    }

    @Override
    protected void updateInventorySubscription() {
        boolean canOutput = io == IO.OUT && (!tank.isEmpty() || !getInventory().isEmpty());
        var level = getLevel();
        if (level != null) {
            hasItemTransfer = GTTransferUtils
                .hasAdjacentItemHandler(level, getBlockPos(), getFrontFacing());
            hasFluidTransfer = GTTransferUtils
                .hasAdjacentFluidHandler(level, getBlockPos(), getFrontFacing());
        } else {
            hasItemTransfer = false;
            hasFluidTransfer = false;
        }
        if (
            !isWorkingEnabled() || !canOutput && io != IO.IN ||
                !hasItemTransfer && !hasFluidTransfer
        ) {
            if (autoIOSubs != null) {
                autoIOSubs.unsubscribe();
                autoIOSubs = null;
            }
        } else {
            autoIOSubs = subscribeServerTick(autoIOSubs, this::autoIO);
        }
    }

    @Override
    protected void autoIO() {
        if (getOffsetTimer() % 5 != 0 || !isWorkingEnabled()) {
            return;
        }

        if (io == IO.OUT) {
            if (hasItemTransfer) {
                exportToNearby(getInventory(), getFrontFacing());
            }
            if (hasFluidTransfer) {
                tank.exportToNearby(getFrontFacing());
            }
        } else if (io == IO.IN) {
            if (hasItemTransfer) {
                getInventory().importFromNearby(getFrontFacing());
            }
            if (hasFluidTransfer) {
                tank.importFromNearby(getFrontFacing());
            }
        }
    }

    @Override
    protected void addExtraInputConfigurators(Flow configurators, PanelSyncManager syncManager) {
        addShareTankConfigurator(configurators, syncManager);
    }

    protected void addShareTankConfigurator(Flow configurators, PanelSyncManager syncManager) {
        var sharedFluidsPanelHandler = syncManager
            .syncedPanel("huge_dual_share_fluids", true, (syncManager1, panelHandler) -> {
                int columns = getShareTankColumns();
                int rows = getShareTankRows(columns);
                return PopupPanel
                    .createPopupPanel("huge_dual_share_fluids_panel", Math.max(92, 18 * columns + 18), 34 + 18 * rows)
                    .child(Text.lang(SHARE_TANK_TITLE).asWidget().margin(4))
                    .child(createShareTankGrid(syncManager1).top(26).leftRel(0.5f));
            });
        configurators.child(new ButtonWidget<>().size(18).onMousePressed((context, button) -> {
            if (button == InputConstants.MOUSE_BUTTON_LEFT) {
                sharedFluidsPanelHandler.openPanel();
                return true;
            }
            return false;
        }).overlay(GTGuiTextures.BUTTON_FLUID_OUTPUT)
            .tooltip(new RichTooltip().addLine(Text.lang(SHARE_TANK_DESC_0)).addLine(Text.lang(SHARE_TANK_DESC_1)))
        );
    }

    protected Grid createShareTankGrid(PanelSyncManager syncManager) {
        for (int i = 0; i < shareTank.getTanks(); i++) {
            syncManager.syncValue(
                "huge_dual_share_tank", i,
                new FluidSlotSyncHandler(shareTank.getStorages()[i]).canDrainSlot(true).canFillSlot(true)
            );
        }
        int columns = getShareTankColumns();
        return new Grid().coverChildren().minElementMargin(0, 0).minColWidth(18).minRowHeight(18).gridOfSizeWidth(
            shareTank.getTanks(), columns,
            (x, y, index) -> new FluidSlot().syncHandler("huge_dual_share_tank", index)
                .background(GTGuiTextures.FLUID_SLOT)
        );
    }

    protected int getShareTankColumns() {
        int tanks = shareTank.getTanks();
        return (int) Math.ceil(Math.sqrt(tanks));
    }

    private int getShareTankRows(int columns) {
        return (shareTank.getTanks() + columns - 1) / columns;
    }

    @Override
    protected void addDisplayText(List<Component> textList) {
        int itemCount = addItemDisplayText(textList);
        int tankCount = 0;
        // tank
        for (int i = 0; i < getTankInventorySize(); ++i) {
            var fs = tank.getFluidInTank(i);
            if (!fs.isEmpty()) {
                textList.add(
                    fs.getHoverName().copy().setStyle(Style.EMPTY.withColor(ChatFormatting.GOLD)).append(
                        Component.literal(
                            fs.getAmount() < 1000 ? fs.getAmount() + "mB" :
                                NumberFormatting.formatNumber(fs.getAmount() / 1000L) + "B"
                        ).setStyle(Style.EMPTY.withColor(ChatFormatting.AQUA))
                    )
                );
                ++tankCount;
            }
        }
        if (textList.isEmpty()) {
            textList.add(Component.translatable(HUGE_ITEM_BUS_TOOLTIP_3));
        }
        textList.add(
            0,
            Component.translatable(HUGE_ITEM_BUS_TOOLTIP_2, itemCount, super.getInventorySize())
                .setStyle(Style.EMPTY.withColor(ChatFormatting.GREEN))
        );
        textList.add(
            1,
            Component.translatable(HUGE_DUAL_HATCH_TOOLTIP_2, tankCount, getTankInventorySize())
                .setStyle(Style.EMPTY.withColor(ChatFormatting.GREEN))
        );
    }
}
