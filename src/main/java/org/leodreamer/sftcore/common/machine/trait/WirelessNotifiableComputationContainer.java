package org.leodreamer.sftcore.common.machine.trait;

import org.leodreamer.sftcore.common.machine.multiblock.part.WirelessCWUHatchMachine;

import com.gregtechceu.gtceu.api.capability.IOpticalComputationProvider;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.feature.IRecipeLogicMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.part.MultiblockPartMachine;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableComputationContainer;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.SectionPos;

import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class WirelessNotifiableComputationContainer extends NotifiableComputationContainer {

    public WirelessNotifiableComputationContainer(IO handlerIO, boolean transmitter) {
        super(handlerIO, transmitter);
    }

    @Override
    public int requestCWUt(int cwut, boolean simulate, Collection<IOpticalComputationProvider> seen) {
        if (handlerIO != IO.IN || isTransmitter()) {
            return super.requestCWUt(cwut, simulate, seen);
        }
        seen.add(this);
        var provider = getReceiverProvider();
        return provider == null || seen.contains(provider) ? 0 : provider.requestCWUt(cwut, simulate, seen);
    }

    @Override
    public int getMaxCWUt(Collection<IOpticalComputationProvider> seen) {
        if (handlerIO != IO.IN || isTransmitter()) {
            return super.getMaxCWUt(seen);
        }
        seen.add(this);
        var provider = getReceiverProvider();
        return provider == null || seen.contains(provider) ? 0 : provider.getMaxCWUt(seen);
    }

    @Override
    public boolean canBridge(Collection<IOpticalComputationProvider> seen) {
        if (handlerIO != IO.IN || isTransmitter()) {
            return super.canBridge(seen);
        }
        seen.add(this);
        var provider = getReceiverProvider();
        return provider == null || !seen.contains(provider) && provider.canBridge(seen);
    }

    @Override
    @Nullable
    public IOpticalComputationProvider getComputationProvider() {
        return handlerIO == IO.IN && !isTransmitter() ? this : super.getComputationProvider();
    }

    @Override
    public List<Integer> handleRecipeInner(IO io, @Nullable GTRecipe recipe, List<Integer> left, boolean simulate) {
        if (io != IO.IN) {
            return super.handleRecipeInner(io, recipe, left, simulate);
        }
        if (isTransmitter()) {
            return left;
        }
        int required = left.stream().mapToInt(Integer::intValue).sum();
        if (required <= 0) {
            return List.of();
        }
        int available = requestCWUt(Integer.MAX_VALUE, true);
        if (available < required) {
            return left;
        }
        boolean total = recipe != null && recipe.data.getBoolean("duration_is_total_cwu");
        int drawn = requestCWUt(total ? available : required, simulate);
        if (total && !simulate) {
            var machine = getMachine();
            if (machine instanceof IRecipeLogicMachine logicMachine) {
                logicMachine.getRecipeLogic().setProgressDelta(drawn - 1);
            } else if (machine instanceof MultiblockPartMachine part) {
                for (var controller : part.getControllers()) {
                    if (controller instanceof IRecipeLogicMachine logicMachine) {
                        logicMachine.getRecipeLogic().setProgressDelta(drawn - 1);
                    }
                }
            }
        }
        return drawn >= required ? List.of() : List.of(required - drawn);
    }

    @Nullable
    protected IOpticalComputationProvider getReceiverProvider() {
        if (!(getMachine() instanceof WirelessCWUHatchMachine receiver)) {
            return null;
        }
        var pos = receiver.getTransmitterPos();
        var level = receiver.getLevel();
        if (
            level == null || !level.getChunkSource().hasChunk(
                SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ())
            )
        ) {
            return null;
        }
        if (
            MetaMachine.getMachine(level, pos) instanceof WirelessCWUHatchMachine transmit &&
                transmit.isTransmitter() && receiver.getBlockPos().equals(transmit.getReceiverPos())
        ) {
            return transmit.getComputationContainer();
        }
        return null;
    }
}
