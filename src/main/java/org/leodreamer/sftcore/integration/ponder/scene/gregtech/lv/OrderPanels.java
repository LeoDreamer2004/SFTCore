package org.leodreamer.sftcore.integration.ponder.scene.gregtech.lv;

import org.leodreamer.sftcore.common.data.SFTItems;
import org.leodreamer.sftcore.common.item.OrderBehavior;
import org.leodreamer.sftcore.integration.ae2.gui.AEMuiStyle;
import org.leodreamer.sftcore.integration.ponder.api.SFTSceneBuilder;

import com.gregtechceu.gtceu.common.mui.GTGuiTextures;
import com.gregtechceu.gtceu.integration.ae2.gui.AEGuiHelper;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;

import appeng.client.gui.Icon;
import appeng.core.localization.GuiText;
import brachy.modularui.api.drawable.IDrawable;
import brachy.modularui.api.drawable.Text;
import brachy.modularui.api.widget.IWidget;
import brachy.modularui.screen.ModularPanel;
import brachy.modularui.utils.Alignment;
import brachy.modularui.widget.Widget;
import brachy.modularui.widgets.layout.Flow;

import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.IntFunction;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
final class OrderPanels {

    static final int ROW_TICKS = 90;

    private OrderPanels() {}

    static ModularPanel<?> marker(ItemStack order, IntSupplier tick) {
        var blank = SFTItems.ORDER.asStack();
        var target = OrderBehavior.getTarget(order);
        return panel(
            Component.translatable("item.sftcore.order.config"),
            row().child(slot(GTGuiTextures.SLOT, () -> tick.getAsInt() < 20 ? ItemStack.EMPTY : target))
                .child(arrow()).child(slot(GTGuiTextures.SLOT, () -> tick.getAsInt() < 35 ? blank : order))
        );
    }

    static ModularPanel<?> processing(List<ItemStack> inputs, ItemStack order, IntSupplier tick) {
        IntSupplier active = () -> tick.getAsInt() / (ROW_TICKS / 3);
        BooleanSupplier output = () -> active.getAsInt() >= inputs.size();
        var outputs = Flow.column().coverChildren()
            .child(slot(AEMuiStyle.SLOT, () -> output.getAsBoolean() ? order : ItemStack.EMPTY, output))
            .child(slot(AEMuiStyle.SLOT, () -> ItemStack.EMPTY))
            .child(slot(AEMuiStyle.SLOT, () -> ItemStack.EMPTY));
        var slots = grid(i -> i <= active.getAsInt() ? inputs.get(i) : ItemStack.EMPTY, active);
        var label = new Widget<>().size(132, 10).overlay((context, x, y, width, height, theme) -> {
            var stack = output.getAsBoolean() ? order : inputs.get(active.getAsInt());
            var name = stack.getHoverName().copy().append(" × " + stack.getCount());
            var font = Minecraft.getInstance().font;
            float scale = Math.min(1f, (float) width / font.width(name));
            var graphics = context.getGraphics();
            var pose = graphics.pose();
            pose.pushPose();
            pose.translate(x + width / 2f, y, 0);
            pose.scale(scale, scale, 1);
            graphics.drawString(font, name, -font.width(name) / 2, 0, AEMuiStyle.textColor(), false);
            pose.popPose();
        });
        return panel(
            Component.translatable(GuiText.ProcessingPattern.getTranslationKey()),
            Flow.column().coverChildren().crossAxisAlignment(Alignment.CrossAxis.CENTER).childPadding(4)
                .child(row().child(slots).child(arrow()).child(outputs)).child(label)
        );
    }

    static ModularPanel<?> request(ItemStack order, IntSupplier tick) {
        var amount = new Widget<>().size(30, 16).background(AEMuiStyle.SLOT)
            .overlay((context, x, y, width, height, theme) -> {
                String count = tick.getAsInt() < 30 ? "1" : "2";
                context.getGraphics()
                    .drawCenteredString(Minecraft.getInstance().font, count, x + 15, y + 4, 0xFFFFFFFF);
            });
        return panel(
            order.getHoverName(),
            row().child(slot(AEMuiStyle.SLOT, () -> order))
                .child(Text.of(Component.literal("×")).color(AEMuiStyle::textColor).shadow(false).asWidget())
                .child(amount)
        );
    }

    static ModularPanel<?> delivery(Container chest) {
        return panel(Blocks.CHEST.getName(), grid(chest::getItem, () -> -1));
    }

    private static ModularPanel<?> panel(Component title, IWidget content) {
        return new ModularPanel<>("order").background(AEMuiStyle.PANEL).padding(6)
            .child(
                Flow.column().coverChildren().childPadding(4).crossAxisAlignment(Alignment.CrossAxis.CENTER)
                    .child(Text.of(title).color(AEMuiStyle::textColor).shadow(false).asWidget())
                    .child(content)
            ).coverChildren();
    }

    private static Flow row() {
        return Flow.row().coverChildren().childPadding(4).crossAxisAlignment(Alignment.CrossAxis.CENTER);
    }

    // Keep the same slot order when switching from the single pattern to the two deliveries.
    private static IWidget grid(IntFunction<ItemStack> contents, IntSupplier active) {
        var grid = Flow.column().coverChildren();
        for (int y = 0; y < 3; y++) {
            var row = Flow.row().coverChildren();
            for (int x = 0; x < 3; x++) {
                int index = y * 3 + x;
                row.child(slot(AEMuiStyle.SLOT, () -> contents.apply(index), () -> active.getAsInt() == index));
            }
            grid.child(row);
        }
        return grid;
    }

    private static IWidget slot(IDrawable background, Supplier<ItemStack> stack) {
        return slot(background, stack, () -> false);
    }

    private static IWidget slot(IDrawable background, Supplier<ItemStack> stack, BooleanSupplier active) {
        return new Widget<>().size(18).background(background).disableHoverBackground()
            .overlay((context, x, y, width, height, theme) -> {
                var item = stack.get();
                if (!item.isEmpty()) {
                    SFTSceneBuilder.countedItem(item).render(context.getGraphics(), x + 1, y + 1);
                }
                if (active.getAsBoolean()) {
                    AEGuiHelper.drawSelectionOverlay(context.getGraphics(), x + 1, y + 1, 16, 16);
                }
            });
    }

    private static IWidget arrow() {
        return AEMuiStyle.icon(Icon.ARROW_RIGHT).asWidget().size(16);
    }
}
