package org.leodreamer.sftcore.client.gui.recipe;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.api.recipe.RecipeTitle;
import org.leodreamer.sftcore.client.gui.FittedText;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;

import javax.annotation.ParametersAreNonnullByDefault;

import static org.leodreamer.sftcore.client.gui.recipe.RecipePalette.*;

/** Pixel coordinates in this class are relative to the current ModularUI widget. */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
final class RecipeGraphics {

    private static final ResourceLocation SHEET = SFTCore.id("textures/gui/recipe_panel.png");
    private static final int SHEET_WIDTH = 128;
    private static final int SHEET_HEIGHT = 32;
    static final int INSET = 4;
    static final int DEPTH = 3;
    static final int BUTTON_WIDTH = 27;
    static final int BUTTON_HEIGHT = 15;

    private RecipeGraphics() {}

    enum Icon {

        TIME(0),
        ENERGY(10),
        POWER(20),
        HEAT(30),
        CLEAN(40),
        SPEED(50),
        STRESS(60),
        COMPUTE(70),
        INFO(80);

        private final int u;

        Icon(int u) {
            this.u = u;
        }

        void draw(GuiGraphics graphics, int y) {
            graphics.blit(SHEET, 0, y, u, 0, 9, 9, SHEET_WIDTH, SHEET_HEIGHT);
        }
    }

    static void frame(GuiGraphics graphics, int width, int height) {
        graphics.fill(0, 0, width, height, OUTLINE);
        graphics.fill(1, height - 1 - DEPTH, width - 1, height - 1, 0xff878fa5);
        bevel(graphics, 1, 1, width - 2, height - DEPTH - 2, 0xffd6d7df, 0xfff2f2f2, 0xffa0a5bb);
    }

    static void tray(GuiGraphics graphics, int top, int width, int height, RecipePalette colors) {
        bevel(graphics, INSET, top, width - INSET * 2, height, colors.tray, 0xff696d88, 0xfff4f4f7);
        graphics.fill(INSET + 1, top + 1, width - INSET - 1, top + 2, colors.trayShade);
    }

    static void header(
        GuiGraphics graphics, int width, int height, RecipeTitle.Category category, RecipePalette colors
    ) {
        bevel(graphics, INSET, INSET, width - INSET * 2, height, colors.header, 0xff696d88, colors.highlight);
        graphics.fill(INSET + 1, INSET + 1, width - INSET - 1, INSET + 2, colors.shadow);
        int u = switch (category) {
            case CIRCUIT -> 0;
            case CHEMISTRY -> 10;
            case PROCESSING -> 20;
            case HEATING -> 30;
        };
        int center = INSET + height / 2 - 1;
        tint(graphics, colors.ink);
        graphics.blit(SHEET, INSET + 5, center - 4, u, 10, 9, 9, SHEET_WIDTH, SHEET_HEIGHT);
        tint(graphics, colors.stripes);
        graphics.blit(SHEET, width - INSET - 19, center - 3, 40, 10, 14, 6, SHEET_WIDTH, SHEET_HEIGHT);
        graphics.setColor(1, 1, 1, 1);
    }

    private static void tint(GuiGraphics graphics, int rgb) {
        graphics.setColor(
            FastColor.ARGB32.red(rgb) / 255f, FastColor.ARGB32.green(rgb) / 255f,
            FastColor.ARGB32.blue(rgb) / 255f, 1
        );
    }

    static void voltage(GuiGraphics graphics, RecipePalette colors, FittedText tier, boolean hovered) {
        graphics.fill(0, 0, BUTTON_WIDTH, BUTTON_HEIGHT, hovered ? 0xffffffff : OUTLINE);
        graphics.fill(1, 1, BUTTON_WIDTH - 1, BUTTON_HEIGHT - 1, colors.buttonBase);
        bevel(
            graphics, 1, 1, BUTTON_WIDTH - 2, BUTTON_HEIGHT - 4,
            hovered ? colors.buttonLight : colors.button, colors.buttonLight, colors.buttonShade
        );
        tier.draw(graphics, (BUTTON_WIDTH - tier.width()) / 2, 3, 0xff242334, BUTTON_WIDTH - 4);
    }

    static void generator(GuiGraphics graphics, RecipePalette colors, FittedText tier) {
        bevel(graphics, 0, 1, BUTTON_WIDTH, BUTTON_HEIGHT - 2, colors.header, colors.shadow, colors.highlight);
        tier.draw(graphics, (BUTTON_WIDTH - tier.width()) / 2, 4, colors.ink, BUTTON_WIDTH - 4);
    }

    static void dots(GuiGraphics graphics, int start, int end) {
        int width = Math.min(SHEET_WIDTH, end - start);
        if (width > 0) {
            graphics.blit(SHEET, end - width, 6, SHEET_WIDTH - width, 20, width, 1, SHEET_WIDTH, SHEET_HEIGHT);
        }
    }

    static void divider(GuiGraphics graphics, int width) {
        graphics.fill(-1, 3, width + 1, 4, 0xffa0a4b8);
        graphics.fill(-1, 4, width + 1, 5, LIGHT);
    }

    private static void bevel(GuiGraphics graphics, int x, int y, int w, int h, int face, int top, int bottom) {
        graphics.fill(x, y, x + w, y + h, bottom);
        graphics.fill(x, y, x + w - 1, y + h - 1, top);
        graphics.fill(x + 1, y + 1, x + w - 1, y + h - 1, face);
    }
}
