package org.leodreamer.sftcore.api.pattern;

import org.leodreamer.sftcore.common.item.AdvancedTerminalBehavior;

import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.api.multiblock.MultiPredicate;
import com.gregtechceu.gtceu.api.multiblock.PredicateContext;
import com.gregtechceu.gtceu.api.multiblock.pattern.BlockPattern;
import com.gregtechceu.gtceu.api.multiblock.pattern.CurrentBlockInfo;
import com.gregtechceu.gtceu.api.multiblock.pattern.PatternSlice;
import com.gregtechceu.gtceu.api.multiblock.pattern.PatternState;
import com.gregtechceu.gtceu.api.multiblock.predicates.BasePredicate;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;

import appeng.api.config.Actionable;
import appeng.api.networking.IGrid;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEFluidKey;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import appeng.api.storage.MEStorage;
import appeng.items.tools.powered.WirelessTerminalItem;
import it.unimi.dsi.fastutil.ints.IntObjectPair;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.apache.commons.lang3.ArrayUtils;
import org.jetbrains.annotations.Nullable;
import oshi.util.tuples.Triplet;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.BiPredicate;
import java.util.function.Consumer;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class AdvancedBlockPattern {

    static final Direction[] FACINGS = { Direction.SOUTH, Direction.NORTH, Direction.WEST, Direction.EAST, Direction.UP,
        Direction.DOWN };

    static final Direction[] FACINGS_H = { Direction.SOUTH, Direction.NORTH, Direction.WEST, Direction.EAST };

    protected final BlockPattern pattern;

    protected final PatternSlice[] slices;

    protected final int[] dimensions;

    protected AdvancedBlockPattern(BlockPattern pattern) {
        this.pattern = pattern;
        this.slices = pattern.getSlices();
        this.dimensions = pattern.getDimensions();
    }

    @Nullable
    public static AdvancedBlockPattern getAdvancedBlockPattern(
        com.gregtechceu.gtceu.api.multiblock.pattern.IBlockPattern blockPattern
    ) {
        if (blockPattern instanceof BlockPattern pattern) {
            return new AdvancedBlockPattern(pattern);
        }
        return null;
    }

    public void autoBuild(
        Player player, PatternState patternState, AdvancedTerminalBehavior.AutoBuildSetting autoBuildSetting
    ) {
        var level = player.level();
        patternState.getCache().clear();
        pattern.getPredicates().values().forEach(MultiPredicate::resetLogic);
        var currentBlockInfo = patternState.getContext().getCurrentBlockInfo();
        currentBlockInfo.setLevel(level);
        var controller = patternState.getController();
        var centerPos = patternState.getControllerPos();
        if (controller == null || centerPos == null) {
            return;
        }
        var globalCount = new Object2IntOpenHashMap<BasePredicate>();
        var layerCount = new Object2IntOpenHashMap<BasePredicate>();
        var blocks = new Long2ObjectOpenHashMap<MetaMachine>();
        var posset = new LongOpenHashSet(1024, 0.5f);
        var repeat = new int[slices.length];
        for (int i = 0; i < slices.length; i++) {
            int min = slices[i].getMinRepeats();
            int max = slices[i].getMaxRepeats();
            repeat[i] = min != max ? Math.clamp(autoBuildSetting.getRepeatCount(), min, max) : min;
        }
        var meStorage = autoBuildSetting.isUseAEMode() ? findFirstAETerminalStorage(player) : null;
        var itemEntities = new ArrayList<ItemEntity>();
        var facing = controller.getFrontFacing();
        var upwardsFacing = controller.getUpwardsFacing();
        boolean flipped = autoBuildSetting.isFlipMode() != controller.isFlipped();
        var pos = centerPos.mutable();
        pattern.getOffset().apply(pos, facing, upwardsFacing, flipped);
        var sliceDirection = pattern.getDirections()[0].getRelativeFacing(facing, upwardsFacing, flipped);
        var rowDirection = pattern.getDirections()[1].getRelativeFacing(facing, upwardsFacing, flipped);
        var columnDirection = pattern.getDirections()[2].getRelativeFacing(facing, upwardsFacing, flipped);
        int sliceOffset = 0;
        for (int sliceIndex = 0; sliceIndex < slices.length; sliceIndex++) {
            var slice = slices[sliceIndex];
            for (int actualRepeats = 0; actualRepeats < repeat[sliceIndex]; actualRepeats++) {
                layerCount.clear();
                var sliceStart = pos.mutable().move(sliceDirection, sliceOffset++);
                var rowStart = sliceStart.mutable();
                var blockPos = sliceStart.mutable();
                for (int row = 0; row < dimensions[1]; row++) {
                    for (int column = 0; column < dimensions[2]; column++) {
                        var predicate = pattern.getPredicates().get(slice.charAt(row, column));
                        checkPredicate(
                            player, level, centerPos, controller, blockPos.immutable(), predicate, currentBlockInfo,
                            globalCount, layerCount, blocks, posset, itemEntities, meStorage, autoBuildSetting
                        );
                        blockPos.move(columnDirection);
                    }
                    rowStart.move(rowDirection);
                    blockPos.set(rowStart);
                }
            }
        }
        for (var entity : itemEntities) {
            if (entity != null) {
                entity.setNoPickUpDelay();
                entity.setPos(
                    player.blockPosition().getX(), player.blockPosition().getY(), player.blockPosition().getZ()
                );
                level.addFreshEntity(entity);
            }
        }
        var controllerFacing = controller.self().getFrontFacing();
        blocks.long2ObjectEntrySet().fastForEach(entry -> {
            long posLong = entry.getLongKey();
            var machine = entry.getValue();
            var machinePos = BlockPos.of(posLong);
            resetFacing(
                machinePos, machine.getBlockState(), controllerFacing,
                (p, dir) -> !posset.contains(p.relative(dir).asLong()) && machine.isFacingValid(dir),
                newState -> level.setBlock(machinePos, newState, 18)
            );
        });
    }

    protected void checkPredicate(
        Player player, Level level, BlockPos centerPos, MultiblockControllerMachine controller, BlockPos worldPos,
        MultiPredicate predicate, CurrentBlockInfo currentBlockInfo, Object2IntOpenHashMap<BasePredicate> globalCount,
        Object2IntOpenHashMap<BasePredicate> layerCount, Long2ObjectOpenHashMap<MetaMachine> blocks,
        LongOpenHashSet posset, List<ItemEntity> itemEntities, @Nullable MEStorage meStorage,
        AdvancedTerminalBehavior.AutoBuildSetting autoBuildSetting
    ) {
        if (predicate.isAir() || predicate.isAny()) {
            return;
        }
        currentBlockInfo.setCurrentPos(worldPos);
        long posLong = worldPos.asLong();
        Item originalItem = null;
        var currentState = level.getBlockState(worldPos);
        var currentBlock = currentState.getBlock();
        if (currentBlock != Blocks.AIR) {
            if (autoBuildSetting.isDemolitionMode()) {
                if (currentBlock instanceof LiquidBlock) {
                    PatternMatchUtils.forceRemoveBlock(level, worldPos);
                    return;
                }
                if (worldPos.equals(centerPos)) {
                    posset.add(posLong);
                    return;
                }
                if (!PatternMatchUtils.matchesDemolitionPredicate(currentBlock, predicate)) {
                    return;
                }
                var dropStack = new ItemStack(currentBlock);
                if (
                    currentState.hasBlockEntity() && level.getBlockEntity(worldPos) instanceof MetaMachine metaMachine
                ) {
                    metaMachine.modifyDrops(Collections.singletonList(dropStack));
                    metaMachine.saveToItem(dropStack, level.registryAccess());
                }
                long inserted = meStorage == null ? 0L :
                    meStorage.insert(AEItemKey.of(dropStack), 1L, Actionable.MODULATE, IActionSource.ofPlayer(player));
                if (!player.isCreative() && inserted == 0L && !player.addItem(dropStack)) {
                    itemEntities.add(player.drop(dropStack, false));
                }
                level.setBlockAndUpdate(worldPos, Blocks.AIR.defaultBlockState());
                return;
            }
            if (!autoBuildSetting.isReplaceMode() || !autoBuildSetting.getBlocks().contains(currentBlock)) {
                posset.add(posLong);
                testLimited(predicate, currentBlockInfo, globalCount, layerCount);
                return;
            }
            originalItem = currentBlock.asItem();
        } else if (autoBuildSetting.isDemolitionMode()) {
            return;
        }
        var candidatesToPlace = collectCandidates(
            predicate, currentBlockInfo, globalCount, layerCount, autoBuildSetting
        );
        var stacks = autoBuildSetting.apply(candidatesToPlace);
        if (stacks.isEmpty()) {
            return;
        }
        List<AEKey> aeKeys = stacks.stream().<AEKey>map(block -> {
            if (block instanceof LiquidBlock liquid) {
                return AEFluidKey.of(liquid.defaultBlockState().getFluidState().getType());
            }
            return AEItemKey.of(block.asItem());
        }).toList();
        if (
            autoBuildSetting.isReplaceMode() && originalItem != null && aeKeys.get(0) instanceof AEItemKey firstKey &&
                firstKey.getReadOnlyStack().is(originalItem)
        ) {
            return;
        }
        List<ItemStack> itemCandidates = aeKeys.stream().filter(AEItemKey.class::isInstance).map(AEItemKey.class::cast)
            .map(AEItemKey::toStack).toList();
        var foundItem = findItemFromPlayerOrAE(player, itemCandidates, meStorage);
        var stackToPlace = foundItem.getA();
        var sourceHandler = foundItem.getB();
        int sourceSlot = foundItem.getC();
        if (stackToPlace != null) {
            placeBlock(
                level, player, worldPos, posLong, originalItem, stackToPlace, sourceHandler, sourceSlot, itemEntities,
                blocks, posset, meStorage, autoBuildSetting
            );
            return;
        }
        List<AEFluidKey> fluidKeys = aeKeys.stream().filter(AEFluidKey.class::isInstance).map(AEFluidKey.class::cast)
            .toList();
        if (fluidKeys.isEmpty()) {
            return;
        }
        var key = fluidKeys.getFirst();
        if (
            player.getAbilities().instabuild || meStorage != null &&
                meStorage.extract(key, 1000, Actionable.MODULATE, IActionSource.ofPlayer(player)) == 1000
        ) {
            level.setBlock(worldPos, key.getFluid().defaultFluidState().createLegacyBlock(), 11);
        }
    }

    private Block[] collectCandidates(
        MultiPredicate predicate, CurrentBlockInfo currentBlockInfo, Object2IntOpenHashMap<BasePredicate> globalCount,
        Object2IntOpenHashMap<BasePredicate> layerCount, AdvancedTerminalBehavior.AutoBuildSetting autoBuildSetting
    ) {
        boolean foundCandidate = false;
        var candidatesToPlace = new Block[0];
        for (var subPredicate : predicate.expand()) {
            var candidates = getCandidates(subPredicate);
            var placeableCandidates = autoBuildSetting.getPlaceableCandidates(candidates, predicate.isSingle());
            if (placeableCandidates.length > 0 && subPredicate.getMinSliceCount() > 0) {
                int currentLayerCount = layerCount.getInt(subPredicate);
                if (
                    currentLayerCount < subPredicate.getMinSliceCount() &&
                        (subPredicate.getMaxSliceCount() == -1 || currentLayerCount < subPredicate.getMaxSliceCount())
                ) {
                    layerCount.addTo(subPredicate, 1);
                    candidatesToPlace = placeableCandidates;
                    foundCandidate = true;
                    break;
                }
            }
        }
        if (!foundCandidate) {
            for (var subPredicate : predicate.expand()) {
                var candidates = getCandidates(subPredicate);
                var placeableCandidates = autoBuildSetting.getPlaceableCandidates(candidates, predicate.isSingle());
                if (placeableCandidates.length > 0 && subPredicate.getMinCount() > 0) {
                    int currentGlobalCount = globalCount.getInt(subPredicate);
                    if (
                        currentGlobalCount < subPredicate.getMinCount() &&
                            (subPredicate.getMaxCount() == -1 || currentGlobalCount < subPredicate.getMaxCount())
                    ) {
                        globalCount.addTo(subPredicate, 1);
                        candidatesToPlace = placeableCandidates;
                        foundCandidate = true;
                        break;
                    }
                }
            }
        }
        if (!foundCandidate) {
            for (var subPredicate : predicate.expand()) {
                var candidates = getCandidates(subPredicate);
                var placeableCandidates = autoBuildSetting.getPlaceableCandidates(candidates, predicate.isSingle());
                if (
                    placeableCandidates.length > 0 && (subPredicate.getMaxSliceCount() == -1 ||
                        layerCount.getOrDefault(subPredicate, Integer.MAX_VALUE) != subPredicate.getMaxSliceCount()) &&
                        (subPredicate.getMaxCount() == -1 ||
                            globalCount.getOrDefault(subPredicate, Integer.MAX_VALUE) > subPredicate.getMaxCount())
                ) {
                    layerCount.addTo(subPredicate, 1);
                    globalCount.addTo(subPredicate, 1);
                    candidatesToPlace = ArrayUtils.addAll(candidatesToPlace, placeableCandidates);
                }
            }
            for (var subPredicate : predicate.expand()) {
                var candidates = getCandidates(subPredicate);
                var placeableCandidates = autoBuildSetting.getPlaceableCandidates(candidates, predicate.isSingle());
                if (
                    placeableCandidates.length > 0 && subPredicate.getMinCount() < 0 &&
                        subPredicate.getMinSliceCount() < 0
                ) {
                    candidatesToPlace = ArrayUtils.addAll(candidatesToPlace, placeableCandidates);
                }
            }
        }
        return candidatesToPlace;
    }

    private void testLimited(
        MultiPredicate predicate, CurrentBlockInfo currentBlockInfo, Object2IntOpenHashMap<BasePredicate> globalCount,
        Object2IntOpenHashMap<BasePredicate> layerCount
    ) {
        if (currentBlockInfo.getLevel() == null) {
            return;
        }
        var context = new PredicateContext(null);
        context.updateLevel(currentBlockInfo.getLevel());
        context.updatePos(currentBlockInfo.getPos());
        var matched = predicate.getPredicateAtPos(context).match();
        if (matched == null) {
            return;
        }
        int newGlobalCount = globalCount.getInt(matched) + 1;
        int newLayerCount = layerCount.getInt(matched) + 1;
        if (matched.testGlobalMax(newGlobalCount) && matched.testSliceMax(newLayerCount)) {
            globalCount.put(matched, newGlobalCount);
            layerCount.put(matched, newLayerCount);
        }
    }

    private Block[] getCandidates(BasePredicate subPredicate) {
        var candidates = subPredicate.getCandidates();
        if (candidates.isEmpty()) {
            return new Block[0];
        }
        return candidates.stream().map(info -> info.getBlockState().getBlock()).toArray(Block[]::new);
    }

    private void placeBlock(
        Level level, Player player, BlockPos worldPos, long posLong, @Nullable Item originalItem,
        ItemStack stackToPlace, @Nullable IItemHandler sourceHandler, int sourceSlot, List<ItemEntity> itemEntities,
        Long2ObjectOpenHashMap<MetaMachine> blocks, LongOpenHashSet posset, @Nullable MEStorage meStorage,
        AdvancedTerminalBehavior.AutoBuildSetting autoBuildSetting
    ) {
        boolean isCreative = player.isCreative();
        if (!isCreative && (sourceHandler == null || sourceHandler.extractItem(sourceSlot, 1, true).isEmpty())) {
            return;
        }
        var oldState = level.getBlockState(worldPos);
        boolean isReplacing = autoBuildSetting.isReplaceMode() && originalItem != null;
        if (isReplacing) {
            level.setBlock(worldPos, Blocks.AIR.defaultBlockState(), 2);
        }
        if (!(stackToPlace.getItem() instanceof BlockItem blockItem)) {
            return;
        }
        var context = new BlockPlaceContext(
            level, player, InteractionHand.MAIN_HAND, stackToPlace,
            BlockHitResult.miss(player.getEyePosition(0), Direction.UP, worldPos)
        );
        var result = blockItem.place(context);
        if (result.consumesAction()) {
            if (!isCreative) {
                var extracted = sourceHandler.extractItem(sourceSlot, 1, false);
                if (extracted.isEmpty()) {
                    level.setBlock(worldPos, isReplacing ? oldState : Blocks.AIR.defaultBlockState(), 3);
                    return;
                }
            }
            if (isReplacing) {
                if (
                    meStorage == null || meStorage
                        .insert(AEItemKey.of(originalItem), 1, Actionable.MODULATE, IActionSource.ofPlayer(player)) == 0
                ) {
                    var originalStack = new ItemStack(originalItem, 1);
                    if (!player.addItem(originalStack)) {
                        itemEntities.add(player.drop(originalStack, false));
                    }
                }
            }
            if (level.getBlockEntity(worldPos) instanceof MetaMachine metaMachine) {
                blocks.put(posLong, metaMachine);
            }
            posset.add(posLong);
        } else if (isReplacing) {
            level.setBlock(worldPos, oldState, 3);
        }
    }

    private static Triplet<ItemStack, IItemHandler, Integer> findItemFromPlayerOrAE(
        Player player, List<ItemStack> candidates, @Nullable MEStorage aeStorage
    ) {
        if (!player.isCreative()) {
            var result = findItemRecursively(
                candidates, player.getCapability(Capabilities.ItemHandler.ENTITY), player, aeStorage
            );
            if (result != null) {
                var handler = result.right();
                int slot = result.leftInt();
                return new Triplet<>(handler.getStackInSlot(slot).copy(), handler, slot);
            }
        } else {
            for (var candidate : candidates) {
                if (!candidate.isEmpty() && candidate.getItem() instanceof BlockItem) {
                    return new Triplet<>(candidate.copy(), null, -1);
                }
            }
        }
        return new Triplet<>(null, null, -1);
    }

    @Nullable
    private static IntObjectPair<IItemHandler> findItemRecursively(
        List<ItemStack> candidates, @Nullable IItemHandler handler, Player player, @Nullable MEStorage aeStorage
    ) {
        if (handler == null) {
            return null;
        }
        for (int slot = 0; slot < handler.getSlots(); slot++) {
            var stack = handler.getStackInSlot(slot);
            if (stack.isEmpty()) {
                continue;
            }
            var subCap = stack.getCapability(Capabilities.ItemHandler.ITEM);
            if (subCap != null) {
                var subResult = findItemRecursively(candidates, subCap, player, aeStorage);
                if (subResult != null) {
                    return subResult;
                }
            } else {
                if (aeStorage != null) {
                    for (var candidate : candidates) {
                        long extracted = aeStorage
                            .extract(AEItemKey.of(candidate), 1, Actionable.MODULATE, IActionSource.ofPlayer(player));
                        if (extracted > 0) {
                            var list = NonNullList.withSize(1, candidate);
                            var tempHandler = new ItemStackHandler(list);
                            return IntObjectPair.of(0, tempHandler);
                        }
                    }
                }
                if (
                    candidates.stream().anyMatch(c -> ItemStack.isSameItem(c, stack)) && !stack.isEmpty() &&
                        stack.getItem() instanceof BlockItem
                ) {
                    return IntObjectPair.of(slot, handler);
                }
            }
        }
        return null;
    }

    private void resetFacing(
        BlockPos pos, BlockState blockState, @Nullable Direction facing, BiPredicate<BlockPos, Direction> checker,
        Consumer<BlockState> consumer
    ) {
        if (blockState.hasProperty(BlockStateProperties.FACING)) {
            tryFacings(
                blockState, pos, checker, consumer, BlockStateProperties.FACING,
                facing == null ? FACINGS : ArrayUtils.addAll(new Direction[] { facing }, FACINGS)
            );
        } else if (blockState.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
            tryFacings(
                blockState, pos, checker, consumer, BlockStateProperties.HORIZONTAL_FACING,
                facing == null || facing.getAxis() == Direction.Axis.Y ? FACINGS_H :
                    ArrayUtils.addAll(new Direction[] { facing }, FACINGS_H)
            );
        }
    }

    private void tryFacings(
        BlockState blockState, BlockPos pos, BiPredicate<BlockPos, Direction> checker, Consumer<BlockState> consumer,
        Property<Direction> property, Direction[] facings
    ) {
        Direction found = null;
        for (var facing : facings) {
            if (checker.test(pos, facing)) {
                found = facing;
                break;
            }
        }
        if (found == null) {
            found = Direction.NORTH;
        }
        consumer.accept(blockState.setValue(property, found));
    }

    @Nullable
    private static MEStorage findFirstAETerminalStorage(Player player) {
        var inv = player.getCapability(Capabilities.ItemHandler.ENTITY);
        if (inv == null) {
            return null;
        }
        for (int i = 0; i < inv.getSlots(); i++) {
            var stack = inv.getStackInSlot(i);
            if (stack.isEmpty()) {
                continue;
            }
            if (stack.getItem() instanceof WirelessTerminalItem terminal) {
                IGrid grid = terminal.getLinkedGrid(stack, player.level(), player::sendSystemMessage);
                if (grid != null) {
                    return grid.getStorageService().getInventory();
                }
            }
        }
        return null;
    }
}
