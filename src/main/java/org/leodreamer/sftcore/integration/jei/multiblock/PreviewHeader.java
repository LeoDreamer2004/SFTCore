package org.leodreamer.sftcore.integration.jei.multiblock;

import org.leodreamer.sftcore.client.gui.FittedText;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

import mezz.jei.api.gui.builder.ITooltipBuilder;

import static org.leodreamer.sftcore.integration.jei.multiblock.StructurePreview.WIDTH;

/** Only machines with alternatives replace the GT emblem with a stage selector. */
final class PreviewHeader {

    private final PreviewState state;
    private final PreviewPart[] icons;
    private final int step;
    private final int left;
    private FittedText title;

    PreviewHeader(PreviewState state) {
        this.state = state;
        icons = new PreviewPart[state.stages.size()];
        for (int i = 0; i < icons.length; i++) {
            icons[i] = new PreviewPart(state.stages.machine(i).getBlock().defaultBlockState());
        }
        step = state.stages.numbered() ? 21 : 15;
        left = WIDTH - 5 - step * icons.length;
        refresh();
    }

    void refresh() {
        title = FittedText.of(controller().name());
    }

    PreviewPart controller() {
        return icons[state.stage];
    }

    int indexAt(int x, int y) {
        return icons.length > 1 && x >= left && x < WIDTH - 5 && y >= 4 && y < 16 ? (x - left) / step : -1;
    }

    void tooltip(ITooltipBuilder tooltip, int index) {
        tooltip.add(
            state.stages.numbered() ? Component.translatable(StructureText.TIER, index + 1) :
                icons[index].name()
        );
        tooltip.add(
            Component.translatable(index == 0 ? StructureText.BASE : StructureText.ORDER_ADDED)
                .withStyle(ChatFormatting.GRAY)
        );
    }

    void draw(GuiGraphics g, int hovered) {
        icon(g, controller(), PreviewSkin.CONTROLLER_ICON.left());
        title.draw(g, 19, 6, 0xFF20515E, icons.length == 1 ? WIDTH - 49 : left - 22);
        if (icons.length == 1) {
            PreviewSkin.logo(g);
            return;
        }
        for (int i = 0; i < icons.length; i++) {
            int x = left + i * step;
            PreviewSkin.tab(g, x, 4, step - 1, 12, state.stage == i, hovered == i);
            if (state.stages.numbered()) {
                PreviewSkin.label(g, Integer.toString(i + 1), x + step / 2, 10, 1);
            } else {
                icon(g, icons[i], x + 2);
            }
        }
    }

    private static void icon(GuiGraphics g, PreviewPart icon, int x) {
        var pose = g.pose();
        pose.pushPose();
        pose.translate(x, 5, 0);
        pose.scale(10 / 16f, 10 / 16f, 1);
        icon.draw(g, 0, 0);
        pose.popPose();
    }
}
