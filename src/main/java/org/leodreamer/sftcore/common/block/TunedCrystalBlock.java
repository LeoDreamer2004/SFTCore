package org.leodreamer.sftcore.common.block;

import org.leodreamer.sftcore.api.optics.OpticalBand;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.multiblock.MultiPredicate;
import com.gregtechceu.gtceu.api.multiblock.Predicates;
import com.gregtechceu.gtceu.api.multiblock.error.BlockMatchingError;
import com.gregtechceu.gtceu.api.multiblock.predicates.BasePredicate;
import com.gregtechceu.gtceu.api.multiblock.util.BlockInfo;

import net.minecraft.world.level.block.Block;

import lombok.Getter;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.ArrayList;
import java.util.List;

import static org.leodreamer.sftcore.common.data.SFTBlocks.TUNED_CRYSTALS;

public final class TunedCrystalBlock extends NonlinearCrystalBlock {

    @Getter
    private final OpticalBand band;

    public TunedCrystalBlock(Properties properties, OpticalBand band) {
        super(properties);
        this.band = band;
    }

    /** Both columns accept the same blocks. Keep their roles distinct for the construction terminal. */
    public static final class ColumnInfo extends BlockInfo {

        @Getter
        private final IO port;

        private ColumnInfo(TunedCrystalBlock crystal, IO port) {
            super(crystal);
            this.port = port;
        }
    }

    public static OpticalBand defaultBand(IO port) {
        return port == IO.IN ? OpticalBand.IR : OpticalBand.VIS;
    }

    public static MultiPredicate column(IO port) {
        // GT sorts candidates within a predicate by registry ID. Give the preview its own first choice.
        var choices = new ArrayList<BasePredicate>();
        var bands = TUNED_CRYSTALS.values().stream().<Block>map(DeferredHolder::get).toList();
        TUNED_CRYSTALS.forEach((band, entry) -> {
            var crystal = entry.get();
            boolean preferred = band == defaultBand(port);
            var choice = Predicates.builder("TunedCrystalColumn")
                .candidates(new ColumnInfo(crystal, port))
                .predicate(context -> {
                    if (!context.state().is(crystal)) {
                        return false;
                    }
                    // The bottom crystal determines the band for the rest of its column.
                    var below = context.level().getBlockState(context.pos().below()).getBlock();
                    return !(below instanceof TunedCrystalBlock) || below == crystal;
                })
                .errorHandler((context, ignored) -> {
                    // GT reports every failed alternative. Show one error with only the valid bands.
                    if (preferred) {
                        var below = context.level().getBlockState(context.pos().below()).getBlock();
                        var expected = below instanceof TunedCrystalBlock ? List.of(below) : bands;
                        context.appendError(new BlockMatchingError(context.pos(), expected));
                    }
                }).build();
            if (preferred) {
                choices.addFirst(choice.setPriority(1));
            } else {
                choices.add(choice);
            }
        });
        return MultiPredicate.or(choices);
    }
}
