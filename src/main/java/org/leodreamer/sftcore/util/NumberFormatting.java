package org.leodreamer.sftcore.util;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.utils.GTUtil;
import com.gregtechceu.gtceu.utils.lang.FormattingUtil;

import net.minecraft.network.chat.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class NumberFormatting {

    private static final BigDecimal LONG_MAX = BigDecimal.valueOf(Long.MAX_VALUE);

    private static final String[] UNITS = { "", "K", "M", "G", "T", "P", "E", "Z", "Y", "B", "N", "D", "C", "S", "O",
        "Q", "X", "W", "V", "U", "Tt", "Gt", "Mt", "St", "Ot", "Nt", "Dt", "Ct", "Lt", "Kt", "Jt", "It", "Ht", "Gtt",
        "Ett", "Dtt", "Ctt", "Btt", "Att" };

    private NumberFormatting() {}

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

    public static String formatNumberReadable(BigDecimal number) {
        int exponent = Math.max(0, number.precision() - number.scale() - 1) / 3;
        if (exponent >= UNITS.length) {
            return FormattingUtil.DECIMAL_FORMAT_SIC_2F.format(number);
        }
        return FormattingUtil.DECIMAL_FORMAT_1F.format(number.movePointLeft(3 * exponent)) + UNITS[exponent];
    }
}
