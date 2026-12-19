package org.leodreamer.sftcore.common.item;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.client.renderer.ContainedItemRenderer;
import org.leodreamer.sftcore.common.data.lang.SFTTooltipsBuilder;

import com.gregtechceu.gtceu.api.item.component.IAddInformation;
import com.gregtechceu.gtceu.api.item.component.ICustomDescriptionId;
import com.gregtechceu.gtceu.api.mui.IItemUIHolder;
import com.gregtechceu.gtceu.api.transfer.item.CustomItemStackHandler;
import com.gregtechceu.gtceu.common.mui.GTGuiTextures;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemContainerContents;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.factory.PlayerInventoryGuiData;
import brachy.modularui.screen.ModularPanel;
import brachy.modularui.screen.UISettings;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widgets.layout.Flow;
import brachy.modularui.widgets.slot.ModularSlot;
import brachy.modularui.widgets.slot.PhantomItemSlot;
import com.mojang.blaze3d.vertex.PoseStack;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

import static org.leodreamer.sftcore.common.data.lang.TooltipEntry.*;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
public class OrderBehavior
    implements IItemUIHolder, ICustomDescriptionId, IAddInformation {

    public static void setTarget(ItemStack stack, ItemStack target) {
        stack.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(List.of(target.copyWithCount(1))));
    }

    public static ItemStack getTarget(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyOne();
    }

    public static void clearTarget(ItemStack stack) {
        stack.remove(DataComponents.CONTAINER);
    }

    @Override
    public Component getItemName(ItemStack stack) {
        var name = Component.empty();
        var target = getTarget(stack);
        if (!target.isEmpty()) {
            name = target.getHoverName().copy().append(" ");
        }
        return Component.translatable(stack.getDescriptionId(), name);
    }

    @Override
    public ModularPanel<?> buildUI(PlayerInventoryGuiData<?> data, PanelSyncManager syncManager, UISettings settings) {
        var stack = data.getUsedItemStack();
        var handler = new CustomItemStackHandler(getTarget(stack)) {

            @Override
            public void onContentsChanged(int slot) {
                var target = getStackInSlot(slot);
                if (target.isEmpty()) {
                    clearTarget(stack);
                } else {
                    setTarget(stack, target);
                }
            }

            @Override
            public int getSlotLimit(int slot) {
                return 1;
            }
        };

        return ModularPanel.defaultPanel("order_marker", 176, 112)
            .background(GTGuiTextures.BACKGROUND)
            .child(
                Flow.column()
                    .coverChildren()
                    .child(Text.lang(ORDER_CONFIG).asWidget().marginBottom(8))
                    .child(
                        new PhantomItemSlot()
                            .slot(new ModularSlot(handler, 0))
                            .background(GTGuiTextures.SLOT)
                    )
                    .center()
            );
    }

    @RegisterLanguage("Order Configuration")
    static final String ORDER_CONFIG = "item.sftcore.order.config";

    @RegisterLanguage("Request a full set of multiblock parts in one ME crafting job")
    private static final String DESCRIPTION = "item.sftcore.order.tooltip.description";

    @Accent(SAND)
    @RegisterLanguage("Right-click: Choose an item to identify this order")
    private static final String MARK = "item.sftcore.order.tooltip.0";

    @Accent(LILAC)
    @RegisterLanguage("In a processing pattern, use the materials as inputs and the order as the output")
    private static final String PATTERN = "item.sftcore.order.tooltip.1";

    @Accent(MINT)
    @RegisterLanguage("The job ends when all materials are sent, with no order to return")
    private static final String COMPLETION = "item.sftcore.order.tooltip.2";

    private static final SFTTooltipsBuilder TOOLTIPS = SFTTooltipsBuilder.of()
        .description(DESCRIPTION)
        .component(MARK)
        .component(PATTERN)
        .component(COMPLETION);

    @Override
    public void appendHoverText(
        ItemStack itemStack,
        TooltipContext context,
        List<Component> list,
        TooltipFlag tooltipFlag
    ) {
        TOOLTIPS.addTo(list);
    }

    public static final class Renderer extends ContainedItemRenderer {

        @Override
        protected ItemStack getContainedItem(ItemStack stack) {
            return getTarget(stack);
        }

        @Override
        protected boolean prepareOverlay(ItemDisplayContext context, PoseStack poseStack) {
            // The model origin is at the bottom left. Place the order badge in the lower-right corner.
            poseStack.translate(0.5F, 0, context == ItemDisplayContext.GUI ? 1 : 0.01F);
            poseStack.scale(0.5F, 0.5F, 0.5F);
            return true;
        }
    }
}
