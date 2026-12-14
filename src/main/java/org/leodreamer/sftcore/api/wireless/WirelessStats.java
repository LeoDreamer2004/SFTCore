package org.leodreamer.sftcore.api.wireless;

import com.gregtechceu.gtceu.api.machine.MetaMachine;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;

import lombok.Getter;
import org.jetbrains.annotations.Nullable;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.util.ArrayDeque;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Stream;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class WirelessStats {

    public record Transfer(Component machine, GlobalPos pos, @Nullable UUID owner, BigInteger amount) {}

    public record Totals(BigInteger input, BigInteger output, int ticks) {

        private static final Totals EMPTY = new Totals(BigInteger.ZERO, BigInteger.ZERO, 0);

        public BigInteger net() {
            return input.subtract(output);
        }

        public BigDecimal average(BigInteger amount) {
            return ticks == 0 ? BigDecimal.ZERO :
                new BigDecimal(amount).divide(BigDecimal.valueOf(ticks), 2, RoundingMode.HALF_UP);
        }

        private Totals plus(Totals other) {
            return new Totals(input.add(other.input), output.add(other.output), ticks + other.ticks);
        }
    }

    private static final class Window {

        private final int capacity;
        private final int ticksPerBucket;
        private final ArrayDeque<Totals> completed = new ArrayDeque<>();
        private Totals current = Totals.EMPTY;
        @Nullable
        private Totals cached;

        private Window(int capacity, int ticksPerBucket) {
            this.capacity = capacity;
            this.ticksPerBucket = ticksPerBucket;
        }

        private void add(Totals second) {
            cached = null;
            if (completed.size() == capacity) {
                completed.removeFirst();
            }
            current = current.plus(second);
            if (current.ticks() == ticksPerBucket) {
                completed.addLast(current);
                current = Totals.EMPTY;
            }
        }

        private Totals total() {
            if (cached == null) {
                cached = completed.stream().reduce(current, Totals::plus);
            }
            return cached;
        }
    }

    private final Window minute = new Window(60, 20);
    private final Window hour = new Window(60, 1200);
    private final Window day = new Window(24, 72000);
    private BigInteger input = BigInteger.ZERO;
    private BigInteger output = BigInteger.ZERO;

    @Getter
    private Totals second = Totals.EMPTY;

    private final Map<MetaMachine, BigInteger> pending = new IdentityHashMap<>();
    private List<Transfer> transfers = List.of();
    private int observedSeconds;

    public void record(BigInteger amount, @Nullable MetaMachine machine) {
        if (amount.signum() > 0) {
            input = input.add(amount);
        } else {
            output = output.subtract(amount);
        }
        if (observedSeconds > 0 && machine != null) {
            pending.merge(machine, amount, BigInteger::add);
        }
    }

    public void tick() {
        second = new Totals(input, output, 20);
        input = output = BigInteger.ZERO;
        minute.add(second);
        hour.add(second);
        day.add(second);
        if (observedSeconds > 0) {
            observedSeconds--;
            transfers = pending.entrySet().stream()
                .filter(entry -> entry.getKey().getLevel() != null)
                .map(entry -> {
                    var machine = entry.getKey();
                    return new Transfer(
                        machine.getBlockState().getBlock().getName(),
                        GlobalPos.of(machine.getLevel().dimension(), machine.getBlockPos()),
                        machine.getOwnerUUID(), entry.getValue()
                    );
                }).toList();
            pending.clear();
        } else {
            transfers = List.of();
        }
    }

    public Stream<Transfer> observe() {
        observedSeconds = 2;
        return transfers.stream();
    }

    public Totals minute() {
        return minute.total();
    }

    public Totals hour() {
        return hour.total();
    }

    public Totals day() {
        return day.total();
    }
}
