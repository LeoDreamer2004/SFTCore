package org.leodreamer.sftcore.api.gui.monitor;

import org.leodreamer.sftcore.util.NumberFormatting;

import java.math.BigDecimal;

public enum Format {

    SCIENCE,
    UNIT;

    public String format(double value) {
        return this == UNIT ? NumberFormatting.formatNumber(value) : NumberFormatting.DECIMAL_FORMAT_SIC.format(value);
    }

    public String format(BigDecimal value) {
        return this == UNIT ? NumberFormatting.formatNumberReadable(value) :
            NumberFormatting.DECIMAL_FORMAT_SIC_2F.format(value);
    }

    public static Format getDefaultValue() {
        return UNIT;
    }
}
