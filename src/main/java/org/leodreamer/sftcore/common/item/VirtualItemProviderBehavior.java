package org.leodreamer.sftcore.common.item;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.client.renderer.ContainedItemRenderer;
import org.leodreamer.sftcore.common.data.SFTDataComponents;
import org.leodreamer.sftcore.common.data.SFTItems;

import com.gregtechceu.gtceu.api.item.component.IAddInformation;
import com.gregtechceu.gtceu.api.mui.IItemUIHolder;
import com.gregtechceu.gtceu.common.mui.GTGuiTextures;

import net.minecraft.ChatFormatting;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Unit;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemContainerContents;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.factory.PlayerInventoryGuiData;
import brachy.modularui.screen.ModularPanel;
import brachy.modularui.screen.UISettings;
import brachy.modularui.utils.Alignment;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widgets.SlotGroupWidget;
import brachy.modularui.widgets.layout.Flow;
import brachy.modularui.widgets.slot.ItemSlot;
import brachy.modularui.widgets.slot.ModularSlot;
import com.mojang.blaze3d.vertex.PoseStack;
import net.neoforged.neoforge.items.IItemHandlerModifiable;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

import static org.leodreamer.sftcore.common.data.lang.TooltipEntry.*;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
public final class VirtualItemProviderBehavior implements IAddInformation, IItemUIHolder {

    @RegisterLanguage("Represents a non-consumable ingredient in a processing pattern")
    private static final String DESCRIPTION = "item.sftcore.virtual_item_provider.tooltip.description";

    @Accent(SAND)
    @RegisterLanguage("Right-click: Insert or replace the catalyst")
    private static final String EDIT = "item.sftcore.virtual_item_provider.tooltip.edit";

    @Accent(LILAC)
    @RegisterLanguage("The catalyst cannot be removed from a virtual copy")
    private static final String READ_ONLY = "item.sftcore.virtual_item_provider.tooltip.read_only";

    @Accent(TEAL)
    @RegisterLanguage("Catalyst: %s")
    private static final String CATALYST = "item.sftcore.virtual_item_provider.tooltip.catalyst";

    public static final VirtualItemProviderBehavior INSTANCE = new VirtualItemProviderBehavior();

    private VirtualItemProviderBehavior() {}

    public static ItemStack createVirtualCatalyst(ItemStack catalyst) {
        return markVirtualItem(setVirtualItem(SFTItems.VIRTUAL_ITEM_PROVIDER.asStack(), catalyst));
    }

    public static ItemStack setVirtualItem(ItemStack stack, ItemStack virtualItem) {
        if (virtualItem.isEmpty()) {
            stack.remove(DataComponents.CONTAINER);
        } else {
            stack.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(List.of(virtualItem.copyWithCount(1))));
        }
        return stack;
    }

    public static ItemStack getVirtualItem(ItemStack item) {
        return item.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyOne();
    }

    /**
     * Uses the same read-only identity as items supplied by virtual provider cells.
     */
    public static ItemStack markVirtualItem(ItemStack stack) {
        stack.set(SFTDataComponents.VIRTUAL_ITEM, Unit.INSTANCE);
        return stack;
    }

    @Override
    public void appendHoverText(
        ItemStack stack, Item.TooltipContext context, List<Component> lines, TooltipFlag flag
    ) {
        lines.add(Component.translatable(DESCRIPTION).withStyle(ChatFormatting.GRAY));
        lines.add(Component.translatable(stack.has(SFTDataComponents.VIRTUAL_ITEM) ? READ_ONLY : EDIT));
        var catalyst = getVirtualItem(stack);
        if (!catalyst.isEmpty()) {
            lines.add(Component.translatable(CATALYST, catalyst.getHoverName()));
        }
    }

    @Override
    public ModularPanel<?> buildUI(PlayerInventoryGuiData<?> data, PanelSyncManager syncManager, UISettings settings) {
        var stack = data.getUsedItemStack();
        return ModularPanel.defaultPanel("virtual_item_provider", 176, 166).background(GTGuiTextures.BACKGROUND).child(
            Flow.column().margin(7).widthRel(1).heightRel(1).mainAxisAlignment(Alignment.MainAxis.START)
                .child(
                    Text.lang(SFTItems.VIRTUAL_ITEM_PROVIDER.get().getDescriptionId()).asWidget().horizontalCenter()
                        .marginBottom(12)
                )
                .child(
                    new ItemSlot().slot(new ModularSlot(new ItemHandler(stack), 0)).background(GTGuiTextures.SLOT)
                        .horizontalCenter()
                ).child(SlotGroupWidget.playerInventory(false).left(0).top(75).disableSortButtons())
        );
    }

    private record ItemHandler(ItemStack stack) implements IItemHandlerModifiable {

        @Override
        public void setStackInSlot(int slot, ItemStack value) {
            if (!stack.has(SFTDataComponents.VIRTUAL_ITEM) && (value.isEmpty() || isItemValid(slot, value))) {
                setVirtualItem(stack, value);
            }
        }

        @Override
        public int getSlots() {
            return 1;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return getVirtualItem(stack);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack inserted, boolean simulate) {
            if (
                inserted.isEmpty() || !isItemValid(slot, inserted) || !getVirtualItem(stack).isEmpty() ||
                    stack.has(SFTDataComponents.VIRTUAL_ITEM)
            ) {
                return inserted;
            }
            if (!simulate) {
                setVirtualItem(stack, inserted);
            }
            return inserted.copyWithCount(inserted.getCount() - 1);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (amount <= 0 || stack.has(SFTDataComponents.VIRTUAL_ITEM)) {
                return ItemStack.EMPTY;
            }
            var virtualItem = getStackInSlot(0);
            if (!simulate) {
                setVirtualItem(stack, ItemStack.EMPTY);
            }
            return virtualItem;
        }

        @Override
        public int getSlotLimit(int slot) {
            return 1;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return !stack.is(SFTItems.VIRTUAL_ITEM_PROVIDER.get());
        }
    }

    public static final class Renderer extends ContainedItemRenderer {

        @Override
        protected ItemStack getContainedItem(ItemStack stack) {
            return getVirtualItem(stack);
        }

        @Override
        protected boolean prepareOverlay(ItemDisplayContext context, PoseStack poseStack) {
            if (context != ItemDisplayContext.GUI) {
                return false;
            }
            poseStack.translate(0, 0, 1);
            return true;
        }
    }
}
