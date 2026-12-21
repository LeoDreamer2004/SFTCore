package org.leodreamer.sftcore.client.gui;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.common.data.lang.SFTTooltipsBuilder;

import net.minecraft.ChatFormatting;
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
public final class ModifiedBySFTTooltip {

    private static final int CYCLE_MILLIS = 4000;

    private ModifiedBySFTTooltip() {}

    @SubscribeEvent
    public static void onTooltip(RenderTooltipEvent.GatherComponents event) {
        // Machine tooltips are cached at registration, so color only the line being drawn.
        var lines = event.getTooltipElements();
        for (int i = lines.size() - 1; i >= 0; i--) {
            if (
                lines.get(i).left().orElse(null) instanceof Component line &&
                    line.getContents() instanceof TranslatableContents text &&
                    SFTTooltipsBuilder.MODIFIED_BY_SFT.equals(text.getKey())
            ) {
                float hue = Math.floorMod(Util.getMillis(), CYCLE_MILLIS) / (float) CYCLE_MILLIS;
                int color = Mth.hsvToRgb(hue, 0.65f, 1.0f);
                // GTM gives the translated text an explicit gray color, overriding the parent's color.
                var colored = Component.literal(SFTTooltipsBuilder.BULLET)
                    .withColor(color)
                    .append(line.copy().withStyle(ChatFormatting.BOLD).withColor(color));
                lines.set(i, Either.left(colored));
                return;
            }
        }
    }
}
