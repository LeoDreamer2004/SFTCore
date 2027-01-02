package org.leodreamer.sftcore.integration.ponder.scene.gregtech.uiv;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.common.dimension.space.SpaceDestination;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

import com.mojang.blaze3d.systems.RenderSystem;
import net.createmod.ponder.foundation.PonderScene;
import net.createmod.ponder.foundation.element.AnimatedOverlayElementBase;
import net.createmod.ponder.foundation.instruction.FadeInOutInstruction;
import net.createmod.ponder.foundation.ui.PonderUI;

import java.util.List;

/** A short cutaway on the Ponder timeline. The two world sections change behind the star field. */
final class SpaceTransit extends FadeInOutInstruction {

    private static final int FLIGHT_TICKS = 48;
    private static final ResourceLocation STARS = texture("common/deep_field");
    private static final List<ResourceLocation> EARTH = List.of(
        texture("orbit/surface"), texture("orbit/clouds"), texture("orbit/terminator"),
        texture("orbit/city_lights"), texture("orbit/airglow")
    );
    private static final ResourceLocation BANDS = texture("europa/jupiter_bands");
    private static final ResourceLocation SHADE = texture("europa/jupiter_shade");
    private final boolean europa;
    private final Component destination;
    private Passage passage;

    SpaceTransit(SpaceDestination target) {
        super(FLIGHT_TICKS);
        europa = target == SpaceDestination.EUROPA;
        destination = Component.translatable(target.dimension().location().toLanguageKey("dimension"));
    }

    private static ResourceLocation texture(String path) {
        return SFTCore.id("textures/environment/" + path + ".png");
    }

    @Override
    protected void show(PonderScene scene) {
        passage = new Passage();
        scene.addElement(passage);
    }

    @Override
    protected void hide(PonderScene scene) {
        passage.setVisible(false);
    }

    @Override
    protected void applyFade(PonderScene scene, float fade) {
        passage.setFade(fade);
    }

    private final class Passage extends AnimatedOverlayElementBase {

        @Override
        public void render(PonderScene scene, PonderUI screen, GuiGraphics graphics, float partialTicks, float fade) {
            if (fade <= 0) {
                return;
            }
            float t = Mth.clamp((totalTicks - remainingTicks - fadeTime + partialTicks) / FLIGHT_TICKS, 0, 1);
            float progress = t * t * (3 - 2 * t);
            int w = graphics.guiWidth();
            int h = graphics.guiHeight();
            int top = h / 6;
            int bottom = h - top;
            var pose = graphics.pose();
            pose.pushPose();
            pose.translate(0, 0, 410);
            graphics.enableScissor(0, top, w, bottom);
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            graphics.setColor(1, 1, 1, fade);
            int sky = Math.max(w, h * 2);
            graphics.blit(STARS, 0, 0, w, h, 160 * progress, 128, 3600, 3600 * h / sky, 4096, 2048);
            int width = Math.round(w * (1.5f - .35f * progress));
            int horizon = Math.round(h * (.48f + (europa ? .45f : .15f) * progress));
            for (var layer : EARTH) {
                graphics.blit(layer, (w - width) / 2, horizon - width / 6, width, width / 2, 0, 0, 2, 1, 2, 1);
            }
            if (europa) {
                int size = Math.round(h * (.15f + .32f * progress));
                int x = (int) (w * (1.04f - .30f * progress)) - size / 2;
                int y = h / 2 - size / 2;
                graphics.blit(BANDS, x, y, size, size, 22 + 6 * progress, 0, 24, 24, 96, 24);
                graphics.blit(SHADE, x, y, size, size, 0, 0, 24, 24, 24, 24);
            }
            graphics.setColor(1, 1, 1, 1);
            RenderSystem.disableBlend();
            var client = Minecraft.getInstance();
            for (int i = 10; i >= 0; i--) {
                float f = Math.max(0, progress - .014f * i);
                int x = Math.round(w * (.18f + .32f * f));
                int y = Math.round(h * (.57f - .07f * f - .21f * Mth.sin(f * Mth.PI)));
                int alpha = Math.round(fade * (255 - i * 23));
                if (i == 0 && client.player != null) {
                    graphics.fill(x - 7, y - 7, x + 7, y + 7, (alpha << 24) | 0x72DFFF);
                    graphics.setColor(1, 1, 1, fade);
                    RenderSystem.enableBlend();
                    PlayerFaceRenderer.draw(graphics, client.player.getSkin(), x - 6, y - 6, 12);
                    graphics.setColor(1, 1, 1, 1);
                    break;
                }
                graphics.fill(x - 3, y - 3, x + 3, y + 3, (alpha / 5 << 24) | 0x72DFFF);
                graphics.fill(x - 1, y - 1, x + 1, y + 1, (alpha << 24) | 0xD5FAFF);
            }
            if (progress > .5f) {
                int alpha = Math.round(255 * fade * Math.min(1, (progress - .5f) * 4));
                if (alpha > 3) {
                    graphics.drawCenteredString(
                        client.font, destination, w / 2, h / 2 + 12, (alpha << 24) | 0xFFFFFF
                    );
                }
            }
            graphics.disableScissor();
            pose.popPose();
        }
    }
}
