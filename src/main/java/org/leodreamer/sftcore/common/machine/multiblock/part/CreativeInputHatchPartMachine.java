package org.leodreamer.sftcore.common.machine.multiblock.part;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.blockentity.IPaintable;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.TickableSubscription;
import com.gregtechceu.gtceu.api.machine.feature.IMuiMachine;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IDistinctPart;
import com.gregtechceu.gtceu.api.machine.multiblock.part.TieredIOPartMachine;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableFluidTank;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.sync_system.annotations.SaveField;
import com.gregtechceu.gtceu.api.transfer.fluid.CustomFluidTank;
import com.gregtechceu.gtceu.common.mui.GTGuiTextures;

import net.minecraft.MethodsReturnNonnullByDefault;

import brachy.modularui.factory.PosGuiData;
import brachy.modularui.screen.UISettings;
import brachy.modularui.value.sync.FluidSlotSyncHandler;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widget.ParentWidget;
import brachy.modularui.widgets.layout.Grid;
import brachy.modularui.widgets.slot.FluidSlot;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import org.jetbrains.annotations.Nullable;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class CreativeInputHatchPartMachine extends TieredIOPartMachine
    implements IDistinctPart, IPaintable, IMuiMachine {

    private static final int SLOT_COUNT = 9;

    @SaveField
    public final NotifiableFluidTank tank;

    @Nullable
    protected TickableSubscription autoIOSubs;

    @SaveField
    private final CustomFluidTank[] creativeTanks;

    public CreativeInputHatchPartMachine(BlockEntityCreationInfo holder) {
        super(holder, GTValues.MAX, IO.IN);
        this.tank = this.attachTrait(new InfinityFluidTank(SLOT_COUNT, Integer.MAX_VALUE, IO.IN));
        this.creativeTanks = new CustomFluidTank[SLOT_COUNT];
        for (int i = 0; i < this.creativeTanks.length; i++) {
            int index = i;
            var marker = new MarkerTank();
            marker.setValidator(fluid -> canSetCreativeTank(index, fluid));
            marker.setOnContentsChanged(() -> {
                refillTank(index);
                updateTankSubscription();
                setChanged();
            });
            this.creativeTanks[i] = marker;
        }
    }

    // ***** Initialization ******//
    @Override
    public void onLoad() {
        super.onLoad();
        refillTanks();
        getHandlerList().setColor(getPaintingColor());
        updateTankSubscription();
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

    protected void updateTankSubscription() {
        if (hasConfiguredFluids()) {
            autoIOSubs = subscribeServerTick(autoIOSubs, this::autoKeep);
        } else if (autoIOSubs != null) {
            autoIOSubs.unsubscribe();
            autoIOSubs = null;
        }
    }

    protected void autoKeep() {
        if (getOffsetTimer() % 5 == 0) {
            refillTanks();
        }
    }

    private void refillTanks() {
        for (int slot = 0; slot < SLOT_COUNT; slot++) {
            refillTank(slot);
        }
    }

    private void refillTank(int slot) {
        var configured = creativeTanks[slot].getFluid().copyWithAmount(Integer.MAX_VALUE);
        if (!FluidStack.matches(tank.getFluidInTank(slot), configured)) {
            tank.setFluidInTank(slot, configured);
        }
    }

    private boolean hasConfiguredFluids() {
        for (var creativeTank : creativeTanks) {
            if (!creativeTank.getFluid().isEmpty()) {
                return true;
            }
        }
        return false;
    }

    // ********** GUI ***********//
    @Override
    public void buildMainUI(
        ParentWidget<?> mainWidget, PosGuiData guiData, PanelSyncManager syncManager, UISettings settings
    ) {
        for (int i = 0; i < SLOT_COUNT; i++) {
            // Applying a UI sync drains and fills the tank. Only server markers should update the machine.
            var marker = syncManager.isClient() ? new MarkerTank() : creativeTanks[i];
            syncManager.syncValue(
                "creative_input_hatch", i, new FluidSlotSyncHandler(marker).phantom(true).controlsAmount(false)
            );
        }
        mainWidget.child(
            new Grid().coverChildren().center().gridOfSizeHeight(
                SLOT_COUNT, 3,
                (x, y, index) -> new FluidSlot().syncHandler("creative_input_hatch", index)
                    .background(GTGuiTextures.FLUID_SLOT)
            )
        );
    }

    private boolean canSetCreativeTank(int index, FluidStack fluid) {
        for (int slot = 0; slot < SLOT_COUNT; slot++) {
            if (slot != index && FluidStack.isSameFluidSameComponents(creativeTanks[slot].getFluid(), fluid)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean isDistinct() {
        return this.tank.isDistinct();
    }

    @Override
    public void setDistinct(boolean isDistinct) {
        this.tank.setDistinct(isDistinct);
    }

    @Override
    public boolean supportsDistinct() {
        return true;
    }

    private static final class MarkerTank extends CustomFluidTank {

        private MarkerTank() {
            super(1);
        }

        @Override
        protected void onContentsChanged() {
            // ModularUI keeps syncing a drained stack until it is the shared empty instance.
            if (fluid.isEmpty()) {
                fluid = FluidStack.EMPTY;
            }
            super.onContentsChanged();
        }
    }

    private static class InfinityFluidTank extends NotifiableFluidTank {

        public InfinityFluidTank(int slots, int capacity, IO io) {
            super(slots, capacity, io);
        }

        @Override
        public List<SizedFluidIngredient> handleRecipeInner(
            IO io, @Nullable GTRecipe recipe, List<SizedFluidIngredient> left, boolean simulate
        ) {
            return super.handleRecipeInner(io, recipe, left, true);
        }
    }
}
