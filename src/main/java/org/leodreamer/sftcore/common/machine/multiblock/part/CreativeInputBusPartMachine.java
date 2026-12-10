package org.leodreamer.sftcore.common.machine.multiblock.part;

import org.leodreamer.sftcore.api.misc.UnlimitedItemStackTransfer;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.blockentity.IPaintable;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.TickableSubscription;
import com.gregtechceu.gtceu.api.machine.feature.IMuiMachine;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IDistinctPart;
import com.gregtechceu.gtceu.api.machine.multiblock.part.TieredIOPartMachine;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableItemStackHandler;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.sync_system.annotations.SaveField;
import com.gregtechceu.gtceu.api.transfer.item.CustomItemStackHandler;
import com.gregtechceu.gtceu.common.item.behavior.IntCircuitBehaviour;
import com.gregtechceu.gtceu.config.ConfigHolder;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.world.item.ItemStack;

import brachy.modularui.factory.PosGuiData;
import brachy.modularui.screen.UISettings;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widget.ParentWidget;
import brachy.modularui.widgets.layout.Grid;
import brachy.modularui.widgets.slot.ModularSlot;
import brachy.modularui.widgets.slot.PhantomItemSlot;
import brachy.modularui.widgets.slot.SlotGroup;
import lombok.Getter;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.IntFunction;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class CreativeInputBusPartMachine extends TieredIOPartMachine implements IDistinctPart, IPaintable, IMuiMachine {

    private static final int GRID_SIZE = 5;

    @Getter
    @SaveField
    private final NotifiableItemStackHandler inventory;

    @Nullable
    protected TickableSubscription autoIOSubs;

    @Getter
    @SaveField
    protected final NotifiableItemStackHandler circuitInventory;

    @SaveField
    private final UnlimitedItemStackTransfer creativeStorage;

    public CreativeInputBusPartMachine(BlockEntityCreationInfo holder) {
        super(holder, GTValues.MAX, IO.IN);
        this.inventory = this.attachTrait(
            new InfinityItemStackHandler(getInventorySize(), io, io, UnlimitedItemStackTransfer::new)
                .shouldDropInventoryInWorld(false)
        );
        this.circuitInventory = this.attachTrait(
            new NotifiableItemStackHandler(1, IO.IN, IO.NONE).setFilter(IntCircuitBehaviour::isIntegratedCircuit)
                .shouldDropInventoryInWorld(!ConfigHolder.INSTANCE.machines.ghostCircuit).shouldSearchContent(false)
        );
        this.creativeStorage = new UnlimitedItemStackTransfer(this.getInventorySize());
    }

    protected int getInventorySize() {
        return GRID_SIZE * GRID_SIZE;
    }

    @Override
    public void onLoad() {
        super.onLoad();
        refillInventory();
        getHandlerList().setColor(getPaintingColor());
        updateInventorySubscription();
    }

    @Override
    public void onUnload() {
        super.onUnload();
        if (autoIOSubs != null) {
            autoIOSubs.unsubscribe();
            autoIOSubs = null;
        }
    }

    @Override
    public void onPaintingColorChanged(int color) {
        getHandlerList().setColor(color, true);
    }

    @Override
    public int tintColor(int index) {
        if (index == 9) {
            return getRealColor();
        }
        return -1;
    }

    @Override
    public boolean isDistinct() {
        return getInventory().isDistinct() && circuitInventory.isDistinct();
    }

    @Override
    public void setDistinct(boolean isDistinct) {
        getInventory().setDistinct(isDistinct);
        circuitInventory.setDistinct(isDistinct);
    }

    @Override
    public boolean supportsDistinct() {
        return true;
    }

    protected void autoKeep() {
        if (getOffsetTimer() % 5 == 0) {
            refillInventory();
        }
    }

    private void refillInventory() {
        for (int slot = 0; slot < getInventorySize(); slot++) {
            var configured = creativeStorage.getStackInSlot(slot).copyWithCount(Integer.MAX_VALUE);
            if (!ItemStack.matches(inventory.getStackInSlot(slot), configured)) {
                inventory.setStackInSlot(slot, configured);
            }
        }
    }

    private boolean hasConfiguredItems() {
        for (int slot = 0; slot < creativeStorage.getSlots(); slot++) {
            if (!creativeStorage.getStackInSlot(slot).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    protected void updateInventorySubscription() {
        if (hasConfiguredItems()) {
            autoIOSubs = subscribeServerTick(autoIOSubs, this::autoKeep);
        } else if (autoIOSubs != null) {
            autoIOSubs.unsubscribe();
            autoIOSubs = null;
        }
    }

    @Override
    public void buildMainUI(
        ParentWidget<?> mainWidget, PosGuiData guiData, PanelSyncManager syncManager, UISettings settings
    ) {
        var slotGroup = new SlotGroup("creative_input_bus", GRID_SIZE, false);
        mainWidget.child(
            new Grid().coverChildren().center().gridOfSizeHeight(
                getInventorySize(), GRID_SIZE,
                (x, y, index) -> new PhantomItemSlot().slot(
                    new ModularSlot(creativeStorage, index).slotGroup(slotGroup)
                        .filter(stack -> canSetCreativeSlot(index, stack))
                        .changeListener((newItem, amount, client, init) -> {
                            if (!client && !init) {
                                updateCreativeSlot(index, newItem);
                            }
                        })
                )
            )
        );
    }

    private boolean canSetCreativeSlot(int slot, ItemStack stack) {
        if (stack.isEmpty()) {
            return true;
        }
        for (int i = 0; i < getInventorySize(); i++) {
            if (i != slot && creativeStorage.getStackInSlot(i).is(stack.getItem())) {
                return false;
            }
        }
        return true;
    }

    private void updateCreativeSlot(int slot, ItemStack stack) {
        creativeStorage.setStackInSlot(slot, stack.copyWithCount(1));
        inventory.setStackInSlot(slot, stack.copyWithCount(Integer.MAX_VALUE));
        updateInventorySubscription();
    }

    private static class InfinityItemStackHandler extends NotifiableItemStackHandler {

        public InfinityItemStackHandler(
            int slots,
            IO handlerIO,
            IO capabilityIO,
            IntFunction<CustomItemStackHandler> storageFactory
        ) {
            super(slots, handlerIO, capabilityIO, storageFactory);
        }

        @Override
        public List<SizedIngredient> handleRecipeInner(
            IO io, @Nullable GTRecipe recipe, List<SizedIngredient> left, boolean simulate
        ) {
            return super.handleRecipeInner(io, recipe, left, true);
        }
    }
}
