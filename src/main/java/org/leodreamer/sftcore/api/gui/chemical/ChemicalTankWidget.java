package org.leodreamer.sftcore.api.gui.chemical;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;

import com.gregtechceu.gtceu.utils.FormattingUtil;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import brachy.modularui.api.ITheme;
import brachy.modularui.api.value.ISyncOrValue;
import brachy.modularui.api.widget.Interactable;
import brachy.modularui.drawable.GuiDraw;
import brachy.modularui.screen.RichTooltip;
import brachy.modularui.screen.viewport.ModularGuiContext;
import brachy.modularui.theme.SlotTheme;
import brachy.modularui.theme.WidgetThemeEntry;
import brachy.modularui.utils.Alignment;
import brachy.modularui.utils.MouseData;
import brachy.modularui.widget.Widget;
import com.mojang.blaze3d.systems.RenderSystem;
import lombok.Getter;
import lombok.Setter;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.chemical.IChemicalHandler;
import mekanism.common.capabilities.Capabilities;
import org.jetbrains.annotations.Nullable;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
public class ChemicalTankWidget extends Widget<ChemicalTankWidget> implements Interactable {

    @RegisterLanguage("Chemical")
    public static final String CHEMICAL = "sftcore.gui.chemical";

    @RegisterLanguage("Empty")
    public static final String CHEMICAL_EMPTY = "sftcore.gui.chemical.empty";

    @RegisterLanguage("Stored: %s / %s mB")
    public static final String CHEMICAL_STORED = "sftcore.gui.chemical.stored";

    @RegisterLanguage("Chemical Amount")
    public static final String CHEMICAL_AMOUNT = "sftcore.gui.chemical.amount";

    private ChemicalSlotSyncHandler syncHandler;
    @Getter
    @Setter
    private boolean showAmount = true;
    @Getter
    @Setter
    private boolean showAmountOverlay = true;

    public ChemicalTankWidget() {
        size(18);
        tooltip().autoUpdate(true);
        tooltipBuilder(this::addTooltip);
    }

    public ChemicalTankWidget(IChemicalHandler chemicalTank, int tank) {
        this();
        syncHandler(new ChemicalSlotSyncHandler(chemicalTank, tank));
    }

    @Nullable
    public ChemicalStack getChemicalStack() {
        return syncHandler == null ? null : syncHandler.getValue();
    }

    public long getCapacity() {
        return syncHandler == null ? 0 : syncHandler.getCapacity();
    }

    public void syncHandler(ChemicalSlotSyncHandler syncHandler) {
        setSyncOrValue(ISyncOrValue.orEmpty(syncHandler));
    }

    public ChemicalTankWidget setAllowClickDrained(boolean allowClickDrained) {
        if (syncHandler != null) {
            syncHandler.canFillSlot(allowClickDrained);
        }
        return this;
    }

    @Override
    public boolean isValidSyncOrValue(ISyncOrValue syncOrValue) {
        return syncOrValue.isTypeOrEmpty(ChemicalSlotSyncHandler.class);
    }

    @Override
    protected void setSyncOrValue(ISyncOrValue syncOrValue) {
        super.setSyncOrValue(syncOrValue);
        this.syncHandler = syncOrValue.castNullable(ChemicalSlotSyncHandler.class);
    }

    @Override
    public ChemicalSlotSyncHandler getSyncHandler() {
        if (syncHandler == null) {
            throw new IllegalStateException("Widget is not initialised or not synced!");
        }
        return syncHandler;
    }

    @Override
    protected WidgetThemeEntry<?> getWidgetThemeEntryInternal(ITheme theme) {
        return theme.getFluidSlotThemeEntry();
    }

    @Override
    public void draw(ModularGuiContext context, WidgetThemeEntry<?> widgetTheme) {
        var chemical = getChemicalStack();
        if (chemical == null || chemical.isEmpty()) {
            return;
        }

        int width = getArea().width - 2;
        int height = getArea().height - 2;
        if (width <= 0 || height <= 0) {
            return;
        }

        ChemicalGuiHelper.drawChemical(context.getGraphics(), chemical, 1, 1, width, height);
    }

    @Override
    public void drawOverlay(ModularGuiContext context, WidgetThemeEntry<?> widgetTheme) {
        super.drawOverlay(context, widgetTheme);
        var chemical = getChemicalStack();
        if (chemical != null && !chemical.isEmpty() && showAmount && showAmountOverlay) {
            GuiDraw.drawScaledAlignedTextInBox(
                context,
                FormattingUtil.formatNumbers(chemical.getAmount()) + "B",
                1,
                0,
                getArea().width - 1,
                getArea().height,
                Alignment.BottomRight
            );
        }
        if (isHovering()) {
            RenderSystem.colorMask(true, true, true, false);
            GuiDraw.drawRect(context.getGraphics(), 1, 1, getArea().w() - 2, getArea().h() - 2, getSlotHoverColor());
            RenderSystem.colorMask(true, true, true, true);
        }
    }

    @Override
    public Result onMousePressed(int button) {
        if (syncHandler == null || (!syncHandler.canFillSlot() && !syncHandler.canDrainSlot())) {
            return Result.ACCEPT;
        }
        var player = Minecraft.getInstance().player;
        if (player == null) {
            return Result.IGNORE;
        }
        var cursorStack = player.containerMenu.getCarried();
        if (!cursorStack.isEmpty() && cursorStack.getCapability(Capabilities.CHEMICAL.item()) != null) {
            var mouseData = MouseData.create(button);
            syncHandler.syncToServer(ChemicalSlotSyncHandler.SYNC_CLICK, mouseData::writeToPacket);
            return Result.SUCCESS;
        }
        return Result.ACCEPT;
    }

    private int getSlotHoverColor() {
        var theme = getWidgetThemeEntry(getTheme(), SlotTheme.class);
        return theme.theme().getSlotHoverColor();
    }

    private void addTooltip(RichTooltip tooltip) {
        var chemical = getChemicalStack();
        long capacity = getCapacity();
        if (chemical != null && !chemical.isEmpty()) {
            tooltip.addLine(chemical.getTextComponent());
            if (showAmount) {
                tooltip.addLine(
                    Component.translatable(
                        CHEMICAL_STORED,
                        FormattingUtil.formatNumbers(chemical.getAmount()),
                        FormattingUtil.formatNumbers(capacity)
                    )
                );
            }
        } else {
            tooltip.addLine(Component.translatable(CHEMICAL_EMPTY));
            if (showAmount) {
                tooltip.addLine(
                    Component.translatable(
                        CHEMICAL_STORED,
                        0,
                        FormattingUtil.formatNumbers(capacity)
                    )
                );
            }
        }
    }
}
