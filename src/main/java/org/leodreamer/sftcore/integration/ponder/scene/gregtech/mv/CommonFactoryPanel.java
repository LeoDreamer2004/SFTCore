package org.leodreamer.sftcore.integration.ponder.scene.gregtech.mv;

import org.leodreamer.sftcore.common.machine.multiblock.CommonFactoryMachine;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.ShowMUIInstruction;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.common.mui.GTGuiTextures;
import com.gregtechceu.gtceu.utils.FormattingUtil;

import net.minecraft.ChatFormatting;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import brachy.modularui.screen.ModularPanel;
import brachy.modularui.utils.Alignment;
import brachy.modularui.value.ObjectValue;
import brachy.modularui.widgets.ItemDisplayWidget;
import brachy.modularui.widgets.TextWidget;
import net.createmod.ponder.api.level.PonderLevel;
import org.jetbrains.annotations.Nullable;

import java.util.function.IntSupplier;

import javax.annotation.ParametersAreNonnullByDefault;

/** Read the controller in the scene so the mode, warning and slot change together. */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
record CommonFactoryPanel(BlockPos controller) implements ShowMUIInstruction.PanelFactory {

    @Override
    public @Nullable ModularPanel<?> build(PonderLevel level, IntSupplier tick) {
        if (!(level.getBlockEntity(controller) instanceof CommonFactoryMachine factory)) {
            return null;
        }
        var machine = new ObjectValue.Dynamic<>(
            ItemStack.class, () -> factory.getMachineInventory().getStackInSlot(0), null
        );
        return new ModularPanel<>("common_factory").size(158, 64).background(GTGuiTextures.DISPLAY)
            .child(
                new TextWidget<>(
                    () -> Component.translatable(
                        "gtceu.gui.machinemode",
                        Component.literal(FormattingUtil.toEnglishName(factory.getRecipeType().id.getPath()))
                            .withStyle(ChatFormatting.GOLD)
                    )
                ).color(0xFFFFFFFF).size(148, 12).pos(5, 4)
            )
            .child(
                new TextWidget<>(() -> {
                    if (!machine.getValue().isEmpty() && !factory.isVoltageValid()) {
                        return Component.translatable(CommonFactoryMachine.VOLTAGE_INVALID)
                            .withStyle(ChatFormatting.RED);
                    }
                    return Component.translatable("gtceu.multiblock.parallel", factory.getMaxParallels())
                        .withStyle(ChatFormatting.GRAY);
                }).size(148, 22).pos(5, 17).textAlign(Alignment.CenterLeft)
            )
            .child(
                new TextWidget<>(() -> {
                    var stack = machine.getValue();
                    if (stack.isEmpty()) {
                        return Component.empty();
                    }
                    return Component.literal(GTValues.VN[factory.getTier()] + " ").append(stack.getHoverName());
                }).color(0xFFFFFFFF).size(126, 20).left(5).bottom(3).textAlign(Alignment.CenterRight)
            )
            .child(
                new ItemDisplayWidget().item(machine).background(GTGuiTextures.SLOT, GTGuiTextures.IN_SLOT_OVERLAY)
                    .right(4).bottom(4)
            );
    }
}
