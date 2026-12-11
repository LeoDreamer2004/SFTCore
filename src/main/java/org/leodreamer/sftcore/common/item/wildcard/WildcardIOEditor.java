package org.leodreamer.sftcore.common.item.wildcard;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.common.item.wildcard.io.SimpleIOComponent;
import org.leodreamer.sftcore.common.item.wildcard.io.TagIOComponent;
import org.leodreamer.sftcore.common.item.wildcard.io.WildcardIOComponent;
import org.leodreamer.sftcore.integration.ae2.gui.AEMuiStyle;
import org.leodreamer.sftcore.integration.ae2.item.GenericGTTag;

import net.minecraft.MethodsReturnNonnullByDefault;

import appeng.client.gui.style.PaletteColor;
import brachy.modularui.api.drawable.Text;
import brachy.modularui.api.widget.IWidget;
import brachy.modularui.utils.Alignment;
import brachy.modularui.widget.ParentWidget;
import brachy.modularui.widget.scroll.VerticalScrollData;
import brachy.modularui.widgets.ButtonWidget;
import brachy.modularui.widgets.ListWidget;
import brachy.modularui.widgets.layout.Flow;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
public final class WildcardIOEditor {

    @RegisterLanguage("Add a fixed item or fluid ingredient shared by all generated recipes.")
    public static final String ADD_SINGLE_TOOLTIP = "item.sftcore.wildcard_pattern.ui.io.add_single";

    @RegisterLanguage("Add a wildcard tag to generate one recipe per matching material.")
    public static final String ADD_TAG_TOOLTIP = "item.sftcore.wildcard_pattern.ui.io.add_tag";

    @RegisterLanguage("Input Configuration")
    public static final String INPUT_TITLE = "item.sftcore.wildcard_pattern.ui.input.title";

    @RegisterLanguage("Output Configuration")
    public static final String OUTPUT_TITLE = "item.sftcore.wildcard_pattern.ui.output.title";

    private final ListWidget<ParentWidget<?>, ?> list = new ListWidget<>();
    private final List<WildcardIOComponent> components = new ArrayList<>();
    private final int width;

    public WildcardIOEditor(int width) {
        this.width = width - 8;
        list.width(this.width).height(96)
            .scrollDirection(new VerticalScrollData()).crossAxisAlignment(Alignment.CrossAxis.START);
    }

    public void setComponents(List<WildcardIOComponent> components) {
        for (int i = list.getTypeChildren().size() - 1; i >= 0; i--) {
            list.remove(i);
        }
        this.components.clear();
        components.forEach(component -> addComponent(component.copy()));
    }

    public List<WildcardIOComponent> getComponents() {
        return components.stream().map(WildcardIOComponent::copy).toList();
    }

    public boolean hasWildcardTag() {
        return components.stream().anyMatch(component -> component instanceof TagIOComponent && !component.isEmpty());
    }

    public void removeEmpty() {
        for (int i = components.size() - 1; i >= 0; i--) {
            if (components.get(i).isEmpty()) {
                components.remove(i);
                list.remove(i);
            }
        }
    }

    private void addComponent(WildcardIOComponent component) {
        components.add(component);
        list.child(component.createEditor(this::removeComponent));
    }

    private void removeComponent(WildcardIOComponent component) {
        for (int i = 0; i < components.size(); i++) {
            if (components.get(i) == component) {
                components.remove(i);
                list.remove(i);
                return;
            }
        }
    }

    public IWidget createWidget(String title) {
        var buttons = Flow.row().width(width).height(18).childPadding(4)
            .child(createAddButton(() -> new SimpleIOComponent(null), SimpleIOComponent.LABEL, ADD_SINGLE_TOOLTIP))
            .child(
                createAddButton(() -> new TagIOComponent(GenericGTTag.EMPTY, 1), TagIOComponent.LABEL, ADD_TAG_TOOLTIP)
            );
        return Flow.column().width(width + 8).coverChildrenHeight().childPadding(4).padding(4)
            .background(AEMuiStyle.INSET)
            .child(
                Text.lang(title).asWidget().size(width, 14).textAlign(Alignment.Center)
                    .color(AEMuiStyle.color(PaletteColor.DEFAULT_TEXT_COLOR))
            )
            .child(list)
            .child(buttons);
    }

    private ButtonWidget<?> createAddButton(Supplier<WildcardIOComponent> factory, String label, String tooltip) {
        return WildcardPatternUIProvider.createButton(
            (width - 4) / 2, Text.lang(label).scale(0.75f), () -> addComponent(factory.get())
        ).tooltipDynamic(tooltips -> tooltips.addLine(Text.lang(tooltip)));
    }
}
