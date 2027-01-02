package org.leodreamer.sftcore.common.item;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.common.data.SFTDataComponents;
import org.leodreamer.sftcore.common.data.lang.SFTTooltipsBuilder;

import com.gregtechceu.gtceu.api.capability.IThermalFluidHandlerItemStack;
import com.gregtechceu.gtceu.api.item.component.IAddInformation;
import com.gregtechceu.gtceu.api.item.component.IComponentCapability;
import com.gregtechceu.gtceu.api.item.component.IItemComponent;
import com.gregtechceu.gtceu.api.mui.IItemUIHolder;
import com.gregtechceu.gtceu.api.transfer.fluid.CustomFluidTank;
import com.gregtechceu.gtceu.common.data.item.GTDataComponents;
import com.gregtechceu.gtceu.common.mui.GTGuiTextures;
import com.gregtechceu.gtceu.utils.lang.FormattingUtil;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Unit;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.drawable.GuiTextures;
import brachy.modularui.factory.PlayerInventoryGuiData;
import brachy.modularui.screen.ModularPanel;
import brachy.modularui.screen.UISettings;
import brachy.modularui.utils.Alignment;
import brachy.modularui.utils.Color;
import brachy.modularui.value.StringValue;
import brachy.modularui.value.sync.BooleanSyncValue;
import brachy.modularui.value.sync.FluidSlotSyncHandler;
import brachy.modularui.value.sync.IntSyncValue;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widgets.SlotGroupWidget;
import brachy.modularui.widgets.ToggleButton;
import brachy.modularui.widgets.layout.Flow;
import brachy.modularui.widgets.slot.FluidSlot;
import brachy.modularui.widgets.textfield.TextFieldWidget;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.fluids.capability.templates.FluidHandlerItemStack;

import java.util.List;

import static org.leodreamer.sftcore.common.data.lang.TooltipEntry.*;

@DataGenScanned
public class CreativeFluidBehavior implements IItemComponent, IComponentCapability, IAddInformation, IItemUIHolder {

    @Accent(TEAL)
    @RegisterLanguage("Fluid: %s")
    private static final String FLUID = "item.sftcore.creative_fluid_cell.tooltip.1";

    @Accent(SAND)
    @RegisterLanguage("Right-click: Choose a fluid and configure precise output")
    private static final String CONFIGURE = "item.sftcore.creative_fluid_cell.tooltip.2";

    @Accent(SKY)
    @RegisterLanguage("Precise output: %s mB")
    private static final String PRECISE_OUTPUT = "item.sftcore.creative_fluid_cell.tooltip.3";

    @RegisterLanguage("Provides an unlimited supply of the selected fluid")
    private static final String DESCRIPTION = "item.sftcore.creative_fluid_cell.tooltip.description";

    private static final SFTTooltipsBuilder TOOLTIPS = SFTTooltipsBuilder.of()
        .description(DESCRIPTION)
        .component(CONFIGURE)
        .creativeOnly();

    @RegisterLanguage("Enable Accurate output")
    public static final String ENABLE_ACCURATE = "item.sftcore.creative_fluid_cell.gui.button.1";

    @RegisterLanguage("Disable Accurate output")
    public static final String DISABLE_ACCURATE = "item.sftcore.creative_fluid_cell.gui.button.2";

    @Override
    public void appendHoverText(
        ItemStack stack, Item.TooltipContext context, List<Component> tooltipComponents, TooltipFlag isAdvanced
    ) {
        TOOLTIPS.addTo(tooltipComponents);
        var fluid = getStored(stack);
        if (!fluid.isEmpty()) {
            tooltipComponents.add(Component.translatable(FLUID, fluid.getHoverName()));
            if (getAccurate(stack)) {
                tooltipComponents
                    .add(Component.translatable(PRECISE_OUTPUT, FormattingUtil.formatNumbers(getCapacity(stack))));
            }
        }
    }

    @Override
    public void attachCapabilities(RegisterCapabilitiesEvent event, Item item) {
        event.registerItem(Capabilities.FluidHandler.ITEM, (itemStack, context) -> {
            var fluidStack = getStored(itemStack);
            int capacity = getAccurate(itemStack) ? getCapacity(itemStack) : Integer.MAX_VALUE;
            if (!fluidStack.isEmpty()) {
                return new FluidHandler(itemStack, capacity);
            }
            return null;
        }, item);
    }

    @Override
    public ModularPanel<?> buildUI(PlayerInventoryGuiData<?> data, PanelSyncManager syncManager, UISettings settings) {
        var stack = data.getUsedItemStack();
        var tank = new CustomFluidTank(1000);
        tank.setFluid(getStored(stack));
        tank.setOnContentsChanged(() -> setStored(stack, tank.getFluid()));
        var fluidSlot = new FluidSlotSyncHandler(tank).phantom(true).controlsAmount(false);
        syncManager.syncValue("creative_fluid", fluidSlot);
        var accurate = new BooleanSyncValue(() -> getAccurate(stack), value -> setAccurate(stack, value))
            .allowC2S();
        syncManager.syncValue("accurate", accurate);
        var capacity = new IntSyncValue(
            () -> getCapacity(stack), value -> setCapacity(stack, Math.max(1, value))
        ).allowC2S();
        syncManager.syncValue("capacity", capacity);
        return ModularPanel.defaultPanel("creative_fluid_cell", 176, 166).background(GTGuiTextures.BACKGROUND).child(
            Flow.column().margin(7).widthRel(1).heightRel(1)
                .child(
                    Flow.row().height(22)
                        .child(Text.lang("gui.gtceu.machine.creative_tank.fluid").asWidget().width(84).verticalCenter())
                        .child(new FluidSlot().syncHandler("creative_fluid").background(GTGuiTextures.FLUID_SLOT))
                )
                .child(
                    Flow.row().height(20).marginTop(4)
                        .child(
                            Text.dynamic(
                                () -> Component
                                    .translatable(accurate.getBoolValue() ? DISABLE_ACCURATE : ENABLE_ACCURATE)
                            ).asWidget().expanded().verticalCenter()
                        )
                        .child(
                            new ToggleButton().size(18).value(accurate)
                                .background(GuiTextures.MC_BUTTON)
                                .background(true, GuiTextures.MC_BUTTON_PRESSED).overlay(
                                    Text.dynamic(
                                        () -> Component
                                            .translatable(accurate.getBoolValue() ? "options.on" : "options.off")
                                    )
                                        .fallbackStyle(ChatFormatting.WHITE).scale(0.55f)
                                )
                        )
                )
                .child(
                    Flow.row().height(20).marginTop(4)
                        .child(Text.lang("gui.gtceu.machine.creative_tank.mbpc").asWidget().width(68).verticalCenter())
                        .child(
                            new TextFieldWidget().height(18).expanded()
                                .value(new StringValue.Dynamic(capacity::getStringValue, capacity::setStringValue))
                                .setNumbers(1, Integer.MAX_VALUE).setTextAlignment(Alignment.Center)
                                .setTextColor(Color.WHITE.main)
                        )
                ).child(SlotGroupWidget.playerInventory(false).left(0).top(75).disableSortButtons())
        );
    }

    private boolean getAccurate(ItemStack fluidCell) {
        return fluidCell.has(SFTDataComponents.CREATIVE_FLUID_ACCURATE);
    }

    private void setAccurate(ItemStack fluidCell, boolean enabled) {
        if (enabled) {
            fluidCell.set(SFTDataComponents.CREATIVE_FLUID_ACCURATE, Unit.INSTANCE);
        } else {
            fluidCell.remove(SFTDataComponents.CREATIVE_FLUID_ACCURATE);
        }
    }

    private FluidStack getStored(ItemStack fluidCell) {
        return fluidCell.getOrDefault(GTDataComponents.FLUID_CONTENT, SimpleFluidContent.EMPTY).copy();
    }

    private void setStored(ItemStack fluidCell, FluidStack fluid) {
        if (fluid.isEmpty()) {
            fluidCell.remove(GTDataComponents.FLUID_CONTENT);
            setAccurate(fluidCell, false);
        } else {
            fluidCell.set(GTDataComponents.FLUID_CONTENT, SimpleFluidContent.copyOf(fluid.copyWithAmount(1000)));
        }
    }

    private int getCapacity(ItemStack fluidCell) {
        return fluidCell.getOrDefault(SFTDataComponents.CREATIVE_FLUID_CAPACITY, 1000);
    }

    private void setCapacity(ItemStack fluidCell, int capacity) {
        fluidCell.set(SFTDataComponents.CREATIVE_FLUID_CAPACITY, capacity);
    }

    private static final class FluidHandler extends FluidHandlerItemStack implements IThermalFluidHandlerItemStack {

        private FluidHandler(ItemStack container, int capacity) {
            super(GTDataComponents.FLUID_CONTENT, container, capacity);
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return FluidStack.isSameFluidSameComponents(resource, getFluid()) ?
                resource.copyWithAmount(Math.min(resource.getAmount(), capacity)) : FluidStack.EMPTY;
        }

        @Override
        public int fill(FluidStack resource, FluidAction doFill) {
            return resource.getAmount();
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return getFluid().copyWithAmount(Math.min(maxDrain, capacity));
        }

        @Override
        public int getMaxFluidTemperature() {
            return Integer.MAX_VALUE;
        }

        @Override
        public boolean isGasProof() {
            return true;
        }

        @Override
        public boolean isAcidProof() {
            return true;
        }

        @Override
        public boolean isCryoProof() {
            return true;
        }

        @Override
        public boolean isPlasmaProof() {
            return true;
        }
    }
}
