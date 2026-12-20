package org.leodreamer.sftcore.integration.gregtech;

import net.minecraft.MethodsReturnNonnullByDefault;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class MachineTickTime {

    public interface Source {

        double sftcore$observeTickMicros();
    }

    private static final int WINDOW = 40;
    private static final int DISPLAY_INTERVAL = 20;

    private final long[] nanos = new long[WINDOW];
    private long lastViewed;
    private long nextRefresh = Long.MIN_VALUE;
    private double displayedMicros;
    private long lastTick;
    private long totalNanos;
    private int index = -1;
    private int count;

    public boolean expired(long tick) {
        return tick - lastViewed >= WINDOW;
    }

    public double observe(long tick) {
        lastViewed = tick;
        if (count > 0 && tick >= nextRefresh) {
            displayedMicros = totalNanos / (1_000.0 * count);
            nextRefresh = tick + DISPLAY_INTERVAL;
        }
        return displayedMicros;
    }

    public void record(long tick, long elapsedNanos) {
        // Accelerators can invoke the same machine more than once per server tick.
        if (count == 0 || tick != lastTick) {
            lastTick = tick;
            index = (index + 1) % WINDOW;
            totalNanos -= nanos[index];
            nanos[index] = 0;
            count = Math.min(count + 1, WINDOW);
        }
        nanos[index] += elapsedNanos;
        totalNanos += elapsedNanos;
    }
}
