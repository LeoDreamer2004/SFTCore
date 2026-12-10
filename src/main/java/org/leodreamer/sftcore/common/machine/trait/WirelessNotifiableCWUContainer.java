package org.leodreamer.sftcore.common.machine.trait;

import org.leodreamer.sftcore.api.wireless.cwu.WirelessCWUContainer;

import com.gregtechceu.gtceu.api.capability.IOpticalComputationProvider;
import com.gregtechceu.gtceu.api.capability.recipe.IO;

import net.minecraft.MethodsReturnNonnullByDefault;

import lombok.Getter;
import lombok.Setter;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class WirelessNotifiableCWUContainer extends WirelessNotifiableComputationContainer {

    @Getter
    @Setter
    @Nullable
    private WirelessCWUContainer wirelessCWUContainerCache;

    public WirelessNotifiableCWUContainer(IO handlerIO, boolean transmitter) {
        super(handlerIO, transmitter);
    }

    @Override
    public int requestCWUt(int cwut, boolean simulate, Collection<IOpticalComputationProvider> seen) {
        if (handlerIO == IO.IN && !isTransmitter()) {
            seen.add(this);
            var container = wirelessCWUContainerCache;
            return container == null || seen.contains(container) ? 0 :
                container.requestCWUt(cwut, simulate, seen, getMachine());
        }
        return super.requestCWUt(cwut, simulate, seen);
    }

    @Override
    @Nullable
    protected IOpticalComputationProvider getReceiverProvider() {
        return wirelessCWUContainerCache;
    }
}
