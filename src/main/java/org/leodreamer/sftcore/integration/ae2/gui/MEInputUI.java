package org.leodreamer.sftcore.integration.ae2.gui;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.common.machine.multiblock.part.MEInputPartMachine;
import org.leodreamer.sftcore.common.machine.trait.MEInputBuffer;

import com.gregtechceu.gtceu.common.mui.GTGuiTextures;
import com.gregtechceu.gtceu.integration.ae2.gui.AEConfigSyncHandler;
import com.gregtechceu.gtceu.integration.ae2.gui.AEGuiHelper;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import appeng.api.stacks.AEFluidKey;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import brachy.modularui.api.widget.Interactable;
import brachy.modularui.screen.RichTooltip;
import brachy.modularui.screen.viewport.ModularGuiContext;
import brachy.modularui.theme.WidgetThemeEntry;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widgets.layout.Flow;
import net.neoforged.neoforge.fluids.FluidUtil;
import org.jetbrains.annotations.Nullable;

import javax.annotation.ParametersAreNonnullByDefault;

@DataGenScanned
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class MEInputUI {

    private static final int COLUMNS = 8;
    private static final String CONFIGURE = "ae_config_set";
    private static final String PICKUP = "ae_stock_pickup";

    @RegisterLanguage("Shift-click this slot with a filled container to select its fluid")
    private static final String FLUID_HINT = "gui.sftcore.me_input.select_fluid";

    private final PanelSyncManager sync;
    private final MEInputPartMachine machine;
    private final AEConfigSyncHandler display;
    private final boolean stocking;
    private @Nullable AEAmountEditor editor;

    private MEInputUI(PanelSyncManager sync, MEInputPartMachine machine) {
        this.sync = sync;
        this.machine = machine;
        var buffer = machine.getSlotList();
        stocking = buffer.isStocking();
        display = new AEConfigSyncHandler(buffer, MEInputBuffer.SIZE);
        sync.syncValue("ae_config_display", display);
        sync.registerServerSyncedAction(CONFIGURE, packet -> {
            int index = packet.readVarInt();
            machine.configure(index, GenericStack.readBuffer(packet));
        });
        if (stocking) {
            return;
        }
        sync.registerServerSyncedAction(AEAmountEditor.ACTION, packet -> {
            int index = packet.readVarInt();
            long amount = packet.readVarLong();
            if (index >= 0 && index < MEInputBuffer.SIZE) {
                var current = buffer.getConfigurableSlot(index).getConfig();
                if (current != null) {
                    machine.configure(index, new GenericStack(current.what(), amount));
                }
            }
        });
        sync.registerServerSyncedAction(PICKUP, packet -> {
            int index = packet.readVarInt();
            var menu = sync.getPlayer().containerMenu;
            if (index < 0 || index >= MEInputBuffer.SIZE || !menu.getCarried().isEmpty()) {
                return;
            }
            var item = buffer.getStackInSlot(index);
            if (!item.isEmpty()) {
                menu.setCarried(buffer.extractItemInternal(index, item.getMaxStackSize(), false));
            }
        });
    }

    public static Flow build(PanelSyncManager sync, MEInputPartMachine machine) {
        var ui = new MEInputUI(sync, machine);
        var flow = Flow.col().coverChildren().child(WirelessMEPanel.header(machine, sync));
        for (int start = 0; start < MEInputBuffer.SIZE; start += COLUMNS) {
            var row = Flow.row().coverChildren().marginBottom(2);
            for (int i = start; i < Math.min(start + COLUMNS, MEInputBuffer.SIZE); i++) {
                row.child(Flow.col().coverChildren().child(ui.new Cell(i, true)).child(ui.new Cell(i, false)));
            }
            flow.child(row);
        }
        return flow;
    }

    private @Nullable GenericStack stack(int index, boolean config) {
        return config ? display.getClientConfig(index) : display.getClientStock(index);
    }

    private @Nullable AEKey key(int index, boolean config) {
        var value = stack(index, config);
        return value == null ? null : value.what();
    }

    private void select(int index, @Nullable GenericStack stack) {
        sync.callSyncedAction(CONFIGURE, packet -> {
            packet.writeVarInt(index);
            GenericStack.writeBuffer(stack, packet);
        });
    }

    private final class Cell extends AEIngredientSlot {

        private final int index;
        private final boolean config;

        private Cell(int index, boolean config) {
            super(() -> key(index, config), config ? value -> select(index, value) : null);
            this.index = index;
            this.config = config;
        }

        @Override
        public @Nullable Object castGhostIngredientIfValid(Object ingredient) {
            return machine.isAutoPull() ? null : super.castGhostIngredientIfValid(ingredient);
        }

        @Override
        protected void drawSlotBackground(ModularGuiContext context, WidgetThemeEntry<?> theme) {
            if (!config || machine.isAutoPull()) {
                GTGuiTextures.SLOT_DARK.draw(context, 0, 0, 18, 18);
            } else {
                var background = key(index, true) instanceof AEFluidKey ? GTGuiTextures.FLUID_SLOT : GTGuiTextures.SLOT;
                background.draw(context, 0, 0, 18, 18);
            }
            if (config) {
                var arrow = machine.isAutoPull() ? GTGuiTextures.CONFIG_ARROW : GTGuiTextures.CONFIG_ARROW_DARK;
                arrow.draw(context, 0, 0, 18, 18);
            }
        }

        @Override
        public void draw(ModularGuiContext context, WidgetThemeEntry<?> theme) {
            super.draw(context, theme);
            var value = stack(index, config);
            if (value != null && (!config || !stocking)) {
                AEGuiHelper.drawAmountOverlay(context.getGraphics(), value.amount(), 1, 1);
            }
        }

        @Override
        protected void describe(RichTooltip tooltip) {
            super.describe(tooltip);
            var value = stack(index, config);
            if (value != null && (!config || !stocking)) {
                String unit = value.what() instanceof AEFluidKey ? " mB" : "";
                tooltip.addLine(Component.literal(AEGuiHelper.formatAmountFull(value.amount()) + unit));
            } else if (config && value == null && !machine.isAutoPull()) {
                tooltip.addLine(Component.translatable(FLUID_HINT));
            }
        }

        @Override
        public Result onMousePressed(int button) {
            var player = Minecraft.getInstance().player;
            if (player == null || machine.isAutoPull()) {
                return Result.IGNORE;
            }
            if (!config) {
                if (button == 0 && !stocking) {
                    sync.callSyncedAction(PICKUP, packet -> packet.writeVarInt(index));
                    return Result.SUCCESS;
                }
                return Result.IGNORE;
            }
            if (button != 0) {
                return super.onMousePressed(button);
            }
            var held = player.containerMenu.getCarried();
            if (!held.isEmpty()) {
                if (Interactable.hasShiftDown()) {
                    FluidUtil.getFluidContained(held.copyWithCount(1)).ifPresent(this::setGhostIngredient);
                } else {
                    setGhostIngredient(held);
                }
            } else if (!stocking) {
                var current = display.getClientConfig(index);
                if (current != null) {
                    if (editor == null) {
                        editor = new AEAmountEditor(getPanel(), sync);
                    }
                    editor.open(index, current);
                }
            }
            return Result.SUCCESS;
        }

        @Override
        public boolean onMouseScrolled(double horizontal, double delta) {
            var current = display.getClientConfig(index);
            return config && !stocking && current != null &&
                AEAmountEditor.scroll(sync, index, current.amount(), delta);
        }
    }
}
