package org.leodreamer.sftcore.common.item.terminal;

import org.leodreamer.sftcore.api.machine.pattern.StructurePlan;
import org.leodreamer.sftcore.client.renderer.TerminalPreview;
import org.leodreamer.sftcore.common.item.terminal.BlockSelector.Candidate;
import org.leodreamer.sftcore.common.item.terminal.TerminalLayout.Cell;
import org.leodreamer.sftcore.common.item.terminal.TerminalSettings.Option;

import com.gregtechceu.gtceu.api.block.MetaMachineBlock;
import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.api.multiblock.util.StructureHelper;
import com.gregtechceu.gtceu.common.item.behavior.TerminalBehavior.ControllerInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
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

final class TerminalBuilder {

    private final MultiblockControllerMachine controller;
    private final Level level;
    private final TerminalSettings settings;
    private final ItemStack terminal;
    private final InteractionHand hand;
    private final TerminalLayout layout;
    private final Map<BlockPos, BlockState> structure = new HashMap<>();
    private final List<BlockPos> placedParts = new ArrayList<>();

    TerminalBuilder(MultiblockControllerMachine controller, StructurePlan plan, UseOnContext context) {
        this.controller = controller;
        terminal = context.getItemInHand();
        hand = context.getHand();
        level = controller.getLevel();
        settings = TerminalSettings.read(terminal);
        layout = new TerminalLayout(plan, new ControllerInfo(controller), settings, controller.getBlockPos());
    }

    public void build(ServerPlayer player) {
        var materials = new MaterialSource(player, terminal, settings.enabled(Option.USE_AE));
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
        for (var cell : layout.cells) {
            var pos = cell.pos();
            if (!level.isInWorldBounds(pos) || !level.isLoaded(pos)) {
                continue;
            }
            var current = level.getBlockState(pos);
            if (current.isAir()) {
                pending.add(cell);
            } else {
                var replacement = layout.selector.replacement(cell.predicate(), current.getBlock());
                if (replacement == null && !layout.selector.matches(cell.predicate(), current.getBlock())) {
                    continue;
                }
                if (replacement == null || !placeAndRecord(cell, replacement, place)) {
                    structure.put(pos, current);
                }
                cell.layer().count(cell.predicate(), structure.get(pos).getBlock());
            }
        }
        for (var cell : pending) {
            cell.layer().place(cell.predicate(), candidate -> placeAndRecord(cell, candidate, place));
        }
        var directions = new ArrayList<>(List.of(StructureHelper.DIRECTIONS_IN_ORDER));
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
        if (!level.mayInteract(player, pos) || !player.mayUseItemAt(pos, Direction.UP, terminal)) {
            return false;
        }
        if (target.getBlock() instanceof LiquidBlock) {
            return current.isAir() && materials.placeFluid(pos, target);
        }
        if (!(target.getBlock().asItem() instanceof BlockItem item)) {
            return false;
        }
        if (!current.isAir() && layout.selector.replacement(cell.predicate(), current.getBlock()) != candidate) {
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
            var context = new BlockPlaceContext(player, hand, stack, hit) {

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
        for (var cell : layout.cells) {
            var pos = cell.pos();
            if (
                !level.isInWorldBounds(pos) || !level.isLoaded(pos) || !level.mayInteract(player, pos) ||
                    !player.mayUseItemAt(pos, Direction.UP, terminal)
            ) {
                continue;
            }
            var state = level.getBlockState(pos);
            if (
                state.isAir() || !layout.selector.matches(cell.predicate(), state.getBlock()) ||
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
            .getDrops(state, player.serverLevel(), pos, level.getBlockEntity(pos), player, terminal);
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
        TerminalPreview.show(min.immutable(), blocks);
    }
}
