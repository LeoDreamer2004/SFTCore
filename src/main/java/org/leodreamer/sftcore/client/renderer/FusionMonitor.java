package org.leodreamer.sftcore.client.renderer;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.common.machine.multiblock.LargeFusionReactorMachine;
import org.leodreamer.sftcore.common.machine.multiblock.LargeFusionReactorMachine.DisplayPhase;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;

import org.joml.Matrix4f;

import javax.annotation.ParametersAreNonnullByDefault;

/** One 112 by 64 pixel surface, seen from the front of the controller. */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
final class FusionMonitor extends MachineMonitor {

    private static final RenderType SCREEN = RenderType.text(SFTCore.id("textures/overlay/fusion_monitor.png"));
    private static final int WIDTH = 112;
    private static final int HEIGHT = 64;
    private static final int FRAMES = 10;
    // One column per module tier: idle, completed, then the heating and running strips.
    private static final int SPRITES = HEIGHT * (2 + 2 * FRAMES);
    private static final int[] INK = { 0xb6fbff, 0xffd5cc, 0xffcfff };
    private static final int[] ACCENT = { 0x22dfd4, 0xff6367, 0xff70fc };

    private FusionMonitor(MultiBufferSource buffers, Matrix4f transform) {
        super(buffers.getBuffer(SCREEN), transform, -3.5f, 4.5f, 0);
    }

    static int frame(long gameTime) {
        return (int) (gameTime / 4 % FRAMES);
    }

    static void draw(
        MultiBufferSource buffers, Matrix4f transform, LargeFusionReactorMachine reactor, int frame
    ) {
        var monitor = new FusionMonitor(buffers, transform);
        int column = reactor.getExpansionTier() - 1;
        var phase = reactor.getDisplayPhase();
        int row = switch (phase) {
            case IDLE -> 0;
            case END -> 1;
            case HEAT -> 2 + frame;
            case RUN -> 2 + FRAMES + frame;
        };
        monitor.blit(0, 0, WIDTH, HEIGHT, WIDTH * column, HEIGHT * row, 0xffffff, 0);
        int percent = reactor.getDisplayPercent();
        if (phase == DisplayPhase.HEAT) {
            monitor.number(percent, 0xffdf8b, 0xffb037);
            monitor.ignition(percent);
        } else if (phase == DisplayPhase.RUN) {
            monitor.number(percent, INK[column], ACCENT[column]);
        }
    }

    private void number(int percent, int ink, int accent) {
        boolean tens = percent >= 10;
        if (tens) {
            glyph(53, percent / 10, ink);
        }
        glyph(tens ? 71 : 61, percent % 10, ink);
        glyph(tens ? 91 : 83, 11, accent);
    }

    private void glyph(int x, int glyph, int color) {
        blit(x, 19, 16, 26, glyph * 16, SPRITES, color, 0.001f);
    }

    private void ignition(int percent) {
        if (percent == 0) {
            return;
        }
        // Each 5% cell has four lit pixels followed by a gap.
        int cells = (percent - 1) / 5;
        int width = cells * 5 + Math.round((percent - cells * 5) * 0.8f);
        blit(6, 50, width, 6, 192, SPRITES, 0xffffff, 0.001f);
        blit(6 + width - 1, 50, 1, 6, 292, SPRITES, 0xffffff, 0.002f);
        int reach = Math.round(14 * percent / 100f);
        if (reach > 0) {
            blit(12, 22, reach, 19, 192, SPRITES + 8, 0xffffff, 0.001f);
            blit(41 - reach, 22, reach, 19, 221 - reach, SPRITES + 8, 0xffffff, 0.001f);
        }
    }

    private void blit(int x, int y, int w, int h, int u, int v, int color, float z) {
        quad(x, y, w, h, u / 336f, v / 1440f, (u + w) / 336f, (v + h) / 1440f, color, z);
    }
}
