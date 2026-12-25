package org.leodreamer.sftcore.integration.jei.multiblock;

import org.leodreamer.sftcore.client.gui.FittedText;
import org.leodreamer.sftcore.integration.jei.multiblock.StructurePreview.Target;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

import com.mojang.math.Axis;
import mezz.jei.api.gui.builder.ITooltipBuilder;

import javax.annotation.ParametersAreNonnullByDefault;

import static org.leodreamer.sftcore.client.gui.PanelGraphics.bevel;
import static org.leodreamer.sftcore.integration.jei.multiblock.PreviewSkin.*;

/** Resizing changes GTM's pattern. The separate slider only clips the completed model to a single Y level. */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
final class PreviewFooter {

    private static final int RESET_X = StructurePreview.WIDTH - 15;
    private static final int END = RESET_X - 3;
    private static final int LABEL_WIDTH = 21;
    private static final int MENU_WIDTH = 72;
    private static final int ROW = 11;
    private final PreviewState state;
    private final PreviewCamera camera;
    private final int plusX;
    private final int track;
    private boolean menu;

    PreviewFooter(PreviewState state, PreviewCamera camera) {
        this.state = state;
        this.camera = camera;
        plusX = state.plan.parameters.size() > 1 ? 38 : 32;
        track = (state.plan.parameters.isEmpty() ? 7 : plusX + 14) + LABEL_WIDTH;
    }

    private StructurePlan.Parameter parameter() {
        return state.plan.parameters.get(state.dimension);
    }

    private int delta(StructurePlan.Parameter parameter) {
        return state.spansAxis(parameter) ? state.span(parameter.axis()) - state.plan.value(parameter) : 0;
    }

    private int value(StructurePlan.Parameter parameter) {
        return state.plan.value(parameter) + delta(parameter);
    }

    private Component name(StructurePlan.Parameter parameter) {
        return StructureText.dimension(parameter, state.spansAxis(parameter));
    }

    private int menuTop() {
        return -2 - ROW * state.plan.parameters.size();
    }

    private int rowAt(int x, int y) {
        if (!menu || x < 7 || x >= 7 + MENU_WIDTH || y < menuTop() || y >= -2) {
            return -1;
        }
        return (y - menuTop()) / ROW;
    }

    boolean menuOpen() {
        return menu;
    }

    Target target(int x, int y) {
        if (menu) {
            return Target.MENU;
        }
        if (y < 1 || y >= 13 || x < 6 || x >= RESET_X + 10) {
            return Target.NONE;
        }
        if (x >= RESET_X) {
            return Target.RESET;
        }
        if (x >= track - 2) {
            return Target.SLIDER;
        }
        if (x >= track - LABEL_WIDTH) {
            return Target.LAYERS;
        }
        if (state.plan.parameters.isEmpty() || x >= plusX + 10) {
            return Target.NONE;
        }
        if (x >= plusX) {
            return Target.MORE;
        }
        return x < 16 ? Target.LESS : Target.PARAMETER;
    }

    boolean slide(double x) {
        int layer = (int) Math.round((x - track) * state.structure.bounds.getYSpan() / (END - track));
        return state.slice(layer);
    }

    void click(Target hit, int x, int y) {
        switch (hit) {
            case MENU -> {
                int row = rowAt(x, y);
                if (row >= 0) {
                    state.dimension = row;
                }
                menu = false;
            }
            case LESS -> state.resize(-1);
            case MORE -> state.resize(1);
            case PARAMETER -> menu = state.plan.parameters.size() > 1;
            case RESET -> camera.reset();
            case LAYERS -> state.slice(0);
            default -> {}
        }
    }

    void tooltip(ITooltipBuilder tooltip, Target hit, int x, int y) {
        switch (hit) {
            case RESET -> tooltip.add(Component.translatable(StructureText.RESET));
            case LAYERS, SLIDER -> {
                int height = state.structure.bounds.getYSpan();
                tooltip.add(
                    state.layer == 0 ? Component.translatable(StructureText.ALL, height) :
                        Component.translatable(StructureText.LAYER, state.layer, height)
                );
            }
            case LESS, MORE -> tooltip.add(
                Component.translatable(hit == Target.LESS ? StructureText.LESS : StructureText.MORE, name(parameter()))
            );
            case PARAMETER, MENU -> {
                int row = hit == Target.MENU ? rowAt(x, y) : state.dimension;
                if (row < 0) {
                    return;
                }
                var parameter = state.plan.parameters.get(row);
                int offset = delta(parameter);
                tooltip.add(
                    Component.translatable(
                        StructureText.PARAMETER, name(parameter), value(parameter),
                        parameter.min() + offset, parameter.max() + offset
                    )
                );
            }
            default -> {}
        }
    }

    void draw(GuiGraphics g, Target hovered, int x, int y) {
        if (!state.plan.parameters.isEmpty()) {
            var parameter = parameter();
            int raw = state.plan.value(parameter);
            adjust(g, 6, false, raw > parameter.min(), hovered == Target.LESS);
            adjust(g, plusX, true, raw < parameter.max(), hovered == Target.MORE);
            if (state.plan.parameters.size() > 1) {
                bevel(
                    g, 17, 2, 20, 10, menu || hovered == Target.PARAMETER ? LIGHT : 0xFFCCD3E6,
                    0xFF878FA5, LIGHT
                );
                g.fill(32, 6, 35, 7, INK);
                g.fill(33, 7, 34, 8, INK);
            }
            axis(g, state.plan.parameters.size() == 1 ? 20 : 21, parameter);
            label(g, Integer.toString(value(parameter)), 28, 7, 0.63f);
            g.fill(plusX + 11, 2, plusX + 12, 12, 0xFF828AA0);
            g.fill(plusX + 12, 2, plusX + 13, 12, LIGHT);
        }

        int center = track - LABEL_WIDTH / 2;
        int height = state.structure.bounds.getYSpan();
        if (state.layer == 0) {
            stack(g, center, hovered == Target.LAYERS ? LIGHT : INK);
        } else {
            label(g, state.layer + "/" + height, center, 7, 0.56f);
        }
        slider(g, track, END, state.layer, height, hovered == Target.SLIDER);
        button(g, RESET_X, 2, 10, true, hovered == Target.RESET);
        g.renderOutline(RESET_X + 2, 4, 6, 6, INK);
        g.fill(RESET_X + 4, 4, RESET_X + 6, 10, 0xFFB6BACC);
        g.fill(RESET_X + 2, 6, RESET_X + 8, 8, 0xFFB6BACC);
        if (menu) {
            drawMenu(g, x, y);
        }
    }

    private void drawMenu(GuiGraphics g, int x, int y) {
        panel(g, 5, menuTop() - 2, MENU_WIDTH + 4, 2 - menuTop());
        int hovered = rowAt(x, y);
        for (int i = 0; i < state.plan.parameters.size(); i++) {
            int top = menuTop() + i * ROW;
            var parameter = state.plan.parameters.get(i);
            if (i == hovered || i == state.dimension) {
                g.fill(7, top, 7 + MENU_WIDTH, top + ROW, i == hovered ? LIGHT : 0xFFB4F4F8);
            }
            FittedText.of(name(parameter)).draw(g, 9, top + 1, INK, MENU_WIDTH - 17);
            label(g, Integer.toString(value(parameter)), MENU_WIDTH, top + 5, 0.7f);
        }
    }

    private static void adjust(GuiGraphics g, int x, boolean plus, boolean enabled, boolean hovered) {
        button(g, x, 2, 10, enabled, hovered);
        int color = enabled ? INK : 0xFF9FA3B9;
        g.fill(x + 3, 6, x + 7, 7, color);
        if (plus) {
            g.fill(x + 4, 4, x + 5, 9, color);
        }
    }

    private static void stack(GuiGraphics g, int x, int color) {
        // Two stepped chevrons below a solid top face.
        var pose = g.pose();
        pose.pushPose();
        pose.translate(x, 7, 0);
        pose.scale(0.5f, 0.5f, 1);
        g.fill(-2, -7, 2, -1, color);
        g.fill(-5, -6, 5, -2, color);
        g.fill(-7, -5, 7, -3, color);
        for (int y = -1; y <= 3; y += 4) {
            g.fill(-7, y, -4, y + 2, color);
            g.fill(4, y, 7, y + 2, color);
            g.fill(-5, y + 1, -1, y + 3, color);
            g.fill(1, y + 1, 5, y + 3, color);
            g.fill(-2, y + 2, 2, y + 4, color);
        }
        pose.popPose();
    }

    private void axis(GuiGraphics g, int x, StructurePlan.Parameter parameter) {
        boolean span = state.spansAxis(parameter);
        boolean vertical = parameter.axis().isVertical();
        // The active direction is visible even while the selector is closed.
        if (span) {
            if (vertical) {
                g.fill(x, 4, x + 1, 11, INK);
                g.fill(x - 1, 5, x + 2, 6, INK);
                g.fill(x - 2, 6, x + 3, 7, INK);
                g.fill(x - 2, 8, x + 3, 9, INK);
                g.fill(x - 1, 9, x + 2, 10, INK);
            } else {
                g.fill(x - 3, 7, x + 4, 8, INK);
                g.fill(x - 2, 6, x - 1, 9, INK);
                g.fill(x - 1, 5, x, 10, INK);
                g.fill(x + 1, 5, x + 2, 10, INK);
                g.fill(x + 2, 6, x + 3, 9, INK);
            }
        } else {
            int angle = switch (parameter.direction()) {
                case UP -> 0;
                case DOWN -> 180;
                case LEFT -> -90;
                case RIGHT -> 90;
                case FRONT -> -135;
                case BACK -> 45;
            };
            var pose = g.pose();
            pose.pushPose();
            pose.translate(x, 7, 0);
            pose.mulPose(Axis.ZP.rotationDegrees(angle));
            g.fill(0, -3, 1, 3, INK);
            g.fill(-1, -2, 2, -1, INK);
            g.fill(-2, -1, 3, 0, INK);
            pose.popPose();
        }
    }
}
