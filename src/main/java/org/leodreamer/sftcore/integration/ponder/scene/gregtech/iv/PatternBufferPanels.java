package org.leodreamer.sftcore.integration.ponder.scene.gregtech.iv;

import org.leodreamer.sftcore.integration.ae2.gui.AEMuiStyle;

import com.gregtechceu.gtceu.common.item.behavior.IntCircuitBehaviour;
import com.gregtechceu.gtceu.common.machine.multiblock.part.ItemBusPartMachine;
import com.gregtechceu.gtceu.common.mui.GTGuiTextures;
import com.gregtechceu.gtceu.integration.ae2.machine.MEBusPartMachine;
import com.gregtechceu.gtceu.integration.ae2.machine.MEPatternBufferPartMachine;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import appeng.client.gui.Icon;
import appeng.helpers.patternprovider.PatternContainer;
import brachy.modularui.api.drawable.IDrawable;
import brachy.modularui.screen.ModularPanel;
import brachy.modularui.utils.Alignment;
import brachy.modularui.value.ObjectValue;
import brachy.modularui.widget.Widget;
import brachy.modularui.widgets.FluidDisplayWidget;
import brachy.modularui.widgets.ItemDisplayWidget;
import brachy.modularui.widgets.TextWidget;
import net.createmod.ponder.api.level.PonderLevel;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

import javax.annotation.ParametersAreNonnullByDefault;

import static org.leodreamer.sftcore.integration.ponder.scene.gregtech.iv.MixerBatch.Alloy.*;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
final class PatternBufferPanels {

    private PatternBufferPanels() {}

    private static ModularPanel<?> panel(int width, int height) {
        return new ModularPanel<>("ponder_pattern_buffer").size(width, height).background(GTGuiTextures.BACKGROUND);
    }

    private static ItemDisplayWidget slot(int x, int y, Supplier<ItemStack> stack) {
        return new ItemDisplayWidget().item(new ObjectValue.Dynamic<>(ItemStack.class, stack, null))
            .displayAmount(true).background(GTGuiTextures.SLOT).pos(x, y);
    }

    private static Widget<?> icon(int x, int y, Icon icon) {
        return new Widget<>().size(16).pos(x, y).background(AEMuiStyle.icon(icon));
    }

    private static void order(ModularPanel<?> panel, MixerBatch batch, int y) {
        panel.child(slot(8, y, () -> batch.powders().getFirst()))
            .child(slot(26, y, () -> batch.powders().getLast()))
            .child(slot(47, y, () -> IntCircuitBehaviour.stack(1)))
            .child(icon(69, y + 1, Icon.ARROW_RIGHT))
            .child(slot(89, y, batch::result));
    }

    // Two rows compare deliveries. They do not imply two simultaneous workers on a standalone buffer.
    static @Nullable ModularPanel<?> orders(PonderLevel level, BlockPos input) {
        var bronze = BRONZE.read(level);
        var invar = INVAR.read(level);
        var cross = CUPRONICKEL.read(level);
        if (bronze == null || invar == null || cross == null) {
            return null;
        }
        boolean buffered = level.getBlockEntity(input) instanceof MEPatternBufferPartMachine;
        var panel = panel(buffered ? 177 : 115, 57);
        order(panel, bronze, 8);
        order(panel, invar, 31);
        if (level.getBlockEntity(input) instanceof MEPatternBufferPartMachine part) {
            checks(panel, part, 0, bronze, cross, 8);
            checks(panel, part, 1, invar, cross, 31);
        }
        return panel;
    }

    private static void checks(
        ModularPanel<?> panel, MEPatternBufferPartMachine part, int index,
        MixerBatch delivery, MixerBatch cross, int y
    ) {
        var slot = MixerBatch.deliver(part, index);
        if (slot == null) {
            return;
        }
        panel.child(icon(109, y + 1, delivery.matches(slot) ? Icon.VALID : Icon.INVALID));
        panel.child(slot(133, y, cross::result));
        panel.child(icon(153, y + 1, cross.matches(slot) ? Icon.VALID : Icon.INVALID));
    }

    static @Nullable ModularPanel<?> mixed(PonderLevel level, BlockPos input) {
        var cross = CUPRONICKEL.read(level);
        if (cross == null || !(level.getBlockEntity(input) instanceof ItemBusPartMachine bus)) {
            return null;
        }
        var panel = panel(151, 35);
        for (int i = 0; i < 4; i++) {
            int index = i;
            var slot = slot(8 + 18 * i, 8, () -> bus.getInventory().getStackInSlot(index));
            if (i == 0 || i == 3) {
                slot.overlay((context, x, y, w, h, theme) -> {
                    var graphics = context.getGraphics();
                    graphics.fill(x, y - 2, x + w, y, 0xFFDE4138);
                    graphics.fill(x, y + h, x + w, y + h + 2, 0xFFDE4138);
                });
            }
            panel.child(slot);
        }
        return panel.child(slot(83, 8, () -> IntCircuitBehaviour.stack(1)))
            .child(icon(105, 9, Icon.ARROW_RIGHT)).child(slot(125, 8, cross::result));
    }

    static @Nullable ModularPanel<?> inventory(PonderLevel level, BlockPos input) {
        if (
            !(level.getBlockEntity(input) instanceof MEBusPartMachine part) ||
                !(part instanceof PatternContainer container)
        ) {
            return null;
        }
        var slots = container.getTerminalPatternInventory();
        boolean single = slots.size() == 1;
        int width = single ? 110 : 162;
        var panel = panel(width + 38, 82);
        panel.child(
            new TextWidget<>(
                Component.translatable(
                    part.isOnline() ?
                        "gui.gtceu.machine.me_part.network.online" : "gui.gtceu.machine.me_part.network.offline"
                )
            ).size(width, 11).pos(30, single ? 21 : 5).textAlign(Alignment.Center)
        );
        for (int i = 0; i < slots.size(); i++) {
            int index = i;
            panel.child(
                slot(
                    single ? 76 : 30 + 18 * (i % 9), single ? 36 : 20 + 18 * (i / 9), () -> slots.getStackInSlot(index)
                )
                    .background(GTGuiTextures.SLOT, GTGuiTextures.PATTERN_OVERLAY)
            );
        }
        return panel.child(button(7, GTGuiTextures.BUTTON_ITEM_OUTPUT))
            .child(button(25, GTGuiTextures.BUTTON_FLUID_OUTPUT)).child(button(43, GTGuiTextures.REFUND_OVERLAY))
            .child(
                slot(6, 61, () -> part.getCircuitSlot().storage.getStackInSlot(0))
                    .background(GTGuiTextures.SLOT, GTGuiTextures.INT_CIRCUIT_OVERLAY)
            );
    }

    private static Widget<?> button(int y, IDrawable icon) {
        return new Widget<>().size(18).pos(6, y).background(GTGuiTextures.BUTTON, icon);
    }

    static @Nullable ModularPanel<?> shared(PonderLevel level, BlockPos input, boolean fluids) {
        if (!(level.getBlockEntity(input) instanceof MEPatternBufferPartMachine part)) {
            return null;
        }
        var panel = panel(116, 82);
        String key = fluids ? "gui.gtceu.machine.pattern_buffer.shared_tank.title" :
            "gui.gtceu.machine.pattern_buffer.shared_inventory.title";
        panel.child(new TextWidget<>(Component.translatable(key)).size(108, 12).pos(4, 5).textAlign(Alignment.Center))
            .child(button(20, fluids ? GTGuiTextures.BUTTON_FLUID_OUTPUT : GTGuiTextures.BUTTON_ITEM_OUTPUT));
        for (int i = 0; i < 9; i++) {
            int index = i;
            int x = 36 + i % 3 * 18;
            int y = 20 + i / 3 * 18;
            if (fluids) {
                panel.child(
                    new FluidDisplayWidget().value(part.getShareTank().getFluidInTank(i))
                        .displayAmount(false).size(18).pos(x, y).background(GTGuiTextures.FLUID_SLOT)
                );
            } else {
                panel.child(slot(x, y, () -> part.getShareInventory().getStackInSlot(index)));
            }
        }
        return panel;
    }
}
