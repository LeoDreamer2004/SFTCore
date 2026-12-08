package org.leodreamer.sftcore.common.machine.trait.chemical;

import org.leodreamer.sftcore.api.recipe.capability.ChemicalRecipeCapability;
import org.leodreamer.sftcore.integration.mek.SimpleChemicalTank;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.capability.recipe.RecipeCapability;
import com.gregtechceu.gtceu.api.machine.trait.ICapabilityTrait;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableRecipeHandlerTrait;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.sync_system.annotations.SaveField;
import com.gregtechceu.gtceu.api.sync_system.annotations.SyncToClient;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;

import lombok.Getter;
import mekanism.api.Action;
import mekanism.api.AutomationType;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.chemical.IChemicalHandler;
import mekanism.common.capabilities.Capabilities;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import javax.annotation.ParametersAreNonnullByDefault;

/**
 * Copy version for chemical from {@link com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableFluidTank}
 */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class NotifiableChemicalTank extends NotifiableRecipeHandlerTrait<ChemicalStack>
    implements ICapabilityTrait, IChemicalHandler {

    @Getter
    public final IO handlerIO;

    @Getter
    public final IO capabilityIO;

    @SaveField
    @SyncToClient
    @Getter
    protected final SimpleChemicalTank[] storages;

    @Nullable
    private Boolean isEmpty;

    public NotifiableChemicalTank(int slots, long capacity, IO io) {
        this(slots, capacity, io, io);
    }

    public NotifiableChemicalTank(int slots, long capacity, IO handlerIO, IO capabilityIO) {
        this.handlerIO = handlerIO;
        this.capabilityIO = capabilityIO;
        this.storages = new SimpleChemicalTank[slots];

        for (int i = 0; i < storages.length; i++) {
            storages[i] = new SimpleChemicalTank(capacity);
            storages[i].setOnContentsChanged(this::onContentsChanged);
        }
    }

    public void onContentsChanged() {
        isEmpty = null;
        syncDataHolder.markClientSyncFieldDirty("storages");
        notifyListeners();
    }

    @Override
    public List<ChemicalStack> handleRecipeInner(
        IO io, @Nullable GTRecipe recipe, List<ChemicalStack> left, boolean simulate
    ) {
        if (io != handlerIO) {
            return left;
        }
        if (io != IO.IN && io != IO.OUT) {
            return left;
        }

        var action = simulate ? Action.SIMULATE : Action.EXECUTE;

        for (var it = left.iterator(); it.hasNext();) {
            var chemical = it.next();

            if (chemical == null || chemical.isEmpty()) {
                it.remove();
                continue;
            }

            if (io == IO.IN) {
                long need = chemical.getAmount();

                for (int tank = 0; tank < getChemicalTanks() && need > 0; tank++) {
                    var stored = getChemicalInTank(tank);
                    if (stored.isEmpty() || !ChemicalStack.isSameChemical(stored, chemical)) {
                        continue;
                    }

                    var extracted = extractChemicalRecipe(tank, chemical.copyWithAmount(need), action);
                    need -= extracted.getAmount();
                }

                if (need <= 0) {
                    it.remove();
                } else {
                    chemical.setAmount(need);
                }
            } else {
                var remaining = chemical.copy();

                for (int tank = 0; tank < getChemicalTanks() && !remaining.isEmpty(); tank++) {
                    remaining = insertChemicalRecipe(tank, remaining, action);
                }

                if (remaining.isEmpty()) {
                    it.remove();
                } else {
                    chemical.setAmount(remaining.getAmount());
                }
            }
        }

        return left;
    }

    @Override
    public RecipeCapability<ChemicalStack> getCapability() {
        return ChemicalRecipeCapability.CAP;
    }

    @Override
    public int getSize() {
        return getChemicalTanks();
    }

    @Override
    public List<Object> getContents() {
        var contents = new ArrayList<>();

        for (int i = 0; i < getChemicalTanks(); i++) {
            var stack = getChemicalInTank(i);
            if (!stack.isEmpty()) {
                contents.add(stack.copy());
            }
        }

        return contents;
    }

    @Override
    public double getTotalContentAmount() {
        long amount = 0;

        for (int i = 0; i < getChemicalTanks(); i++) {
            amount += getChemicalInTank(i).getAmount();
        }

        return amount;
    }

    public boolean isEmpty() {
        if (isEmpty == null) {
            isEmpty = true;
            for (SimpleChemicalTank tank : storages) {
                if (!tank.getStack().isEmpty()) {
                    isEmpty = false;
                    break;
                }
            }
        }
        return isEmpty;
    }

    public void exportToNearby(Direction... facings) {
        if (isEmpty()) {
            return;
        }

        var level = getMachine().getLevel();
        var pos = getMachine().getBlockPos();

        for (var facing : facings) {
            getAdjacentChemicalHandler(level, pos, facing)
                .ifPresent(adjacent -> transferChemical(this, adjacent));
        }
    }

    public void importFromNearby(Direction... facings) {
        var level = getMachine().getLevel();
        var pos = getMachine().getBlockPos();

        for (var facing : facings) {
            getAdjacentChemicalHandler(level, pos, facing)
                .ifPresent(adjacent -> transferChemical(adjacent, this));
        }
    }

    @Override
    public int getChemicalTanks() {
        return storages.length;
    }

    @Override
    public ChemicalStack getChemicalInTank(int tank) {
        return storages[tank].getStack();
    }

    @Override
    public void setChemicalInTank(int tank, ChemicalStack stack) {
        storages[tank].setStack(stack);
    }

    @Override
    public long getChemicalTankCapacity(int tank) {
        return storages[tank].getCapacity();
    }

    @Override
    public boolean isValid(int tank, ChemicalStack stack) {
        return storages[tank].isValid(stack);
    }

    @Override
    public ChemicalStack insertChemical(int tank, ChemicalStack stack, Action action) {
        if (!canCapInput()) {
            return stack;
        }
        return storages[tank].insert(stack, action, AutomationType.EXTERNAL);
    }

    @Override
    public ChemicalStack extractChemical(int tank, long amount, Action action) {
        if (!canCapOutput()) {
            return ChemicalStack.EMPTY;
        }
        return storages[tank].extract(amount, action, AutomationType.EXTERNAL);
    }

    private ChemicalStack insertChemicalRecipe(int tank, ChemicalStack stack, Action action) {
        if (tank < 0 || tank >= storages.length || stack.isEmpty()) {
            return stack;
        }

        return storages[tank].insert(stack, action, AutomationType.MANUAL);
    }

    private ChemicalStack extractChemicalRecipe(int tank, ChemicalStack requested, Action action) {
        if (tank < 0 || tank >= storages.length || requested.isEmpty()) {
            return ChemicalStack.EMPTY;
        }

        var stored = getChemicalInTank(tank);
        if (stored.isEmpty() || !ChemicalStack.isSameChemical(stored, requested)) {
            return ChemicalStack.EMPTY;
        }

        return storages[tank].extract(requested.getAmount(), action, AutomationType.MANUAL);
    }

    private static Optional<IChemicalHandler> getAdjacentChemicalHandler(Level level, BlockPos pos, Direction facing) {
        return Optional.ofNullable(
            level.getCapability(
                Capabilities.CHEMICAL.block(),
                pos.relative(facing), facing.getOpposite()
            )
        );
    }

    public static boolean hasAdjacentChemicalHandler(Level level, BlockPos pos, Direction facing) {
        return getAdjacentChemicalHandler(level, pos, facing).isPresent();
    }

    private static void transferChemical(IChemicalHandler from, IChemicalHandler to) {
        for (int tank = 0; tank < from.getChemicalTanks(); tank++) {
            var stored = from.getChemicalInTank(tank);
            if (stored.isEmpty()) {
                continue;
            }

            var simulatedExtract = from.extractChemical(tank, stored.getAmount(), Action.SIMULATE);

            if (simulatedExtract.isEmpty()) {
                continue;
            }

            var remainder = to.insertChemical(simulatedExtract.copy(), Action.SIMULATE);
            long accepted = simulatedExtract.getAmount() - remainder.getAmount();

            if (accepted <= 0) {
                continue;
            }
            var extracted = from.extractChemical(tank, accepted, Action.EXECUTE);

            if (!extracted.isEmpty()) {
                to.insertChemical(extracted, Action.EXECUTE);
            }
        }
    }
}
