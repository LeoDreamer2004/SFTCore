package org.leodreamer.sftcore.api.wireless.energy.record;

import net.minecraft.MethodsReturnNonnullByDefault;

import lombok.AllArgsConstructor;
import lombok.Data;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Data
@AllArgsConstructor
public class LossEnergy {

    private long wirelessEnergy;

    private long cabinEnergy;

    public LossEnergy getAfterEnergy() {
        long previous = wirelessEnergy;
        wirelessEnergy = cabinEnergy;
        cabinEnergy = previous;
        return this;
    }
}
