package org.leodreamer.sftcore.integration.ae2.gui;

import appeng.client.gui.Icon;
import appeng.client.gui.style.BackgroundGenerator;
import appeng.client.gui.style.PaletteColor;
import appeng.client.gui.style.StyleManager;
import appeng.core.AppEng;
import brachy.modularui.api.drawable.IDrawable;
import brachy.modularui.drawable.GuiDraw;
import brachy.modularui.drawable.UITexture;
import brachy.modularui.widgets.ButtonWidget;
import brachy.modularui.widgets.textfield.TextFieldWidget;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.systems.RenderSystem;

/** AE2's native GUI assets and palette adapted to MUI widgets. */
public final class AEMuiStyle {

    public static final IDrawable PANEL = (context, x, y, width, height, theme) -> {
        RenderSystem.setShaderColor(1, 1, 1, 1);
        BackgroundGenerator.draw(width, height, context.getGraphics(), x, y);
    };
    public static final IDrawable INSET = UITexture.builder()
        .location(AppEng.makeId("textures/guis/background.png")).imageSize(256, 256)
        .adaptable(4).colorOverride(0xFFE0E0E0).build();
    public static final IDrawable SLOT = (context, x, y, width, height, theme) -> {
        var graphics = context.getGraphics();
        RenderSystem.setShaderColor(1, 1, 1, 1);
        Icon.SLOT_BACKGROUND.getBlitter().dest(x, y, width, height).blit(graphics);
        // AE2's optional-slot background has a transparent perimeter, not a complete slot frame.
        int dark = color(PaletteColor.DEFAULT_TEXT_COLOR);
        int light = color(PaletteColor.TEXTFIELD_TEXT);
        GuiDraw.drawRect(graphics, x, y, width, 1, dark);
        GuiDraw.drawRect(graphics, x, y, 1, height, dark);
        GuiDraw.drawRect(graphics, x + 1, y + height - 1, width - 1, 1, light);
        GuiDraw.drawRect(graphics, x + width - 1, y + 1, 1, height - 1, light);
        RenderSystem.setShaderColor(1, 1, 1, 1);
    };
    public static final IDrawable BUTTON = sprite("button");
    public static final IDrawable BUTTON_HOVERED = sprite("button_highlighted");
    public static final UITexture BUTTON_DISABLED = sprite("button_disabled");
    private static final IDrawable FIELD = fieldBackground(0);
    private static final IDrawable FIELD_FOCUSED = fieldBackground(24);

    private AEMuiStyle() {}

    public static int color(PaletteColor color) {
        return StyleManager.loadStyleDoc("/screens/common/palette.json").getColor(color).toARGB();
    }

    public static int textColor() {
        return color(PaletteColor.DEFAULT_TEXT_COLOR);
    }

    public static IDrawable icon(Icon icon) {
        return (context, x, y, width, height, theme) -> {
            RenderSystem.setShaderColor(1, 1, 1, 1);
            icon.getBlitter().dest(x, y, width, height).blit(context.getGraphics());
        };
    }

    public static TextFieldWidget textField() {
        var field = new TextFieldWidget() {

            @Override
            public void onInit() {
                super.onInit();
                // Widget initialization is client-side; UI construction also runs on the server.
                setTextColor(color(PaletteColor.TEXTFIELD_TEXT));
                setMarkedColor(color(PaletteColor.TEXTFIELD_SELECTION));
                hintColor(color(PaletteColor.TEXTFIELD_PLACEHOLDER));
            }
        };
        return field.background(
            (context, x, y, width, height, theme) -> (field.isFocused() ? FIELD_FOCUSED : FIELD)
                .draw(context, x, y, width, height, theme)
        );
    }

    public static ButtonWidget<?> button(int width, IDrawable label, Runnable action) {
        return new ButtonWidget<>()
            .size(width, 18)
            .background(BUTTON)
            .hoverBackground(BUTTON_HOVERED)
            .overlay(label)
            .onMousePressed((context, button) -> {
                if (button == InputConstants.MOUSE_BUTTON_LEFT) {
                    action.run();
                    return true;
                }
                return false;
            });
    }

    private static UITexture sprite(String name) {
        // Stretch the center instead of repeating AE2's 20px-high button shading on taller cards.
        return UITexture.builder().location(AppEng.makeId("textures/gui/sprites/" + name + ".png"))
            .imageSize(200, 20).adaptable(3).colorOverride(0xFFFFFFFF).build();
    }

    private static UITexture fieldBackground(int y) {
        return UITexture.builder().location(AppEng.makeId("textures/guis/text_field.png"))
            .imageSize(128, 128).subAreaXYWH(0, y, 128, 12).adaptable(1).colorOverride(0xFFFFFFFF).build();
    }
}
