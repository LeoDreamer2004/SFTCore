package org.leodreamer.sftcore.common.machine.multiblock.magnetic;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.api.machine.expandable.ExpandableMultiblockMachine;
import org.leodreamer.sftcore.common.machine.multiblock.part.MagneticControlHatchMachine;
import org.leodreamer.sftcore.common.machine.multiblock.part.MagneticControlHatchMachine.Mode;
import org.leodreamer.sftcore.common.machine.multiblock.part.MagneticFieldDisplay;
import org.leodreamer.sftcore.common.recipe.condition.MagneticFieldCondition;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.fluids.store.FluidStorageKeys;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableFluidTank;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;
import com.gregtechceu.gtceu.api.multiblock.error.BlockMatchingError;
import com.gregtechceu.gtceu.api.multiblock.pattern.PatternState;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.sync_system.annotations.SaveField;
import com.gregtechceu.gtceu.api.sync_system.annotations.SyncToClient;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.mui.GTMultiblockTextUtil;
import com.gregtechceu.gtceu.utils.lang.GTCommonComponents;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.api.widget.IWidget;
import brachy.modularui.utils.Alignment;
import brachy.modularui.utils.Color;
import brachy.modularui.value.sync.DoubleSyncValue;
import brachy.modularui.value.sync.IntSyncValue;
import brachy.modularui.value.sync.LongSyncValue;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widgets.layout.Flow;
import brachy.modularui.widgets.textfield.TextFieldWidget;
import it.unimi.dsi.fastutil.longs.Long2ObjectMaps;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

import static com.gregtechceu.gtceu.api.GTValues.UEV;
import static com.gregtechceu.gtceu.api.GTValues.VA;
import static com.gregtechceu.gtceu.common.data.GTMaterials.Helium;
import static org.leodreamer.sftcore.common.data.SFTBlocks.*;
import static org.leodreamer.sftcore.common.data.SFTMaterials.SUB_KELVIN_COOLANT;
import static org.leodreamer.sftcore.common.machine.multiblock.magnetic.MagneticField.FULL;

@DataGenScanned
public final class MagneticHallMachine extends ExpandableMultiblockMachine {

    @RegisterLanguage("Field: %s / %s T")
    private static final String FIELD = "sftcore.magnetics.field";
    @RegisterLanguage("Set T (0 = auto)")
    private static final String SETPOINT = "sftcore.magnetics.setpoint";
    @RegisterLanguage("Redstone control")
    private static final String REDSTONE = "sftcore.magnetics.redstone";
    @RegisterLanguage("Shimming active")
    private static final String SHIMMING = "sftcore.magnetics.shimming";
    @RegisterLanguage("Mk2 waives magnetic requirements")
    private static final String BYPASS = "sftcore.magnetics.bypass";
    @RegisterLanguage("Check power, coolant and helium return")
    private static final String LIMITED = "sftcore.magnetics.limited";
    @RegisterLanguage("%s: %s mB/t")
    private static final String COOLANT = "sftcore.magnetics.coolant";

    // Full excitation takes 30 ticks.
    static final int FIELD_INTERVAL = 5;
    private static final int STEP = FULL * FIELD_INTERVAL / 30;
    private static final int HELIUM_LIMIT = FULL / 2;
    private static final int HELIUM_STEP = FULL / 4; // 8 mB/t per 3 T
    private static final int HELIUM_PER_STEP = 8;
    private static final int SUB_KELVIN_STEP = FULL / 2; // 1 mB/t per 6 T

    private final FieldRequests requests = new FieldRequests();
    private @Nullable MagneticControlHatchMachine control;
    private @Nullable MagneticField snapshot;
    private @Nullable Direction snapshotFront;
    private boolean efficient;
    private boolean precise;
    // Keep the saved value in tesla so existing integer setpoints load without rescaling.
    @SaveField
    private double setpoint;
    @SyncToClient
    private int excitation;
    @SyncToClient
    private boolean subKelvin;
    @SyncToClient
    private boolean shim;
    private int target;
    private int flow;
    private long usage;

    public MagneticHallMachine(BlockEntityCreationInfo info) {
        super(info, new ExcitationLogic());
    }

    @Override
    public void createStructurePatterns() {
        super.createStructurePatterns();
        patternStates.put(DEFAULT_STRUCTURE, new HallPatternState());
    }

    @Override
    public void onLoad() {
        super.onLoad();
        MagneticFields.add(this);
    }

    @Override
    public void onUnload() {
        requests.clear();
        MagneticFields.remove(this);
        super.onUnload();
    }

    boolean includes(BlockPos pos) {
        var center = field().center();
        return Math.abs(pos.getX() - center.getX()) <= MagneticField.RADIUS + 1 &&
            Math.abs(pos.getZ() - center.getZ()) <= MagneticField.RADIUS + 1 &&
            Math.abs(pos.getY() - center.getY()) <= MagneticField.HALF_HEIGHT + 1;
    }

    public MagneticField field() {
        var front = getFrontFacing();
        boolean bypass = excitation == FULL && subKelvin && getExpansionTier() == 2;
        if (
            snapshot == null || snapshotFront != front || snapshot.excitation() != excitation ||
                snapshot.shim() != shim || snapshot.bypass() != bypass
        ) {
            // The south console is at (6, 5, 13) and the common pole axis at (0, 11, 0).
            var center = getBlockPos().relative(front, -13).relative(front.getClockWise(), 6).above(6);
            snapshot = new MagneticField(center, excitation, shim, bypass);
            snapshotFront = front;
        }
        return snapshot;
    }

    @Override
    protected @Nullable BlockMatchingError validateExpansions(PatternState state) {
        Block winding = null;
        Block regulator = null;
        for (var entry : Long2ObjectMaps.fastIterable(state.getCache())) {
            var block = entry.getValue().getBlockState().getBlock();
            if (block == GTBlocks.SUPERCONDUCTING_COIL.get() || block == MAGNETIC_CONSTRAINT_COIL_UHV.get()) {
                if (winding != null && winding != block) {
                    return new BlockMatchingError(BlockPos.of(entry.getLongKey()), List.of(winding));
                }
                winding = block;
            } else if (block == ENERGY_CONTROL_CASING_MK1.get() || block == ENERGY_CONTROL_CASING_MK2.get()) {
                if (regulator != null && regulator != block) {
                    return new BlockMatchingError(BlockPos.of(entry.getLongKey()), List.of(regulator));
                }
                regulator = block;
            }
        }
        efficient = winding == MAGNETIC_CONSTRAINT_COIL_UHV.get();
        precise = regulator == ENERGY_CONTROL_CASING_MK2.get();
        return null;
    }

    public BlockPos controlPos() {
        // The console and the display driver share the entrance wall at x = 6 and x = -5.
        return getBlockPos().relative(getFrontFacing().getClockWise(), 11);
    }

    @Override
    public void formStructure(String name) {
        super.formStructure(name);
        control = null;
        if (isFormed() && getLevel().getBlockEntity(controlPos()) instanceof MagneticControlHatchMachine hatch) {
            control = hatch;
            if (!isRemote()) {
                MagneticFieldDisplay.install(hatch, getFrontFacing().getOpposite());
            }
        }
    }

    @Override
    public void invalidateStructure(String name) {
        release();
        super.invalidateStructure(name);
    }

    @Override
    public void onPartUnload() {
        release();
        super.onPartUnload();
    }

    private void release() {
        control = null;
        requests.clear();
        if (!isRemote()) {
            stop();
        }
    }

    public boolean checkField(GTRecipe recipe, RecipeLogic logic, MagneticFieldCondition condition) {
        var machine = logic.getMachine();
        var field = field();
        var pos = machine.getBlockPos();
        if (!field.contains(pos)) {
            return false;
        }
        if (isRemote() || condition.isReverse()) {
            var focus = condition.getProfile().focus(pos, machine.getFrontFacing());
            return field.qualifies(
                focus, condition.getProfile(), condition.getMinExcitation(), condition.getMaxExcitation()
            );
        }
        return requests.request(
            logic, recipe, condition, field, getLevel().getGameTime(), getExpansionTier() == 2,
            setpoint > 0 || redstone()
        );
    }

    private boolean redstone() {
        return control != null && control.getMode() == Mode.REDSTONE;
    }

    private static double normalizeSetpoint(double tesla) {
        return MagneticField.toTesla(MagneticField.toUnits(tesla));
    }

    private void setSetpoint(double tesla) {
        double value = normalizeSetpoint(tesla);
        if (setpoint != value) {
            setpoint = value;
            setChanged();
        }
    }

    private void excite() {
        if (!isFormed() || energyContainer == null || !recipeLogic.isWorkingEnabled()) {
            stop();
            return;
        }
        boolean trim = precise && control != null && control.getMode() == Mode.SHIM;
        if (trim != shim) {
            shim = trim;
            getSyncDataHolder().markClientSyncFieldDirty("shim");
            requests.clear();
        }
        int level = control == null ? 0 : control.getFieldLevel();
        boolean signal = redstone();
        requests.expire(getLevel().getGameTime());
        if (excitation == 0 && level == 0 && (signal || setpoint == 0 && requests.isEmpty())) {
            target = 0;
            return;
        }

        long rated = energyContainer.getInputVoltage() * energyContainer.getInputAmperage();
        // Reserve a complete interval. Voltage, cooling limits and displayed rates remain per tick.
        long budget = Math.min(rated, energyContainer.getEnergyStored() / FIELD_INTERVAL);
        long fullCost = efficient ? VA[UEV] * 3L / 4 : VA[UEV];
        // Invert the rounded-up cost in integer units so exact budgets never lose 0.01 T to rounding.
        long squaredLimit = Math.min(budget, fullCost) * FULL * FULL / fullCost;
        int powerLimit = (int) Math.sqrt(squaredLimit);

        int space = availableRate(IO.OUT, Helium.getFluid(HELIUM_LIMIT / HELIUM_STEP * HELIUM_PER_STEP));
        int cold = availableRate(IO.IN, SUB_KELVIN_COOLANT.getFluid(Math.min(space, FULL / SUB_KELVIN_STEP)));
        // One step of sub-kelvin coolant already covers the entire liquid helium range.
        boolean useCold = cold > 0;
        int thermalLimit = useCold ? cold * SUB_KELVIN_STEP :
            availableRate(IO.IN, Helium.getFluid(FluidStorageKeys.LIQUID, space)) / HELIUM_PER_STEP * HELIUM_STEP;
        int available = Math.min(powerLimit, thermalLimit);
        if (signal) {
            target = level * (useCold ? FULL : HELIUM_LIMIT) / 15;
        } else if (setpoint > 0) {
            target = MagneticField.toUnits(setpoint);
        } else {
            target = requests.target(level * FULL / 15, available, getExpansionTier() == 2);
        }
        int next = Math.min(available, excitation + Mth.clamp(target - excitation, -STEP, STEP));
        supply(next, useCold, fullCost);
    }

    private int availableRate(IO io, FluidStack fluid) {
        if (fluid.isEmpty()) {
            return 0;
        }
        fluid.setAmount(fluid.getAmount() * FIELD_INTERVAL);
        return transfer(io, fluid, FluidAction.SIMULATE) / FIELD_INTERVAL;
    }

    private void supply(int next, boolean useCold, long fullCost) {
        if (next == 0 || energyContainer == null) {
            publish(0, false, 0, 0);
            return;
        }
        int rate = useCold ? Math.ceilDiv(next, SUB_KELVIN_STEP) : Math.ceilDiv(next, HELIUM_STEP) * HELIUM_PER_STEP;
        int required = rate * FIELD_INTERVAL;
        long cost = Math.ceilDiv(fullCost * next * next, FULL * FULL);
        long charge = cost * FIELD_INTERVAL;

        if (energyContainer.removeEnergy(charge) != charge) {
            publish(0, false, 0, 0);
            return;
        }
        var coolant = useCold ? SUB_KELVIN_COOLANT.getFluid(required) :
            Helium.getFluid(FluidStorageKeys.LIQUID, required);
        int consumed = transfer(IO.IN, coolant, FluidAction.EXECUTE);
        int returned = transfer(IO.OUT, Helium.getFluid(consumed), FluidAction.EXECUTE);
        if (consumed != required || returned != required) {
            publish(0, false, consumed / FIELD_INTERVAL, cost);
            return;
        }
        publish(next, useCold, rate, cost);
    }

    // A machine consumes from its inputs and inserts into its outputs, opposite to external pipe access.
    private int transfer(IO io, FluidStack fluid, FluidAction action) {
        int total = fluid.getAmount();
        if (total == 0) {
            return 0;
        }
        for (var handler : getCapabilitiesFlat(io, FluidRecipeCapability.CAP)) {
            if (handler instanceof NotifiableFluidTank tank) {
                int amount = io == IO.IN ? tank.drainInternal(fluid, action).getAmount() :
                    tank.fillInternal(fluid, action);
                fluid.shrink(amount);
                if (fluid.isEmpty()) {
                    return total;
                }
            }
        }
        return total - fluid.getAmount();
    }

    private void stop() {
        target = 0;
        publish(0, false, 0, 0);
    }

    private void publish(int value, boolean cold, int amount, long eu) {
        flow = amount;
        usage = eu;
        if (excitation != value) {
            excitation = value;
            getSyncDataHolder().markClientSyncFieldDirty("excitation");
        }
        if (subKelvin != cold) {
            subKelvin = cold;
            getSyncDataHolder().markClientSyncFieldDirty("subKelvin");
        }
        if (!recipeLogic.isSuspend()) {
            recipeLogic.setStatus(value > 0 ? RecipeLogic.Status.WORKING : RecipeLogic.Status.IDLE);
        }
    }

    @Override
    public long getRecipeEUt() {
        return usage;
    }

    @Override
    public List<IWidget> getWidgetsForDisplay(PanelSyncManager syncManager) {
        // Excitation runs continuously without a timed GT recipe.
        var widgets = new ArrayList<IWidget>();
        widgets.add(expansionTierLine());
        widgets.add(GTMultiblockTextUtil.addEnergyUsageLine(this, syncManager));
        widgets.add(GTMultiblockTextUtil.addWorkingStatusLine(this, syncManager));
        var selected = new DoubleSyncValue(() -> setpoint, this::setSetpoint).allowC2S();
        var demand = new IntSyncValue(() -> target);
        var rate = new IntSyncValue(() -> flow);
        var power = new LongSyncValue(this::getRecipeEUt);
        var signal = new IntSyncValue(() -> redstone() ? 1 : 0);
        syncManager.syncValue("fieldSetpoint", selected);
        syncManager.syncValue("fieldTarget", demand);
        syncManager.syncValue("flow", rate);
        syncManager.syncValue("fieldPower", power);
        syncManager.syncValue("fieldSignal", signal);
        widgets.add(
            Flow.row().height(19)
                .child(Text.lang(SETPOINT).asWidget().expanded().verticalCenter())
                .child(
                    new TextFieldWidget().size(40, 18).value(selected)
                        .setNumbersDouble(MagneticHallMachine::normalizeSetpoint)
                        .setTextAlignment(Alignment.Center).setTextColor(Color.WHITE.main).verticalCenter()
                )
                .setEnabledIf(widget -> isFormed() && signal.getIntValue() == 0)
        );
        widgets.add(Text.lang(REDSTONE).asWidget().setEnabledIf(widget -> isFormed() && signal.getIntValue() != 0));
        widgets.add(
            Text.dynamic(
                () -> Component.translatable(
                    FIELD, MagneticField.formatTesla(excitation), MagneticField.formatTesla(demand.getIntValue())
                )
                    .withStyle(ChatFormatting.AQUA)
            ).asWidget().setEnabledIf(widget -> isFormed())
        );
        widgets.add(
            Text.dynamic(() -> GTCommonComponents.euPerTick(power.getLongValue())).asWidget()
                .setEnabledIf(widget -> power.getLongValue() > 0)
        );
        widgets.add(
            Text.dynamic(
                () -> Component.translatable(
                    COOLANT,
                    (subKelvin ? SUB_KELVIN_COOLANT.getFluid(1) : Helium.getFluid(FluidStorageKeys.LIQUID, 1))
                        .getHoverName(),
                    rate.getIntValue()
                )
            ).asWidget().setEnabledIf(widget -> rate.getIntValue() > 0)
        );
        widgets.add(Text.lang(SHIMMING).asWidget().setEnabledIf(widget -> isFormed() && shim));
        widgets
            .add(Text.lang(BYPASS).withStyle(ChatFormatting.GREEN).asWidget().setEnabledIf(widget -> field().bypass()));
        widgets.add(
            Text.lang(LIMITED).withStyle(ChatFormatting.GOLD).asWidget()
                .setEnabledIf(widget -> demand.getIntValue() > 0 && excitation == 0)
        );
        return widgets;
    }

    private static final class ExcitationLogic extends RecipeLogic {

        @Override
        public void serverTick() {
            var hall = (MagneticHallMachine) getMachine();
            if (hall.getOffsetTimer() % FIELD_INTERVAL == 0) {
                hall.excite();
            }
        }

        @Override
        public void setWorkingEnabled(boolean enabled) {
            if (isRemote()) {
                return;
            }
            if (!enabled) {
                ((MagneticHallMachine) getMachine()).stop();
            }
            super.setWorkingEnabled(enabled);
        }
    }

    /** Opening a door must not disassemble and rematch tens of thousands of blocks. */
    private static final class HallPatternState extends PatternState {

        @Override
        public void onBlockStateChanged(BlockPos pos, BlockState before, BlockState after) {
            if (before.is(Blocks.IRON_DOOR) && after.is(Blocks.IRON_DOOR)) {
                var cached = getCache().get(pos.asLong());
                if (cached != null) {
                    getCache().put(pos.asLong(), cached.withBlockState(after));
                }
                return;
            }
            super.onBlockStateChanged(pos, before, after);
        }
    }
}
