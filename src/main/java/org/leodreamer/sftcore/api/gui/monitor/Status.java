package org.leodreamer.sftcore.api.gui.monitor;

import org.leodreamer.sftcore.api.machine.wireless.WirelessStats;

import java.math.BigDecimal;
import java.math.BigInteger;

public enum Status {

    ALL,
    IN,
    OUT;

    public BigDecimal average(WirelessStats.Totals totals) {
        return totals.average(switch (this) {
            case ALL -> totals.net();
            case IN -> totals.input();
            case OUT -> totals.output();
        });
    }

    public boolean matches(BigInteger amount) {
        return this == ALL || (this == IN ? amount.signum() > 0 : amount.signum() < 0);
    }
}
