package org.leodreamer.sftcore.client.gui;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.common.data.lang.SFTTooltipsBuilder;

import net.minecraft.Util;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.util.Mth;

import com.mojang.datafixers.util.Either;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderTooltipEvent;

@EventBusSubscriber(modid = SFTCore.MOD_ID, value = Dist.CLIENT)
public final class RainbowTooltip {

    private static final int CYCLE_MILLIS = 4000;

    private RainbowTooltip() {}

    @SubscribeEvent
    public static void onTooltip(RenderTooltipEvent.GatherComponents event) {
        var lines = event.getTooltipElements();
        int color = -1;
        for (int i = 0; i < lines.size(); i++) {
            if (
                !(lines.get(i).left().orElse(null) instanceof Component line) ||
                    !(line.getContents() instanceof TranslatableContents text) ||
                    !SFTTooltipsBuilder.isRainbow(text.getKey())
            ) {
                continue;
            }
            if (color == -1) {
                float hue = Math.floorMod(Util.getMillis(), CYCLE_MILLIS) / (float) CYCLE_MILLIS;
                color = Mth.hsvToRgb(hue, 0.65f, 1.0f);
            }
            lines.set(i, Either.left(line.copy().withColor(color)));
        }
    }
}
