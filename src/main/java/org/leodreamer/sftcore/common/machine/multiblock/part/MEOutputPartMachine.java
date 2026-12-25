package org.leodreamer.sftcore.common.machine.multiblock.part;

import org.leodreamer.sftcore.common.data.SFTDataComponents;
import org.leodreamer.sftcore.common.machine.trait.MEOutputBuffer;
import org.leodreamer.sftcore.integration.ae2.gui.MEOutputUI;
import org.leodreamer.sftcore.integration.ae2.logic.MERecipeOutput;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableFluidTank;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableItemStackHandler;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.sync_system.annotations.SaveField;
import com.gregtechceu.gtceu.integration.ae2.gui.AEStackDisplayWidget;
import com.gregtechceu.gtceu.integration.ae2.machine.MEBusPartMachine;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;

import appeng.api.stacks.AEFluidKey;
import appeng.api.stacks.AEItemKey;
import brachy.modularui.factory.PosGuiData;
import brachy.modularui.screen.UISettings;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widget.ParentWidget;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import org.jetbrains.annotations.Nullable;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class MEOutputPartMachine extends MEBusPartMachine {

    @SaveField
    private final MEOutputBuffer buffer;

    public MEOutputPartMachine(BlockEntityCreationInfo holder) {
        this(holder, new MEOutputBuffer());
    }

    private MEOutputPartMachine(BlockEntityCreationInfo holder, MEOutputBuffer buffer) {
        super(holder, IO.OUT, new ItemOutput(buffer));
        this.buffer = buffer;
        var tank = attachTrait(new FluidOutput());
        buffer.setOnContentsChanged(() -> {
            setChanged();
            getInventory().notifyListeners();
            tank.notifyListeners();
        });
    }

    // MEBusPartMachine hardcodes LuV instead of using the registered tier.
    @Override
    public int getTier() {
        return getDefinition().getTier();
    }

    @Override
    protected boolean shouldSubscribe() {
        return super.shouldSubscribe() && !buffer.isEmpty();
    }

    @Override
    protected void autoIO() {
        if (shouldSyncME()) {
            buffer.flush(this, actionSource);
            updateInventorySubscription();
        }
    }

    @Override
    public void saveToItem(ItemStack stack, HolderLookup.Provider registries) {
        super.saveToItem(stack, registries);
        buffer.flush(this, actionSource);
        buffer.saveToItem(stack);
    }

    @Override
    protected void applyImplicitComponents(DataComponentInput input) {
        super.applyImplicitComponents(input);
        buffer.restore(
            input.getOrDefault(SFTDataComponents.ME_OUTPUT_BUFFER, List.of()),
            key -> key instanceof AEItemKey || key instanceof AEFluidKey
        );
    }

    @Override
    public boolean isWorkingEnabled() {
        return true;
    }

    @Override
    public void buildMainUI(
        ParentWidget<?> mainWidget, PosGuiData guiData, PanelSyncManager syncManager, UISettings settings
    ) {
        mainWidget.child(MEOutputUI.build(syncManager, this, buffer, AEStackDisplayWidget::new));
    }

    private static final class ItemOutput extends NotifiableItemStackHandler implements MERecipeOutput.Handler {

        private final MEOutputBuffer buffer;
        private final MERecipeOutput output;

        private ItemOutput(MEOutputBuffer buffer) {
            super(0, IO.OUT, IO.NONE);
            this.buffer = buffer;
            this.output = new MERecipeOutput(buffer, Long.MAX_VALUE);
        }

        @Override
        public MERecipeOutput sftcore$getRecipeOutput() {
            return output;
        }

        @Override
        public ItemStack insertItemInternal(int slot, ItemStack stack, boolean simulate) {
            if (stack.isEmpty()) {
                return ItemStack.EMPTY;
            }
            int accepted = (int) buffer.insert(AEItemKey.of(stack), stack.getCount(), simulate);
            return stack.copyWithCount(stack.getCount() - accepted);
        }

        @Override
        public List<SizedIngredient> handleRecipeInner(
            IO io, @Nullable GTRecipe recipe, List<SizedIngredient> left, boolean simulate
        ) {
            return io == IO.OUT ? output.handleItems(recipe, left, simulate) : left;
        }
    }

    private final class FluidOutput extends NotifiableFluidTank implements MERecipeOutput.Handler {

        private final MERecipeOutput output = new MERecipeOutput(buffer, Long.MAX_VALUE);

        @Override
        public MERecipeOutput sftcore$getRecipeOutput() {
            return output;
        }

        private FluidOutput() {
            super(0, 0, IO.OUT, IO.NONE);
        }

        @Override
        public int fillInternal(FluidStack resource, FluidAction action) {
            return resource.isEmpty() ? 0 :
                (int) buffer.insert(AEFluidKey.of(resource), resource.getAmount(), action.simulate());
        }

        @Override
        public List<SizedFluidIngredient> handleRecipeInner(
            IO io, @Nullable GTRecipe recipe, List<SizedFluidIngredient> left, boolean simulate
        ) {
            return io == IO.OUT ? output.handleFluids(left, simulate) : left;
        }
    }
}
