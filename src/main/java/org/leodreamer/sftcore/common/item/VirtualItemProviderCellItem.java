package org.leodreamer.sftcore.common.item;

import org.leodreamer.sftcore.common.data.SFTItems;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.world.item.ItemStack;

import appeng.api.ids.AEComponents;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKeyType;
import appeng.api.stacks.GenericStack;
import appeng.items.storage.CreativeCellItem;
import appeng.util.ConfigInventory;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Set;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class VirtualItemProviderCellItem extends CreativeCellItem {

    public VirtualItemProviderCellItem(Properties props) {
        super(props);
    }

    @Override
    public ConfigInventory getConfigInventory(ItemStack is) {
        var holder = new Holder(is);
        holder.inv = new VirtualConfigInventory(63, holder::save);
        holder.inv.beginBatch();
        holder.load();
        holder.inv.endBatch();
        return holder.inv;
    }

    private static class Holder {

        private final ItemStack stack;

        private ConfigInventory inv;

        Holder(ItemStack stack) {
            this.stack = stack;
        }

        void load() {
            inv.readFromList(stack.getOrDefault(AEComponents.STORAGE_CELL_CONFIG_INV, List.of()));
        }

        void save() {
            stack.set(AEComponents.STORAGE_CELL_CONFIG_INV, inv.toList());
        }
    }

    private static class VirtualConfigInventory extends ConfigInventory {

        private VirtualConfigInventory(int size, @Nullable Runnable listener) {
            super(Set.of(AEKeyType.items()), null, Mode.CONFIG_TYPES, size, listener, false);
        }

        @Override
        public void setStack(int slot, @Nullable GenericStack stack) {
            if (stack == null) {
                super.setStack(slot, null);
            } else if (
                stack.what() instanceof AEItemKey itemKey &&
                    itemKey.getItem() == SFTItems.VIRTUAL_ITEM_PROVIDER.asItem() &&
                    !VirtualItemProviderBehavior.getVirtualItem(itemKey.getReadOnlyStack()).isEmpty()
            ) {
                var virtualItem = VirtualItemProviderBehavior.markVirtualItem(itemKey.toStack());
                super.setStack(slot, new GenericStack(AEItemKey.of(virtualItem), stack.amount()));
            }
        }
    }
}
