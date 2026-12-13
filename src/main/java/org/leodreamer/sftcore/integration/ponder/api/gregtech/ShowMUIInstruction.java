package org.leodreamer.sftcore.integration.ponder.api.gregtech;

import org.leodreamer.sftcore.SFTCore;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import brachy.modularui.screen.EmbedHandler;
import brachy.modularui.screen.ModularPanel;
import brachy.modularui.screen.ModularScreen;
import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.level.PonderLevel;
import net.createmod.ponder.foundation.PonderScene;
import net.createmod.ponder.foundation.element.AnimatedOverlayElementBase;
import net.createmod.ponder.foundation.element.TextWindowElement;
import net.createmod.ponder.foundation.instruction.FadeInOutInstruction;
import net.createmod.ponder.foundation.ui.PonderUI;
import org.jetbrains.annotations.Nullable;

import java.util.function.IntSupplier;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class ShowMUIInstruction extends FadeInOutInstruction {

    private final Vec3 anchor;
    private final PanelFactory panel;
    private Window window;

    public ShowMUIInstruction(Vec3 anchor, int duration, PanelFactory panel) {
        super(duration);
        this.anchor = anchor;
        this.panel = panel;
    }

    /**
     * A provider for {@link ModularPanel} instances to be displayed in Ponder.
     */
    @FunctionalInterface
    public interface PanelFactory {

        @Nullable
        ModularPanel<?> build(PonderLevel level, IntSupplier tick);
    }

    @Override
    protected void show(PonderScene scene) {
        window = new Window();
        scene.addElement(window);
    }

    @Override
    protected void hide(PonderScene scene) {
        window.setVisible(false);
    }

    @Override
    protected void applyFade(PonderScene scene, float fade) {
        window.setFade(fade);
    }

    private class Window extends AnimatedOverlayElementBase {

        private ModularScreen embed;
        private boolean hasCaption;

        @Override
        public void render(PonderScene scene, PonderUI screen, GuiGraphics graphics, float partialTicks, float fade) {
            if (fade <= 0) {
                return;
            }
            if (embed == null) {
                // Ponder decrements remainingTicks before rendering the first frame (scene tick zero).
                var content = panel.build(scene.getWorld(), () -> totalTicks - remainingTicks - 1);
                if (content == null) {
                    setVisible(false);
                    return;
                }
                embed = ModularScreen.createEmbed(SFTCore.MOD_ID, content);
                // Keep the same lane when the caption fades before the panel.
                scene.forEachVisible(TextWindowElement.class, text -> hasCaption = true);
            }
            var pos = scene.getTransform().sceneToScreen(anchor, partialTicks);
            int width = EmbedHandler.getEmbedWidth(embed);
            int height = EmbedHandler.getEmbedHeight(embed);
            // Ponder's unanchored captions start at 5/8 of the screen width minus 10 px.
            int right = hasCaption ? screen.width * 5 / 8 - 20 : screen.width - 6;
            // Large editors must fit beside the caption and above the playback controls.
            float scale = Math.min(1f, Math.min((right - 6f) / width, (screen.height - 68f) / height));
            int halfWidth = Math.round(width * scale / 2);
            int center = Mth.clamp(Math.round(pos.x), 6 + halfWidth, right - halfWidth);
            // DOWN places the box 10 px above its tip. Leave space for the border and navigation bar.
            int y = Mth.clamp(Math.round(pos.y - 8 * (1 - fade)), Math.round(height * scale) + 16, screen.height - 52);
            var pose = graphics.pose();
            pose.pushPose();
            pose.translate(center, y, 400);
            pose.scale(scale, scale, 1);
            PonderUI.renderSpeechBox(graphics, 0, 0, width, height, false, Pointing.DOWN, true);
            pose.translate(0, 0, 101);
            EmbedHandler.drawEmbed(embed, graphics, -1, -1, partialTicks);
            pose.popPose();
        }
    }
}
