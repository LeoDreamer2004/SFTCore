package org.leodreamer.sftcore.common.item.terminal;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.api.machine.pattern.StructurePlan;
import org.leodreamer.sftcore.client.renderer.TerminalPreview;
import org.leodreamer.sftcore.common.item.terminal.BlockSelector.Candidate;
import org.leodreamer.sftcore.common.item.terminal.TerminalLayout.Cell;
import org.leodreamer.sftcore.common.item.terminal.TerminalSettings.Option;

import com.gregtechceu.gtceu.api.block.MetaMachineBlock;
import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.api.multiblock.MultiblockWorldSavedData;
import com.gregtechceu.gtceu.api.multiblock.util.AutobuildHelper;
import com.gregtechceu.gtceu.api.multiblock.util.StructureHelper;
import com.gregtechceu.gtceu.common.data.item.GTDataComponents;
import com.gregtechceu.gtceu.common.item.behavior.TerminalBehavior.ControllerInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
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
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiPredicate;

final class TerminalBuilder {

    private static final int MAX_STEPS = 512;
    private static final int PROGRESS_INTERVAL = 10;

    private final MultiblockControllerMachine controller;
    private final Level level;
    private final TerminalSettings settings;
    private final ItemStack terminal;
    private final InteractionHand hand;
    private final ControllerInfo info;
    private final CompletableFuture<TerminalLayout> prepared;
    private final List<Direction> directions = new ArrayList<>(List.of(StructureHelper.DIRECTIONS_IN_ORDER));
    private final List<Cell> pending = new ArrayList<>();
    private final Map<BlockPos, BlockState> structure = new HashMap<>();
    private final List<BlockPos> placedParts = new ArrayList<>();

    private int scanned;
    private int filled;
    private int oriented;
    private boolean dismantled;
    private int batches;

    TerminalBuilder(MultiblockControllerMachine controller, StructurePlan plan, UseOnContext context) {
        this.controller = controller;
        terminal = context.getItemInHand();
        hand = context.getHand();
        level = controller.getLevel();
        settings = TerminalSettings.read(terminal);
        info = new ControllerInfo(controller);
        directions.remove(info.facing());
        directions.addFirst(info.facing());
        structure.put(controller.getBlockPos(), controller.getBlockState());
        prepared = TerminalLayout.atController(plan, info, settings, level.isClientSide());
    }

    boolean targets(MultiblockControllerMachine machine) {
        return controller == machine;
    }

    private boolean controllerPresent() {
        var pos = info.pos().pos();
        return !controller.isRemoved() && level.isLoaded(pos) && level.getBlockEntity(pos) == controller;
    }

    private boolean valid(ServerPlayer player) {
        var binding = terminal.get(GTDataComponents.TERMINAL_CONTROLLER_INFO);
        return player.isAlive() && !player.isSpectator() && !player.hasDisconnected() && player.level() == level &&
            player.getItemInHand(hand) == terminal && !terminal.isEmpty() &&
            TerminalSettings.read(terminal).equals(settings) &&
            binding != null && binding.definition() == info.definition() &&
            AutobuildHelper.isInAutobuildRange(player, info) &&
            controllerPresent() &&
            controller.getFrontFacing() == info.facing() && controller.getUpwardsFacing() == info.upFace();
    }

    boolean advance(ServerPlayer player, long deadline) {
        if (!valid(player)) {
            if (batches > 0) {
                finish(player);
            }
            return true;
        }
        if (!prepared.isDone()) {
            return false;
        }
        if (prepared.isCompletedExceptionally()) {
            SFTCore.LOGGER
                .error("Failed to prepare terminal layout for {}", info.definition().getId(), prepared.exceptionNow());
            return true;
        }
        var layout = prepared.resultNow();
        boolean remove = settings.enabled(Option.DISMANTLE);
        boolean readyToFinish = !hasNext(layout);
        if (!readyToFinish) {
            runBatch(player, layout, remove, deadline);
        }
        if (readyToFinish || !hasNext(layout) && System.nanoTime() < deadline) {
            finish(player);
            return true;
        }
        if (++batches % PROGRESS_INTERVAL == 0) {
            // Each position needs a scan and, only if empty, a second pass for placement.
            int size = layout.cells.size();
            int percent = remove ? scanned * 100 / size : (2 * scanned - pending.size() + filled) * 50 / size;
            String label = remove ? TerminalText.DISMANTLE : TerminalText.CONSTRUCT;
            player.displayClientMessage(Component.translatable(label).append(" " + Math.min(percent, 99) + "%"), true);
        }
        return false;
    }

    private void runBatch(ServerPlayer player, TerminalLayout layout, boolean remove, long deadline) {
        var materials = new MaterialSource(player, terminal, settings.enabled(Option.USE_AE));
        BiPredicate<Cell, Candidate> place = (cell, candidate) -> place(player, materials, layout, cell, candidate);

        // GTM otherwise rechecks the entire unfinished structure on every block change.
        // Unsubscribe only this controller for the duration of this batch, never across ticks.
        var data = MultiblockWorldSavedData.getOrCreate(player.serverLevel());
        var pattern = controller.getDefaultPatternState();
        boolean defer = !remove && !controller.isFormed() && controller.getStructureNames().size() == 1 &&
            data.mapping.getOrDefault(controller.getBlockPos(), Set.of()).contains(pattern);
        if (defer) {
            data.removeMapping(pattern);
        }
        try {
            for (int step = 0; step < MAX_STEPS && hasNext(layout); step++) {
                if (remove) {
                    // Remove doors and other supported blocks before taking out their floor.
                    dismantle(player, materials, layout, layout.cells.get(layout.cells.size() - 1 - scanned++));
                } else {
                    populateNext(layout, place);
                }
                if (System.nanoTime() >= deadline) {
                    break;
                }
            }
        } finally {
            if (defer && !controller.isRemoved()) {
                data.addMapping(pattern);
            }
        }
    }

    private void finish(ServerPlayer player) {
        if (batches >= PROGRESS_INTERVAL && !player.hasDisconnected()) {
            player.displayClientMessage(Component.empty(), true);
        }
        if (!controllerPresent()) {
            return;
        }
        if (dismantled) {
            controller.onPartUnload();
        } else if (!settings.enabled(Option.DISMANTLE)) {
            controller.checkAndFormStructure();
        }
    }

    private boolean hasNext(TerminalLayout layout) {
        return scanned < layout.cells.size() || filled < pending.size() || oriented < placedParts.size();
    }

    private void populateNext(TerminalLayout layout, BiPredicate<Cell, Candidate> place) {
        // Count existing parts first, even when they appear at the end of a repeated layer.
        if (scanned < layout.cells.size()) {
            scan(layout, layout.cells.get(scanned++), place);
        } else if (filled < pending.size()) {
            var cell = pending.get(filled++);
            if (level.isLoaded(cell.pos()) && level.getBlockState(cell.pos()).isAir()) {
                cell.layer().place(cell.predicate(), candidate -> placeAndRecord(cell, candidate, place));
            }
        } else {
            faceOutwards(placedParts.get(oriented++));
        }
    }

    private void scan(TerminalLayout layout, Cell cell, BiPredicate<Cell, Candidate> place) {
        var pos = cell.pos();
        if (!level.isInWorldBounds(pos) || !level.isLoaded(pos)) {
            return;
        }
        var current = level.getBlockState(pos);
        if (current.isAir()) {
            pending.add(cell);
            return;
        }
        var replacement = layout.selector.replacement(cell.predicate(), current.getBlock());
        if (replacement == null && !layout.selector.matches(cell.predicate(), current.getBlock())) {
            return;
        }
        if (replacement == null || !placeAndRecord(cell, replacement, place)) {
            structure.put(pos, current);
        }
        cell.layer().count(cell.predicate(), structure.get(pos).getBlock());
    }

    private boolean placeAndRecord(Cell cell, Candidate candidate, BiPredicate<Cell, Candidate> place) {
        if (!place.test(cell, candidate)) {
            return false;
        }
        var target = candidate.state();
        structure.put(cell.pos(), target);
        if (target.getBlock() instanceof MetaMachineBlock) {
            placedParts.add(cell.pos());
        } else if (!level.isClientSide() && target.getBlock() instanceof DoorBlock) {
            var above = cell.pos().above();
            structure.put(above, level.getBlockState(above));
        }
        return true;
    }

    private void faceOutwards(BlockPos pos) {
        var state = structure.get(pos);
        var rotation = ((MetaMachineBlock) state.getBlock()).getRotationState();
        if (
            rotation == RotationState.NONE ||
                !level.isClientSide() && (!level.isLoaded(pos) || !level.getBlockState(pos).is(state.getBlock()))
        ) {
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

    private boolean place(
        ServerPlayer player, MaterialSource materials, TerminalLayout layout, Cell cell, Candidate candidate
    ) {
        var target = candidate.state();
        var pos = cell.pos();
        var current = level.getBlockState(pos);
        if (!level.mayInteract(player, pos) || !player.mayUseItemAt(pos, Direction.UP, terminal)) {
            return false;
        }
        if (target.getBlock() instanceof DoorBlock) {
            var above = pos.above();
            if (
                StructurePlan.isUpperDoor(target) || !level.isLoaded(above) || !level.isEmptyBlock(above) ||
                    !level.mayInteract(player, above) || !player.mayUseItemAt(above, Direction.UP, terminal)
            ) {
                return false;
            }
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

    private void dismantle(ServerPlayer player, MaterialSource materials, TerminalLayout layout, Cell cell) {
        var pos = cell.pos();
        if (
            !level.isInWorldBounds(pos) || !level.isLoaded(pos) || !level.mayInteract(player, pos) ||
                !player.mayUseItemAt(pos, Direction.UP, terminal)
        ) {
            return;
        }
        var state = level.getBlockState(pos);
        if (
            state.isAir() || StructurePlan.isUpperDoor(state) ||
                !layout.selector.matches(cell.predicate(), state.getBlock()) || removalBlocked(player, pos, state)
        ) {
            return;
        }
        if (!dismantled) {
            controller.invalidateStructure();
            dismantled = true;
        }
        var drops = drops(player, pos, state);
        int flags = state.getBlock() instanceof LiquidBlock ? Block.UPDATE_CLIENTS : Block.UPDATE_ALL;
        if (level.setBlock(pos, Blocks.AIR.defaultBlockState(), flags)) {
            drops.forEach(materials::store);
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
        var layout = prepared.resultNow();
        while (hasNext(layout)) {
            populateNext(layout, (cell, candidate) -> true);
        }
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
