package org.leodreamer.sftcore.integration.ae2.gui;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;

import appeng.client.gui.Icon;
import appeng.client.gui.widgets.ITooltip;
import lombok.Setter;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class TinyTextButton extends Button implements ITooltip {

    @Setter
    private List<Component> tooltips;

    @Setter
    private boolean selected;

    public TinyTextButton(Component pMessage, OnPress pOnPress) {
        super(0, 0, 8, 8, pMessage, pOnPress, DEFAULT_NARRATION);
    }

    @Override
    protected void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partial) {
        if (isFocused()) {
            guiGraphics.renderOutline(getX() - 1, getY() - 1, width + 2, height + 2, 0xFFFFFFFF);
        }

        // AE2 bakes the small button frame and fill into the first two rows, above the clear glyph.
        var icon = Icon.S_CLEAR;
        var background = icon.getBlitter();
        background.src(icon.x, icon.y, icon.width, 1)
            .dest(getX(), getY(), width, height).blit(guiGraphics);
        background.src(icon.x + 1, icon.y + 1, icon.width - 2, 1)
            .dest(getX() + 1, getY() + 1, width - 2, height - 2).blit(guiGraphics);

        var stack = guiGraphics.pose();
        stack.pushPose();
        var font = Minecraft.getInstance().font;
        stack.scale(0.5f, 0.5f, 0.5f);
        int x = getX() * 2 + width - font.width(getMessage()) / 2;
        int y = getY() * 2 + height - font.lineHeight / 2;
        guiGraphics.drawString(font, getMessage(), x, y, selected ? 0x55FF55 : 0xFFFFFF, true);
        stack.popPose();
    }

    @Override
    public List<Component> getTooltipMessage() {
        return tooltips;
    }

    @Override
    public Rect2i getTooltipArea() {
        return new Rect2i(getX(), getY(), width, height);
    }

    @Override
    public boolean isTooltipAreaVisible() {
        return this.visible;
    }
}
