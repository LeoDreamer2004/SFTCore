package org.leodreamer.sftcore.api.misc.time;

import org.leodreamer.sftcore.api.gui.monitor.Status;

import net.minecraft.MethodsReturnNonnullByDefault;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class TimeStat {

    private final TimeWheel minute;

    private final TimeWheel hour;

    private final TimeWheel day;

    private BigInteger lastChanged = BigInteger.ZERO;

    private BigInteger lastInput = BigInteger.ZERO;

    private BigInteger lastOutput = BigInteger.ZERO;

    private BigDecimal avgChanged = BigDecimal.ZERO;

    private BigDecimal avgInput = BigDecimal.ZERO;

    private BigDecimal avgOutput = BigDecimal.ZERO;

    public TimeStat() {
        this(0);
    }

    public TimeStat(int windowStart) {
        minute = new TimeWheel(TimeWheel.SECOND, 60, windowStart);
        hour = new TimeWheel(TimeWheel.MINUTE, 60, windowStart);
        day = new TimeWheel(TimeWheel.HOUR, 24, windowStart);
    }

    public void tick(int currentTick) {
        if (minute.tock(currentTick) && hour.tock(currentTick)) {
            day.tock(currentTick);
        }
        var divisor = BigDecimal.valueOf(minute.getSlotResolution());
        avgChanged = new BigDecimal(lastChanged).divide(divisor, RoundingMode.HALF_UP);
        avgInput = new BigDecimal(lastInput).divide(divisor, RoundingMode.HALF_UP);
        avgOutput = new BigDecimal(lastOutput).divide(divisor, RoundingMode.HALF_UP);
        lastChanged = BigInteger.ZERO;
        lastInput = BigInteger.ZERO;
        lastOutput = BigInteger.ZERO;
    }

    public void update(BigInteger value, int currentTick) {
        minute.update(value, currentTick);
        hour.update(value, currentTick);
        day.update(value, currentTick);
        lastChanged = lastChanged.add(value);
        if (value.signum() > 0) {
            lastInput = lastInput.add(value);
        } else if (value.signum() < 0) {
            lastOutput = lastOutput.add(value.negate());
        }
    }

    public BigDecimal getAvg(Status status) {
        return switch (status) {
            case ALL -> avgChanged;
            case IN -> avgInput;
            case OUT -> avgOutput;
        };
    }

    public BigDecimal getMinuteAvg(Status status) {
        return getAvg(minute, status);
    }

    public BigDecimal getHourAvg(Status status) {
        return getAvg(hour, status);
    }

    public BigDecimal getDayAvg(Status status) {
        return getAvg(day, status);
    }

    private static BigDecimal getAvg(TimeWheel wheel, Status status) {
        return switch (status) {
            case ALL -> wheel.getAvgChangedByTick();
            case IN -> wheel.getAvgInputByTick();
            case OUT -> wheel.getAvgOutputByTick();
        };
    }
}
