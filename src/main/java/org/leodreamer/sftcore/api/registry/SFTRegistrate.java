package org.leodreamer.sftcore.api.registry;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.machine.MachineInstanceFactory;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.api.registry.registrate.GTRegistrate;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MachineEntry;

import net.minecraft.MethodsReturnNonnullByDefault;

import java.util.function.BiFunction;

import javax.annotation.ParametersAreNonnullByDefault;

/** Creates SFT machine builders on the mod's existing Registrate instance and event bus. */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class SFTRegistrate {

    private final GTRegistrate owner;

    public SFTRegistrate(GTRegistrate owner) {
        this.owner = owner;
    }

    public <M extends MetaMachine> SFTMachineBuilder<M> machine(String name, MachineInstanceFactory<M> factory) {
        return owner.entry(name, callback -> new SFTMachineBuilder<>(owner, name, callback, factory));
    }

    public <M extends MultiblockControllerMachine> SFTMultiblockMachineBuilder<M> multiblock(
        String name, MachineInstanceFactory<M> factory
    ) {
        // Registrate infers GTM's fixed multiblock self type even though this factory always builds our subclass.
        var builder = owner.entry(name, callback -> new SFTMultiblockMachineBuilder<>(owner, name, callback, factory));
        return (SFTMultiblockMachineBuilder<M>) builder;
    }

    public <M extends MetaMachine> MachineEntry<MachineDefinition>[] tieredMachines(
        String name, MachineInstanceFactory.Tiered<M> factory,
        BiFunction<Integer, SFTMachineBuilder<M>, MachineEntry<MachineDefinition>> register, int... tiers
    ) {
        @SuppressWarnings("unchecked")
        var entries = (MachineEntry<MachineDefinition>[]) new MachineEntry<?>[GTValues.TIER_COUNT];
        for (int tier : tiers) {
            String id = GTValues.VNL[tier] + "_" + name;
            var builder = machine(id, info -> factory.buildMachine(info, tier)).tier(tier);
            entries[tier] = register.apply(tier, builder);
        }
        return entries;
    }
}
