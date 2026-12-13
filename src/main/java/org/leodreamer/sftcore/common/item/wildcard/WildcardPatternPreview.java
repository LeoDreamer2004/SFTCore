package org.leodreamer.sftcore.common.item.wildcard;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.integration.ae2.gui.AEMuiStyle;

import com.gregtechceu.gtceu.integration.ae2.gui.AEGuiHelper;
import com.gregtechceu.gtceu.integration.ae2.gui.AEStackDisplayWidget;

import net.minecraft.MethodsReturnNonnullByDefault;

import appeng.api.stacks.AEFluidKey;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.GenericStack;
import appeng.client.gui.Icon;
import appeng.client.gui.style.PaletteColor;
import brachy.modularui.api.drawable.IDrawable;
import brachy.modularui.api.drawable.Text;
import brachy.modularui.api.widget.IWidget;
import brachy.modularui.screen.viewport.GuiContext;
import brachy.modularui.screen.viewport.ModularGuiContext;
import brachy.modularui.theme.WidgetTheme;
import brachy.modularui.theme.WidgetThemeEntry;
import brachy.modularui.utils.Alignment;
import brachy.modularui.widget.SingleChildWidget;
import brachy.modularui.widget.scroll.VerticalScrollData;
import brachy.modularui.widgets.layout.Flow;
import brachy.modularui.widgets.layout.Grid;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
public class WildcardPatternPreview {

    private static final int PATTERN_CYCLE = 20;
    private static final int VISIBLE_SLOTS = 4;
    private static final IDrawable ARROW = AEMuiStyle.icon(Icon.ARROW_RIGHT);

    private List<WildcardMaterialPattern> patterns = List.of();
    private final List<GenericStack> inputStacks = new ArrayList<>(VISIBLE_SLOTS);
    private final List<GenericStack> outputStacks = new ArrayList<>(VISIBLE_SLOTS);

    private final SingleChildWidget<?> content;
    private final WildcardPatternLogic logic;
    private final int width;
    private final Runnable onFilter;
    private int tick;
    private int patternIndex;

    @RegisterLanguage("Wildcard Pattern Preview")
    public static final String TITLE = "item.sftcore.wildcard_pattern.ui.index.title";

    @RegisterLanguage("%d Patterns Available")
    public static final String PATTERNS_AVAILABLE = "item.sftcore.wildcard_pattern.patterns_available";

    public WildcardPatternPreview(int width, WildcardPatternLogic logic, Runnable onFilter) {
        this.width = width;
        this.logic = logic;
        this.onFilter = onFilter;
        content = new SingleChildWidget<>().size(width, 48);
        refreshContent();
    }

    public void refresh() {
        patterns = logic.getMaterialPatterns(true).stream()
            .filter(logic::isMaterialEnabled)
            .toList();
        tick = 0;
        patternIndex = 0;
        displayPattern(patterns.isEmpty() ? null : patterns.getFirst());
        refreshContent();
    }

    public IWidget createWidget() {
        return content.onUpdateListener(widget -> update());
    }

    private void update() {
        if (patterns.isEmpty() || ++tick % PATTERN_CYCLE != 0) {
            return;
        }

        int inputs = inputStacks.size();
        int outputs = outputStacks.size();
        patternIndex = (patternIndex + 1) % patterns.size();
        displayPattern(patterns.get(patternIndex));
        // Stack widgets read the lists dynamically; keep the scroll position while cycling equal-sized recipes.
        if (inputs != inputStacks.size() || outputs != outputStacks.size()) {
            refreshContent();
        }
    }

    private void refreshContent() {
        content.child(
            Flow.column()
                .width(width)
                .height(48)
                .background(AEMuiStyle.INSET)
                .padding(6, 6, 4, 6)
                .childPadding(4)
                .crossAxisAlignment(Alignment.CrossAxis.CENTER)
                .child(
                    Flow.row().widthRel(1).height(16).childPadding(4)
                        .child(
                            Text.lang(TITLE).scale(0.8f).asWidget().size((width - 36) / 2, 16)
                                .textAlign(Alignment.CenterLeft)
                                .color(AEMuiStyle.color(PaletteColor.DEFAULT_TEXT_COLOR))
                        )
                        .child(
                            Text.lang(PATTERNS_AVAILABLE, patterns.size()).scale(0.8f)
                                .asWidget().size((width - 36) / 2, 16)
                                .textAlign(Alignment.CenterRight)
                                .color(AEMuiStyle.color(PaletteColor.DEFAULT_TEXT_COLOR))
                        )
                        .child(
                            WildcardPatternUIProvider.createButton(16, AEMuiStyle.icon(Icon.COG), onFilter)
                                .height(16)
                                .tooltipBuilder(tooltip -> tooltip.addLine(Text.lang(WildcardMaterialFilter.TITLE)))
                        )
                )
                .child(createPatternPreview())
        );
    }

    private IWidget createPatternPreview() {
        return Flow.row()
            .coverChildren()
            .childPadding(8)
            .crossAxisAlignment(Alignment.CrossAxis.CENTER)
            .child(createStackGrid(inputStacks))
            .child(ARROW.asWidget().size(20, 16))
            .child(createStackGrid(outputStacks));
    }

    private static IWidget createStackGrid(List<GenericStack> stacks) {
        return new Grid()
            .size(VISIBLE_SLOTS * 18 + 4, 18)
            .scrollable(new VerticalScrollData(false, 4))
            .minElementMargin(0)
            .minColWidth(18)
            .minRowHeight(18)
            .gridOfSizeWidth(
                Math.max(VISIBLE_SLOTS, stacks.size()), VISIBLE_SLOTS,
                (x, y, index) -> new AEStackDisplayWidget(stacks, index) {

                    @Override
                    public void draw(ModularGuiContext context, WidgetThemeEntry<?> widgetTheme) {
                        drawStack(context, stacks, index, 0, 0, widgetTheme.theme());
                    }
                }.background(IDrawable.EMPTY).disableHoverBackground()
            );
    }

    private void displayPattern(@Nullable WildcardMaterialPattern pattern) {
        inputStacks.clear();
        outputStacks.clear();

        if (pattern == null) {
            return;
        }

        inputStacks.addAll(pattern.inputs());
        outputStacks.addAll(pattern.outputs());
    }

    public static IDrawable recipePreview(WildcardMaterialPattern pattern) {
        var inputs = pattern.inputs();
        var outputs = pattern.outputs();
        int sideWidth = VISIBLE_SLOTS * 18;
        int height = Math.max(1, (Math.max(inputs.size(), outputs.size()) + VISIBLE_SLOTS - 1) / VISIBLE_SLOTS) * 18;
        IDrawable drawable = (context, x, y, width, drawHeight, theme) -> {
            drawStacks(context, inputs, x, y, theme);
            ARROW.draw(context, x + sideWidth + 10, y + (height - 16) / 2, 16, 16, theme);
            drawStacks(context, outputs, x + sideWidth + 36, y, theme);
        };
        return drawable.asIcon().size(sideWidth * 2 + 36, height);
    }

    private static void drawStacks(GuiContext context, List<GenericStack> stacks, int x, int y, WidgetTheme theme) {
        int size = Math.max(VISIBLE_SLOTS, ((stacks.size() + VISIBLE_SLOTS - 1) / VISIBLE_SLOTS) * VISIBLE_SLOTS);
        for (int i = 0; i < size; i++) {
            drawStack(context, stacks, i, x + i % VISIBLE_SLOTS * 18, y + i / VISIBLE_SLOTS * 18, theme);
        }
    }

    private static void drawStack(
        GuiContext context, List<GenericStack> stacks, int index, int x, int y, WidgetTheme theme
    ) {
        AEMuiStyle.SLOT.draw(context, x, y, 18, 18, theme);
        if (index >= stacks.size()) {
            return;
        }
        var stack = stacks.get(index);
        if (stack.what() instanceof AEItemKey item) {
            context.getGraphics().renderItem(item.toStack(1), x + 1, y + 1);
        } else if (stack.what() instanceof AEFluidKey) {
            AEGuiHelper.drawFluid(context.getGraphics(), stack, x + 1, y + 1);
        } else {
            context.getGraphics().renderItem(GenericStack.wrapInItemStack(stack), x + 1, y + 1);
        }
        AEGuiHelper.drawAmountOverlay(context.getGraphics(), stack.amount(), x + 1, y + 1);
    }
}
