package org.leodreamer.sftcore.common.item.wildcard;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.integration.ae2.gui.AEMuiStyle;
import org.leodreamer.sftcore.integration.jech.JECHSearch;

import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.chemical.material.properties.PropertyKey;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.registry.GTRegistries;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import appeng.client.gui.Icon;
import appeng.client.gui.style.PaletteColor;
import brachy.modularui.api.drawable.IDrawable;
import brachy.modularui.api.drawable.Text;
import brachy.modularui.api.widget.IWidget;
import brachy.modularui.drawable.FluidDrawable;
import brachy.modularui.drawable.GuiTextures;
import brachy.modularui.drawable.ItemDrawable;
import brachy.modularui.utils.Alignment;
import brachy.modularui.value.BoolValue;
import brachy.modularui.value.StringValue;
import brachy.modularui.widget.SingleChildWidget;
import brachy.modularui.widget.Widget;
import brachy.modularui.widget.scroll.VerticalScrollData;
import brachy.modularui.widgets.TextWidget;
import brachy.modularui.widgets.ToggleButton;
import brachy.modularui.widgets.layout.Flow;
import brachy.modularui.widgets.layout.Grid;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.BiConsumer;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
public final class WildcardMaterialFilter {

    @RegisterLanguage("Materials")
    public static final String TITLE = "item.sftcore.wildcard_pattern.ui.materials";

    @RegisterLanguage("Search materials")
    private static final String SEARCH = "item.sftcore.wildcard_pattern.ui.material_search";

    @RegisterLanguage("No matching materials")
    private static final String EMPTY = "item.sftcore.wildcard_pattern.ui.no_materials";

    private final WildcardPatternLogic logic;
    private final BiConsumer<Material, Boolean> onToggle;
    private List<WildcardMaterialPattern> materials = List.of();
    private List<Entry> entries = List.of();
    private String query = "";
    private boolean dirty = true;
    private int gridWidth;
    private int gridHeight;
    private int columns;
    @Nullable
    private SingleChildWidget<?> content;

    public WildcardMaterialFilter(WildcardPatternLogic logic, BiConsumer<Material, Boolean> onToggle) {
        this.logic = logic;
        this.onToggle = onToggle;
    }

    public void refresh() {
        var materials = logic.getMaterialPatterns(true);
        if (this.materials != materials) {
            this.materials = materials;
            dirty = true;
        }
        if (dirty && content != null && content.isValid()) {
            refreshEntries();
        }
    }

    public IWidget createWidget(Runnable onBack) {
        var window = Minecraft.getInstance().getWindow();
        int width = Math.min(440, window.getGuiScaledWidth() - 20);
        int height = Math.min(310, window.getGuiScaledHeight() - 20);
        return createWidget(onBack, width, height);
    }

    public void setQuery(String query) {
        this.query = query;
        refreshGrid();
    }

    public IWidget createWidget(Runnable onBack, int width, int height) {
        gridWidth = width - 12;
        gridHeight = height - 36;
        columns = width >= 380 ? 3 : 2;
        content = new SingleChildWidget<>().size(gridWidth, gridHeight).padding(4).background(AEMuiStyle.INSET);
        var search = AEMuiStyle.textField().size(gridWidth - 24, 18)
            .hintText(Component.translatable(SEARCH)).setMaxLength(128)
            .value(new StringValue.Dynamic(() -> query, this::setQuery))
            .autoUpdateOnChange(true);
        if (dirty) {
            refreshEntries();
        } else {
            refreshGrid();
        }
        return Flow.column().size(width, height).padding(6).childPadding(6).background(AEMuiStyle.PANEL)
            .child(
                Flow.row().width(gridWidth).height(18).childPadding(6)
                    .child(search)
                    .child(WildcardPatternUIProvider.createButton(18, AEMuiStyle.icon(Icon.BACK), onBack))
            )
            .child(content);
    }

    private void refreshEntries() {
        entries = materials.stream().map(source -> {
            var material = source.material();
            String text = (material.getLocalizedName().getString() + " " + material.getResourceLocation())
                .toLowerCase(Locale.ROOT);
            return new Entry(source, icon(material), text);
        }).sorted(Comparator.comparing(Entry::searchText)).toList();
        dirty = false;
        refreshGrid();
    }

    private void refreshGrid() {
        if (content == null) {
            return;
        }
        int width = gridWidth - 8;
        int height = gridHeight - 8;
        String text = query.strip().toLowerCase(Locale.ROOT);
        var terms = text.isEmpty() ? new String[0] : text.split("\\s+");
        var visible = entries.stream().filter(entry -> {
            for (String term : terms) {
                if (!JECHSearch.contains(entry.searchText(), term)) {
                    return false;
                }
            }
            return true;
        }).toList();
        if (visible.isEmpty()) {
            content.child(
                Text.lang(EMPTY).asWidget().size(width, height)
                    .textAlign(Alignment.Center).color(AEMuiStyle.color(PaletteColor.MUTED_TEXT_COLOR))
            );
            return;
        }
        int cellWidth = (width - 4) / columns - 4;
        content.child(
            new Grid().size(width, height).scrollable(new VerticalScrollData(false, 4))
                .minElementMargin(2).minColWidth(cellWidth).minRowHeight(24).alignment(Alignment.TopLeft)
                .gridOfSizeWidth(
                    visible.size(), columns, (x, y, index) -> index < visible.size() ?
                        createButton(visible.get(index), cellWidth) : new Widget<>().size(cellWidth, 24)
                )
        );
    }

    private ToggleButton createButton(Entry entry, int width) {
        var material = entry.source().material();
        var button = new ToggleButton().size(width, 24)
            .value(new BoolValue.Dynamic(() -> logic.isMaterialEnabled(entry.source()), enabled -> {
                if (logic.setMaterialEnabled(material, enabled)) {
                    onToggle.accept(material, enabled);
                }
            }))
            .background(true, AEMuiStyle.BUTTON)
            .background(false, AEMuiStyle.BUTTON_DISABLED)
            .hoverBackground(true, AEMuiStyle.BUTTON_HOVERED)
            .hoverBackground(false, AEMuiStyle.BUTTON_HOVERED);
        button.child(true, buttonContent(entry, width, true));
        button.child(false, buttonContent(entry, width, false));
        button.tooltipBuilder(tooltip -> {
            tooltip.addLine(entry.source().material().getLocalizedName());
            tooltip.addDrawableLine(WildcardPatternPreview.recipePreview(entry.source()));
        });
        return button;
    }

    private static IWidget buttonContent(Entry entry, int width, boolean enabled) {
        int nameWidth = width - 38;
        int textWidth = (int) (nameWidth / 0.75f);
        var font = Minecraft.getInstance().font;
        String name = entry.source().material().getLocalizedName().getString();
        if (font.width(name) > textWidth) {
            name = font.plainSubstrByWidth(name, textWidth - font.width("…")) + "…";
        }
        return Flow.row().size(width, 24).padding(3).childPadding(3)
            .crossAxisAlignment(Alignment.CrossAxis.CENTER)
            .child((enabled ? GuiTextures.CHECK_BOX_FULL : GuiTextures.CHECK_BOX_EMPTY).asWidget().size(10))
            .child(entry.icon().asWidget().size(16))
            .child(
                new TextWidget<>(Component.literal(name)).scale(0.75f)
                    .size(nameWidth, 16).maxWidth(nameWidth).textAlign(Alignment.CenterLeft)
                    .color(AEMuiStyle.color(enabled ? PaletteColor.TEXTFIELD_TEXT : PaletteColor.MUTED_TEXT_COLOR))
            );
    }

    private static IDrawable icon(Material material) {
        var dust = ChemicalHelper.get(TagPrefix.dust, material);
        if (!dust.isEmpty()) {
            return new ItemDrawable(dust);
        }
        if (material.hasProperty(PropertyKey.FLUID)) {
            var fluid = material.getFluid(1000);
            if (!fluid.isEmpty()) {
                return new FluidDrawable(fluid);
            }
        }
        for (var prefix : GTRegistries.TAG_PREFIXES) {
            var stack = ChemicalHelper.get(prefix, material);
            if (!stack.isEmpty()) {
                return new ItemDrawable(stack);
            }
        }
        return IDrawable.EMPTY;
    }

    private record Entry(WildcardMaterialPattern source, IDrawable icon, String searchText) {}
}
