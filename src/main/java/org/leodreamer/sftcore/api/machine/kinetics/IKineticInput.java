package org.leodreamer.sftcore.api.machine.kinetics;

import com.gregtechceu.gtceu.api.capability.recipe.IO;

/** The usable shaft speed and stress supplied to a multiblock recipe. */
public interface IKineticInput {

    IO getIO();

    float getShaftSpeed();

    float getAvailableStress();
}
