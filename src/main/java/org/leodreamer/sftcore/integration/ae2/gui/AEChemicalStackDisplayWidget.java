package org.leodreamer.sftcore.integration.ae2.gui;

import org.leodreamer.sftcore.api.gui.chemical.ChemicalGuiHelper;

import com.gregtechceu.gtceu.common.mui.GTGuiTextures;
import com.gregtechceu.gtceu.integration.ae2.gui.AEGuiHelper;

import net.minecraft.MethodsReturnNonnullByDefault;

import appeng.api.stacks.GenericStack;
import brachy.modularui.api.ITheme;
import brachy.modularui.screen.viewport.ModularGuiContext;
import brachy.modularui.theme.WidgetThemeEntry;
import brachy.modularui.widget.Widget;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.jetbrains.annotations.Nullable;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

/** Chemical counterpart of {@link com.gregtechceu.gtceu.integration.ae2.gui.AEStackDisplayWidget}. */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class AEChemicalStackDisplayWidget extends Widget<AEChemicalStackDisplayWidget> {

    private final List<GenericStack> source;
    private final int index;

    public AEChemicalStackDisplayWidget(List<GenericStack> source, int index) {
        this.source = source;
        this.index = index;
        size(18);
    }

    private @Nullable GenericStack getStack() {
        return index < source.size() ? source.get(index) : null;
    }

    @Override
    protected WidgetThemeEntry<?> getWidgetThemeEntryInternal(ITheme theme) {
        return theme.getItemSlotThemeEntry();
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void draw(ModularGuiContext context, WidgetThemeEntry<?> widgetTheme) {
        var graphics = context.getGraphics();
        GTGuiTextures.SLOT_DARK.draw(context, 0, 0, 18, 18);

        var stack = getStack();
        if (stack == null) {
            return;
        }

        var chemical = ChemicalGuiHelper.getChemicalStack(stack);
        if (chemical.isEmpty()) {
            return;
        }

        ChemicalGuiHelper.drawChemical(graphics, chemical, 1, 1);
        ChemicalGuiHelper.drawAmountOverlay(graphics, chemical.getAmount(), 1, 1);
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void drawForeground(ModularGuiContext context) {
        if (!isHovering()) {
            return;
        }

        var stack = getStack();
        if (stack == null) {
            return;
        }

        if (ChemicalGuiHelper.getChemicalStack(stack).isEmpty()) {
            return;
        }

        AEGuiHelper.drawSelectionOverlay(context.getGraphics(), 1, 1, 16, 16);
        ChemicalGuiHelper.renderTooltip(
            context.getGraphics(),
            stack,
            context.getAbsMouseX(),
            context.getAbsMouseY()
        );
    }
}
