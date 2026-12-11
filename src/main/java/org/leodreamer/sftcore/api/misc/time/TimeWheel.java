package org.leodreamer.sftcore.api.misc.time;

import net.minecraft.MethodsReturnNonnullByDefault;

import lombok.Getter;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.util.ArrayDeque;
import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class TimeWheel {

    public static final int SECOND = 20;

    public static final int MINUTE = SECOND * 60;

    public static final int HOUR = MINUTE * 60;

    @Getter
    private final int slotResolution;

    private final int slotNum;

    private final int startIndex;

    private final ArrayDeque<Slot> slots;

    private int currentIndex;

    private int firstUpdateTick = -1;

    private int lastObservedTick = -1;

    private BigInteger changedSum = BigInteger.ZERO;

    private BigInteger inputSum = BigInteger.ZERO;

    private BigInteger outputSum = BigInteger.ZERO;

    public TimeWheel(int slotResolution, int slotNum, int windowStart) {
        this.slotResolution = slotResolution > 0 ? slotResolution : SECOND;
        this.slotNum = slotNum;
        startIndex = windowStart / this.slotResolution % slotNum;
        currentIndex = startIndex;
        slots = new ArrayDeque<>(slotNum);
        slots.offer(new Slot());
    }

    public boolean tock(int currentTick) {
        lastObservedTick = currentTick;
        if (slots.size() == slotNum) {
            var expired = slots.removeFirst();
            changedSum = changedSum.subtract(expired.inputSum).add(expired.outputSum);
            inputSum = inputSum.subtract(expired.inputSum);
            outputSum = outputSum.subtract(expired.outputSum);
        }
        slots.offer(new Slot());
        currentIndex = (currentIndex + 1) % slotNum;
        return currentIndex == startIndex;
    }

    public void update(BigInteger value, int currentTick) {
        var slot = slots.peekLast();
        if (slot == null) {
            return;
        }
        if (value.signum() > 0) {
            slot.inputSum = slot.inputSum.add(value);
            inputSum = inputSum.add(value);
            changedSum = changedSum.add(value);
        } else if (value.signum() < 0) {
            var positive = value.negate();
            slot.outputSum = slot.outputSum.add(positive);
            outputSum = outputSum.add(positive);
            changedSum = changedSum.add(value);
        }
        lastObservedTick = currentTick;
        if (firstUpdateTick == -1) {
            firstUpdateTick = currentTick;
        }
    }

    public BigDecimal getAvgChangedByTick() {
        return calculateAvg(changedSum);
    }

    public BigDecimal getAvgInputByTick() {
        return calculateAvg(inputSum);
    }

    public BigDecimal getAvgOutputByTick() {
        return calculateAvg(outputSum);
    }

    public List<BigInteger> getChangedHistory() {
        return slots.stream().map(slot -> slot.inputSum.subtract(slot.outputSum)).toList();
    }

    public List<BigInteger> getInputHistory() {
        return slots.stream().map(slot -> slot.inputSum).toList();
    }

    public List<BigInteger> getOutputHistory() {
        return slots.stream().map(slot -> slot.outputSum).toList();
    }

    private BigDecimal calculateAvg(BigInteger total) {
        if (total.signum() == 0 || firstUpdateTick == -1 || lastObservedTick < firstUpdateTick) {
            return BigDecimal.ZERO;
        }
        long span = Math.min((long) lastObservedTick - firstUpdateTick + 1, (long) slotResolution * slotNum);
        return span <= 0 ? BigDecimal.ZERO :
            new BigDecimal(total).divide(BigDecimal.valueOf(span), 2, RoundingMode.HALF_UP);
    }
}
