package org.leodreamer.sftcore.common.machine.multiblock.space;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.api.machine.modular.ModularLink;
import org.leodreamer.sftcore.api.machine.modular.ModularNetwork;

import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;

import java.util.LinkedHashMap;

/** Short-lived reservations, local to one station. Idle machines stop renewing automatically. */
@DataGenScanned
final class StationHeat {

    @RegisterLanguage("Cooling limited: waiting for a slot")
    static final String OVERLOAD = "gui.sftcore.station.overload";

    private static final int RESERVATION_TICKS = 40;
    private static final int TIME_SLICE = 100;
    private final LinkedHashMap<MultiblockControllerMachine, Reservation> requests = new LinkedHashMap<>();
    private long nextRotation;
    private int capacity;
    private int demand;
    private int allocated;

    /** Renew at least once per second, after all other prerequisites for work have been met. */
    static boolean request(MultiblockControllerMachine machine, int heat) {
        if (heat <= 0 || !machine.isFormed() || machine.isRemoved()) {
            return false;
        }
        var link = machine.getTrait(ModularLink.class);
        return link != null && link.network().enabled() && link.network().core() instanceof StationCoreMachine core &&
            core.reserveHeat(machine, heat);
    }

    int capacity() {
        return capacity;
    }

    int demand() {
        return demand;
    }

    int allocated() {
        return allocated;
    }

    void reconnect(ModularNetwork network) {
        if (network.enabled()) {
            requests.keySet().retainAll(network.members());
        } else {
            requests.clear();
        }
        redistribute();
    }

    boolean reserve(MultiblockControllerMachine machine, int heat, long now) {
        var reservation = requests.get(machine);
        if (reservation == null || reservation.heat != heat) {
            reservation = new Reservation(heat);
            requests.put(machine, reservation);
            redistribute();
        }
        reservation.expires = now + RESERVATION_TICKS;
        return reservation.granted;
    }

    void refresh(int cooling, long now) {
        boolean expired = requests.values().removeIf(request -> request.expires <= now);
        boolean rotate = now >= nextRotation && allocated < demand && requests.size() > 1;
        if (rotate) {
            // Each requester gets first pick once per cycle, even if smaller jobs can fill every gap.
            var first = requests.pollFirstEntry();
            requests.putLast(first.getKey(), first.getValue());
        }
        if (now >= nextRotation) {
            nextRotation = now + TIME_SLICE;
        }
        if (expired || rotate || capacity != cooling) {
            capacity = cooling;
            redistribute();
        }
    }

    private void redistribute() {
        demand = 0;
        allocated = 0;
        for (var reservation : requests.values()) {
            demand += reservation.heat;
            reservation.granted = reservation.heat <= capacity - allocated;
            if (reservation.granted) {
                allocated += reservation.heat;
            }
        }
    }

    private static final class Reservation {

        private final int heat;
        private long expires;
        private boolean granted;

        private Reservation(int heat) {
            this.heat = heat;
        }
    }
}
