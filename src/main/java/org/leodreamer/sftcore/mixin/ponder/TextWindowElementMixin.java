package org.leodreamer.sftcore.mixin.ponder;

import org.leodreamer.sftcore.SFTCore;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.Minecraft;
import net.minecraft.client.StringSplitter;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;

import com.ibm.icu.text.BreakIterator;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import net.createmod.ponder.foundation.PonderScene;
import net.createmod.ponder.foundation.element.TextWindowElement;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(value = TextWindowElement.class, remap = false)
public abstract class TextWindowElementMixin {

    @Unique
    private int sftcore$width;
    @Unique
    private List<FormattedText> sftcore$lines = List.of();

    @WrapOperation(
        method = "render", at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/StringSplitter;splitLines(Ljava/lang/String;ILnet/minecraft/network/chat/Style;)Ljava/util/List;"
        )
    )
    private List<FormattedText> sftcore$wrapChinese(
        StringSplitter splitter, String content, int maxWidth, Style style, Operation<List<FormattedText>> original,
        @Local(argsOnly = true) PonderScene scene, @Share("lineCount") LocalIntRef lineCount
    ) {
        if (
            !SFTCore.MOD_ID.equals(scene.getNamespace()) ||
                !"zh_cn".equals(Minecraft.getInstance().getLanguageManager().getSelected()) ||
                maxWidth <= 0 || content.indexOf('\n') >= 0 || content.indexOf('§') >= 0
        ) {
            return original.call(splitter, content, maxWidth, style);
        }

        // Ponder bakes the text once per element, but the available width changes with the camera.
        if (maxWidth != sftcore$width) {
            sftcore$lines = sftcore$splitLines(splitter, content, maxWidth, style);
            sftcore$width = maxWidth;
        }
        lineCount.set(sftcore$lines.size());
        return sftcore$lines;
    }

    @Unique
    private static List<FormattedText> sftcore$splitLines(
        StringSplitter splitter, String text, int width, Style style
    ) {
        var breaks = BreakIterator.getLineInstance(Locale.SIMPLIFIED_CHINESE);
        // Keep units like EU/t intact without changing the rendered text or its indices.
        breaks.setText(text.replace('/', '\u2060'));
        var lines = new ArrayList<FormattedText>();
        int start = 0;
        while (start < text.length()) {
            int fit = start + splitter.plainIndexAtWidth(text.substring(start), width, style);
            if (fit == start) {
                fit = text.offsetByCodePoints(start, 1);
            }
            int end = fit == text.length() ? fit : breaks.preceding(fit + 1);
            if (end <= start) {
                end = fit;
            }
            lines.add(FormattedText.of(text.substring(start, end), style));
            start = end;
        }
        return lines;
    }

    @WrapOperation(
        method = "render", at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/Font;wordWrapHeight(Ljava/lang/String;I)I"
        )
    )
    private int sftcore$boxHeight(
        Font font, String text, int maxWidth, Operation<Integer> original, @Share("lineCount") LocalIntRef lineCount
    ) {
        return lineCount.get() > 0 ? lineCount.get() * font.lineHeight : original.call(font, text, maxWidth);
    }
}
