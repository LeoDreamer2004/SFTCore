package org.leodreamer.sftcore.api.gui.monitor;

import org.leodreamer.sftcore.util.NumberFormatting;

import com.gregtechceu.gtceu.utils.lang.FormattingUtil;

import java.math.BigDecimal;

public enum Format {

    SCIENCE,
    UNIT;

    public String format(BigDecimal value) {
        return this == UNIT ? NumberFormatting.formatNumberReadable(value) :
            FormattingUtil.DECIMAL_FORMAT_SIC_2F.format(value);
    }
}
