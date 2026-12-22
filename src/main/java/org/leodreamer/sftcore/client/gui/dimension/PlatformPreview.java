package org.leodreamer.sftcore.client.gui.dimension;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.Util;
import net.minecraft.util.Mth;

import brachy.modularui.api.widget.Interactable;
import brachy.modularui.drawable.GuiDraw;
import brachy.modularui.screen.viewport.ModularGuiContext;
import brachy.modularui.theme.WidgetThemeEntry;
import brachy.modularui.widget.Widget;
import org.lwjgl.glfw.GLFW;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
final class PlatformPreview extends Widget<PlatformPreview> implements Interactable {

    private final PlatformView view;
    private long lastClick;

    PlatformPreview(PlatformView view) {
        this.view = view;
    }

    @Override
    public void draw(ModularGuiContext context, WidgetThemeEntry<?> widgetTheme) {
        int width = getArea().width;
        int height = getArea().height;
        var graphics = context.getGraphics();
        GuiDraw.drawRect(graphics, 0, 0, width, height, 0xFFFFFFFF);
        GuiDraw.drawRect(graphics, 0, 0, width - 1, height - 1, 0xFF414147);
        view.renderer.draw(graphics, view, width - 2, height - 2);
    }

    @Override
    public Result onMousePressed(int button) {
        long now = Util.getMillis();
        if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT && now - lastClick < 280) {
            view.reset();
            lastClick = 0;
        } else {
            lastClick = button == GLFW.GLFW_MOUSE_BUTTON_LEFT ? now : 0;
        }
        return Result.SUCCESS;
    }

    @Override
    public void onMouseDrag(int button, double dragX, double dragY) {
        lastClick = 0;
        var camera = view.camera();
        float viewport = PreviewCamera.viewport(getArea().width, getArea().height);
        if (Interactable.hasAltDown()) {
            view.scrub((float) dragX * Mth.TWO_PI / getArea().width);
        } else if (Interactable.hasControlDown()) {
            camera.lift((float) dragY, viewport);
        } else if (button != GLFW.GLFW_MOUSE_BUTTON_LEFT || Interactable.hasShiftDown()) {
            camera.pan((float) dragX, (float) dragY, viewport);
        } else {
            camera.rotate((float) dragX, (float) dragY);
        }
    }

    @Override
    public boolean onMouseScrolled(double scrollX, double scrollY) {
        if (Interactable.hasShiftDown()) {
            view.scrub((float) scrollY * 0.235f);
        } else {
            int width = getArea().width;
            int height = getArea().height;
            view.camera().zoom(
                scrollY, getContext().getMouseX() - width * 0.5f,
                getContext().getMouseY() - height * 0.5f, PreviewCamera.viewport(width, height)
            );
        }
        return true;
    }
}
