package org.leodreamer.sftcore.common.cover;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.common.data.lang.SFTTooltipsBuilder;

import com.gregtechceu.gtceu.api.capability.ICoverable;
import com.gregtechceu.gtceu.api.cover.CoverDefinition;
import com.gregtechceu.gtceu.api.cover.IMuiCover;
import com.gregtechceu.gtceu.api.cover.filter.FilterHandler;
import com.gregtechceu.gtceu.api.sync_system.annotations.SaveField;
import com.gregtechceu.gtceu.api.sync_system.annotations.SyncToClient;
import com.gregtechceu.gtceu.common.mui.GTMuiWidgets;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;

import brachy.modularui.factory.SidedPosGuiData;
import brachy.modularui.screen.UISettings;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widgets.layout.Flow;
import lombok.Getter;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

import static org.leodreamer.sftcore.common.data.lang.TooltipEntry.*;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
public class AdvancedWirelessTransferCover extends WirelessTransferCover implements IMuiCover {

    @Accent(LILAC)
    @RegisterLanguage("Use a filter card to select what this cover can send")
    private static final String ADVANCED_TOOLTIP = "item.sftcore.advanced_wireless_transfer.tooltip.1";

    @Accent(TEAL)
    @RegisterLanguage("Multiple covers of this type can share one machine")
    private static final String INSTALLATION = "item.sftcore.advanced_wireless_transfer.tooltip.installation";

    public static SFTTooltipsBuilder getTooltips(int transferType) {
        return WirelessTransferCover.getTooltips(transferType).component(ADVANCED_TOOLTIP).component(INSTALLATION);
    }

    @SaveField
    @SyncToClient
    @Getter
    protected final FilterHandler<FluidStack> filterHandlerFluid;

    @SaveField
    @SyncToClient
    @Getter
    protected final FilterHandler<ItemStack> filterHandlerItem;

    public AdvancedWirelessTransferCover(
        CoverDefinition definition,
        ICoverable coverHolder,
        Direction attachedSide,
        int transferType
    ) {
        super(definition, coverHolder, attachedSide, transferType);
        filterHandlerFluid = new FilterHandler<>(this, FluidStack.class);
        filterHandlerItem = new FilterHandler<>(this, ItemStack.class);
    }

    @Override
    protected boolean allowsMultiple() {
        return true;
    }

    @Override
    protected boolean testItem(ItemStack stack) {
        return filterHandlerItem.getFilter().test(stack);
    }

    @Override
    protected boolean testFluid(FluidStack stack) {
        return filterHandlerFluid.getFilter().test(stack);
    }

    @Override
    public List<ItemStack> getAdditionalDrops() {
        var drops = super.getAdditionalDrops();
        if (!filterHandlerFluid.getFilterItem().isEmpty()) {
            drops.add(filterHandlerFluid.getFilterItem());
        }
        if (!filterHandlerItem.getFilterItem().isEmpty()) {
            drops.add(filterHandlerItem.getFilterItem());
        }
        return drops;
    }

    @Override
    public void createCoverUIRows(
        Flow column, SidedPosGuiData data, PanelSyncManager syncManager, UISettings settings
    ) {
        if (transferType == TRANSFER_ITEM) {
            column.child(GTMuiWidgets.createFilterRow(filterHandlerItem, data, syncManager, settings));
        } else {
            column.child(GTMuiWidgets.createFilterRow(filterHandlerFluid, data, syncManager, settings));
        }
    }
}
