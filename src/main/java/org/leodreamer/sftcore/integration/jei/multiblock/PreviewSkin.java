package org.leodreamer.sftcore.integration.jei.multiblock;

import org.leodreamer.sftcore.client.gui.FittedText;

import com.gregtechceu.gtceu.GTCEu;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import com.mojang.blaze3d.systems.RenderSystem;

import javax.annotation.ParametersAreNonnullByDefault;

import static org.leodreamer.sftcore.integration.jei.multiblock.StructurePreview.WIDTH;

/** All dimensions are in JEI's logical pixels. Take the slots, controls and emblem from the active GTM pack. */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
final class PreviewSkin {

    private static final ResourceLocation LOGO = texture("icon/gregtech_logo");
    private static final ResourceLocation SLOT = texture("base/slot");
    private static final ResourceLocation BUTTON = texture("widget/button");
    private static final ResourceLocation LEFT = texture("widget/left");
    private static final ResourceLocation RIGHT = texture("widget/right");
    private static final ResourceLocation SLIDER = texture("widget/slider");
    private static final ResourceLocation TRACK = texture("widget/slider_background_row");
    static final ScreenRectangle CONTROLLER_ICON = new ScreenRectangle(6, 5, 10, 10);
    static final int INK = 0xFF30354C;
    static final int LIGHT = 0xFFF2F2F7;
    static final int SHADOW = 0xFF696D88;
    static final int EDGE = 0xFF413F54;

    private PreviewSkin() {}

    private static ResourceLocation texture(String path) {
        return GTCEu.id("textures/gui/" + path + ".png");
    }

    private static void sprite(GuiGraphics g, ResourceLocation image, int x, int y, int w, int h) {
        g.blit(image, x, y, w, h, 0, 0, 1, 1, 1, 1);
    }

    static void bevel(GuiGraphics g, int x, int y, int w, int h, int face, int top, int bottom) {
        g.fill(x, y, x + w, y + h, bottom);
        g.fill(x, y, x + w - 1, y + h - 1, top);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, face);
    }

    static void background(GuiGraphics g, ItemStack controller, FittedText title, int footerTop) {
        bevel(g, 3, 3, WIDTH - 6, 14, 0xFFB4F4F8, SHADOW, 0xFFEAFFFF);
        g.fill(4, 4, WIDTH - 4, 5, 0xFF80C9D1);
        title.draw(g, 19, 6, 0xFF20515E, WIDTH - 49);
        var pose = g.pose();
        pose.pushPose();
        pose.translate(CONTROLLER_ICON.left(), CONTROLLER_ICON.top(), 0);
        pose.scale(CONTROLLER_ICON.width() / 16f, CONTROLLER_ICON.height() / 16f, 1);
        g.renderFakeItem(controller, 0, 0);
        pose.popPose();
        // Deliberately sample only the top of the large logo, without stretching it into the title bar.
        RenderSystem.enableBlend();
        g.setColor(1, 1, 1, 0.42f);
        g.blit(LOGO, WIDTH - 25, 5, 19, 11, 0, 0, 19, 11, 19, 19);
        g.setColor(1, 1, 1, 1);
        RenderSystem.disableBlend();
        g.fill(3, 19, WIDTH - 3, footerTop - 2, EDGE);
        bevel(g, 4, 20, WIDTH - 8, footerTop - 23, 0xFF414156, 0xFF858CA5, LIGHT);
        g.fill(3, footerTop, WIDTH - 3, footerTop + 14, EDGE);
        bevel(g, 4, footerTop + 1, WIDTH - 8, 12, 0xFFB6BACC, LIGHT, 0xFF878FA5);
    }

    static void panel(GuiGraphics g, int x, int y, int width, int height) {
        g.fill(x, y, x + width + 1, y + height + 1, 0x880E1326);
        bevel(g, x, y, width, height, 0xFFCBCCD4, LIGHT, SHADOW);
    }

    static void slot(GuiGraphics g, int x, int y, int size, boolean selected, boolean hovered) {
        sprite(g, SLOT, x, y, size, size);
        if (selected || hovered) {
            g.renderOutline(x, y, size, size, hovered ? 0xFFFFFFFF : 0xFF7CE6F5);
            g.fill(x + 1, y + 1, x + size - 1, y + size - 1, hovered ? 0x70FFFFFF : 0x5080EAFF);
        }
    }

    static void tab(GuiGraphics g, int x, int y, int w, int h, boolean selected, boolean hovered) {
        g.fill(x, y, x + w, y + h, selected ? 0xFF865F2D : EDGE);
        if (selected) {
            bevel(g, x + 1, y + 1, w - 2, h - 2, 0xFFFFDC91, 0xFFFFF4D0, 0xFFC78B36);
        } else {
            bevel(g, x + 1, y + 1, w - 2, h - 2, 0xFF9CA1B6, 0xFFD7D9E4, SHADOW);
        }
        if (hovered) {
            g.renderOutline(x, y, w, h, 0xFFFFFFFF);
        }
    }

    static void button(GuiGraphics g, int x, int y, int w, int h, boolean enabled, boolean hovered) {
        if (enabled) {
            sprite(g, BUTTON, x, y, w, h);
            if (hovered) {
                g.renderOutline(x, y, w, h, 0xFFFFFFFF);
            }
        } else {
            bevel(g, x, y, w, h, SHADOW, EDGE, 0xFFDFE1EC);
        }
    }

    static void arrow(GuiGraphics g, int x, int y, boolean right, boolean enabled, boolean hovered) {
        button(g, x, y, 11, 10, enabled, hovered);
        sprite(g, right ? RIGHT : LEFT, x + 2, y + 1, 7, 8);
        if (!enabled) {
            g.fill(x + 1, y + 1, x + 10, y + 9, 0xAB696D88);
        }
    }

    static void slider(GuiGraphics g, int left, int right, int layer, int count, boolean hovered) {
        sprite(g, TRACK, left - 1, 2, right - left + 2, 10);
        int x = left + Math.round((right - left) * (float) layer / count);
        if (right - left >= count * 2) {
            for (int i = 1; i <= count; i++) {
                int mark = left + Math.round((right - left) * (float) i / count);
                g.fill(mark, 9, mark + 1, 10, 0xFF777D97);
            }
        }
        if (hovered) {
            g.fill(x - 2, 2, x + 3, 12, 0x90E6FCFF);
        }
        sprite(g, SLIDER, x - 2, 2, 5, 10);
    }

    static void label(GuiGraphics g, String text, int x, int y, float scale) {
        var font = Minecraft.getInstance().font;
        var pose = g.pose();
        pose.pushPose();
        pose.translate(x - font.width(text) * scale / 2, y - 4 * scale, 0);
        pose.scale(scale, scale, 1);
        g.drawString(font, text, 0, 0, INK, false);
        pose.popPose();
    }

    static void count(GuiGraphics g, int count, int right, int bottom) {
        if (count <= 1) {
            return;
        }
        var font = Minecraft.getInstance().font;
        String text = Integer.toString(count);
        float scale = Math.min(0.82f, 14f / font.width(text));
        var pose = g.pose();
        pose.pushPose();
        pose.translate(right, bottom, 200);
        pose.scale(scale, scale, 1);
        g.drawString(font, text, -font.width(text), -8, 0xFFFFFFFF, true);
        pose.popPose();
    }
}
