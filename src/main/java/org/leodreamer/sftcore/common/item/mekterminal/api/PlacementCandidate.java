package org.leodreamer.sftcore.common.item.mekterminal.api;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Accessors(fluent = true, chain = true)
public class PlacementCandidate {

    @Getter
    @Setter
    private @Nullable BlockState state;
    @Getter
    @Setter
    private @Nullable Item item;
    @Getter
    @Setter
    private boolean consumeItem = true;

    private static final PlacementCandidate AIR = new PlacementCandidate();

    public static PlacementCandidate air() {
        return AIR;
    }

    public static PlacementCandidate simple(Holder<? extends Block> block) {
        return simple(block.value());
    }

    public static PlacementCandidate simple(Block block) {
        return new PlacementCandidate().state(block.defaultBlockState()).item(block.asItem());
    }

    @SafeVarargs
    public static PlacementCandidate anyOf(InventorySnapshot snapshot, Holder<? extends Block>... candidates) {
        return anyOf(
            snapshot, Arrays.stream(candidates).map(PlacementCandidate::simple).toArray(PlacementCandidate[]::new)
        );
    }

    public static PlacementCandidate anyOf(InventorySnapshot snapshot, Block... candidates) {
        return anyOf(
            snapshot, Arrays.stream(candidates).map(PlacementCandidate::simple).toArray(PlacementCandidate[]::new)
        );
    }

    public static PlacementCandidate anyOf(InventorySnapshot snapshot, PlacementCandidate... candidates) {
        for (var candidate : candidates) {
            if (!candidate.isAir() && snapshot.count(candidate.item()) > 0) {
                snapshot.takeVirtual(candidate.item());
                return candidate;
            }
        }
        return air();
    }

    public boolean isAir() {
        return state == null;
    }

    public Placement toPlacement(BlockPos pos) {
        if (isAir()) {
            throw new IllegalStateException("Air candidate cannot be converted to placement");
        }
        return new Placement(pos, state, item, consumeItem);
    }
}
