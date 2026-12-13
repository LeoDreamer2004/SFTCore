package org.leodreamer.sftcore.integration.ponder.scene.gregtech.mv;

import org.leodreamer.sftcore.common.data.SFTItems;
import org.leodreamer.sftcore.common.item.VirtualItemProviderBehavior;
import org.leodreamer.sftcore.common.item.wildcard.WildcardMaterialFilter;
import org.leodreamer.sftcore.common.item.wildcard.WildcardMaterialPattern;
import org.leodreamer.sftcore.common.item.wildcard.WildcardPatternData;
import org.leodreamer.sftcore.common.item.wildcard.WildcardPatternEditor;
import org.leodreamer.sftcore.common.item.wildcard.WildcardPatternLogic;
import org.leodreamer.sftcore.common.item.wildcard.WildcardPatternPreview;
import org.leodreamer.sftcore.common.item.wildcard.io.SimpleIOComponent;
import org.leodreamer.sftcore.common.item.wildcard.io.TagIOComponent;
import org.leodreamer.sftcore.integration.ae2.gui.AEMuiStyle;
import org.leodreamer.sftcore.integration.ae2.item.GenericGTTag;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderGTRecipePanel;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.ShowMUIInstruction;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.common.item.behavior.IntCircuitBehaviour;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import appeng.api.stacks.GenericStack;
import brachy.modularui.api.drawable.IDrawable;
import brachy.modularui.api.drawable.Text;
import brachy.modularui.api.widget.IWidget;
import brachy.modularui.screen.ModularPanel;
import brachy.modularui.screen.viewport.ModularGuiContext;
import brachy.modularui.widgets.layout.Flow;
import net.createmod.ponder.api.level.PonderLevel;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

import javax.annotation.ParametersAreNonnullByDefault;

import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.WIREMILL_RECIPES;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
final class WildcardPatternPanels {

    static final int STEP = 100;
    static final PonderGTRecipePanel WIRE_RECIPE = new PonderGTRecipePanel(
        WIREMILL_RECIPES, GTCEu.id("mill_copper_wire"), 15, 40
    );

    private WildcardPatternPanels() {}

    static ItemStack circuit() {
        return VirtualItemProviderBehavior.setVirtualItem(
            SFTItems.VIRTUAL_ITEM_PROVIDER.asStack(), IntCircuitBehaviour.stack(1)
        );
    }

    static ItemStack cell() {
        var cell = SFTItems.VIRTUAL_ITEM_PROVIDER_CELL.asStack();
        SFTItems.VIRTUAL_ITEM_PROVIDER_CELL.get().getConfigInventory(cell)
            .setStack(0, GenericStack.fromItemStack(circuit()));
        return cell;
    }

    static WildcardPatternData wire(PonderLevel level) {
        var holder = level.getRecipeManager().byKey(WIRE_RECIPE.id()).orElse(null);
        if (holder != null && holder.value() instanceof GTRecipe recipe) {
            var imported = WildcardPatternData.fromRecipe(recipe);
            if (imported != null) {
                return imported;
            }
        }
        // The same template can be entered by hand if a data pack replaces the example recipe.
        return new WildcardPatternData(
            List.of(
                new TagIOComponent(GenericGTTag.item(ingot.value()), 1),
                new SimpleIOComponent(
                    GenericStack.fromItemStack(VirtualItemProviderBehavior.markVirtualItem(circuit()))
                )
            ),
            List.of(new TagIOComponent(GenericGTTag.item(wireGtSingle.value()), 2)), Set.of()
        );
    }

    static WildcardPatternData cable() {
        return new WildcardPatternData(
            List.of(
                new TagIOComponent(GenericGTTag.item(wireGtSingle.value()), 1),
                new SimpleIOComponent(GenericStack.fromFluidStack(Rubber.value().getFluid(144)))
            ),
            List.of(new TagIOComponent(GenericGTTag.item(cableGtSingle.value()), 1)), Set.of()
        );
    }

    static ItemStack pattern(WildcardPatternData data) {
        var stack = SFTItems.WILDCARD_PATTERN.asStack();
        WildcardPatternLogic.on(stack).setData(data);
        return stack;
    }

    static ShowMUIInstruction.PanelFactory draft() {
        return (level, tick) -> {
            var logic = WildcardPatternLogic.on(SFTItems.WILDCARD_PATTERN.asStack());
            var editor = editor(logic);
            editor.setDraft(wire(level));
            return new GuidedPanel(editor.createWidget(logic::setData), () -> switch (tick.getAsInt() / STEP) {
                case 0 -> Focus.TAGS;
                case 1 -> Focus.CIRCUIT;
                case 2 -> Focus.ADD_TAG;
                case 3 -> Focus.AMOUNT;
                case 4 -> Focus.ADD_FIXED;
                default -> Focus.SAVE;
            });
        };
    }

    static ModularPanel<?> empty() {
        var logic = WildcardPatternLogic.on(SFTItems.WILDCARD_PATTERN.asStack());
        return new GuidedPanel(editor(logic).createWidget(logic::setData), () -> Focus.SAVE);
    }

    static ModularPanel<?> saved(WildcardPatternData data, boolean gear) {
        var logic = WildcardPatternLogic.on(pattern(data));
        return new GuidedPanel(editor(logic).createWidget(logic::setData), () -> gear ? Focus.GEAR : Focus.PREVIEW);
    }

    private static WildcardPatternEditor editor(WildcardPatternLogic logic) {
        var editor = new WildcardPatternEditor(logic, () -> {});
        editor.refresh();
        return editor;
    }

    static ModularPanel<?> filter(boolean search, boolean excluded) {
        var logic = WildcardPatternLogic.on(pattern(cable()));
        var material = Aluminium.value();
        logic.setMaterialEnabled(material, !excluded);
        var filter = new WildcardMaterialFilter(logic, (m, enabled) -> {});
        filter.refresh();
        if (search) {
            filter.setQuery(material.getResourceLocation().toString());
        }
        return new GuidedPanel(filter.createWidget(() -> {}, 284, 136), () -> {
            if (!search) {
                return Focus.SEARCH;
            }
            return excluded ? Focus.BACK : Focus.ALUMINIUM;
        });
    }

    static ModularPanel<?> dedicatedMill(WildcardPatternData data, IntSupplier tick) {
        var logic = WildcardPatternLogic.on(pattern(data));
        var editor = editor(logic);
        var ingots = data.inputs().stream().filter(TagIOComponent.class::isInstance).toList();
        var dedicated = new WildcardPatternData(ingots, data.outputs(), data.blacklist());
        var panel = new GuidedPanel(editor.createWidget(logic::setData), () -> {
            if (tick.getAsInt() < 35) {
                return Focus.DELETE_CIRCUIT;
            }
            return tick.getAsInt() < 65 ? Focus.SAVE : Focus.PREVIEW;
        });
        return panel.onUpdateListener(new Consumer<>() {

            private boolean removed;
            private boolean saved;

            @Override
            public void accept(GuidedPanel widget) {
                if (!removed && tick.getAsInt() >= 35) {
                    editor.setDraft(dedicated);
                    removed = true;
                }
                if (!saved && tick.getAsInt() >= 65) {
                    logic.setData(dedicated);
                    editor.refresh();
                    saved = true;
                }
            }
        });
    }

    static @Nullable ModularPanel<?> preview(WildcardPatternData data, Material material, int batches) {
        var pattern = WildcardMaterialPattern.create(material, data);
        if (pattern == null) {
            return null;
        }
        var total = new WildcardMaterialPattern(
            material, multiply(pattern.inputs(), batches), multiply(pattern.outputs(), batches)
        );
        var title = material.getLocalizedName().copy();
        if (batches > 1) {
            title.append(Component.literal(" × " + batches));
        }
        return new ModularPanel<>("wildcard_result").background(AEMuiStyle.PANEL).padding(5)
            .child(
                Flow.column().coverChildren().childPadding(4)
                    .child(Text.of(title).color(AEMuiStyle::textColor).shadow(false).asWidget())
                    .child(WildcardPatternPreview.recipePreview(total).asWidget().size(180, 18))
            )
            .coverChildren();
    }

    private static List<GenericStack> multiply(List<GenericStack> stacks, int batches) {
        return stacks.stream().map(stack -> new GenericStack(stack.what(), stack.amount() * batches)).toList();
    }

    // Coordinates are local to the unscaled editor. The focus ring and the widgets scale together.
    private enum Focus {

        TAGS(10, 80, 316, 23),
        CIRCUIT(10, 104, 150, 23),
        DELETE_CIRCUIT(140, 108, 14, 14),
        ADD_TAG(87, 180, 73, 18),
        AMOUNT(252, 83, 50, 16),
        ADD_FIXED(10, 180, 73, 18),
        SAVE(128, 206, 80, 18),
        PREVIEW(6, 6, 324, 48),
        GEAR(308, 10, 16, 16),
        SEARCH(6, 6, 248, 18),
        ALUMINIUM(11, 35, 129, 26),
        BACK(260, 6, 18, 18);

        private final int x, y, width, height;

        Focus(int x, int y, int width, int height) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
        }
    }

    private static final class GuidedPanel extends ModularPanel<GuidedPanel> {

        private final Supplier<Focus> focus;

        private GuidedPanel(IWidget content, Supplier<Focus> focus) {
            super("wildcard_guide");
            this.focus = focus;
            background(IDrawable.EMPTY).child(content).coverChildren();
        }

        @Override
        public void drawForeground(ModularGuiContext context) {
            super.drawForeground(context);
            var rect = focus.get();
            var graphics = context.getGraphics();
            graphics.renderOutline(rect.x - 2, rect.y - 2, rect.width + 4, rect.height + 4, 0xFF332407);
            graphics.renderOutline(rect.x - 1, rect.y - 1, rect.width + 2, rect.height + 2, 0xFFFFDE5D);
        }
    }
}
