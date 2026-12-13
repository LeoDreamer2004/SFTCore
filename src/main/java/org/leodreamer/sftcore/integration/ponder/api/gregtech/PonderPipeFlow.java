package org.leodreamer.sftcore.integration.ponder.api.gregtech;

import org.leodreamer.sftcore.integration.ponder.api.SFTSceneBuilder;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import brachy.modularui.drawable.GuiDraw;
import net.createmod.catnip.gui.element.ScreenElement;
import net.createmod.ponder.foundation.PonderScene;
import net.createmod.ponder.foundation.element.AnimatedOverlayElementBase;
import net.createmod.ponder.foundation.instruction.FadeInOutInstruction;
import net.createmod.ponder.foundation.ui.PonderUI;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

/** Follow the pipe in world space while keeping the transported stack readable at any camera angle. */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public record PonderPipeFlow(List<Vec3> path, int ticksPerSegment) {

    public PonderPipeFlow(List<Vec3> path) {
        this(path, 6);
    }

    public int ticks() {
        return (path.size() - 1) * ticksPerSegment;
    }

    public void send(SFTSceneBuilder scene, ItemStack stack) {
        scene.addInstruction(new Transfer(SFTSceneBuilder.countedItem(stack)));
    }

    public void send(SFTSceneBuilder scene, FluidStack fluid) {
        scene.addInstruction(
            new Transfer((graphics, x, y) -> GuiDraw.drawFluidTexture(graphics, fluid, x, y, 16, 16, 0))
        );
    }

    private class Transfer extends FadeInOutInstruction {

        private final ScreenElement icon;
        private Marker marker;

        private Transfer(ScreenElement icon) {
            super(ticks());
            this.icon = icon;
        }

        @Override
        protected void show(PonderScene scene) {
            marker = new Marker();
            scene.addElement(marker);
        }

        @Override
        protected void hide(PonderScene scene) {
            marker.setVisible(false);
        }

        @Override
        protected void applyFade(PonderScene scene, float fade) {
            marker.setFade(fade);
        }

        private class Marker extends AnimatedOverlayElementBase {

            @Override
            public void render(
                PonderScene scene, PonderUI screen, GuiGraphics graphics, float partialTicks, float fade
            ) {
                if (fade <= 0) {
                    return;
                }
                float time = totalTicks - remainingTicks - fadeTime - 1 + partialTicks;
                float distance = Math.clamp(time, 0, ticks()) / ticksPerSegment;
                int index = Math.min((int) distance, path.size() - 2);
                var point = path.get(index).lerp(path.get(index + 1), distance - index);
                var pos = scene.getTransform().sceneToScreen(point, partialTicks);
                var pose = graphics.pose();
                pose.pushPose();
                pose.translate(pos.x, pos.y, 400);
                pose.scale(fade, fade, 1);
                graphics.fill(-10, -10, 10, 10, 0xB0202030);
                icon.render(graphics, -8, -8);
                pose.popPose();
            }
        }
    }
}
