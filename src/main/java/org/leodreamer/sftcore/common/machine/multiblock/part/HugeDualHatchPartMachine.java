package org.leodreamer.sftcore.common.machine.multiblock.part;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableFluidTank;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.sync_system.annotations.SaveField;
import com.gregtechceu.gtceu.common.mui.GTGuiTextures;
import com.gregtechceu.gtceu.common.mui.widgets.PopupPanel;
import com.gregtechceu.gtceu.utils.GTTransferUtils;
import com.gregtechceu.gtceu.utils.ISubscription;
import com.gregtechceu.gtceu.utils.lang.FormattingUtil;

import net.minecraft.ChatFormatting;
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
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import org.jetbrains.annotations.Nullable;

import java.util.List;

@DataGenScanned
public class HugeDualHatchPartMachine extends HugeBusPartMachine {

    @RegisterLanguage("Fluid slots: %1$s/%2$s")
    public static final String HUGE_DUAL_HATCH_TOOLTIP_2 = "machine.sftcore.huge_dual_hatch.tooltip.2";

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
    protected final NotifiableFluidTank shareTank;

    public HugeDualHatchPartMachine(BlockEntityCreationInfo holder, int tier) {
        super(holder, tier, IO.IN, 9);
        this.tank = attachTrait(createTank());
        this.shareTank = attachTrait(new CatalystTank());
    }

    protected NotifiableFluidTank createTank() {
        return new NotifiableFluidTank(getTankInventorySize(), Integer.MAX_VALUE, IO.IN) {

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
        tank.exportToNearby(getFrontFacing());
    }

    @Override
    protected boolean hasTransferTarget() {
        return super.hasTransferTarget() ||
            GTTransferUtils.hasAdjacentFluidHandler(getLevel(), getBlockPos(), getFrontFacing());
    }

    @Override
    protected void importFromNearby() {
        super.importFromNearby();
        tank.importFromNearby(getFrontFacing());
    }

    @Override
    protected void addExtraInputConfigurators(Flow configurators, PanelSyncManager syncManager) {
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
                            FormattingUtil.formatBuckets(fs.getAmount())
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

    private static final class CatalystTank extends NotifiableFluidTank {

        private CatalystTank() {
            super(9, 16_000, IO.IN, IO.NONE);
        }

        @Override
        public List<SizedFluidIngredient> handleRecipeInner(
            IO io, @Nullable GTRecipe recipe, List<SizedFluidIngredient> left, boolean simulate
        ) {
            if (recipe == null) {
                return super.handleRecipeInner(io, null, left, simulate);
            }
            for (var content : recipe.getInputContents(FluidRecipeCapability.CAP)) {
                if (content.chance() <= 0) {
                    continue;
                }
                var ingredient = ((SizedFluidIngredient) content.content()).ingredient();
                for (var storage : getStorages()) {
                    var fluid = storage.getFluid();
                    if (!fluid.isEmpty() && ingredient.test(fluid)) {
                        return left;
                    }
                }
            }
            return super.handleRecipeInner(io, recipe, left, simulate);
        }
    }
}
