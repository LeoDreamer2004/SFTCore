package org.leodreamer.sftcore.common.item.terminal;

import org.leodreamer.sftcore.common.block.TunedCrystalBlock;
import org.leodreamer.sftcore.common.data.SFTBlocks;
import org.leodreamer.sftcore.common.data.lang.StructureLabels;
import org.leodreamer.sftcore.common.machine.multiblock.SFTPartAbility;

import com.gregtechceu.gtceu.api.GTCEuAPI;
import com.gregtechceu.gtceu.api.block.ICoilType;
import com.gregtechceu.gtceu.api.block.MetaMachineBlock;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.multiblock.IBatteryData;
import com.gregtechceu.gtceu.api.multiblock.util.BlockInfo;
import com.gregtechceu.gtceu.common.data.GTBlocks;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import com.tterrag.registrate.util.entry.RegistryEntry;
import lombok.Getter;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.function.Supplier;

@Getter
enum TierBlockCategory {

    HEATING_COILS(StructureLabels.COILS, sorted(GTCEuAPI.HEATING_COILS, Comparator.comparingInt(ICoilType::getTier))),
    CLEANROOM_FILTERS(
        StructureLabels.FILTERS, sorted(
            GTCEuAPI.CLEANROOM_FILTERS,
            Comparator.comparingInt(filter -> filter.getCleanroomType().getTier())
        )
    ),
    BATTERIES(
        StructureLabels.BATTERIES, sorted(GTCEuAPI.PSS_BATTERIES, Comparator.comparingInt(IBatteryData::getTier))
    ),
    LAMP(
        StructureLabels.LAMP,
        GTBlocks.LAMPS.values().stream().map(RegistryEntry::get).sorted(Comparator.comparing(Block::getDescriptionId))
            .toList()
    ),
    BORDERLESS_LAMP(
        StructureLabels.BORDERLESS_LAMP,
        GTBlocks.BORDERLESS_LAMPS.values().stream().map(RegistryEntry::get)
            .sorted(Comparator.comparing(Block::getDescriptionId)).toList()
    ),
    GLASS(
        StructureLabels.GLASS, List.of(
            Blocks.GLASS,
            GTBlocks.CASING_TEMPERED_GLASS.get(), GTBlocks.CASING_LAMINATED_GLASS.get(),
            GTBlocks.CLEANROOM_GLASS.get(), GTBlocks.FUSION_GLASS.get(),
            SFTBlocks.LAMINAR_FLOW_GLASS.get(), SFTBlocks.CHEMICAL_GRADE_GLASS.get(),
            SFTBlocks.TUNGSTENSTEEL_SHOCKPROOF_GLASS.get()
        )
    ),
    BONDING_HEADS(StructureLabels.BONDING_HEADS, SFTBlocks.BONDING_HEADS.stream().map(RegistryEntry::get).toList()),
    INPUT_CRYSTAL(StructureLabels.INPUT_CRYSTAL, IO.IN),
    OUTPUT_CRYSTAL(StructureLabels.OUTPUT_CRYSTAL, IO.OUT);

    private static final Map<Block, TierBlockCategory> BY_BLOCK = new IdentityHashMap<>();

    static {
        for (var category : values()) {
            // A tuned crystal belongs to a column by position, never by block identity alone.
            if (!category.isCrystalColumn()) {
                category.blocks.forEach(block -> BY_BLOCK.put(block, category));
            }
        }
    }

    private final String id;
    private final String label;
    private final List<Block> blocks;
    private final int defaultTier;

    TierBlockCategory(String label, List<? extends Block> blocks) {
        this(label, blocks, 0);
    }

    TierBlockCategory(String label, IO port) {
        this(
            label, SFTBlocks.TUNED_CRYSTALS.values().stream().map(RegistryEntry::get).toList(),
            TunedCrystalBlock.defaultBand(port).ordinal() + 1
        );
    }

    TierBlockCategory(String label, List<? extends Block> blocks, int defaultTier) {
        this.label = label;
        this.id = label.substring(label.lastIndexOf('.') + 1);
        this.defaultTier = defaultTier;
        this.blocks = blocks.stream().filter(
            block -> !(block instanceof MetaMachineBlock) &&
                !SFTPartAbility.isPartBlock(block)
        ).map(Block.class::cast).distinct().toList();
    }

    @Nullable
    static TierBlockCategory of(Block block) {
        return BY_BLOCK.get(block);
    }

    boolean isCrystalColumn() {
        return this == INPUT_CRYSTAL || this == OUTPUT_CRYSTAL;
    }

    @Nullable
    static TierBlockCategory of(BlockInfo info) {
        if (info instanceof TunedCrystalBlock.ColumnInfo crystal) {
            return crystal.getPort() == IO.IN ? INPUT_CRYSTAL : OUTPUT_CRYSTAL;
        }
        return of(info.getBlockState().getBlock());
    }

    private static <K> List<Block> sorted(Map<K, ? extends Supplier<? extends Block>> entries, Comparator<K> order) {
        return entries.keySet().stream().sorted(order.thenComparing(key -> entries.get(key).get().getDescriptionId()))
            .<Block>map(key -> entries.get(key).get()).toList();
    }
}
