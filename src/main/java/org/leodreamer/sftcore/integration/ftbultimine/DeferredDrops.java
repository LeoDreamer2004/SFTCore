package org.leodreamer.sftcore.integration.ftbultimine;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;

import org.jetbrains.annotations.Nullable;

import java.util.AbstractList;
import java.util.List;
import java.util.function.Supplier;

import javax.annotation.ParametersAreNonnullByDefault;

/**
 * The common single-stack drop can stay lazy until a BlockDropsEvent listener needs an entity.
 * Access, mutation or a second drop restores the normal mutable list.
 */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class DeferredDrops extends AbstractList<ItemEntity> {

    private final List<ItemEntity> drops;
    private final ItemStack stack;
    @Nullable
    private Supplier<ItemEntity> pending;

    public DeferredDrops(List<ItemEntity> drops, ItemStack stack, Supplier<ItemEntity> pending) {
        this.drops = drops;
        this.stack = stack;
        this.pending = pending;
    }

    public boolean collect() {
        var batch = MiningBatch.current();
        if (pending == null || batch == null) {
            return false;
        }
        batch.collect(stack);
        pending = null;
        return true;
    }

    private List<ItemEntity> materialize() {
        if (pending != null) {
            var entity = pending.get();
            entity.setDefaultPickUpDelay();
            drops.add(entity);
            pending = null;
        }
        return drops;
    }

    @Override
    public int size() {
        return pending == null ? drops.size() : 1;
    }

    @Override
    public ItemEntity get(int index) {
        return materialize().get(index);
    }

    @Override
    public ItemEntity set(int index, ItemEntity element) {
        return materialize().set(index, element);
    }

    @Override
    public void add(int index, ItemEntity element) {
        materialize().add(index, element);
        modCount++;
    }

    @Override
    public ItemEntity remove(int index) {
        var removed = materialize().remove(index);
        modCount++;
        return removed;
    }
}
