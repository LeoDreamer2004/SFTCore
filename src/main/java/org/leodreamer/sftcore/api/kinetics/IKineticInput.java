package org.leodreamer.sftcore.api.kinetics;

import com.gregtechceu.gtceu.api.capability.recipe.IO;

import net.minecraft.MethodsReturnNonnullByDefault;

import javax.annotation.ParametersAreNonnullByDefault;

/** The usable shaft speed and stress supplied to a multiblock recipe. */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public interface IKineticInput {

    IO getIO();

    float getShaftSpeed();

    float getAvailableStress();
}
