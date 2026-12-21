package org.leodreamer.sftcore.common.item.advterminal;

import org.leodreamer.sftcore.common.item.advterminal.AdvTerminalSettings.Option;
import org.leodreamer.sftcore.common.item.advterminal.BlockSelector.Candidate;

import com.gregtechceu.gtceu.api.block.MetaMachineBlock;
import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.api.multiblock.MultiPredicate;
import com.gregtechceu.gtceu.api.multiblock.pattern.BlockPattern;
import com.gregtechceu.gtceu.api.multiblock.util.AbstractStructureHelper;
import com.gregtechceu.gtceu.client.mui.schema.MutableSchema;
import com.gregtechceu.gtceu.client.renderer.PatternPreviewRenderer;
import com.gregtechceu.gtceu.config.ConfigHolder;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import it.unimi.dsi.fastutil.longs.Long2ReferenceOpenHashMap;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.common.CommonHooks;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiPredicate;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class AdvTerminalMultiblockBuilder {

    private final MultiblockControllerMachine controller;
    private final Level level;
    private final AdvTerminalSettings settings;
    private final BlockSelector selector;
    private final List<Cell> layout = new ArrayList<>();
    private final Map<BlockPos, BlockState> structure = new HashMap<>();
    private final List<BlockPos> placedParts = new ArrayList<>();

    private record Cell(BlockPos pos, MultiPredicate predicate, BlockSelector.Layer layer) {}

    public AdvTerminalMultiblockBuilder(
        MultiblockControllerMachine controller,
        BlockPattern pattern,
        ItemStack terminal
    ) {
        this.controller = controller;
        level = controller.getLevel();
        settings = AdvTerminalSettings.read(terminal);
        var front = controller.getFrontFacing();
        var up = controller.getUpwardsFacing();
        boolean flipped = settings.enabled(Option.FLIP) != controller.isFlipped();
        selector = new BlockSelector(settings, front, up, flipped);
        collectLayout(pattern, front, up, flipped);
    }

    private void collectLayout(BlockPattern pattern, Direction front, Direction up, boolean flipped) {
        var start = controller.getBlockPos().mutable();
        pattern.getOffset().apply(start, front, up, flipped);
        var directions = pattern.getDirections();
        var depth = directions[0].getRelativeFacing(front, up, flipped);
        var vertical = directions[1].getRelativeFacing(front, up, flipped);
        var horizontal = directions[2].getRelativeFacing(front, up, flipped);
        for (var slice : pattern.getSlices()) {
            int repeats = Math.clamp(settings.repeats(), slice.getMinRepeats(), slice.getMaxRepeats());
            for (int repeat = 0; repeat < repeats; repeat++) {
                var layer = selector.new Layer();
                var rowStart = start.mutable();
                for (var row : slice.getPattern()) {
                    var pos = rowStart.mutable();
                    for (char symbol : row) {
                        var predicate = pattern.getPredicates().get(symbol);
                        if (
                            !predicate.isAir() && !predicate.isAny() && !predicate.isController() &&
                                !pos.equals(controller.getBlockPos())
                        ) {
                            layout.add(new Cell(pos.immutable(), predicate, layer));
                        }
                        pos.move(horizontal);
                    }
                    rowStart.move(vertical);
                }
                start.move(depth);
            }
        }
    }

    public void build(ServerPlayer player) {
        var materials = new MaterialSource(player, settings.enabled(Option.USE_AE));
        if (settings.enabled(Option.DISMANTLE)) {
            dismantle(player, materials);
            return;
        }
        populate((cell, candidate) -> place(player, materials, cell, candidate));
        controller.checkAndFormStructure();
    }

    private void populate(BiPredicate<Cell, Candidate> place) {
        structure.put(controller.getBlockPos(), controller.getBlockState());
        var pending = new ArrayList<Cell>();
        // Count existing parts first, even when they appear at the end of a repeated layer.
        for (var cell : layout) {
            var pos = cell.pos();
            if (!level.isInWorldBounds(pos) || !level.isLoaded(pos)) {
                continue;
            }
            var current = level.getBlockState(pos);
            if (current.isAir()) {
                pending.add(cell);
            } else if (selector.matches(cell.predicate(), current.getBlock())) {
                var replacement = selector.replacement(cell.predicate(), current.getBlock());
                if (replacement == null || !placeAndRecord(cell, replacement, place)) {
                    structure.put(pos, current);
                }
                cell.layer().count(cell.predicate(), structure.get(pos).getBlock());
            }
        }
        for (var cell : pending) {
            cell.layer().place(cell.predicate(), candidate -> placeAndRecord(cell, candidate, place));
        }
        var directions = new ArrayList<>(List.of(AbstractStructureHelper.DIRECTIONS_IN_ORDER));
        directions.remove(controller.getFrontFacing());
        directions.addFirst(controller.getFrontFacing());
        placedParts.forEach(pos -> faceOutwards(pos, directions));
    }

    private boolean placeAndRecord(Cell cell, Candidate candidate, BiPredicate<Cell, Candidate> place) {
        if (!place.test(cell, candidate)) {
            return false;
        }
        var target = candidate.state();
        structure.put(cell.pos(), target);
        if (target.getBlock() instanceof MetaMachineBlock) {
            placedParts.add(cell.pos());
        }
        return true;
    }

    private void faceOutwards(BlockPos pos, List<Direction> directions) {
        var state = structure.get(pos);
        var rotation = ((MetaMachineBlock) state.getBlock()).getRotationState();
        if (rotation == RotationState.NONE) {
            return;
        }
        var machine = level.isClientSide() ? null : MetaMachine.getMachine(level, pos);
        for (var side : directions) {
            if (!rotation.test(side) || structure.containsKey(pos.relative(side))) {
                continue;
            }
            if (machine != null && machine.getFrontFacing() != side) {
                if (!machine.isFacingValid(side)) {
                    continue;
                }
                machine.setFrontFacing(side);
            }
            structure.put(pos, state.setValue(rotation.property, side));
            return;
        }
    }

    private boolean place(ServerPlayer player, MaterialSource materials, Cell cell, Candidate candidate) {
        var target = candidate.state();
        var pos = cell.pos();
        var current = level.getBlockState(pos);
        if (!level.mayInteract(player, pos) || !player.mayUseItemAt(pos, Direction.UP, player.getMainHandItem())) {
            return false;
        }
        if (target.getBlock() instanceof LiquidBlock) {
            return current.isAir() && materials.placeFluid(pos, target);
        }
        if (!(target.getBlock().asItem() instanceof BlockItem item)) {
            return false;
        }
        if (!current.isAir() && selector.replacement(cell.predicate(), current.getBlock()) != candidate) {
            return false;
        }
        return materials.useItem(item, stack -> {
            if (level.getBlockState(pos) != current || (!current.isAir() && removalBlocked(player, pos, current))) {
                return false;
            }
            var drops = drops(player, pos, current);
            if (!candidate.orientation().isEmpty()) {
                stack.set(DataComponents.BLOCK_STATE, candidate.orientation());
            }
            var hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
            // Only replace the validated target. Never clear the old block before BlockItem accepts placement.
            var context = new BlockPlaceContext(player, InteractionHand.MAIN_HAND, stack, hit) {

                {
                    replaceClicked = true;
                }
            };
            if (!item.place(context).consumesAction()) {
                return false;
            }
            drops.forEach(materials::store);
            return true;
        });
    }

    private void dismantle(ServerPlayer player, MaterialSource materials) {
        boolean changed = false;
        for (var cell : layout) {
            var pos = cell.pos();
            if (!level.isInWorldBounds(pos) || !level.isLoaded(pos) || !level.mayInteract(player, pos)) {
                continue;
            }
            var state = level.getBlockState(pos);
            if (
                state.isAir() || !selector.matches(cell.predicate(), state.getBlock()) ||
                    removalBlocked(player, pos, state)
            ) {
                continue;
            }
            if (!changed) {
                controller.invalidateStructure();
                changed = true;
            }
            var drops = drops(player, pos, state);
            int flags = state.getBlock() instanceof LiquidBlock ? Block.UPDATE_CLIENTS : Block.UPDATE_ALL;
            if (level.setBlock(pos, Blocks.AIR.defaultBlockState(), flags)) {
                drops.forEach(materials::store);
            }
        }
        if (changed) {
            controller.onPartUnload();
        }
    }

    private boolean removalBlocked(ServerPlayer player, BlockPos pos, BlockState state) {
        boolean breakable = state.getDestroySpeed(level, pos) >= 0;
        return !breakable ||
            CommonHooks.fireBlockBreak(level, player.gameMode.getGameModeForPlayer(), player, pos, state)
                .isCanceled() ||
            level.getBlockState(pos) != state;
    }

    private List<ItemStack> drops(ServerPlayer player, BlockPos pos, BlockState state) {
        if (player.isCreative() || state.isAir() || state.getBlock() instanceof LiquidBlock) {
            return List.of();
        }
        return Block
            .getDrops(state, player.serverLevel(), pos, level.getBlockEntity(pos), player, player.getMainHandItem());
    }

    @OnlyIn(Dist.CLIENT)
    public void preview() {
        populate((cell, candidate) -> true);
        var blocks = new Long2ReferenceOpenHashMap<BlockState>();
        var min = controller.getBlockPos().mutable();
        for (var pos : structure.keySet()) {
            min.set(
                Math.min(min.getX(), pos.getX()), Math.min(min.getY(), pos.getY()), Math.min(min.getZ(), pos.getZ())
            );
        }
        structure.forEach((pos, state) -> blocks.put(pos.subtract(min).asLong(), state));
        PatternPreviewRenderer.INSTANCE.showPreviewCycleLevel(
            min.immutable(), new MutableSchema(blocks),
            ConfigHolder.INSTANCE.client.inWorldPreviewDuration * 20
        );
    }
}
