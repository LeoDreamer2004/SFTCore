package org.leodreamer.sftcore.integration.ae2.gui;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.common.machine.multiblock.part.MEInputPartMachine;
import org.leodreamer.sftcore.common.machine.multiblock.part.MEStockingInputPartMachine;
import org.leodreamer.sftcore.common.machine.simple.me.MEInputBuffer;

import com.gregtechceu.gtceu.common.item.behavior.IntCircuitBehaviour;
import com.gregtechceu.gtceu.config.ConfigHolder;
import com.gregtechceu.gtceu.integration.ae2.gui.AEConfigSyncHandler;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import appeng.api.stacks.AEFluidKey;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import brachy.modularui.value.sync.PanelSyncManager;
import org.jetbrains.annotations.Nullable;

import java.util.LinkedHashMap;
import java.util.Map;

import javax.annotation.ParametersAreNonnullByDefault;

@DataGenScanned
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class MEInputConfigSync extends AEConfigSyncHandler {

    public static final int NO_CIRCUIT = -1;

    private static final String DISPLAY = "sftcore_me_input";
    private static final String TRANSFER = "ae_config_recipe";
    private static final StreamCodec<RegistryFriendlyByteBuf, Map<AEKey, Long>> TARGETS = ByteBufCodecs
        .map(LinkedHashMap::new, AEKey.STREAM_CODEC, ByteBufCodecs.VAR_LONG, MEInputBuffer.SIZE);

    @RegisterLanguage("Disable auto-pull before configuring inputs")
    private static final String AUTO_PULL = "gui.sftcore.me_input.auto_pull";
    @RegisterLanguage("Not enough empty input slots")
    private static final String FULL = "gui.sftcore.me_input.full";
    @RegisterLanguage("Input amount exceeds the slot limit")
    private static final String OVERFLOW = "gui.sftcore.me_input.overflow";
    @RegisterLanguage("Clear the circuit slot or set it to %s first")
    private static final String CIRCUIT = "gui.sftcore.me_input.circuit";
    @RegisterLanguage("Another stocking input already supplies %s")
    private static final String CONFLICT = "gui.sftcore.me_input.conflict";

    private final MEInputPartMachine machine;

    MEInputConfigSync(PanelSyncManager sync, MEInputPartMachine machine) {
        super(machine.getSlotList(), MEInputBuffer.SIZE);
        this.machine = machine;
        sync.syncValue(DISPLAY, this);
        sync.registerServerSyncedAction(TRANSFER, packet -> {
            var error = merge(TARGETS.decode(packet), packet.readVarInt(), true);
            if (error != null) {
                sync.getPlayer().displayClientMessage(error, true);
            }
        });
    }

    public static @Nullable MEInputConfigSync find(PanelSyncManager sync) {
        return sync.findSyncHandlerNullable(DISPLAY, MEInputConfigSync.class);
    }

    public boolean stocking() {
        return machine.getSlotList().isStocking();
    }

    public boolean hasCircuitSlot() {
        var slot = machine.getCircuitSlot();
        return ConfigHolder.INSTANCE.machines.ghostCircuit && slot.isEnabled() && slot.isControllerAllowsCircuits();
    }

    public @Nullable Component transfer(Map<AEKey, Long> targets, int circuit, boolean doTransfer) {
        var error = merge(targets, circuit, false);
        if (error == null && doTransfer) {
            // Send targets, not slot indices. Another player may have edited the buffer since the preview.
            getSyncManager().callSyncedAction(TRANSFER, packet -> {
                TARGETS.encode(packet, targets);
                packet.writeVarInt(circuit);
            });
        }
        return error;
    }

    private @Nullable Component merge(Map<AEKey, Long> targets, int circuit, boolean apply) {
        if (machine.isAutoPull()) {
            return Component.translatable(AUTO_PULL);
        }
        // GTM's getCurrentCircuit() returns zero for both an empty slot and a configured circuit 0.
        var slot = machine.getCircuitSlot();
        boolean emptyCircuit = slot.storage.getStackInSlot(0).isEmpty();
        if (
            circuit != NO_CIRCUIT && (circuit < 0 || circuit > IntCircuitBehaviour.CIRCUIT_MAX ||
                !hasCircuitSlot() || !emptyCircuit && slot.getCurrentCircuit() != circuit)
        ) {
            return Component.translatable(CIRCUIT, circuit);
        }
        var buffer = machine.getSlotList();
        var edits = new LinkedHashMap<Integer, GenericStack>();
        for (var entry : targets.entrySet()) {
            var key = entry.getKey();
            long amount = entry.getValue();
            if (!(key instanceof AEItemKey || key instanceof AEFluidKey) || amount < 1 || amount > Integer.MAX_VALUE) {
                return Component.translatable(OVERFLOW);
            }
            long missing = stocking() ? 1 : amount;
            int empty = -1;
            int match = -1;
            long previous = 0;
            for (int i = 0; i < MEInputBuffer.SIZE; i++) {
                var config = apply ? buffer.getConfigurableSlot(i).getConfig() : getClientConfig(i);
                if (config == null) {
                    if (empty < 0 && !edits.containsKey(i)) {
                        empty = i;
                    }
                } else if (config.what().equals(key)) {
                    missing -= config.amount();
                    match = i;
                    previous = config.amount();
                }
            }
            if (missing <= 0) {
                continue;
            }
            int index = match >= 0 ? match : empty;
            if (index < 0) {
                return Component.translatable(FULL);
            }
            var stack = new GenericStack(key, previous + missing);
            if (apply && machine instanceof MEStockingInputPartMachine part && part.testConfiguredInOtherPart(stack)) {
                return Component.translatable(CONFLICT, key.getDisplayName());
            }
            edits.put(index, stack);
        }
        // Validate the entire batch before touching any filter or the ghost circuit.
        if (apply) {
            edits.forEach(machine::configure);
            if (circuit != NO_CIRCUIT && emptyCircuit) {
                slot.storage.setStackInSlot(0, IntCircuitBehaviour.stack(circuit));
                machine.setChanged();
            }
        }
        return null;
    }
}
