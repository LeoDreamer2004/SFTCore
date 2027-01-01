package org.leodreamer.sftcore.integration.jei.multiblock;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;

import mezz.jei.api.gui.builder.ITooltipBuilder;
import org.jetbrains.annotations.Nullable;

/** Three independent grids share the right rail. Paging one never changes the structure. */
final class PreviewSlots {

    private static final int SLOT = 18;
    private static final int TOP = 26;
    private static final int GAP = 7;
    private static final int PAGE_HEIGHT = 12;

    private final PreviewState state;
    final int left;
    private final int width;
    private final int maxColumns;
    private final int bottom;
    private final Grid materials = new Grid();
    private final Grid groups = new Grid();
    private final Grid choices = new Grid();
    @Nullable
    private StructureIndex.Group lastGroup;

    PreviewSlots(PreviewState state, int bottom) {
        // Trade one column of scene width for more candidates in short windows. Keep the camera and
        // sidebar fixed when the selected cell, candidate family or page changes.
        maxColumns = bottom - TOP < 7 * SLOT ? 6 : 5;
        width = maxColumns * SLOT;
        left = StructurePreview.WIDTH - width - 10;
        this.bottom = bottom;
        this.state = state;
        refresh();
    }

    void refresh() {
        if (!state.ready()) {
            return;
        }
        int tabCount = state.selected == null ? 0 : state.selected.groups().size();
        groups.layout(0, tabCount > 1 ? tabCount : 0, 2 * SLOT);
        if (groups.total > 0 && groups.pages() == 1) {
            groups.columns = Math.ceilDiv(groups.visible(), groups.rows());
        }
        var current = state.currentGroup();
        // Reserve space for one full candidate row and its pager, even for a long list in a short window.
        int tabHeight = groups.total == 0 ? 0 : groups.bottom() + 1;
        int reserved = current == null ? 0 : GAP + tabHeight + SLOT + PAGE_HEIGHT;
        materials.layout(TOP, state.view.materials().size(), Math.min(3 * SLOT, bottom - TOP - reserved));
        groups.top = materials.bottom() + GAP;
        if (lastGroup != current) {
            groups.page = state.group / groups.capacity;
            if (lastGroup == null || current == null || !lastGroup.family().equals(current.family())) {
                choices.page = 0;
            }
            lastGroup = current;
        }
        int start = groups.top + tabHeight;
        choices.layout(start, current == null ? 0 : current.choices().size(), bottom - start);
    }

    void reset() {
        materials.page = 0;
        choices.page = 0;
        groups.page = 0;
        lastGroup = null;
        refresh();
    }

    @Nullable
    private Grid at(int x, int y) {
        if (x < left - 2 || x >= left + width + 2) {
            return null;
        }
        if (materials.total > 0 && y >= TOP - 2 && y < materials.bottom() + 2) {
            return materials;
        }
        if (choices.total > 0 && y >= groups.top - 2 && y < choices.bottom() + 2) {
            return y < choices.top && groups.total != 0 ? groups : choices;
        }
        return null;
    }

    boolean contains(int x, int y) {
        return at(x, y) != null;
    }

    record Slot(PreviewPart part, @Nullable Component limit, @Nullable String family) {}

    @Nullable
    Slot slotAt(int x, int y) {
        var grid = at(x, y);
        int index = grid == null ? -1 : grid.index(x, y);
        if (index < 0) {
            return null;
        }
        if (grid == materials) {
            var material = state.view.materials().get(index);
            return new Slot(material.part(), material.limit(), null);
        }
        if (state.selected == null) {
            return null;
        }
        var options = state.selected.groups();
        if (grid == groups) {
            var group = options.get(index);
            return new Slot(group.choices().getFirst(), group.limit(), group.family());
        }
        var group = options.get(state.group);
        return new Slot(group.choices().get(index), group.limit(), null);
    }

    @Nullable
    Block highlight(int x, int y) {
        int index = materials.index(x, y);
        return index < 0 ? state.pinned : state.view.materials().get(index).part().block();
    }

    void draw(GuiGraphics g, int mouseX, int mouseY) {
        if (materials.total > 0) {
            PreviewSkin.panel(g, left - 2, TOP - 2, width + 4, materials.bottom() - TOP + 4);
            drawGrid(g, materials, mouseX, mouseY);
        }
        if (choices.total > 0) {
            PreviewSkin.panel(g, left - 2, groups.top - 2, width + 4, choices.bottom() - groups.top + 4);
            drawGrid(g, groups, mouseX, mouseY);
            drawGrid(g, choices, mouseX, mouseY);
        }
    }

    private void drawGrid(GuiGraphics g, Grid grid, int mouseX, int mouseY) {
        int hovered = grid.index(mouseX, mouseY);
        for (int i = 0; i < grid.rows() * grid.columns; i++) {
            int index = grid.page * grid.capacity + i;
            int col = i % grid.columns;
            int x = grid.columnX(col);
            int y = grid.top + i / grid.columns * SLOT;
            if (grid == groups) {
                if (state.selected != null && index < grid.total) {
                    int tabWidth = grid.columnX(col + 1) - x;
                    PreviewSkin.tab(g, x, y, tabWidth, SLOT, index == state.group, index == hovered);
                    state.selected.groups().get(index).choices().getFirst().draw(g, x + (tabWidth - 16) / 2, y + 1);
                }
            } else if (index >= grid.total) {
                PreviewSkin.slot(g, x, y, SLOT, false, false);
            } else if (grid == materials) {
                var material = state.view.materials().get(index);
                var block = material.part().block();
                boolean selected = state.pinned == block ||
                    state.selected != null && state.selected.part().block() == block;
                PreviewSkin.slot(g, x, y, SLOT, selected, index == hovered);
                material.part().draw(g, x + 1, y + 1);
                PreviewSkin.count(g, material.positions().size(), x + SLOT - 1, y + SLOT - 1);
            } else if (state.selected != null) {
                var part = state.selected.groups().get(state.group).choices().get(index);
                PreviewSkin.slot(g, x, y, SLOT, part.block() == state.selected.part().block(), index == hovered);
                part.draw(g, x + 1, y + 1);
            }
        }
        if (grid.pages() > 1) {
            int y = grid.bottom() - 10;
            int arrow = grid.arrow(mouseX, mouseY);
            PreviewSkin.arrow(g, left, y, false, grid.page > 0, arrow < 0);
            PreviewSkin.arrow(g, left + width - 11, y, true, grid.page + 1 < grid.pages(), arrow > 0);
            PreviewSkin.label(g, (grid.page + 1) + " / " + grid.pages(), left + width / 2, y + 5, 0.8f);
        }
    }

    void tooltip(ITooltipBuilder tooltip, int x, int y) {
        var slot = slotAt(x, y);
        if (slot == null) {
            var grid = at(x, y);
            int arrow = grid == null ? 0 : grid.arrow(x, y);
            if (arrow != 0) {
                tooltip.add(Component.translatable(arrow < 0 ? StructureText.PREVIOUS : StructureText.NEXT));
            }
        } else if (slot.family() != null) {
            tooltip.add(StructureText.group(slot.family(), slot.part().name()));
            if (slot.limit() != null) {
                tooltip.add(slot.limit());
            }
        } else {
            slot.part().tooltip(tooltip, slot.limit());
        }
    }

    void click(int x, int y) {
        var grid = at(x, y);
        if (grid == null) {
            return;
        }
        int index = grid.index(x, y);
        if (index < 0) {
            grid.turn(grid.arrow(x, y));
        } else if (grid == materials) {
            state.pin(state.view.materials().get(index).part().block());
        } else if (grid == groups) {
            state.group = index;
            choices.page = 0;
        }
    }

    void scroll(int x, int y, int change) {
        var grid = at(x, y);
        if (grid != null) {
            if (grid == groups && groups.pages() == 1) {
                grid = choices;
            }
            grid.turn(change);
            refresh();
        }
    }

    private final class Grid {

        private int top;
        private int total;
        private int columns;
        private int capacity;
        private int page;

        void layout(int y, int count, int availableHeight) {
            top = y;
            total = count;
            columns = maxColumns;
            boolean paged = count > availableHeight / SLOT * columns;
            int rows = (availableHeight - (paged ? PAGE_HEIGHT : 0)) / SLOT;
            capacity = Math.max(1, rows) * columns;
            turn(0);
        }

        int visible() {
            return Math.min(capacity, total - page * capacity);
        }

        int pages() {
            return Math.max(1, Math.ceilDiv(total, capacity));
        }

        void turn(int change) {
            page = Mth.clamp(page + change, 0, pages() - 1);
        }

        int rows() {
            return Math.ceilDiv(Math.min(total, capacity), columns);
        }

        int bottom() {
            return top + rows() * SLOT + (pages() > 1 ? PAGE_HEIGHT : 0);
        }

        int columnX(int column) {
            return left + column * width / columns;
        }

        int index(int x, int y) {
            if (x < left || x >= left + width || y < top || y >= top + rows() * SLOT) {
                return -1;
            }
            int column = ((x - left + 1) * columns - 1) / width;
            int index = page * capacity + (y - top) / SLOT * columns + column;
            return index < total ? index : -1;
        }

        int arrow(int x, int y) {
            if (pages() <= 1 || y < bottom() - 10 || y >= bottom()) {
                return 0;
            }
            if (x >= left && x < left + 11) {
                return -1;
            }
            return x >= left + width - 11 && x < left + width ? 1 : 0;
        }
    }
}
