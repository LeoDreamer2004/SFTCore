package org.leodreamer.sftcore.integration.jei.multiblock;

import org.leodreamer.sftcore.client.renderer.structure.PreviewScene;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.navigation.ScreenPosition;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;

import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.inputs.IJeiGuiEventListener;
import mezz.jei.api.gui.widgets.IRecipeWidget;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/** One widget owns drawing, tooltips and input, all in the same recipe-relative coordinate space. */
final class StructurePreview implements IRecipeWidget, IJeiGuiEventListener {

    static final int WIDTH = 248;
    static final int HEIGHT = 224;
    // Even in the compact layout, allow one row and a pager for each list plus two rows of group buttons.
    static final int MIN_HEIGHT = 154;

    enum Target {
        NONE,
        STAGE,
        SCENE,
        SLOTS,
        LESS,
        PARAMETER,
        MORE,
        MENU,
        LAYERS,
        SLIDER,
        RESET
    }

    private final ScreenRectangle area;
    private final ScreenRectangle viewport;
    private final int footerTop;
    private final float scale;
    private final PreviewHeader header;
    private final PreviewState state;
    private final PreviewScene scene;
    private final PreviewSlots slots;
    private final PreviewFooter footer;
    private Target pressed = Target.NONE;
    private @Nullable BlockPos hover;
    private double startX;
    private double startY;
    private boolean dragged;

    StructurePreview(PreviewState state, ScreenRectangle area) {
        this.area = area;
        int height = Math.max(area.height(), MIN_HEIGHT);
        scale = (float) area.height() / height;
        footerTop = height - 16;
        viewport = new ScreenRectangle(5, 22, WIDTH - 10, height - 42);
        header = new PreviewHeader(state);
        this.state = state;
        slots = new PreviewSlots(state, viewport.bottom() - 4);
        scene = new PreviewScene(state, state.plan.front, viewport, slots.left);
        footer = new PreviewFooter(state, scene.camera);
    }

    @Override
    public ScreenPosition getPosition() {
        return area.position();
    }

    @Override
    public ScreenRectangle getArea() {
        return area;
    }

    @Override
    public ScreenRectangle getScreenRectangle() {
        return area;
    }

    private Target target(int x, int y) {
        if (!state.ready()) {
            return header.indexAt(x, y) >= 0 ? Target.STAGE : Target.NONE;
        }
        if (footer.menuOpen() || y >= footerTop) {
            return footer.target(x, y - footerTop);
        }
        if (header.indexAt(x, y) >= 0) {
            return Target.STAGE;
        }
        if (slots.contains(x, y)) {
            return Target.SLOTS;
        }
        return viewport.containsPoint(x, y) ? Target.SCENE : Target.NONE;
    }

    @Nullable
    PreviewPart partAt(double mouseX, double mouseY) {
        if (pressed != Target.NONE || !area.containsPoint(Mth.floor(mouseX), Mth.floor(mouseY))) {
            return null;
        }
        mouseX /= scale;
        mouseY /= scale;
        int x = Mth.floor(mouseX);
        int y = Mth.floor(mouseY);
        // Input can arrive before the next draw, especially just after a layer or camera change.
        return switch (target(x, y)) {
            case SLOTS -> {
                var slot = slots.slotAt(x, y);
                yield slot == null ? null : slot.part();
            }
            case SCENE -> partAt(scene.pick(mouseX, mouseY, state.pinned));
            case NONE -> PreviewSkin.CONTROLLER_ICON.containsPoint(x, y) ? header.controller() : null;
            default -> null;
        };
    }

    @Nullable
    private PreviewPart partAt(@Nullable BlockPos pos) {
        var cell = state.structure.at(pos);
        return cell == null ? null : cell.part();
    }

    @Override
    public void drawWidget(GuiGraphics graphics, double mouseX, double mouseY) {
        if (state.poll()) {
            slots.refresh();
        }
        if (!area.containsPoint(Mth.floor(mouseX), Mth.floor(mouseY))) {
            pressed = Target.NONE;
        }
        mouseX /= scale;
        mouseY /= scale;
        int x = Mth.floor(mouseX);
        int y = Mth.floor(mouseY);
        var hovered = target(x, y);
        var target = pressed == Target.NONE ? hovered : pressed;
        hover = target == Target.SCENE && pressed == Target.NONE ? scene.pick(mouseX, mouseY, state.pinned) : null;
        var material = target == Target.SLOTS ? slots.highlight(x, y) : state.pinned;
        var pose = graphics.pose();
        pose.pushPose();
        try {
            pose.scale(scale, scale, 1);
            PreviewSkin.background(graphics, footerTop);
            scene.draw(graphics, hover, material, state.selected == null ? null : state.selected.pos());
            header.draw(graphics, hovered == Target.STAGE ? header.indexAt(x, y) : -1);
            if (!state.ready()) {
                return;
            }
            slots.draw(graphics, target == Target.SLOTS ? x : -1, y);
            pose.translate(0, footerTop, 0);
            footer.draw(graphics, hovered, x, y - footerTop);
        } finally {
            pose.popPose();
        }
    }

    @Override
    public void getTooltip(ITooltipBuilder tooltip, double mouseX, double mouseY) {
        if (pressed != Target.NONE) {
            return;
        }
        mouseX /= scale;
        mouseY /= scale;
        int x = Mth.floor(mouseX);
        int y = Mth.floor(mouseY);
        var hit = target(x, y);
        switch (hit) {
            case STAGE -> header.tooltip(tooltip, header.indexAt(x, y));
            case SLOTS -> slots.tooltip(tooltip, x, y);
            case SCENE -> {
                if (Screen.hasShiftDown()) {
                    var cell = state.structure.at(hover);
                    if (cell != null) {
                        cell.part().tooltip(tooltip, cell.limit());
                    }
                }
            }
            case NONE -> {}
            default -> footer.tooltip(tooltip, hit, x, y - footerTop);
        }
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        x /= scale;
        y /= scale;
        pressed = target(Mth.floor(x), Mth.floor(y));
        if (
            button != GLFW.GLFW_MOUSE_BUTTON_LEFT && (pressed != Target.SCENE ||
                button != GLFW.GLFW_MOUSE_BUTTON_RIGHT && button != GLFW.GLFW_MOUSE_BUTTON_MIDDLE)
        ) {
            pressed = Target.NONE;
        }
        startX = x;
        startY = y;
        dragged = false;
        if (pressed == Target.SLIDER) {
            slide(x);
        }
        return pressed != Target.NONE;
    }

    private void slide(double x) {
        if (state.ready() && footer.slide(x)) {
            slots.refresh();
        }
    }

    private void switchStage(int next) {
        if (state.switchStage(next)) {
            hover = null;
            header.refresh();
            slots.reset();
            scene.camera.reset();
        }
    }

    @Override
    public boolean mouseDragged(double x, double y, int button, double dx, double dy) {
        x /= scale;
        y /= scale;
        if (pressed == Target.SLIDER) {
            slide(x);
        } else if (pressed == Target.SCENE) {
            dragged |= Math.abs(x - startX) + Math.abs(y - startY) > 1;
            if (dragged) {
                scene.camera
                    .drag(dx / scale, dy / scale, button != GLFW.GLFW_MOUSE_BUTTON_LEFT || Screen.hasShiftDown());
            }
        }
        return pressed != Target.NONE;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        var previous = pressed;
        pressed = Target.NONE;
        mouseX /= scale;
        mouseY /= scale;
        int x = Mth.floor(mouseX);
        int y = Mth.floor(mouseY);
        if (previous == Target.SLIDER) {
            slide(mouseX);
        } else if (!dragged && previous == target(x, y) && button == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            switch (previous) {
                case STAGE -> {
                    int next = header.indexAt(x, y);
                    if (next == header.indexAt(Mth.floor(startX), Mth.floor(startY))) {
                        switchStage(next);
                    }
                    return true;
                }
                case SLOTS -> slots.click(x, y);
                case SCENE -> state.choose(scene.pick(mouseX, mouseY, state.pinned));
                case NONE -> {
                    return false;
                }
                default -> footer.click(previous, x, y - footerTop);
            }
            slots.refresh();
        }
        return previous != Target.NONE;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (scrollY == 0 || footer.menuOpen()) {
            return footer.menuOpen();
        }
        mouseX /= scale;
        mouseY /= scale;
        int x = Mth.floor(mouseX);
        int y = Mth.floor(mouseY);
        int steps = scrollY > 0 ? 1 : -1;
        var hit = target(x, y);
        switch (hit) {
            case STAGE -> switchStage(state.stage - steps);
            case SLOTS -> slots.scroll(x, y, -steps);
            case LESS, MORE, PARAMETER -> {
                if (state.resize(steps)) {
                    slots.refresh();
                }
            }
            case SLIDER, LAYERS, SCENE -> {
                if (hit == Target.SCENE && !Screen.hasShiftDown()) {
                    scene.camera.zoom(scrollY);
                } else if (state.slice(state.layer + steps)) {
                    slots.refresh();
                }
            }
            default -> {
                return false;
            }
        }
        return true;
    }
}
