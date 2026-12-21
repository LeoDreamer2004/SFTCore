package org.leodreamer.sftcore.integration.ae2.gui;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.integration.ae2.progress.ProcessingStatus.Cycle;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

import appeng.api.util.AEColor;

import java.util.List;

@DataGenScanned
public final class ProcessingOverlay {

    @RegisterLanguage("Batch: %1$d%% (%2$d/%3$d t)  Parallel: %4$d")
    private static final String BATCH = "sftcore.mixin.ae2.crafting.batch";

    private ProcessingOverlay() {}

    public static void draw(GuiGraphics graphics, int left, int top, int right, int bottom, List<Cycle> cycles) {
        int width = (int) Math.round((right - left) * batchProgress(cycles));
        if (width > 0) {
            graphics.fill(left, top, left + width, bottom, AEColor.GREEN.mediumVariant | 0x65000000);
        }
    }

    // Each parallel lane contributes its elapsed and total ticks, not a share of the entire CPU order.
    static double batchProgress(List<Cycle> cycles) {
        double progress = 0;
        double duration = 0;
        for (var cycle : cycles) {
            progress += (double) cycle.progress() * cycle.parallel();
            duration += (double) cycle.duration() * cycle.parallel();
        }
        return duration > 0 ? Mth.clamp(progress / duration, 0, 1) : 0;
    }

    public static void appendTooltip(List<Component> lines, List<Cycle> cycles) {
        for (var cycle : cycles) {
            lines.add(Component.translatable(cycle.machine()).withStyle(ChatFormatting.AQUA));
            if (cycle.duration() > 0) {
                long percent = Mth.clamp(100L * cycle.progress() / cycle.duration(), 0L, 100L);
                lines.add(
                    Component.translatable(BATCH, percent, cycle.progress(), cycle.duration(), cycle.parallel())
                        .withStyle(ChatFormatting.GRAY)
                );
            }
            cycle.reason().ifPresent(lines::add);
        }
    }
}
