package org.leodreamer.sftcore.common.machine.multiblock.part;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.api.gui.chemical.ChemicalTankWidget;
import org.leodreamer.sftcore.common.machine.trait.chemical.NotifiableChemicalTank;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.TickableSubscription;
import com.gregtechceu.gtceu.api.machine.feature.IMuiMachine;
import com.gregtechceu.gtceu.api.machine.mui.MachineUIPanel;
import com.gregtechceu.gtceu.api.machine.multiblock.part.TieredIOPartMachine;
import com.gregtechceu.gtceu.api.sync_system.annotations.SaveField;
import com.gregtechceu.gtceu.common.machine.trait.ProgrammableCircuitSlotTrait;
import com.gregtechceu.gtceu.common.mui.GTGuiTextures;
import com.gregtechceu.gtceu.common.mui.GTMuiMachineUtil;
import com.gregtechceu.gtceu.utils.ISubscription;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Block;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.factory.PosGuiData;
import brachy.modularui.screen.UISettings;
import brachy.modularui.utils.Alignment;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widget.ParentWidget;
import brachy.modularui.widgets.SlotGroupWidget;
import brachy.modularui.widgets.TextWidget;
import brachy.modularui.widgets.layout.Flow;
import lombok.Getter;
import mekanism.api.chemical.ChemicalStack;
import org.jetbrains.annotations.Nullable;

import javax.annotation.ParametersAreNonnullByDefault;

import static org.leodreamer.sftcore.common.data.lang.SFTTooltipsBuilder.POINT;

/**
 * Copy version for chemical from {@link com.gregtechceu.gtceu.common.machine.multiblock.part.FluidHatchPartMachine}
 */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
public class ChemicalHatchPartMachine extends TieredIOPartMachine implements IMuiMachine {

    public static final long INITIAL_TANK_CAPACITY_1X = 8_000;
    public static final long INITIAL_TANK_CAPACITY_4X = 2_000;
    public static final long INITIAL_TANK_CAPACITY_9X = 1_000;

    private final int slots;

    @SaveField
    public final NotifiableChemicalTank tank;

    @Nullable
    protected TickableSubscription autoIOSubs;

    @Nullable
    protected ISubscription tankSubs;

    @Getter
    @SaveField
    protected final ProgrammableCircuitSlotTrait circuitSlot;

    @RegisterLanguage(POINT + "Supply §bchemicals §7to a multiblock")
    public static final String IMPORT_TOOLTIP = "sftcore.machine.chemical_hatch.import.tooltip";

    @RegisterLanguage(POINT + "Extract §bchemicals §7from a multiblock")
    public static final String EXPORT_TOOLTIP = "sftcore.machine.chemical_hatch.export.tooltip";

    @RegisterLanguage("§9● §lChemical capacity§r§9: §f%s mB")
    public static final String CHEMICAL_CAPACITY = "sftcore.tooltip.chemical_storage_capacity";

    @RegisterLanguage("§9● §lChemical capacity§r§9: §f%1$d §7tanks of §f%2$s mB")
    public static final String CHEMICAL_CAPACITY_MULTI = "sftcore.tooltip.chemical_storage_capacity_multi";

    public ChemicalHatchPartMachine(BlockEntityCreationInfo info, int tier, IO io, long initialCapacity, int slots) {
        super(info, tier, io);
        this.tank = attachTrait(createTank(initialCapacity, slots));
        this.slots = slots;
        this.circuitSlot = attachTrait(new ProgrammableCircuitSlotTrait());
        this.circuitSlot.setEnabled(io == IO.IN);
    }

    protected NotifiableChemicalTank createTank(long initialCapacity, int slots) {
        return new NotifiableChemicalTank(slots, getTankCapacity(initialCapacity, getTier()), io);
    }

    public static long getTankCapacity(long initialCapacity, int tier) {
        return initialCapacity * (1L << Math.min(9, tier));
    }

    @Override
    public void onLoad() {
        super.onLoad();
        scheduleForNextServerTick(this::updateTankSubscription);
        tankSubs = tank.addChangedListener(this::updateTankSubscription);
    }

    @Override
    public void onUnload() {
        super.onUnload();

        if (tankSubs != null) {
            tankSubs.unsubscribe();
            tankSubs = null;
        }

        if (autoIOSubs != null) {
            autoIOSubs.unsubscribe();
            autoIOSubs = null;
        }
    }

    @Override
    public void onNeighborChanged(Block block, BlockPos fromPos, boolean isMoving) {
        super.onNeighborChanged(block, fromPos, isMoving);
        updateTankSubscription();
    }

    @Override
    public void onRotated(Direction oldFacing, Direction newFacing) {
        super.onRotated(oldFacing, newFacing);
        updateTankSubscription(newFacing);
    }

    protected void updateTankSubscription() {
        updateTankSubscription(getFrontFacing());
    }

    protected void updateTankSubscription(Direction newFacing) {
        if (
            isWorkingEnabled() && (io.support(IO.IN) || (io.support(IO.OUT) && !tank.isEmpty())) &&
                NotifiableChemicalTank.hasAdjacentChemicalHandler(getLevel(), getBlockPos(), newFacing)
        ) {
            autoIOSubs = subscribeServerTick(autoIOSubs, this::autoIO);
        } else if (autoIOSubs != null) {
            autoIOSubs.unsubscribe();
            autoIOSubs = null;
        }
    }

    protected void autoIO() {
        if (getOffsetTimer() % 5 != 0) {
            return;
        }

        if (!isWorkingEnabled()) {
            updateTankSubscription();
            return;
        }

        if (io == IO.OUT) {
            tank.exportToNearby(getFrontFacing());
        } else if (io == IO.IN) {
            tank.importFromNearby(getFrontFacing());
        } else if (io == IO.BOTH) {
            tank.importFromNearby(getFrontFacing());
            tank.exportToNearby(getFrontFacing().getOpposite());
        }

        updateTankSubscription();
    }

    @Override
    public void setWorkingEnabled(boolean workingEnabled) {
        super.setWorkingEnabled(workingEnabled);
        updateTankSubscription();
    }

    @Override
    public void buildMainUI(
        ParentWidget<?> mainWidget, PosGuiData guiData, PanelSyncManager syncManager,
        UISettings settings
    ) {
        mainWidget.child(slots == 1 ? createSingleSlotUI() : createMultiSlotUI());
    }

    protected Flow createSingleSlotUI() {
        return Flow.col()
            .width(MachineUIPanel.DEFAULT_CONTENT_WIDTH)
            .height(MachineUIPanel.DEFAULT_CONTENT_HEIGHT)
            .mainAxisAlignment(Alignment.MainAxis.CENTER)
            .childPadding(4)
            .child(new TextWidget<>(Text.dynamic(this::getChemicalNameText)).horizontalCenter())
            .child(new TextWidget<>(Text.dynamic(this::getChemicalAmountText)).horizontalCenter())
            .child(
                Flow.row().coverChildren()
                    .child(
                        new ChemicalTankWidget(this.tank, 0)
                            .setAllowClickDrained(io.support(IO.IN))
                            .background(GTGuiTextures.FLUID_SLOT)
                    )
            );
    }

    protected Flow createMultiSlotUI() {
        var slotsWidget = SlotGroupWidget.builder()
            .matrix(GTMuiMachineUtil.createSquareMatrix(slots, 'G'))
            .key(
                'G', i -> new ChemicalTankWidget(this.tank, i)
                    .setAllowClickDrained(io.support(IO.IN))
                    .background(GTGuiTextures.FLUID_SLOT)
            )
            .build();
        return Flow.col()
            .width(MachineUIPanel.DEFAULT_CONTENT_WIDTH)
            .height(MachineUIPanel.DEFAULT_CONTENT_HEIGHT)
            .crossAxisAlignment(Alignment.CrossAxis.CENTER)
            .child(
                Flow.col()
                    .expanded().widthRel(1f)
                    .mainAxisAlignment(Alignment.MainAxis.CENTER)
                    .crossAxisAlignment(Alignment.CrossAxis.CENTER)
                    .child(slotsWidget)
            );
    }

    private Component getChemicalNameText() {
        var chemical = tank.getChemicalInTank(0);

        if (!chemical.isEmpty()) {
            return chemical.getTextComponent();
        }

        return Component.translatable(ChemicalTankWidget.CHEMICAL_EMPTY);
    }

    private Component getChemicalAmountText() {
        var chemical = tank.getChemicalInTank(0);

        if (!chemical.isEmpty()) {
            return Component.literal(getFormattedChemicalAmount(chemical));
        }

        return Component.empty();
    }

    public String getFormattedChemicalAmount(ChemicalStack chemicalStack) {
        return String.format("%,d", chemicalStack.isEmpty() ? 0 : chemicalStack.getAmount());
    }
}
