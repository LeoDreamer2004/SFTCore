package org.leodreamer.sftcore.api.gui.chemical;

import org.leodreamer.sftcore.SFTCore;

import com.gregtechceu.gtceu.api.capability.recipe.*;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.gui.GTRecipeTypeUILayout;
import com.gregtechceu.gtceu.api.recipe.gui.GTRecipeViewerWidget;
import com.gregtechceu.gtceu.api.recipe.gui.RecipeViewerCapabilityLayoutBuilder;

import net.minecraft.world.item.ItemStack;

import brachy.modularui.drawable.UITexture;
import brachy.modularui.drawable.progress.ProgressDrawable.Direction;
import brachy.modularui.integration.recipeviewer.RecipeViewerSlotWidget;
import brachy.modularui.value.DoubleValue;
import brachy.modularui.widget.ParentWidget;
import brachy.modularui.widgets.ProgressWidget;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.Locale;

/** A GT recipe row: the two slot banks share a process diagram, not a separate JEI category. */
public enum ProcessRecipeUI implements GTRecipeTypeUILayout.CustomRecipeUIBuilder {

    POLYMERIZATION(1, 1),
    SUBSTITUTION(2, 2),
    COUPLING(2, 1),
    CLEAVAGE(1, 2),
    CYCLIZATION(1, 2),
    CHEMICAL_PLANT(2, 1),
    ROLL_TO_ROLL(1, 1);

    private static final int SLOT = 18;
    private static final int WIDTH = 108;
    private static final int HEIGHT = 54;
    private static final int PORT = 12;
    private static final UITexture MANIFOLDS = texture("manifolds");
    private static final UITexture MATERIAL_FEED = texture("material_feed");

    private final int inlets;
    private final int outlets;
    private final UITexture diagram;

    ProcessRecipeUI(int inlets, int outlets) {
        this.inlets = inlets;
        this.outlets = outlets;
        this.diagram = texture(id());
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    private static UITexture texture(String name) {
        return UITexture.fullImage(SFTCore.id("textures/gui/progress_bar/progress_bar_" + name + ".png"));
    }

    @Override
    public ParentWidget<?> buildMainRow(GTRecipeViewerWidget viewer, GTRecipeTypeUILayout layout, GTRecipe recipe) {
        RecipeViewerCapabilityLayoutBuilder.EU.createCapabilityUILayout(layout, viewer, IO.IN);
        var inputs = new Bank(recipe, IO.IN);
        var outputs = new Bank(recipe, IO.OUT);
        boolean printer = this == ROLL_TO_ROLL;
        boolean itemTray = !printer && (inputs.rows() > 4 || this == CHEMICAL_PLANT && inputs.items > 0);
        var left = itemTray ? new Bank(IO.IN, 0, inputs.fluids) : inputs;
        int rows = printer ? 3 : Math.max(left.rows(), outputs.rows());
        int height = itemTray ? 4 * SLOT : Math.max(HEIGHT, SLOT * rows);
        int width = WIDTH + 2 * SLOT;
        int span = printer ? WIDTH + SLOT : WIDTH;
        // The plant's lower edge is reserved for solids. Other diagrams need a separate overflow row.
        int trayY = this == CHEMICAL_PLANT ? height - SLOT : height;
        var row = new ParentWidget<>().size(width, itemTray ? trayY + SLOT : height).horizontalCenter();
        var canvas = new ParentWidget<>().size(span, HEIGHT).pos(printer ? 0 : SLOT, (height - HEIGHT) / 2);
        row.child(canvas);
        var flow = new Flow(canvas, diagram, DoubleValue.simulateProgress(2400), span);
        if (printer) {
            inputs.addPrinterFeeds(row, (span - PORT) / 2);
        } else {
            left.addColumn(row, 0, height);
            flow.port(IO.IN, inlets, left.rows());
            if (itemTray) {
                inputs.addItemRow(row, flow, width / 2, trayY);
            }
        }
        outputs.addColumn(row, width - SLOT, height);
        flow.port(IO.OUT, outlets, outputs.rows());
        animate(flow);
        return row;
    }

    // Coordinates are native texture pixels. The last 10% of each cycle lights the outlet.
    private void animate(Flow flow) {
        switch (this) {
            case POLYMERIZATION -> {
                flow.stage(PORT, 35, Direction.RIGHT, 10, 28);
                flow.stage(35, 73, Direction.UP, 28, 72);
                flow.stage(73, WIDTH - PORT, Direction.RIGHT, 72, 90);
            }
            case CYCLIZATION -> {
                flow.stage(PORT, 26, Direction.RIGHT, 10, 20);
                flow.stage(26, 0, 69, 27, Direction.RIGHT, 20, 47);
                flow.stage(26, 27, 69, HEIGHT, Direction.LEFT, 47, 74);
                flow.stage(69, WIDTH - PORT, Direction.RIGHT, 74, 90);
            }
            case CHEMICAL_PLANT -> {
                flow.stage(PORT, 22, Direction.RIGHT, 10, 20);
                flow.stage(22, 48, Direction.UP, 20, 44);
                flow.stage(48, 61, Direction.RIGHT, 44, 55);
                flow.stage(61, 82, Direction.DOWN, 55, 80);
                flow.stage(82, WIDTH - PORT, Direction.RIGHT, 80, 90);
            }
            case ROLL_TO_ROLL -> flow.stage(0, SLOT, flow.width - PORT, 2 * SLOT, Direction.RIGHT, 0, 90);
            default -> flow.stage(PORT, WIDTH - PORT, Direction.RIGHT, 10, 90);
        }
    }

    private record Bank(IO io, int items, int fluids) {

        Bank(GTRecipe recipe, IO io) {
            this(io, count(recipe, io, ItemRecipeCapability.CAP), count(recipe, io, FluidRecipeCapability.CAP));
        }

        private static int count(GTRecipe recipe, IO io, RecipeCapability<?> cap) {
            return io == IO.IN ? recipe.getInputContents(cap).size() + recipe.getTickInputContents(cap).size() :
                recipe.getOutputContents(cap).size() + recipe.getTickOutputContents(cap).size();
        }

        int rows() {
            return items + fluids;
        }

        void addColumn(ParentWidget<?> row, int x, int height) {
            int pitch = rows() == 2 ? 2 * SLOT : SLOT;
            int top = (height - SLOT - (rows() - 1) * pitch) / 2;
            for (int i = 0; i < items; i++) {
                item(row, i, x, top + i * pitch);
            }
            for (int i = 0; i < fluids; i++) {
                fluid(row, i, x, top + (items + i) * pitch);
            }
        }

        void addItemRow(ParentWidget<?> row, Flow flow, int center, int y) {
            for (int i = 0; i < items; i++) {
                int x = center - items * SLOT / 2 + i * SLOT;
                item(row, i, x, y);
                row.child(flow.widget(x, y - 8, x + SLOT, y, 0, 16).texture(MATERIAL_FEED, Direction.UP));
            }
        }

        // Leave the middle row for the web, with inks above and substrates below.
        void addPrinterFeeds(ParentWidget<?> row, int center) {
            for (int i = 0; i < fluids; i++) {
                fluid(row, i, center - fluids * SLOT / 2 + i * SLOT, 0);
            }
            for (int i = 0; i < items; i++) {
                item(row, i, center - items * SLOT / 2 + i * SLOT, 2 * SLOT);
            }
        }

        @SuppressWarnings("UnstableApiUsage")
        private void item(ParentWidget<?> row, int index, int x, int y) {
            row.child(
                RecipeViewerSlotWidget.create(ItemStack.class).value(ItemStack.EMPTY)
                    .name(GTRecipeViewerWidget.capabilityWidgetName(ItemRecipeCapability.CAP, io, index))
                    .pos(x, y)
            );
        }

        @SuppressWarnings("UnstableApiUsage")
        private void fluid(ParentWidget<?> row, int index, int x, int y) {
            row.child(
                RecipeViewerSlotWidget.create(FluidStack.class).value(FluidStack.EMPTY)
                    .name(GTRecipeViewerWidget.capabilityWidgetName(FluidRecipeCapability.CAP, io, index))
                    .pos(x, y)
            );
        }
    }

    private record Flow(ParentWidget<?> canvas, UITexture diagram, DoubleValue progress, int width) {

        // Use a short manifold when the recipe has more or fewer ingredients than the drawing has ports.
        void port(IO io, int ports, int rows) {
            boolean input = io == IO.IN;
            int left = input ? 0 : width - PORT;
            int right = left + PORT;
            int start = input ? 0 : 90;
            if (rows == ports) {
                stage(left, right, Direction.RIGHT, start, start + 10);
            } else if (rows > 0) {
                int column = (input ? 0 : 2) + ports - 1;
                var texture = MANIFOLDS.getSubArea(column / 4f, (rows - 1) / 4f, (column + 1) / 4f, rows / 4f);
                canvas.child(widget(left, 0, right, HEIGHT, start, start + 10).texture(texture, Direction.RIGHT));
            }
        }

        void stage(int left, int right, Direction direction, int start, int end) {
            stage(left, 0, right, HEIGHT, direction, start, end);
        }

        void stage(int left, int top, int right, int bottom, Direction direction, int start, int end) {
            float u = (float) left / width;
            float v = (float) top / (2 * HEIGHT);
            float uEnd = (float) right / width;
            float vEnd = (float) bottom / (2 * HEIGHT);
            canvas.child(
                widget(left, top, right, bottom, start, end).texture(
                    diagram.getSubArea(u, v, uEnd, vEnd),
                    diagram.getSubArea(u, v + 0.5f, uEnd, vEnd + 0.5f), direction
                )
            );
        }

        private ProgressWidget widget(int left, int top, int right, int bottom, int start, int end) {
            var widget = new ProgressWidget().pos(left, top).size(right - left, bottom - top);
            // Progress values 100–110 hold the last frame before the next pass.
            return widget.clientValue(
                () -> Math.clamp((progress.getDoubleValue() * 110 - start) / (end - start), 0, 1)
            );
        }
    }
}
