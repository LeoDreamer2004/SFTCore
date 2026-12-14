package org.leodreamer.sftcore.common.machine.multiblock.part;

import org.leodreamer.sftcore.api.gui.chemical.ChemicalGuiHelper;
import org.leodreamer.sftcore.common.data.SFTDataComponents;
import org.leodreamer.sftcore.common.machine.trait.MEOutputBuffer;
import org.leodreamer.sftcore.common.machine.trait.chemical.NotifiableChemicalTank;
import org.leodreamer.sftcore.integration.ae2.gui.AEChemicalStackDisplayWidget;
import org.leodreamer.sftcore.integration.ae2.gui.MEOutputUI;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.sync_system.annotations.SaveField;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;

import brachy.modularui.factory.PosGuiData;
import brachy.modularui.screen.UISettings;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widget.ParentWidget;
import mekanism.api.chemical.ChemicalStack;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

/**
 * Copy version for chemical from {@link com.gregtechceu.gtceu.integration.ae2.machine.MEOutputHatchPartMachine}
 */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class MEChemicalOutputHatchPartMachine extends MEChemicalHatchPartMachine {

    @SaveField
    private MEOutputBuffer buffer;

    public MEChemicalOutputHatchPartMachine(BlockEntityCreationInfo info) {
        super(info, IO.OUT);
    }

    @Override
    protected NotifiableChemicalTank createTank(long initialCapacity, int slots) {
        this.buffer = new MEOutputBuffer();
        return new InaccessibleInfiniteChemicalTank();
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
        buffer
            .restore(input.getOrDefault(SFTDataComponents.ME_OUTPUT_BUFFER, List.of()), ChemicalGuiHelper::isChemical);
    }

    @Override
    protected boolean shouldSubscribe() {
        return super.shouldSubscribe() && !buffer.isEmpty();
    }

    @Override
    protected void autoIO() {
        if (shouldSyncME()) {
            buffer.flush(this, actionSource);
            updateTankSubscription();
        }
    }

    @Override
    public void buildMainUI(
        ParentWidget<?> mainWidget, PosGuiData guiData, PanelSyncManager syncManager,
        UISettings settings
    ) {
        mainWidget.child(MEOutputUI.build(syncManager, this, buffer, AEChemicalStackDisplayWidget::new));
    }

    private class InaccessibleInfiniteChemicalTank extends NotifiableChemicalTank {

        public InaccessibleInfiniteChemicalTank() {
            super(1, Long.MAX_VALUE, IO.OUT, IO.NONE);
            buffer.setOnContentsChanged(() -> {
                MEChemicalOutputHatchPartMachine.this.setChanged();
                onContentsChanged();
            });
        }

        @Override
        public int getChemicalTanks() {
            return 128;
        }

        @Override
        public List<Object> getContents() {
            return Collections.emptyList();
        }

        @Override
        public double getTotalContentAmount() {
            return 0;
        }

        @Override
        public boolean shouldSearchContent() {
            return false;
        }

        @Override
        public boolean isEmpty() {
            return true;
        }

        @Override
        public ChemicalStack getChemicalInTank(int tank) {
            return ChemicalStack.EMPTY;
        }

        @Override
        public void setChemicalInTank(int tank, ChemicalStack stack) {}

        @Override
        public long getChemicalTankCapacity(int tank) {
            return Long.MAX_VALUE;
        }

        @Override
        public boolean isValid(int tank, ChemicalStack stack) {
            return true;
        }

        @Override
        public List<ChemicalStack> handleRecipeInner(
            IO io, @Nullable GTRecipe recipe, List<ChemicalStack> left, boolean simulate
        ) {
            if (io != IO.OUT) {
                return left;
            }

            for (var it = left.iterator(); it.hasNext();) {
                var chemical = it.next();

                if (chemical == null || chemical.isEmpty()) {
                    it.remove();
                    continue;
                }

                long accepted = buffer
                    .insert(ChemicalGuiHelper.getChemicalKey(chemical), chemical.getAmount(), simulate);
                if (accepted <= 0) {
                    continue;
                }

                long remaining = chemical.getAmount() - accepted;
                if (remaining <= 0) {
                    it.remove();
                } else {
                    chemical.setAmount(remaining);
                }
            }

            return left;
        }
    }
}
