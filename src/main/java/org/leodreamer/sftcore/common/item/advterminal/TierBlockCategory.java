package org.leodreamer.sftcore.common.item.advterminal;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;

import com.gregtechceu.gtceu.api.GTCEuAPI;
import com.gregtechceu.gtceu.api.block.ICoilType;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.IBatteryData;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MachineEntry;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.GTMachines;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.world.level.block.Block;

import com.tterrag.registrate.util.entry.RegistryEntry;
import lombok.Getter;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.function.Supplier;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Getter
enum TierBlockCategory {

    HEATING_COILS(Labels.COILS, sorted(GTCEuAPI.HEATING_COILS, Comparator.comparingInt(ICoilType::getTier))),
    CLEANROOM_FILTERS(
        Labels.FILTERS, sorted(
            GTCEuAPI.CLEANROOM_FILTERS,
            Comparator.comparingInt(filter -> filter.getCleanroomType().getTier())
        )
    ),
    BATTERIES(Labels.BATTERIES, sorted(GTCEuAPI.PSS_BATTERIES, Comparator.comparingInt(IBatteryData::getTier))),
    LAMP(Labels.LAMP, GTBlocks.LAMPS.values().stream().map(RegistryEntry::get).toList()),
    BORDERLESS_LAMP(
        Labels.BORDERLESS_LAMP, GTBlocks.BORDERLESS_LAMPS.values().stream().map(RegistryEntry::get).toList()
    ),
    MUFFLER_HATCH(Labels.MUFFLER, machines(GTMachines.MUFFLER_HATCH)),
    ROTOR_HATCH(Labels.ROTOR, machines(GTMachines.ROTOR_HOLDER));

    private static final Map<Block, TierBlockCategory> BY_BLOCK = new IdentityHashMap<>();

    static {
        for (var category : values()) {
            category.blocks.forEach(block -> BY_BLOCK.put(block, category));
        }
    }

    private final String id;
    private final String label;
    private final List<Block> blocks;

    TierBlockCategory(String label, List<? extends Block> blocks) {
        this.label = label;
        this.id = label.substring(label.lastIndexOf('.') + 1);
        this.blocks = List.copyOf(blocks);
    }

    @Nullable
    static TierBlockCategory of(Block block) {
        return BY_BLOCK.get(block);
    }

    private static <K> List<Block> sorted(Map<K, ? extends Supplier<? extends Block>> entries, Comparator<K> order) {
        return entries.keySet().stream().sorted(order).<Block>map(key -> entries.get(key).get()).toList();
    }

    private static List<? extends Block> machines(MachineEntry<MachineDefinition>[] definitions) {
        return Arrays.stream(definitions).filter(Objects::nonNull).map(MachineEntry::get)
            .sorted(Comparator.comparingInt(MachineDefinition::getTier)).map(MachineDefinition::getBlock).toList();
    }

    @DataGenScanned
    private static class Labels {

        @RegisterLanguage("Heating Coils")
        private static final String COILS = "sftcore.adv_terminal.blockmap.heating_coils";
        @RegisterLanguage("Cleanroom Filters")
        private static final String FILTERS = "sftcore.adv_terminal.blockmap.cleanroom_filters";
        @RegisterLanguage("Batteries")
        private static final String BATTERIES = "sftcore.adv_terminal.blockmap.batteries";
        @RegisterLanguage("Lamp")
        private static final String LAMP = "sftcore.adv_terminal.blockmap.lamp";
        @RegisterLanguage("Borderless Lamp")
        private static final String BORDERLESS_LAMP = "sftcore.adv_terminal.blockmap.borlamp";
        @RegisterLanguage("Muffler Hatch")
        private static final String MUFFLER = "sftcore.adv_terminal.blockmap.muffler_hatch";
        @RegisterLanguage("Rotor Holder")
        private static final String ROTOR = "sftcore.adv_terminal.blockmap.rotor_hatch";
    }
}
