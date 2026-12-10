package org.leodreamer.sftcore.api.pattern;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;

import com.gregtechceu.gtceu.api.GTCEuAPI;
import com.gregtechceu.gtceu.api.block.ICoilType;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.IBatteryData;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MachineEntry;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.GTMachines;

import net.minecraft.world.level.block.Block;

import com.tterrag.registrate.util.entry.RegistryEntry;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;

@DataGenScanned
public class TerminalBlockCategories {

    public static final Object2ObjectOpenHashMap<String, Block[]> MAP = new Object2ObjectOpenHashMap<>(128);

    public static final Reference2ObjectOpenHashMap<Block, String> BLOCK_CATEGORY_MAP = new Reference2ObjectOpenHashMap<>(
        1024
    );

    private static final String HEATING_COILS = "heating_coils";

    private static final String CLEANROOM_FILTERS = "cleanroom_filters";

    private static final String BATTERIES = "batteries";

    private static final String LAMP = "lamp";

    private static final String BORDERLESS_LAMP = "borlamp";

    private static final String MUFFLER_HATCH = "muffler_hatch";

    private static final String ROTOR_HATCH = "rotor_hatch";

    public static void registerCategory(@NotNull String category, @NotNull Block @NotNull [] blocks) {
        MAP.put(category, blocks);
        for (var block : blocks) {
            BLOCK_CATEGORY_MAP.put(block, category);
        }
    }

    @NotNull
    public static <K, V extends Supplier<? extends Block>> Block @NotNull [] sortEntries(
        @NotNull Collection<? extends Map.@NotNull Entry<K, V>> entries, @NotNull Comparator<? super K> tierComparator
    ) {
        return entries.stream().sorted((a, b) -> tierComparator.compare(a.getKey(), b.getKey()))
            .map(e -> e.getValue().get()).toArray(Block[]::new);
    }

    @NotNull
    public static Block[] filterSort(MachineEntry<MachineDefinition>[] definitions) {
        return Arrays.stream(definitions).filter(Objects::nonNull).map(MachineEntry::get)
            .sorted(Comparator.comparingInt(MachineDefinition::getTier)).map(MachineDefinition::getBlock)
            .toArray(Block[]::new);
    }

    public static void build() {
        registerCategory(
            HEATING_COILS, sortEntries(GTCEuAPI.HEATING_COILS.entrySet(), Comparator.comparingInt(ICoilType::getTier))
        );
        registerCategory(
            CLEANROOM_FILTERS,
            sortEntries(
                GTCEuAPI.CLEANROOM_FILTERS.entrySet(),
                Comparator.comparingInt(filter -> filter.getCleanroomType().hashCode())
            )
        );
        registerCategory(
            BATTERIES, sortEntries(GTCEuAPI.PSS_BATTERIES.entrySet(), Comparator.comparingInt(IBatteryData::getTier))
        );
        registerCategory(LAMP, GTBlocks.LAMPS.values().stream().map(RegistryEntry::get).toArray(Block[]::new));
        registerCategory(
            BORDERLESS_LAMP, GTBlocks.BORDERLESS_LAMPS.values().stream().map(RegistryEntry::get).toArray(Block[]::new)
        );
        registerCategory(MUFFLER_HATCH, filterSort(GTMachines.MUFFLER_HATCH));
        registerCategory(ROTOR_HATCH, filterSort(GTMachines.ROTOR_HOLDER));
    }

    @Nullable
    public static String getCategory(Block block) {
        return BLOCK_CATEGORY_MAP.get(block);
    }

    @RegisterLanguage("Batteries")
    public static final String BATTERIES_NAME = "sftcore.adv_terminal.blockmap.batteries";

    @RegisterLanguage("Borderless Lamp")
    public static final String BORLAMP_NAME = "sftcore.adv_terminal.blockmap.borlamp";

    @RegisterLanguage("Cleanroom Filters")
    public static final String CLEANROOM_FILTERS_NAME = "sftcore.adv_terminal.blockmap.cleanroom_filters";

    @RegisterLanguage("Heating Coils")
    public static final String HEATING_COILS_NAME = "sftcore.adv_terminal.blockmap.heating_coils";

    @RegisterLanguage("Lamp")
    public static final String LAMP_NAME = "sftcore.adv_terminal.blockmap.lamp";

    @RegisterLanguage("Muffler Hatch")
    public static final String MUFFLER_HATCH_NAME = "sftcore.adv_terminal.blockmap.muffler_hatch";

    @RegisterLanguage("Rotor Holder")
    public static final String ROTOR_HATCH_NAME = "sftcore.adv_terminal.blockmap.rotor_hatch";
}
