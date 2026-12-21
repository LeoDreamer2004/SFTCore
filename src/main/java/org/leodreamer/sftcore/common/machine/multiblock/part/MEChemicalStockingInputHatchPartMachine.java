package org.leodreamer.sftcore.common.machine.multiblock.part;

import org.leodreamer.sftcore.api.gui.chemical.ChemicalGuiHelper;
import org.leodreamer.sftcore.api.gui.chemical.ExportOnlyAEChemicalSlot;
import org.leodreamer.sftcore.common.machine.trait.chemical.ExportOnlyAEChemicalList;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.api.sync_system.annotations.SaveField;
import com.gregtechceu.gtceu.api.sync_system.annotations.SyncToClient;
import com.gregtechceu.gtceu.config.ConfigHolder;
import com.gregtechceu.gtceu.integration.ae2.machine.feature.multiblock.IMEStockingPart;
import com.gregtechceu.gtceu.integration.ae2.slot.ExportOnlyAESlot;
import com.gregtechceu.gtceu.integration.ae2.slot.IConfigurableSlotList;
import com.gregtechceu.gtceu.utils.ExtendedUseOnContext;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;

import appeng.api.config.Actionable;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import appeng.api.storage.MEStorage;
import it.unimi.dsi.fastutil.objects.Object2LongMap;
import lombok.Getter;
import lombok.Setter;
import mekanism.api.Action;
import mekanism.api.chemical.ChemicalStack;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.PriorityQueue;
import java.util.function.Predicate;

import javax.annotation.ParametersAreNonnullByDefault;

/**
 * Copy version for chemical from {@link com.gregtechceu.gtceu.integration.ae2.machine.MEStockingHatchPartMachine}
 */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class MEChemicalStockingInputHatchPartMachine extends MEChemicalInputHatchPartMachine
    implements IMEStockingPart {

    @SyncToClient
    @SaveField
    @Getter
    private boolean autoPull;

    @Getter
    @Setter
    @SaveField
    private int minStackSize = 1;

    @Getter
    @SaveField
    private int ticksPerCycle = 40;

    @Setter
    private Predicate<GenericStack> autoPullTest;

    public MEChemicalStockingInputHatchPartMachine(BlockEntityCreationInfo info) {
        super(info);
        this.autoPullTest = $ -> false;
        setOffsetBound(ticksPerCycle);
    }

    @Override
    protected ExportOnlyAEChemicalList createChemicalHandler(int slots) {
        return new ExportOnlyAEStockingChemicalList(slots);
    }

    private ExportOnlyAEStockingChemicalList stockingHandler() {
        return (ExportOnlyAEStockingChemicalList) chemicalHandler;
    }

    @Override
    public void addedToController(MultiblockControllerMachine controller, String name) {
        super.addedToController(controller, name);
        IMEStockingPart.super.addedToController(controller, name);
    }

    @Override
    public void removedFromController(MultiblockControllerMachine controller) {
        IMEStockingPart.super.removedFromController(controller);
        super.removedFromController(controller);
    }

    @Override
    protected void autoIO() {
        super.autoIO();
        if (ticksPerCycle == 0) {
            ticksPerCycle = ConfigHolder.INSTANCE.compat.ae2.updateIntervals;
        }
        if (getOffsetTimer() % ticksPerCycle == 0) {
            if (autoPull) {
                refreshList();
            }
            syncME();
        }
    }

    @Override
    protected void syncME() {
        var grid = getMainNode().getGrid();
        if (grid == null) {
            return;
        }
        var network = grid.getStorageService().getInventory();
        stockingHandler().syncFromME(network, actionSource);
    }

    @Override
    protected void flushInventory() {
        // Stocking hatch does not own real chemical.
    }

    @Override
    public IConfigurableSlotList getSlotList() {
        return chemicalHandler;
    }

    @Override
    public boolean testConfiguredInOtherPart(@Nullable GenericStack config) {
        if (!ChemicalGuiHelper.isChemical(config) || !isFormed()) {
            return false;
        }

        for (var controller : getControllers()) {
            for (var part : controller.getParts()) {
                if (part instanceof MEChemicalStockingInputHatchPartMachine hatch && hatch != this) {
                    if (hatch.chemicalHandler.hasStackInConfig(config, false)) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    @Override
    public void setAutoPull(boolean autoPull) {
        this.autoPull = autoPull;

        if (!isRemote()) {
            syncDataHolder.markClientSyncFieldDirty("autoPull");

            if (!autoPull) {
                chemicalHandler.clearInventory(0);
            } else if (updateMEStatus()) {
                refreshList();
                updateTankSubscription();
            }
        }
    }

    @Override
    public void setTicksPerCycle(int ticksPerCycle) {
        this.ticksPerCycle = ticksPerCycle;
        setOffsetBound(ticksPerCycle);
    }

    @Override
    protected InteractionResult onScrewdriverClick(ExtendedUseOnContext context) {
        if (!isRemote()) {
            setAutoPull(!autoPull);

            context.getPlayer().sendSystemMessage(
                Component.translatable(
                    autoPull ? "gui.gtceu.machine.me_stocking.auto_pull.enabled" :
                        "gui.gtceu.machine.me_stocking.auto_pull.disabled"
                )
            );
        }

        return InteractionResult.sidedSuccess(isRemote());
    }

    private void refreshList() {
        var grid = getMainNode().getGrid();
        if (grid == null) {
            chemicalHandler.clearInventory(0);
            return;
        }

        var network = grid.getStorageService().getInventory();
        var topChemicals = new PriorityQueue<>(Comparator.comparingLong(Object2LongMap.Entry<AEKey>::getLongValue));

        for (var entry : network.getAvailableStacks()) {
            long amount = entry.getLongValue();
            var what = entry.getKey();

            if (amount <= 0) {
                continue;
            }
            if (!ChemicalGuiHelper.isChemical(what)) {
                continue;
            }

            long request = network.extract(what, amount, Actionable.SIMULATE, actionSource);
            if (request == 0) {
                continue;
            }

            if (autoPullTest != null && !autoPullTest.test(new GenericStack(what, amount))) {
                continue;
            }
            if (amount >= minStackSize) {
                if (topChemicals.size() < CONFIG_SIZE) {
                    topChemicals.offer(entry);
                } else if (topChemicals.peek() != null && amount > topChemicals.peek().getLongValue()) {
                    topChemicals.poll();
                    topChemicals.offer(entry);
                }
            }
        }

        int index;
        int chemicalAmount = topChemicals.size();
        for (index = 0; index < CONFIG_SIZE; index++) {
            if (topChemicals.isEmpty()) {
                break;
            }
            var entry = topChemicals.poll();
            var what = entry.getKey();
            long amount = entry.getLongValue();

            long request = network.extract(what, amount, Actionable.SIMULATE, actionSource);

            var slot = chemicalHandler.getInventory()[chemicalAmount - index - 1];
            slot.setConfig(new GenericStack(what, 1));
            slot.setStock(new GenericStack(what, request));
        }

        chemicalHandler.clearInventory(index);
    }

    @Override
    protected CompoundTag writeConfigToTag(HolderLookup.Provider registries) {
        if (!autoPull) {
            var tag = super.writeConfigToTag(registries);
            tag.putBoolean("AutoPull", false);
            return tag;
        }

        var tag = new CompoundTag();
        tag.putBoolean("AutoPull", true);
        tag.putByte("GhostCircuit", (byte) circuitSlot.getCurrentCircuit());

        return tag;
    }

    @Override
    protected void readConfigFromTag(HolderLookup.Provider registries, CompoundTag tag) {
        if (tag.getBoolean("AutoPull")) {
            setAutoPull(true);
            circuitSlot.setCurrentCircuit(tag.getByte("GhostCircuit"));
            return;
        }

        setAutoPull(false);
        super.readConfigFromTag(registries, tag);
    }

    private class ExportOnlyAEStockingChemicalList extends ExportOnlyAEChemicalList {

        public ExportOnlyAEStockingChemicalList(int slots) {
            super(slots);
        }

        @Override
        protected ExportOnlyAEChemicalSlot createSlot() {
            return new ExportOnlyAEStockingChemicalSlot();
        }

        @Override
        public void syncFromME(MEStorage network, IActionSource actionSource) {
            for (var slot : inventory) {
                var config = slot.getConfig();

                if (!ChemicalGuiHelper.isChemical(config)) {
                    slot.setStock(null);
                    continue;
                }

                long available = network.extract(
                    config.what(),
                    Long.MAX_VALUE,
                    Actionable.SIMULATE,
                    actionSource
                );

                if (available >= minStackSize) {
                    slot.setStock(new GenericStack(config.what(), available));
                    continue;
                }

                slot.setStock(null);
            }
        }

        @Override
        public void flushToME(@Nullable MEStorage network, IActionSource actionSource) {
            // Stocking hatch has no real local chemical buffer.
        }

        @Override
        public boolean isAutoPull() {
            return autoPull;
        }

        @Override
        public boolean isStocking() {
            return true;
        }

        @Override
        public boolean hasStackInConfig(GenericStack stack, boolean checkExternal) {
            boolean inThisHatch = super.hasStackInConfig(stack, false);
            if (inThisHatch) {
                return true;
            }
            return checkExternal && testConfiguredInOtherPart(stack);
        }
    }

    private class ExportOnlyAEStockingChemicalSlot extends ExportOnlyAEChemicalSlot {

        public ExportOnlyAEStockingChemicalSlot() {
            super();
        }

        public ExportOnlyAEStockingChemicalSlot(@Nullable GenericStack config, @Nullable GenericStack stock) {
            super(config, stock);
        }

        @Override
        public ExportOnlyAEChemicalSlot copy() {
            return new ExportOnlyAEStockingChemicalSlot(
                this.config == null ? null : ExportOnlyAESlot.copy(this.config),
                this.stock == null ? null : ExportOnlyAESlot.copy(this.stock)
            );
        }

        @Override
        public ChemicalStack drain(ChemicalStack requested, Action action) {
            if (requested.isEmpty() || this.stock == null || this.config == null || !isOnline()) {
                return ChemicalStack.EMPTY;
            }

            var grid = getMainNode().getGrid();
            if (grid == null) {
                return ChemicalStack.EMPTY;
            }

            var requestedKey = ChemicalGuiHelper.getChemicalKey(requested);
            if (!this.config.what().equals(requestedKey)) {
                return ChemicalStack.EMPTY;
            }

            var actionable = action.simulate() ? Actionable.SIMULATE : Actionable.MODULATE;
            var network = grid.getStorageService().getInventory();
            long extracted = network.extract(requestedKey, requested.getAmount(), actionable, actionSource);
            if (extracted <= 0) {
                return ChemicalStack.EMPTY;
            }

            var result = ChemicalGuiHelper.getChemicalStack(new GenericStack(requestedKey, extracted));
            if (!result.isEmpty() && action.execute()) {
                this.stock = ExportOnlyAESlot.copy(stock, stock.amount() - extracted);
                if (this.stock.amount() == 0) {
                    this.stock = null;
                }
                onContentsChanged.run();
            }

            return result;
        }
    }
}
