package org.leodreamer.sftcore.api.misc;

import com.gregtechceu.gtceu.api.capability.IThermalFluidHandlerItemStack;
import com.gregtechceu.gtceu.common.data.item.GTDataComponents;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.world.item.ItemStack;

import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.templates.FluidHandlerItemStack;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class CreativeFluidHandlerItemStack extends FluidHandlerItemStack implements IThermalFluidHandlerItemStack {

    /**
     * @param container The container itemStack, fluid is stored in its data component.
     * @param capacity  The maximum capacity of this fluid tank.
     */
    public CreativeFluidHandlerItemStack(ItemStack container, int capacity) {
        super(GTDataComponents.FLUID_CONTENT, container, capacity);
    }

    @Override
    public FluidStack drain(FluidStack resource, FluidAction action) {
        if (FluidStack.isSameFluidSameComponents(resource, this.getFluid())) {
            if (capacity == Integer.MAX_VALUE) {
                return resource.copy();
            } else {
                var fluidStack = resource.copy();
                fluidStack.setAmount(Math.min(resource.getAmount(), capacity));
                return fluidStack;
            }
        } else {
            return FluidStack.EMPTY;
        }
    }

    @Override
    public int fill(FluidStack resource, FluidAction doFill) {
        return resource.getAmount();
    }

    @Override
    public FluidStack drain(int maxDrain, FluidAction action) {
        var contained = this.getFluid();
        if (contained.isEmpty()) {
            return FluidStack.EMPTY;
        }
        var drained = contained.copy();
        drained.setAmount(Math.min(maxDrain, capacity));
        return drained;
    }

    @Override
    public int getMaxFluidTemperature() {
        return Integer.MAX_VALUE;
    }

    @Override
    public boolean isGasProof() {
        return true;
    }

    @Override
    public boolean isAcidProof() {
        return true;
    }

    @Override
    public boolean isCryoProof() {
        return true;
    }

    @Override
    public boolean isPlasmaProof() {
        return true;
    }
}
