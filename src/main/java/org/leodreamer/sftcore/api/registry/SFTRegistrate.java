package org.leodreamer.sftcore.api.registry;

import org.leodreamer.sftcore.SFTCore;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.item.ComponentItem;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.machine.MachineInstanceFactory;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.api.registry.registrate.GTRegistrate;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MachineEntry;

import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

import com.tterrag.registrate.util.nullness.NonNullFunction;

import java.util.function.BiFunction;

/** Creates SFT builders on the mod's existing Registrate instance and event bus. */
public final class SFTRegistrate {

    public static final SFTRegistrate REGISTRATE = new SFTRegistrate(SFTCore.REGISTRATE);

    private final GTRegistrate owner;

    private SFTRegistrate(GTRegistrate owner) {
        this.owner = owner;
    }

    public SFTItemBuilder.Component item(String name) {
        return new SFTItemBuilder.Component(owner.item(name, ComponentItem::new));
    }

    public <T extends Item> SFTItemBuilder.Custom<T> item(String name, NonNullFunction<Item.Properties, T> factory) {
        return new SFTItemBuilder.Custom<>(owner.item(name, factory));
    }

    public <B extends Block> SFTBlockBuilder<B> block(
        String name, NonNullFunction<BlockBehaviour.Properties, B> factory
    ) {
        var builder = owner.entry(name, callback -> new SFTBlockBuilder<>(owner, name, callback, factory));
        return (SFTBlockBuilder<B>) builder;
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
