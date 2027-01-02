package org.leodreamer.sftcore.common.machine.multiblock.space;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.common.data.SFTDimensions;
import org.leodreamer.sftcore.common.dimension.space.MercuryEnvironment;

import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.content.ContentModifier;
import com.gregtechceu.gtceu.api.recipe.modifier.ModifierFunction;

import net.minecraft.server.level.ServerLevel;

/** Applied after the normal voltage checks, overclocking and parallel limits of a cryogenic machine. */
@DataGenScanned
public final class MercuryCooling {

    public static final int MAX_SAVINGS = 50;

    @RegisterLanguage("Saves up to %s%% EU in a pressurized workshop on Mercury's nightside")
    public static final String TOOLTIP = "sftcore.space.nightside_cooling";

    private MercuryCooling() {}

    public static ModifierFunction discount(MetaMachine machine, GTRecipe recipe) {
        if (!(machine.getLevel() instanceof ServerLevel level) || level.dimension() != SFTDimensions.MERCURY) {
            return ModifierFunction.IDENTITY;
        }
        var pos = machine.getBlockPos();
        long saving = savedVoltage(pos.getX(), recipe.getInputEUt().voltage());
        if (saving == 0 || !HabitatMachine.isPressurized(level, pos)) {
            return ModifierFunction.IDENTITY;
        }
        return ModifierFunction.builder().eutModifier(ContentModifier.addition(-saving)).build();
    }

    static long savedVoltage(int x, long voltage) {
        if (MercuryEnvironment.zone(x) != MercuryEnvironment.Zone.NIGHT) {
            return 0;
        }
        // Round down the saving rather than the cost: even a 1 EU/t recipe must consume power.
        return (long) (voltage * MercuryEnvironment.nightFactor(x) * MAX_SAVINGS / 100.0);
    }
}
