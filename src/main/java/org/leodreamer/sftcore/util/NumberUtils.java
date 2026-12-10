package org.leodreamer.sftcore.util;

import org.leodreamer.sftcore.api.gui.monitor.Format;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.math.BigDecimal;
import java.math.BigInteger;

public final class NumberUtils {

    private NumberUtils() {}

    public static String formatInt(int value) {
        return NumberFormatting.formatNumber(value);
    }

    public static String formatInt(int value, Format format) {
        return formatDouble(value, format);
    }

    public static String formatLong(long value) {
        return NumberFormatting.formatNumber(value);
    }

    public static String formatLong(long value, Format format) {
        return formatDouble(value, format);
    }

    public static MutableComponent longnumberText(long value) {
        return Component.literal(formatLong(value));
    }

    public static String formatDouble(double value) {
        return NumberFormatting.formatNumber(value);
    }

    public static String formatDouble(double value, Format format) {
        return format == Format.UNIT ? formatDouble(value) : NumberFormatting.DECIMAL_FORMAT_SIC.format(value);
    }

    public static MutableComponent doublenumberText(double value) {
        return Component.literal(formatDouble(value));
    }

    public static String formatBigDecimalNumberOrSic(BigDecimal value) {
        return NumberFormatting.formatNumberReadable(value);
    }

    public static String formatBigIntegerNumberOrSic(BigInteger value) {
        return formatBigDecimalNumberOrSic(new BigDecimal(value));
    }

    public static String formatBigDecimalNumberOrSic(BigDecimal value, Format format) {
        return format == Format.UNIT ? formatBigDecimalNumberOrSic(value) :
            NumberFormatting.DECIMAL_FORMAT_SIC_2F.format(value);
    }

    public static String formatBigIntegerNumberOrSic(BigInteger value, Format format) {
        return formatBigDecimalNumberOrSic(new BigDecimal(value), format);
    }
}
