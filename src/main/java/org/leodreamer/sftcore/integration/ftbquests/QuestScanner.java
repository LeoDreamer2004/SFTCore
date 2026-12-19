package org.leodreamer.sftcore.integration.ftbquests;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.level.material.Fluids;

import appeng.api.config.FuzzyMode;
import appeng.api.networking.IGrid;
import appeng.api.stacks.AEFluidKey;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.KeyCounter;
import dev.ftb.mods.ftbquests.integration.item_filtering.ItemMatchingSystem;
import dev.ftb.mods.ftbquests.item.MissingItem;
import dev.ftb.mods.ftbquests.quest.TeamData;
import dev.ftb.mods.ftbquests.quest.task.FluidTask;
import dev.ftb.mods.ftbquests.quest.task.ItemTask;
import dev.ftb.mods.ftbquests.quest.task.Task;
import it.unimi.dsi.fastutil.objects.Object2LongMap;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class QuestScanner {

    public interface Holder {

        QuestScanner sftcore$questScanner();
    }

    private static final int MAX_UPDATES = 64;

    private List<Task> source = List.of();
    private final List<Target> active = new ArrayList<>();

    void scan(TeamData team, List<Task> tasks, IGrid grid, KeyCounter receipts) {
        // FTB replaces the submit list when reloading quests. Team progress invalidates the scanner separately.
        if (source != tasks) {
            rebuild(team, tasks);
        }
        if (active.isEmpty()) {
            return;
        }
        var inventory = grid.getStorageService().getCachedInventory();
        int updates = 0;
        for (var target : active) {
            var task = target.task();
            long current = team.getProgress(task);
            long goal = task.getMaxProgress();
            if (current >= goal) {
                continue;
            }
            long amount = target.count(receipts, true, goal);
            if (amount < goal) {
                amount = Math.max(amount, target.count(inventory, false, goal));
            }
            if (amount > current && eligible(team, task)) {
                team.setProgress(task, amount);
                if (++updates >= MAX_UPDATES) {
                    break;
                }
            }
        }
    }

    private void rebuild(TeamData team, List<Task> tasks) {
        active.clear();
        for (var task : tasks) {
            if (task.consumesResources() || !eligible(team, task)) {
                continue;
            }
            if (task instanceof ItemTask item && !item.isOnlyFromCrafting() && !item.isTaskScreenOnly()) {
                var stack = item.getItemStack();
                if (!stack.isEmpty() && !(stack.getItem() instanceof MissingItem)) {
                    var key = Objects.requireNonNull(AEItemKey.of(stack));
                    active.add(
                        new Target(
                            item, key, ItemMatchingSystem.INSTANCE.isItemFilter(stack),
                            bucketFluid(item)
                        )
                    );
                }
            } else if (task instanceof FluidTask fluid) {
                active.add(new Target(fluid, AEFluidKey.of(fluid.getFluid()), false, null));
            }
        }
        source = tasks;
    }

    private static boolean eligible(TeamData team, Task task) {
        var quest = task.getQuest();
        if (team.isCompleted(task) || !team.canStartTasks(quest)) {
            return false;
        }
        if (!quest.getRequireSequentialTasks()) {
            return true;
        }
        var tasks = quest.getTasksAsList();
        int index = tasks.indexOf(task);
        return index == 0 || index > 0 && team.isCompleted(tasks.get(index - 1));
    }

    @Nullable
    private static AEFluidKey bucketFluid(ItemTask task) {
        // Only the fluid's own bucket qualifies, never a fish bucket, tank or custom component variant.
        if (
            task.getItemStack().getItem() instanceof BucketItem bucket && bucket.content != Fluids.EMPTY &&
                bucket.content.getBucket() == bucket && task.test(bucket.getDefaultInstance())
        ) {
            return AEFluidKey.of(bucket.content);
        }
        return null;
    }

    private record Target(Task task, AEKey key, boolean filter, @Nullable AEFluidKey bucketFluid) {

        long count(KeyCounter stacks, boolean peaks, long goal) {
            if (bucketFluid != null && stacks.get(bucketFluid) > 0) {
                return goal;
            }
            if (!(task instanceof ItemTask item)) {
                return Math.min(goal, stacks.get(key));
            }
            // The primary-key index limits ordinary tasks to variants of one item.
            var candidates = filter ? stacks :
                stacks.findFuzzy(key, FuzzyMode.IGNORE_ALL);
            long total = 0;
            for (var entry : candidates) {
                long amount = entry.getLongValue();
                if (
                    amount <= 0 || !(entry.getKey() instanceof AEItemKey candidate) ||
                        !item.test(candidate.getReadOnlyStack())
                ) {
                    continue;
                }
                // Only a live inventory snapshot can safely sum different matching variants.
                total = peaks ? Math.max(total, amount) : total + Math.min(goal - total, amount);
                if (total >= goal) {
                    return goal;
                }
            }
            return total;
        }
    }
}
