package org.leodreamer.sftcore.api.gui.magnetic;

import org.leodreamer.sftcore.SFTCore;

import com.gregtechceu.gtceu.api.recipe.gui.GTRecipeTypeUILayout.ProgressWidgetSupplier;
import com.gregtechceu.gtceu.api.recipe.gui.ProgressBarTextureSet;

import net.minecraft.resources.ResourceLocation;

import brachy.modularui.drawable.ColorType;
import brachy.modularui.drawable.UITexture;
import brachy.modularui.drawable.progress.ProgressDrawable.Direction;
import brachy.modularui.widget.Widget;

public final class MagneticRecipeUI {

    private static final String PATH = "textures/gui/progress_bar/progress_bar_";
    private static final ResourceLocation PLATES = SFTCore.id(PATH + "demagnetization.png");
    private static final int WIDTH = 84;
    private static final int HEIGHT = 36;
    private static final int FRAMES = 24;

    public static final ProgressBarTextureSet LEVITATION = icon("levitation");
    public static final ProgressBarTextureSet ZONE_REFINING = icon("zone_refining");

    // Follow GT's simulated JEI progress and the real machine's progress with the same two strokes.
    public static final ProgressWidgetSupplier POLES = (layout, progress, machine) -> new Widget<>()
        .size(WIDTH, HEIGHT)
        .background((context, x, y, w, h, theme) -> {
            int frame = Math.clamp((int) (progress.getDoubleValue() * FRAMES), 0, FRAMES - 1);
            context.getGraphics().blit(PLATES, 0, 0, 0, frame * HEIGHT, WIDTH, HEIGHT, WIDTH, HEIGHT * FRAMES);
        });

    private MagneticRecipeUI() {}

    private static ProgressBarTextureSet icon(String name) {
        var texture = new UITexture.Builder().location(SFTCore.MOD_ID, PATH + name + ".png")
            .imageSize(20, 40).colorType(ColorType.DEFAULT).build();
        return new ProgressBarTextureSet(20, Direction.UP, texture);
    }
}
