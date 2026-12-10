package org.leodreamer.sftcore.util;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.utils.GTUtil;

import net.minecraft.ChatFormatting;
import net.minecraft.client.ComponentCollector;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;

import org.jetbrains.annotations.Nullable;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

public final class NumberFormatting {

    public static final DecimalFormat DECIMAL_FORMAT_1F = new DecimalFormat("#,##0.#");

    public static final DecimalFormat DECIMAL_FORMAT_2F = new DecimalFormat("#,##0.##");

    public static final DecimalFormat DECIMAL_FORMAT_SIC = new DecimalFormat("0E0");

    public static final DecimalFormat DECIMAL_FORMAT_SIC_2F = new DecimalFormat("0.00E00");

    private static final DecimalFormat SHORT_FORMAT = new DecimalFormat("#.##");

    private static final BigDecimal THOUSAND = BigDecimal.valueOf(1000);

    private static final BigDecimal LONG_MAX = BigDecimal.valueOf(Long.MAX_VALUE);

    private static final String[] UNITS = { "", "K", "M", "G", "T", "P", "E", "Z", "Y", "B", "N", "D", "C", "S", "O",
        "Q", "X", "W", "V", "U", "Tt", "Gt", "Mt", "St", "Ot", "Nt", "Dt", "Ct", "Lt", "Kt", "Jt", "It", "Ht", "Gtt",
        "Ett", "Dtt", "Ctt", "Btt", "Att" };

    private NumberFormatting() {}

    public static MutableComponent formatWithConstantWidth(String key, Component body, Component... appends) {
        var arguments = new Component[appends.length + 1];
        arguments[0] = Component.literal(".").append(body);
        System.arraycopy(appends, 0, arguments, 1, appends.length);
        return Component.translatable(key, (Object[]) arguments);
    }

    public static Component voltageName(BigDecimal energy) {
        int tier = GTUtil.getFloorTierByVoltage(energy.abs().min(LONG_MAX).longValue());
        return Component.literal(GTValues.VNF[tier]);
    }

    public static Component voltageName(long energy) {
        return voltageName(BigDecimal.valueOf(energy));
    }

    public static BigDecimal voltageAmperage(BigDecimal energy) {
        int tier = GTUtil.getFloorTierByVoltage(energy.abs().min(LONG_MAX).longValue());
        return energy.abs().divide(BigDecimal.valueOf(GTValues.VEX[tier]), 1, RoundingMode.FLOOR);
    }

    public static BigDecimal voltageAmperage(long energy) {
        return voltageAmperage(BigDecimal.valueOf(energy));
    }

    public static String getSpacer(Font font, String splitChar, int spaceLength) {
        int splitWidth = font.width(splitChar);
        if (spaceLength <= 0 || splitWidth <= 0) {
            return " ";
        }
        int count = spaceLength / splitWidth;
        while (font.width(splitChar.repeat(count) + " ") <= spaceLength) {
            count++;
        }
        return splitChar.repeat(Math.max(0, count - 2)) + " ";
    }

    public static List<FormattedCharSequence> formatJustifyComponent(
        FormattedText component, int maxWidth, Font font, String splitChar
    ) {
        var collector = new ComponentCollector();
        var before = new AtomicInteger();
        var after = new AtomicInteger();
        var hasSplit = new AtomicBoolean();
        component.visit((style, text) -> {
            if (text.equals(splitChar)) {
                hasSplit.set(true);
            } else {
                (hasSplit.get() ? after : before).addAndGet(font.width(text));
            }
            return Optional.empty();
        }, Style.EMPTY);
        component.visit((style, text) -> {
            String content = text.equals(splitChar) ?
                getSpacer(font, splitChar, Math.max(0, maxWidth - before.get() - after.get())) : text;
            if (!Minecraft.getInstance().options.chatColors().get()) {
                content = ChatFormatting.stripFormatting(content);
            }
            collector.append(FormattedText.of(content, style));
            return Optional.empty();
        }, Style.EMPTY);
        var lines = new ArrayList<FormattedCharSequence>();
        font.getSplitter().splitLines(collector.getResultOrEmpty(), maxWidth, Style.EMPTY, (text, continued) -> {
            var order = Language.getInstance().getVisualOrder(text);
            lines.add(
                continued ? FormattedCharSequence.composite(FormattedCharSequence.codepoint(32, Style.EMPTY), order) :
                    order
            );
        });
        return lines.isEmpty() ? List.of(FormattedCharSequence.EMPTY) : lines;
    }

    public static String formatNumberReadable(BigDecimal number) {
        return formatNumberReadable(number, false);
    }

    public static String formatNumberReadable(BigDecimal number, boolean milli) {
        return formatNumberReadable(number, milli, DECIMAL_FORMAT_1F, null);
    }

    public static String formatNumberReadable(
        BigDecimal number, boolean milli, NumberFormat format, @Nullable String unit
    ) {
        var result = new StringBuilder();
        if (number.signum() < 0) {
            result.append('-');
        }
        var absolute = number.abs();
        if (milli && absolute.compareTo(THOUSAND) >= 0) {
            milli = false;
            absolute = absolute.movePointLeft(3).round(MathContext.DECIMAL128);
        }
        int exponent = absolute.compareTo(THOUSAND) >= 0 ?
            (Math.max(0, absolute.precision() - absolute.scale()) - 1) / 3 : 0;
        if (exponent >= UNITS.length) {
            return DECIMAL_FORMAT_SIC_2F.format(absolute);
        }
        var scaled = exponent > 0 ? absolute.movePointLeft(3 * exponent).round(MathContext.DECIMAL128) : absolute;
        result.append(format.format(scaled));
        if (exponent > 0) {
            result.append(UNITS[exponent]);
        } else if (milli && scaled.signum() != 0) {
            result.append('m');
        }
        if (unit != null) {
            result.append(unit);
        }
        return result.toString();
    }

    public static String formatNumber(double number) {
        int index = 0;
        while (number >= 100 && index < 11) {
            number /= 100;
            index++;
        }
        return SHORT_FORMAT.format(number) + UNITS[index];
    }
}
