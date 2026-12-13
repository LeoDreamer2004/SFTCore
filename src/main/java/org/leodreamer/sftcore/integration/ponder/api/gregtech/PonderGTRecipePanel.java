package org.leodreamer.sftcore.integration.ponder.api.gregtech;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.api.gui.chemical.ChemicalGuiHelper;
import org.leodreamer.sftcore.api.recipe.capability.ChemicalRecipeCapability;
import org.leodreamer.sftcore.integration.ponder.api.SFTSceneBuilder;
import org.leodreamer.sftcore.util.SearchUtils;

import com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.RecipeCapability;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.content.Content;
import com.gregtechceu.gtceu.api.recipe.content.ContentModifier;
import com.gregtechceu.gtceu.api.recipe.gui.ContentOverlay;
import com.gregtechceu.gtceu.api.registry.registrate.entry.GTRecipeTypeEntry;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.item.GTDataComponents;
import com.gregtechceu.gtceu.common.mui.GTGuiTextures;
import com.gregtechceu.gtceu.common.recipe.condition.ResearchCondition;
import com.gregtechceu.gtceu.utils.ResearchManager;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import brachy.modularui.api.drawable.IDrawable;
import brachy.modularui.drawable.GuiDraw;
import brachy.modularui.screen.ModularPanel;
import brachy.modularui.value.DoubleValue;
import brachy.modularui.widget.ParentWidget;
import brachy.modularui.widget.Widget;
import brachy.modularui.widgets.FluidDisplayWidget;
import brachy.modularui.widgets.ItemDisplayWidget;
import brachy.modularui.widgets.SlotGroupWidget;
import brachy.modularui.widgets.layout.Flow;
import net.createmod.ponder.api.element.InputElementBuilder;
import net.createmod.ponder.api.level.PonderLevel;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

import java.util.function.IntSupplier;

import javax.annotation.ParametersAreNonnullByDefault;

/**
 * A Modular Panel for displaying GT recipes in Ponder.
 */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public record PonderGTRecipePanel(
    GTRecipeTypeEntry type, ResourceLocation id, int insertTicks, int workTicks, int parallels
)
    implements ShowMUIInstruction.PanelFactory {

    public PonderGTRecipePanel(GTRecipeTypeEntry type, ResourceLocation id) {
        this(type, id, 24, 64);
    }

    public PonderGTRecipePanel(GTRecipeTypeEntry type, ResourceLocation id, int insertTicks, int workTicks) {
        this(type, id, insertTicks, workTicks, 1);
    }

    public PonderGTRecipePanel {
        if (insertTicks < 0 || workTicks <= 0) {
            throw new IllegalArgumentException("Invalid recipe animation duration");
        }
        String prefix = type.getId().getPath() + "/";
        if (!id.getPath().startsWith(prefix)) {
            id = id.withPrefix(prefix);
        }
    }

    public void show(SFTSceneBuilder scene, Vec3 anchor, int resultTicks) {
        scene.mui(anchor, insertTicks + workTicks + resultTicks, this);
    }

    @Nullable
    public GTRecipe recipe(PonderLevel level) {
        var holder = level.getRecipeManager().byKey(id).orElse(null);
        if (
            holder == null || !(holder.value() instanceof GTRecipe recipe) || recipe.getType() != type.value()
        ) {
            SFTCore.LOGGER.warn("Cannot display Ponder recipe {} for {}", id, type.getId());
            return null;
        }
        return parallels == 1 ? recipe : recipe.copy(ContentModifier.multiplier(parallels), false);
    }

    public void showContent(PonderLevel level, IO io, RecipeCapability<?> cap, int index, InputElementBuilder bubble) {
        var recipe = recipe(level);
        if (recipe == null) {
            return;
        }
        var contents = io == IO.IN ? recipe.getInputContents(cap) : recipe.getOutputContents(cap);
        if (index >= contents.size()) {
            return;
        }
        var content = contents.get(index);
        if (cap == ItemRecipeCapability.CAP) {
            bubble.showing(SFTSceneBuilder.countedItem(item(content)));
        } else if (cap == ChemicalRecipeCapability.CAP) {
            var chemical = ChemicalRecipeCapability.CAP.of(content.content());
            bubble.showing((graphics, x, y) -> {
                ChemicalGuiHelper.drawChemical(graphics, chemical, x, y);
                ChemicalGuiHelper.drawAmountOverlay(graphics, chemical.getAmount(), x, y);
            });
        } else if (cap == FluidRecipeCapability.CAP) {
            var fluid = fluid(content);
            var overlay = new ContentOverlay(content, false);
            bubble.showing((graphics, x, y) -> {
                GuiDraw.drawFluidTexture(graphics, fluid, x, y, 16, 16, 0);
                overlay.drawFluidAmount(graphics, x, y, 16, 16);
            });
        }
    }

    @Override
    public @Nullable ModularPanel<?> build(PonderLevel level, IntSupplier tick) {
        var recipe = recipe(level);
        if (recipe == null) {
            return null;
        }
        var layout = type.value().getUiLayout();
        var progress = new DoubleValue.Dynamic(
            () -> Math.clamp((tick.getAsInt() - insertTicks) / (double) workTicks, 0, 1), null
        );
        var row = Flow.row().coverChildren().padding(8).childPadding(6)
            .child(column(recipe, IO.IN, tick))
            .child(layout.getProgressWidgetSupplier().get(layout, progress, null))
            .child(column(recipe, IO.OUT, tick));
        return new ModularPanel<>("ponder_" + type.getId().getPath())
            .background(GTGuiTextures.BACKGROUND).child(row).coverChildren();
    }

    private Flow column(GTRecipe recipe, IO io, IntSupplier tick) {
        var column = Flow.column().coverChildren();
        addGrid(column, recipe, ItemRecipeCapability.CAP, io, tick);
        addGrid(column, recipe, FluidRecipeCapability.CAP, io, tick);
        return column;
    }

    private void addGrid(Flow column, GTRecipe recipe, RecipeCapability<?> cap, IO io, IntSupplier tick) {
        if (type.getMaxSlots(cap, io) == 0) {
            return;
        }
        var info = type.value().getUiLayout().capabilityInfo(cap);
        var contents = io == IO.IN ? recipe.getInputContents(cap) : recipe.getOutputContents(cap);
        var background = cap == ItemRecipeCapability.CAP ? GTGuiTextures.SLOT : GTGuiTextures.FLUID_SLOT;
        var slots = SlotGroupWidget.builder().matrix(info.getRecipeViewerGrid(io))
            .key('s', index -> {
                var slot = new ParentWidget<>().size(18).background(background, info.getOverlay(io, index));
                if (index >= contents.size()) {
                    return slot;
                }
                var content = contents.get(index);
                var display = display(cap, content);
                if (display == null) {
                    return slot;
                }
                display.setEnabled(visible(io, content, tick.getAsInt()));
                return slot.child(
                    display.background(IDrawable.EMPTY)
                        .overlay(new ContentOverlay(content, false))
                        .setEnabledIf(w -> visible(io, content, tick.getAsInt()))
                );
            }).build().disableSortButtons();
        column.child(slots);
    }

    private boolean visible(IO io, Content content, int tick) {
        return io == IO.IN ? content.chance() == 0 || tick < insertTicks : tick >= insertTicks + workTicks;
    }

    private static @Nullable Widget<?> display(RecipeCapability<?> cap, Content content) {
        if (cap == ItemRecipeCapability.CAP) {
            var stack = item(content);
            return stack.isEmpty() ? null : new ItemDisplayWidget().item(stack);
        }
        var fluid = fluid(content);
        // ContentOverlay already draws the recipe amount, including ranged ingredients.
        return fluid.isEmpty() ? null : new FluidDisplayWidget().value(fluid).displayAmount(false);
    }

    public static ItemStack research(GTRecipe recipe) {
        for (var condition : recipe.conditions) {
            if (condition instanceof ResearchCondition research) {
                for (var entry : research.getData()) {
                    var stick = entry.dataItem().copy();
                    stick.set(
                        GTDataComponents.RESEARCH_ITEM,
                        new ResearchManager.ResearchItem(entry.researchId(), recipe.getType())
                    );
                    return stick;
                }
            }
        }
        return GTItems.TOOL_DATA_STICK.asStack();
    }

    public static ItemStack item(Content content) {
        var ingredient = ItemRecipeCapability.CAP.of(content.content());
        return SearchUtils.getFirstItem(ingredient.ingredient()).copyWithCount(ingredient.count());
    }

    public static FluidStack fluid(Content content) {
        var fluids = FluidRecipeCapability.CAP.of(content.content()).getFluids();
        return fluids.length == 0 ? FluidStack.EMPTY : fluids[0];
    }
}
