package org.leodreamer.sftcore.common.item.wildcard.gui;

import com.gregtechceu.gtceu.api.transfer.item.CustomItemStackHandler;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.item.ItemStack;

import brachy.modularui.value.sync.ValueSyncHandler;
import lombok.Getter;

public class WildcardSampleSyncValue
    extends ValueSyncHandler<RegistryFriendlyByteBuf, ItemStack, WildcardSampleSyncValue> {

    @Getter
    private final CustomItemStackHandler storage;
    private ItemStack cache;

    public WildcardSampleSyncValue(CustomItemStackHandler storage) {
        this.storage = storage;
        this.cache = storage.getStackInSlot(0).copy();
        allowC2S();
    }

    @Override
    public ItemStack getValue() {
        return cache;
    }

    @Override
    public void setValue(ItemStack value, boolean setSource, boolean sync) {
        if (!value.isEmpty() && (!isValid() || !getSyncManager().isClient()) && !storage.isItemValid(0, value)) {
            value = storage.getStackInSlot(0);
        }
        cache = value.isEmpty() ? ItemStack.EMPTY : value.copyWithCount(1);
        if (setSource) {
            storage.setStackInSlot(0, cache.copy());
        }
        onValueChanged();
        if (sync) {
            sync();
        }
    }

    @Override
    public boolean updateCacheFromSource(boolean isFirstSync) {
        var value = storage.getStackInSlot(0);
        if (!isFirstSync && ItemStack.matches(cache, value)) {
            return false;
        }
        setValue(value, false, false);
        return true;
    }

    @Override
    public void notifyUpdate() {
        setValue(storage.getStackInSlot(0), false, true);
    }

    @Override
    public void write(RegistryFriendlyByteBuf buffer) {
        ItemStack.OPTIONAL_STREAM_CODEC.encode(buffer, cache);
    }

    @Override
    public void read(RegistryFriendlyByteBuf buffer) {
        setValue(ItemStack.OPTIONAL_STREAM_CODEC.decode(buffer), true, false);
    }

    @Override
    public void readOnServer(int id, RegistryFriendlyByteBuf buffer) {
        if (id == SYNC_VALUE) {
            read(buffer);
            sync();
        }
    }

    @Override
    public Class<ItemStack> getValueType() {
        return ItemStack.class;
    }
}
