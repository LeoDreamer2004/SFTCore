package org.leodreamer.sftcore.common.item.terminal;

import org.leodreamer.sftcore.api.machine.expandable.ExpandablePattern;
import org.leodreamer.sftcore.client.renderer.structure.PreviewScene;
import org.leodreamer.sftcore.common.block.TunedCrystalBlock;
import org.leodreamer.sftcore.common.item.terminal.TerminalSettings.Option;

import com.gregtechceu.gtceu.api.multiblock.pattern.BlockPattern;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import appeng.client.gui.Icon;
import brachy.modularui.api.widget.Interactable;
import brachy.modularui.screen.viewport.ModularGuiContext;
import brachy.modularui.theme.WidgetThemeEntry;
import brachy.modularui.widget.Widget;
import org.jetbrains.annotations.Nullable;

import java.util.List;

import static org.leodreamer.sftcore.client.gui.PanelGraphics.bevel;
import static org.leodreamer.sftcore.common.item.terminal.TerminalControls.*;
import static org.leodreamer.sftcore.common.item.terminal.TerminalText.*;

final class TerminalWidget extends Widget<TerminalWidget> implements Interactable {

    private enum Tab {

        OPTIONS(Icon.COG, GENERAL),
        LAYOUT(Icon.PLACEMENT_BLOCK, STRUCTURE),
        BILL(Icon.SORT_BY_AMOUNT, MATERIALS),
        PORTS(Icon.BACKGROUND_WIRELESS_TERM, DOCKING);

        final Icon icon;
        final Component name;

        Tab(Icon icon, String key) {
            this.icon = icon;
            name = text(key);
        }
    }

    private static final ScreenRectangle VIEW = new ScreenRectangle(9, 23, 174, 157);
    private static final int SIDE = 191;
    private static final int WIDTH = 116;
    private static final int PER_PAGE = 5;
    private final TerminalSession session;
    private final TerminalModel model;
    private final PreviewScene scene;
    private final List<TierBlockCategory> tiers;
    private List<Target> controls = List.of();
    private Tab tab = Tab.OPTIONS;
    private int page;
    private int port;
    private boolean dragging;
    @Nullable
    private Component hint;
    @Nullable
    private Block focus;
    @Nullable
    private BlockPos marker;

    TerminalWidget(TerminalSession session) {
        this.session = session;
        model = new TerminalModel(session);
        scene = new PreviewScene(model, session.info.facing(), VIEW, VIEW.right());
        tiers = List.copyOf(session.choices.keySet());
    }

    @Override
    public void draw(ModularGuiContext context, WidgetThemeEntry<?> widgetTheme) {
        model.update();
        var ui = new TerminalControls(context, widgetTheme.getTheme(false));
        focus = null;
        marker = null;
        ui.label(session.info.definition().getBlock().getName(), 9, 9, 172, TEXT);
        ui.inset(189, 21, 120, 183);
        tabs(ui);
        ui.center(tab.name, SIDE, 50, WIDTH, ACCENT);
        ui.graphics.fill(SIDE + 5, 62, SIDE + WIDTH - 5, 63, 0x55818A97);
        switch (tab) {
            case OPTIONS -> options(ui);
            case LAYOUT -> layout(ui);
            case BILL -> materials(ui);
            case PORTS -> docking(ui);
        }
        preview(ui, context);
        controls = ui.targets;
        hint = ui.tooltip;
    }

    private void tabs(TerminalControls ui) {
        boolean modular = session.docking.getValue().port() != Blocks.AIR;
        if (!modular && tab == Tab.PORTS) {
            select(Tab.OPTIONS);
        }
        int width = modular ? 28 : 37;
        for (var entry : Tab.values()) {
            if (entry != Tab.PORTS || modular) {
                ui.button(
                    SIDE + 2 + width * entry.ordinal(), 25, width - 2, entry.icon, entry.name, entry == tab,
                    () -> select(entry)
                );
            }
        }
        boolean remove = session.settings().enabled(Option.DISMANTLE);
        ui.center(text(remove ? DISMANTLE : CONSTRUCT), SIDE, 9, WIDTH, remove ? DANGER : GOOD);
    }

    private void select(Tab next) {
        tab = next;
        page = 0;
        if (next == Tab.PORTS) {
            model.selectLayer(0);
        }
    }

    private void preview(TerminalControls ui, ModularGuiContext context) {
        var graphics = ui.graphics;
        bevel(graphics, 7, 21, 178, 161, PreviewScene.BACKGROUND, 0xFF545D6C, 0xFFF8FBFF);
        boolean inside = ui.over(VIEW.left(), VIEW.top(), VIEW.width(), VIEW.height());
        var hit = inside && !dragging ? scene.pick(context.getMouseX(), context.getMouseY(), null) : null;
        scene.draw(graphics, marker != null ? marker : hit, focus, null);
        if (!model.ready()) {
            return;
        }
        var block = model.blockAt(hit);
        if (block != null) {
            ui.tooltip = block.getName();
        }
        var box = model.bounds;
        ui.label(
            Component.literal(box.getXSpan() + " × " + box.getYSpan() + " × " + box.getZSpan()), 14, 28, 160, MUTED
        );
        var layers = model.whole() ? text(ALL) : text(LAYER, model.layer(), box.getYSpan());
        ui.stepper(8, 186, 151, layers, delta -> model.selectLayer(model.layer() + delta));
        ui.button(165, 186, 19, Icon.S_CYCLE, text(RESET), false, () -> {
            scene.camera.reset();
            model.selectLayer(0);
        });
    }

    private void options(TerminalControls ui) {
        option(ui, 68, Option.USE_AE, USE_AE, USE_AE_TIP);
        option(ui, 95, Option.FLIP, FLIP, FLIP_TIP);
        option(ui, 122, Option.REPLACE, REPLACE, REPLACE_TIP);
        option(ui, 149, Option.DISMANTLE, DISMANTLE, DISMANTLE_TIP);
        ui.graphics.fill(SIDE + 5, 177, SIDE + WIDTH - 5, 178, 0x55818A97);
        ui.center(text(session.settings().enabled(Option.USE_AE) ? USE_AE : SUPPLY), SIDE, 186, WIDTH, MUTED);
    }

    private void option(TerminalControls ui, int y, Option option, String label, String tip) {
        var value = session.switches.get(option);
        ui.row(SIDE + 2, y, WIDTH - 4, 23, text(tip), ignored -> value.setBoolValue(!value.getBoolValue(), true, true));
        boolean danger = option == Option.DISMANTLE && value.getBoolValue();
        ui.label(text(label), SIDE + 7, y + 7, WIDTH - 39, danger ? DANGER : TEXT);
        ui.toggle(SIDE + WIDTH - 29, y + 6, value.getBoolValue(), danger);
    }

    private void layout(TerminalControls ui) {
        int size = session.dimensions.size() + tiers.size();
        if (size == 0) {
            ui.center(text(FIXED), SIDE, 111, WIDTH, MUTED);
            return;
        }
        pager(ui, size, 3);
        for (int i = page * 3; i < Math.min(size, (page + 1) * 3); i++) {
            int y = 68 + (i % 3) * 38;
            if (i < session.dimensions.size()) {
                dimension(ui, i, y);
            } else {
                tier(ui, tiers.get(i - session.dimensions.size()), y);
            }
        }
    }

    private void dimension(TerminalControls ui, int index, int y) {
        var plan = session.plan;
        var caption = plan.pattern instanceof ExpandablePattern ? text(LEVEL) :
            plan.pattern instanceof BlockPattern ? text(REPEATS) :
                plan.parameters.get(index).direction().getDescription().copy();
        if (session.dimensions.size() > 1 && plan.pattern instanceof BlockPattern) {
            caption = caption.copy().append(" " + (index + 1));
        }
        ui.label(caption, SIDE + 6, y, WIDTH - 12, MUTED);
        ui.stepper(
            SIDE + 5, y + 12, WIDTH - 10, number(session.dimensions.get(index).getIntValue()),
            delta -> session.resize(index, delta * (Interactable.hasShiftDown() ? 10 : 1))
        );
    }

    private void tier(TerminalControls ui, TierBlockCategory category, int y) {
        var block = session.settings().selected(category);
        boolean selected = block != null && session.choices.get(category).contains(block);
        var shown = selected ? block : model.first(category);
        var name = selected ? block.getName() : text(AUTOMATIC);
        ui.label(text(category.getLabel()), SIDE + 6, y, WIDTH - 12, MUTED);
        int x = SIDE + 4;
        ui.inset(x, y + 11, WIDTH - 8, 22);
        if (ui.row(x, y + 11, WIDTH - 8, 22, name, delta -> session.cycle(category, delta))) {
            focus = shown;
        }
        if (shown != null) {
            ui.item(shown, x + 2, y + 13);
        }
        var label = shown instanceof TunedCrystalBlock crystal ? Component.literal(crystal.getBand().name()) : name;
        ui.label(label, x + 23, y + 18, WIDTH - 45, TEXT);
        Icon.ARROW_RIGHT.getBlitter().dest(x + WIDTH - 22, y + 16, 11, 11).blit(ui.graphics);
    }

    private void materials(TerminalControls ui) {
        var items = model.materials;
        pager(ui, items.size(), PER_PAGE);
        for (int i = page * PER_PAGE; i < Math.min(items.size(), (page + 1) * PER_PAGE); i++) {
            var item = items.get(i);
            var name = item.block().getName();
            int y = 66 + i % PER_PAGE * 23;
            if (ui.row(SIDE + 2, y, WIDTH - 4, 22, name, null)) {
                focus = item.block();
            }
            ui.item(item.block(), SIDE + 4, y + 2);
            ui.label(name, SIDE + 26, y + 7, 57, TEXT);
            ui.center(number(item.count()), SIDE + 83, y + 7, 31, ACCENT);
        }
    }

    private void pager(TerminalControls ui, int size, int perPage) {
        int pages = Math.max(1, Math.ceilDiv(size, perPage));
        page = Math.clamp(page, 0, pages - 1);
        if (pages > 1) {
            ui.stepper(
                SIDE + 5, 182, WIDTH - 10, Component.literal((page + 1) + " / " + pages),
                delta -> page = Math.floorMod(page + delta, pages)
            );
        }
    }

    private void docking(TerminalControls ui) {
        var status = session.docking.getValue();
        String state = switch (status.state()) {
            case OFFLINE -> OFFLINE;
            case CONNECTED -> CONNECTED;
            case DISABLED -> DISABLED;
            case CONFLICT -> CONFLICT;
            case NO_CORE -> NO_CORE;
            case UNFORMED -> UNFORMED;
        };
        int color = status.state() == DockingStatus.State.CONNECTED ? GOOD : DANGER;
        ui.center(text(state), SIDE, 70, WIDTH, color);
        ui.label(text(MODULES), SIDE + 7, 87, 73, TEXT);
        ui.center(number(status.modules()), SIDE + 83, 87, 31, TEXT);
        int count = model.ports.size();
        if (count == 0) {
            return;
        }
        port = Math.floorMod(port, count);
        var selected = model.ports.get(port);
        var adjacent = selected.pos().relative(selected.side());
        boolean linked = status.connected().contains(selected.pos());
        focus = status.port();
        if (model.whole() || model.layer() == selected.pos().getY() - model.bounds.minY() + 1) {
            marker = selected.pos();
        }
        ui.stepper(SIDE + 3, 103, WIDTH - 6, text(PORT, port + 1, count), delta -> {
            port = Math.floorMod(port + delta, count);
            model.selectLayer(0);
        });
        String direction = switch (selected.side()) {
            case NORTH -> NORTH;
            case EAST -> EAST;
            case SOUTH -> SOUTH;
            case WEST -> WEST;
            case UP -> UP;
            case DOWN -> DOWN;
        };
        ui.center(text(direction), SIDE, 128, WIDTH, TEXT);
        ui.center(text(linked ? CONNECTED : AVAILABLE), SIDE, 143, WIDTH, linked ? GOOD : ACCENT);
        ui.center(text(TARGET), SIDE, 164, WIDTH, MUTED);
        ui.center(
            Component.literal(session.info.pos().pos().offset(adjacent).toShortString()), SIDE, 181, WIDTH, ACCENT
        );
    }

    private static Component number(int value) {
        return Component.literal(Integer.toString(value));
    }

    @Override
    public void drawForeground(ModularGuiContext context) {
        if (hint != null && isHoveringFor(8) && !dragging) {
            context.getGraphics()
                .renderTooltip(Minecraft.getInstance().font, hint, context.getAbsMouseX(), context.getAbsMouseY());
        }
    }

    @Override
    public Result onMousePressed(int button) {
        int x = getContext().getMouseX();
        int y = getContext().getMouseY();
        dragging = VIEW.containsPoint(x, y);
        if (!dragging) {
            for (var target : controls) {
                if (target.bounds().containsPoint(x, y)) {
                    target.press().accept(button == 1 ? -1 : 1);
                    break;
                }
            }
        }
        return Result.SUCCESS;
    }

    @Override
    public boolean onMouseReleased(int button) {
        dragging = false;
        return true;
    }

    @Override
    public void onMouseDrag(int button, double dragX, double dragY) {
        if (dragging) {
            scene.camera.drag(dragX, dragY, button == 1);
        }
    }

    @Override
    public boolean onMouseScrolled(double scrollX, double scrollY) {
        if (VIEW.containsPoint(getContext().getMouseX(), getContext().getMouseY())) {
            if (Interactable.hasShiftDown()) {
                model.selectLayer(model.layer() + (int) Math.signum(scrollY));
            } else {
                scene.camera.zoom(scrollY);
            }
        } else {
            page = Math.max(0, page - (int) Math.signum(scrollY));
        }
        return true;
    }
}
