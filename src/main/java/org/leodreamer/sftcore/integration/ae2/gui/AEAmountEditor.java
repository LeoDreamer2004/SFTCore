package org.leodreamer.sftcore.integration.ae2.gui;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;

import com.gregtechceu.gtceu.common.mui.GTGuiTextures;
import com.gregtechceu.gtceu.integration.ae2.gui.AEGuiHelper;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

import appeng.api.stacks.AEFluidKey;
import appeng.api.stacks.GenericStack;
import brachy.modularui.api.drawable.Text;
import brachy.modularui.api.widget.Interactable;
import brachy.modularui.drawable.GuiTextures;
import brachy.modularui.screen.ModularPanel;
import brachy.modularui.screen.SecondaryPanel;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widgets.ButtonWidget;
import brachy.modularui.widgets.layout.Flow;
import brachy.modularui.widgets.textfield.TextFieldWidget;
import com.mojang.blaze3d.platform.InputConstants;
import org.jetbrains.annotations.Nullable;

import javax.annotation.ParametersAreNonnullByDefault;

@DataGenScanned
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
final class AEAmountEditor {

    @RegisterLanguage("Amount")
    private static final String AMOUNT = "gui.sftcore.me_input.amount";
    @RegisterLanguage("Amount (mB)")
    private static final String FLUID_AMOUNT = "gui.sftcore.me_input.fluid_amount";

    static final String ACTION = "ae_config_amount";

    private final PanelSyncManager sync;
    private final SecondaryPanel panel;
    private @Nullable String pendingAmount;
    private int slot;
    private String title = AMOUNT;

    AEAmountEditor(ModularPanel<?> parent, PanelSyncManager sync) {
        this.sync = sync;
        panel = new SecondaryPanel(parent, this::build, true);
    }

    void open(int index, GenericStack stack) {
        slot = index;
        title = stack.what() instanceof AEFluidKey ? FLUID_AMOUNT : AMOUNT;
        panel.openPanel();
        // MUI removes focus after dispatching the slot click. Select the value on the following update.
        pendingAmount = Long.toString(stack.amount());
    }

    private final class AmountField extends TextFieldWidget {

        @Override
        public void onUpdate() {
            super.onUpdate();
            if (pendingAmount != null) {
                setText(pendingAmount);
                pendingAmount = null;
                getContext().focus(this);
                handler.markAll();
            }
        }

        @Override
        public Interactable.Result onKeyPressed(int keyCode, int scanCode, int modifiers) {
            if (isFocused() && (keyCode == InputConstants.KEY_RETURN || keyCode == InputConstants.KEY_NUMPADENTER)) {
                confirm(getText());
                return Interactable.Result.SUCCESS;
            }
            return super.onKeyPressed(keyCode, scanCode, modifiers);
        }
    }

    private ModularPanel<?> build(ModularPanel<?> parent, Player player) {
        var field = new AmountField();
        field.expanded().heightRel(1f);
        return new ModularPanel<>("me_amount_editor")
            .size(120, 38).posRel(0.5f, 0.35f)
            .background(GTGuiTextures.BACKGROUND)
            .child(ButtonWidget.panelCloseButton())
            .child(Text.dynamic(() -> Component.translatable(title)).asWidget().pos(4, 4))
            .child(
                Flow.row().left(4).widthRelOffset(1f, -8).bottom(4).height(18)
                    .child(field)
                    .child(
                        new ButtonWidget<>().size(18).overlay(GuiTextures.CHECKMARK)
                            .onMousePressed((context, button) -> {
                                if (button != 0) {
                                    return false;
                                }
                                confirm(field.getText());
                                return true;
                            })
                    )
            );
    }

    private void confirm(String text) {
        long amount = AEGuiHelper.parseAmount(text);
        if (amount > 0) {
            send(sync, slot, amount);
            panel.closePanel();
        }
    }

    static boolean scroll(PanelSyncManager sync, int index, long current, double delta) {
        if (delta == 0) {
            return false;
        }
        long next = Interactable.hasControlDown() ?
            (delta > 0 ? current * 2 : current / 2) : (delta > 0 ? current + 1 : current - 1);
        if (next < 1 || next > Integer.MAX_VALUE) {
            return false;
        }
        send(sync, index, next);
        return true;
    }

    private static void send(PanelSyncManager sync, int index, long amount) {
        sync.callSyncedAction(ACTION, packet -> {
            packet.writeVarInt(index);
            packet.writeVarLong(amount);
        });
    }
}
