package org.leodreamer.sftcore.common.machine.multiblock.part;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.api.misc.UnlimitedItemStackTransfer;
import org.leodreamer.sftcore.api.transfer.UnlimitItemTransferHelper;
import org.leodreamer.sftcore.common.machine.trait.CatalystItemStackHandler;
import org.leodreamer.sftcore.util.NumberFormatting;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.blockentity.IPaintable;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.TickableSubscription;
import com.gregtechceu.gtceu.api.machine.feature.IMuiMachine;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IDistinctPart;
import com.gregtechceu.gtceu.api.machine.mui.MachineUIPanel;
import com.gregtechceu.gtceu.api.machine.mui.MachineUIPanelBuilder;
import com.gregtechceu.gtceu.api.machine.multiblock.part.TieredIOPartMachine;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableItemStackHandler;
import com.gregtechceu.gtceu.api.sync_system.annotations.SaveField;
import com.gregtechceu.gtceu.common.item.behavior.IntCircuitBehaviour;
import com.gregtechceu.gtceu.common.mui.GTGuiTextures;
import com.gregtechceu.gtceu.common.mui.widgets.PopupPanel;
import com.gregtechceu.gtceu.utils.GTTransferUtils;
import com.gregtechceu.gtceu.utils.ISubscription;

import net.minecraft.ChatFormatting;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.factory.PosGuiData;
import brachy.modularui.screen.RichTooltip;
import brachy.modularui.screen.UISettings;
import brachy.modularui.utils.Alignment;
import brachy.modularui.utils.Color;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.value.sync.StringSyncValue;
import brachy.modularui.value.sync.SyncHandlers;
import brachy.modularui.widget.ParentWidget;
import brachy.modularui.widgets.ButtonWidget;
import brachy.modularui.widgets.ListWidget;
import brachy.modularui.widgets.TextWidget;
import brachy.modularui.widgets.layout.Flow;
import brachy.modularui.widgets.layout.Grid;
import brachy.modularui.widgets.slot.ItemSlot;
import brachy.modularui.widgets.slot.SlotGroup;
import com.mojang.blaze3d.platform.InputConstants;
import lombok.Getter;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
public class HugeBusPartMachine extends TieredIOPartMachine implements IDistinctPart, IPaintable, IMuiMachine {

    private static final String REFUND_ACTION = "huge_bus_refund";

    @RegisterLanguage("Returns all items to the container in front")
    public static final String HUGE_ITEM_BUS_TOOLTIP_1 = "sftcore.machine.huge_item_bus.tooltip.1";

    @RegisterLanguage("Item slots: %s/%s")
    public static final String HUGE_ITEM_BUS_TOOLTIP_2 = "sftcore.machine.huge_item_bus.tooltip.2";

    @RegisterLanguage("Empty")
    public static final String HUGE_ITEM_BUS_TOOLTIP_3 = "sftcore.machine.huge_item_bus.tooltip.3";

    @RegisterLanguage("Catalyst")
    public static final String SHARE_INVENTORY_TITLE = "gui.sftcore.share_inventory.title";

    @RegisterLanguage("Open Catalyst Slot")
    public static final String SHARE_INVENTORY_DESC_0 = "gui.sftcore.share_inventory.desc.0";

    @RegisterLanguage("In the catalyst slot, only non-consumable items can participate in the synthesis")
    public static final String SHARE_INVENTORY_DESC_1 = "gui.sftcore.share_inventory.desc.1";

    @RegisterLanguage("Common items can be automatically input by placing a container in front of the input bus")
    public static final String SHARE_INVENTORY_DESC_2 = "gui.sftcore.share_inventory.desc.2";

    public static final int INV_MULTIPLE = 2;

    @Getter
    @SaveField
    protected NotifiableItemStackHandler inventory;

    @Nullable
    protected TickableSubscription autoIOSubs;

    protected ISubscription inventorySubs;

    @Getter
    @SaveField
    protected final NotifiableItemStackHandler circuitInventory;

    @Getter
    @SaveField
    protected final CatalystItemStackHandler shareInventory;

    public HugeBusPartMachine(BlockEntityCreationInfo holder, int tier, IO io) {
        this(holder, tier, io, 4);
    }

    public HugeBusPartMachine(BlockEntityCreationInfo holder, int tier, IO io, int shareSize) {
        super(holder, tier, io);
        this.inventory = this.attachTrait(createInventory(io));
        this.circuitInventory = this.attachTrait(createCircuitItemHandler(io));
        this.shareInventory = this.attachTrait(new CatalystItemStackHandler(shareSize, IO.IN, IO.NONE));
    }

    // ***** Initialization ******//
    protected int getInventorySize() {
        return getInventorySize(this.getTier());
    }

    public static int getInventorySize(int tier) {
        return (tier + 1) * (tier < GTValues.EV ? 1 : INV_MULTIPLE);
    }

    protected NotifiableItemStackHandler createInventory(IO io) {
        return new NotifiableItemStackHandler(getInventorySize(), io, io, UnlimitedItemStackTransfer::new) {

            @Override
            public boolean canCapOutput() {
                return true;
            }
        };
    }

    protected NotifiableItemStackHandler createCircuitItemHandler(IO io) {
        if (io == IO.IN) {
            return new NotifiableItemStackHandler(1, IO.IN, IO.NONE)
                .setFilter(IntCircuitBehaviour::isIntegratedCircuit);
        }
        return new NotifiableItemStackHandler(0, IO.NONE);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (getLevel() instanceof ServerLevel serverLevel) {
            serverLevel.getServer().tell(new TickTask(0, this::updateInventorySubscription));
        }
        getHandlerList().setColor(getPaintingColor());
        inventorySubs = getInventory().addChangedListener(this::updateInventorySubscription);
    }

    @Override
    public void onUnload() {
        super.onUnload();
        if (inventorySubs != null) {
            inventorySubs.unsubscribe();
            inventorySubs = null;
        }
    }

    @Override
    public void onPaintingColorChanged(int color) {
        getHandlerList().setColor(color, true);
    }

    @Override
    public int tintColor(int index) {
        if (index == 9) {
            return getRealColor();
        }
        return -1;
    }

    @Override
    public boolean isDistinct() {
        return getInventory().isDistinct() && circuitInventory.isDistinct() && shareInventory.isDistinct();
    }

    @Override
    public void setDistinct(boolean isDistinct) {
        boolean distinct = supportsDistinct() && isDistinct;
        getInventory().setDistinct(distinct);
        circuitInventory.setDistinct(distinct);
        shareInventory.setDistinct(distinct);
    }

    @Override
    public boolean supportsDistinct() {
        return io == IO.IN;
    }

    protected void refundAll() {
        if (GTTransferUtils.hasAdjacentItemHandler(getLevel(), getBlockPos(), getFrontFacing())) {
            setWorkingEnabled(false);
            exportToNearby(getInventory(), getFrontFacing());
        }
    }

    // ******** Auto IO *********//
    @Override
    public void onNeighborChanged(Block block, BlockPos fromPos, boolean isMoving) {
        super.onNeighborChanged(block, fromPos, isMoving);
        updateInventorySubscription();
    }

    @Override
    public void onRotated(Direction oldFacing, Direction newFacing) {
        super.onRotated(oldFacing, newFacing);
        updateInventorySubscription();
    }

    @Override
    public void onMachineDestroyed() {
        clearInventory(shareInventory);
    }

    public void clearInventory(IItemHandlerModifiable inventory) {
        for (int i = 0; i < inventory.getSlots(); i++) {
            var stackInSlot = inventory.getStackInSlot(i);
            if (!stackInSlot.isEmpty()) {
                inventory.setStackInSlot(i, ItemStack.EMPTY);
                Block.popResource(getLevel(), getBlockPos(), stackInSlot);
            }
        }
    }

    protected void updateInventorySubscription() {
        if (
            isWorkingEnabled() && ((io == IO.OUT && !getInventory().isEmpty()) || io == IO.IN) &&
                GTTransferUtils.hasAdjacentItemHandler(getLevel(), getBlockPos(), getFrontFacing())
        ) {
            autoIOSubs = subscribeServerTick(autoIOSubs, this::autoIO);
        } else if (autoIOSubs != null) {
            autoIOSubs.unsubscribe();
            autoIOSubs = null;
        }
    }

    protected void autoIO() {
        if (getOffsetTimer() % 5 != 0) {
            return;
        }
        if (isWorkingEnabled()) {
            if (io == IO.OUT) {
                exportToNearby(getInventory(), getFrontFacing());
            } else if (io == IO.IN) {
                getInventory().importFromNearby(getFrontFacing());
            }
        }
        updateInventorySubscription();
    }

    public void exportToNearby(NotifiableItemStackHandler handler, Direction... facings) {
        if (handler.isEmpty()) {
            return;
        }
        var level = getLevel();
        var pos = getBlockPos();
        for (var facing : facings) {
            UnlimitItemTransferHelper.exportToTarget(
                handler, Integer.MAX_VALUE, f -> true, level, pos.relative(facing), facing.getOpposite()
            );
        }
    }

    @Override
    public void setWorkingEnabled(boolean workingEnabled) {
        super.setWorkingEnabled(workingEnabled);
        updateInventorySubscription();
    }

    // ********** GUI ***********//

    @Override
    public MachineUIPanelBuilder getPanelBuilder(PosGuiData data, PanelSyncManager syncManager, UISettings settings) {
        if (io == IO.IN) {
            syncManager.registerServerSyncedAction(REFUND_ACTION, packet -> refundAll());
        }
        return MachineUIPanelBuilder.panelBuilder(this)
            .leftConfigurators(configurators -> addLeftConfigurators(configurators, syncManager));
    }

    protected void addLeftConfigurators(Flow configurators, PanelSyncManager syncManager) {
        if (io != IO.IN) {
            return;
        }
        addShareInventoryConfigurator(configurators, syncManager);
        addExtraInputConfigurators(configurators, syncManager);
        addRefundConfigurator(configurators, syncManager);
    }

    protected void addExtraInputConfigurators(Flow configurators, PanelSyncManager syncManager) {}

    protected void addShareInventoryConfigurator(Flow configurators, PanelSyncManager syncManager) {
        var sharedItemsPanelHandler = syncManager
            .syncedPanel("huge_bus_share_items", true, (syncManager1, panelHandler) -> {
                int columns = getShareInventoryColumns();
                int rows = getShareInventoryRows(columns);
                return PopupPanel
                    .createPopupPanel("huge_bus_share_items_panel", Math.max(92, 18 * columns + 18), 34 + 18 * rows)
                    .child(Text.lang(SHARE_INVENTORY_TITLE).asWidget().margin(4))
                    .child(createShareInventoryGrid().top(26).leftRel(0.5f));
            });
        configurators.child(new ButtonWidget<>().size(18).onMousePressed((context, button) -> {
            if (button == InputConstants.MOUSE_BUTTON_LEFT) {
                sharedItemsPanelHandler.openPanel();
                return true;
            }
            return false;
        }).overlay(GTGuiTextures.BUTTON_ITEM_OUTPUT).tooltip(
            new RichTooltip().addLine(Text.lang(SHARE_INVENTORY_DESC_0)).addLine(Text.lang(SHARE_INVENTORY_DESC_1))
                .addLine(Text.lang(SHARE_INVENTORY_DESC_2))
        ));
    }

    protected void addRefundConfigurator(Flow configurators, PanelSyncManager syncManager) {
        configurators.child(
            new ButtonWidget<>()
                .size(18)
                .onMousePressed(
                    (context, button) -> {
                        if (button == InputConstants.MOUSE_BUTTON_LEFT) {
                            syncManager.callSyncedAction(REFUND_ACTION);
                            return true;
                        }
                        return false;
                    }
                ).overlay(GTGuiTextures.REFUND_OVERLAY.asIcon().size(16))
                .tooltip(new RichTooltip().addLine(Text.lang(HUGE_ITEM_BUS_TOOLTIP_1)))
        );
    }

    @Override
    public void buildMainUI(
        ParentWidget<?> mainWidget, PosGuiData guiData, PanelSyncManager syncManager, UISettings settings
    ) {
        var display = new StringSyncValue(() -> "", this::buildDisplayString);
        syncManager.syncValue("huge_bus_display", display);
        var root = Flow.column().width(MachineUIPanel.DEFAULT_CONTENT_WIDTH)
            .height(MachineUIPanel.DEFAULT_CONTENT_HEIGHT);
        root.child(
            new ListWidget<>().width(MachineUIPanel.DEFAULT_CONTENT_WIDTH).height(MachineUIPanel.DEFAULT_CONTENT_HEIGHT)
                .crossAxisAlignment(Alignment.CrossAxis.START).background(GTGuiTextures.DISPLAY).child(
                    new TextWidget<>(Text.dynamic(() -> Component.literal(display.getStringValue())))
                        .width(MachineUIPanel.DEFAULT_CONTENT_WIDTH - 8)
                        .maxWidth(MachineUIPanel.DEFAULT_CONTENT_WIDTH - 8).color(Color.WHITE.main).margin(4)
                )
        );
        mainWidget.child(root);
    }

    protected String buildDisplayString() {
        return getDisplayText().stream().map(Component::getString).collect(Collectors.joining("\n"));
    }

    protected List<Component> getDisplayText() {
        var textList = new ArrayList<Component>();
        addDisplayText(textList);
        return textList;
    }

    protected Grid createShareInventoryGrid() {
        int columns = getShareInventoryColumns();
        var slotGroup = new SlotGroup("huge_bus_share", columns, false);
        return new Grid().coverChildren().minElementMargin(0, 0).minColWidth(18).minRowHeight(18).gridOfSizeWidth(
            shareInventory.getSlots(), columns,
            (x, y, index) -> new ItemSlot()
                .slot(SyncHandlers.itemSlot(shareInventory, index).slotGroup(slotGroup).accessibility(true, true))
        );
    }

    protected int getShareInventoryColumns() {
        int slots = shareInventory.getSlots();
        if (slots <= 4) {
            return Math.max(1, slots);
        }
        return (int) Math.ceil(Math.sqrt(slots));
    }

    private int getShareInventoryRows(int columns) {
        return (shareInventory.getSlots() + columns - 1) / columns;
    }

    protected void addDisplayText(List<Component> textList) {
        int itemCount = addItemDisplayText(textList);
        if (textList.isEmpty()) {
            textList.add(Component.translatable(HUGE_ITEM_BUS_TOOLTIP_3));
        }
        textList.addFirst(
            Component.translatable(HUGE_ITEM_BUS_TOOLTIP_2, itemCount, getInventory().getSlots())
                .withStyle(ChatFormatting.GREEN)
        );
    }

    protected int addItemDisplayText(List<Component> textList) {
        int itemCount = 0;
        for (int i = 0; i < getInventory().getSlots(); i++) {
            var is = getInventory().getStackInSlot(i);
            if (is.isEmpty()) {
                continue;
            }
            textList.add(
                is.getDisplayName().copy().setStyle(Style.EMPTY.withColor(ChatFormatting.YELLOW)).append(
                    Component.literal(NumberFormatting.formatNumber(is.getCount()))
                        .setStyle(Style.EMPTY.withColor(ChatFormatting.AQUA))
                )
            );
            itemCount++;
        }
        return itemCount;
    }
}
