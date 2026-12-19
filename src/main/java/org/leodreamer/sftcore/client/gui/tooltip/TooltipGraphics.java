package org.leodreamer.sftcore.client.gui.tooltip;

import org.leodreamer.sftcore.SFTCore;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.FormattedCharSequence;

import org.joml.Matrix4f;

import javax.annotation.ParametersAreNonnullByDefault;

import static org.leodreamer.sftcore.client.gui.tooltip.TooltipTheme.mix;

/** Submit the panel, atlas and text to the caller's buffers, without changing shader or blend state. */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
record TooltipGraphics(Font font, Matrix4f pose, MultiBufferSource.BufferSource buffers) {

    private static final int OUTLINE = 0xff080b13;
    private static final int SHEET_WIDTH = 128;
    private static final int SHEET_HEIGHT = 36;
    private static final RenderType SHEET = RenderType.text(SFTCore.id("textures/gui/tooltip.png"));
    static final int STAMP_SIZE = 16;

    private void frame(int x, int y, int w, int h, TooltipTheme theme, int fill) {
        int innerX = x + 1;
        int innerWidth = w - 2;
        rect(x + 2, y + 3, w - 1, h - 2, 0x79070912);
        rect(innerX, y, innerWidth, h, OUTLINE);
        rect(x, y + 1, w, h - 2, OUTLINE);
        rect(innerX, y + 1, innerWidth, h - 2, theme.border);
        rect(innerX, y + 1, 1, h - 3, theme.highlight);
        rect(x + 2, y + 2, w - 4, h - 4, fill);
        rect(x + 2, y + h - 3, w - 4, 1, mix(fill, OUTLINE, .34f));
    }

    void panel(int x, int y, int w, int h, int header, TooltipStyle style) {
        var theme = style.theme();
        int color = style.accent();
        int face = style.tier().isEmpty() ? mix(theme.background, color, .22f) : TooltipTheme.tierBackground(color);
        frame(x, y, w, h, theme, theme.background);
        int innerX = x + 1;
        int innerWidth = w - 2;
        // All header bands meet the outer outline. Only the body has a recessed side bevel.
        rect(innerX, y + 1, innerWidth, 1, mix(face, color, .14f));
        rect(innerX, y + 2, innerWidth, 1, mix(face, color, .15f));
        rect(innerX, y + 3, innerWidth, header - 5, face);
        rect(innerX, y + header - 2, innerWidth, 1, mix(face, color, .36f));
        rect(innerX, y + header - 1, innerWidth, 1, OUTLINE);
    }

    void tier(int right, int y, String label, int color) {
        int width = Math.max(22, font.width(label) + 7);
        int x = right - width;
        rect(x, y, width, 13, OUTLINE);
        rect(x + 1, y + 1, width - 2, 11, mix(color, OUTLINE, .32f));
        rect(x + 2, y + 2, width - 4, 9, mix(OUTLINE, color, .09f));
        rect(x + 1, y + 1, width - 2, 1, color);
        font.drawInBatch(
            label, x + (width - font.width(label)) / 2f, y + 3, color, true, pose, buffers,
            Font.DisplayMode.NORMAL, 0, LightTexture.FULL_BRIGHT
        );
    }

    void rect(int x, int y, int w, int h, int color) {
        if (w <= 0 || h <= 0) {
            return;
        }
        var target = buffers.getBuffer(RenderType.gui());
        target.addVertex(pose, x, y, 0).setColor(color);
        target.addVertex(pose, x, y + h, 0).setColor(color);
        target.addVertex(pose, x + w, y + h, 0).setColor(color);
        target.addVertex(pose, x + w, y, 0).setColor(color);
    }

    void icon(TooltipIcon icon, int x, int y, int tint) {
        sprite(x, y, 9, 9, icon.u, icon.v, tint);
    }

    void stamp(int right, int bottom, TooltipTheme theme) {
        sprite(
            right - STAMP_SIZE, bottom - STAMP_SIZE, STAMP_SIZE, STAMP_SIZE, theme.stampU, 20,
            theme.watermark
        );
    }

    void stripes(int x, int y, int color) {
        sprite(x, y, 14, 6, 64, 22, color);
    }

    void gridRow(int left, int right, int y) {
        for (int end = right; end > left; end -= 63) {
            int width = Math.min(end - left, 63);
            sprite(end - width, y, width, 1, SHEET_WIDTH - width, 20, 0xff24374a);
        }
    }

    private void sprite(int x, int y, int w, int h, int u, int v, int color) {
        float u0 = (float) u / SHEET_WIDTH;
        float v0 = (float) v / SHEET_HEIGHT;
        float u1 = (float) (u + w) / SHEET_WIDTH;
        float v1 = (float) (v + h) / SHEET_HEIGHT;
        var target = buffers.getBuffer(SHEET);
        target.addVertex(pose, x, y, 0).setColor(color).setUv(u0, v0).setLight(LightTexture.FULL_BRIGHT);
        target.addVertex(pose, x, y + h, 0).setColor(color).setUv(u0, v1).setLight(LightTexture.FULL_BRIGHT);
        target.addVertex(pose, x + w, y + h, 0).setColor(color).setUv(u1, v1).setLight(LightTexture.FULL_BRIGHT);
        target.addVertex(pose, x + w, y, 0).setColor(color).setUv(u1, v0).setLight(LightTexture.FULL_BRIGHT);
    }

    void text(FormattedCharSequence text, int x, int y, int color) {
        font.drawInBatch(text, x, y, color, true, pose, buffers, Font.DisplayMode.NORMAL, 0, LightTexture.FULL_BRIGHT);
    }
}
