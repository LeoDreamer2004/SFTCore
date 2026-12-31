package org.leodreamer.sftcore.common.data.recipe;

import org.leodreamer.sftcore.api.machine.kinetics.KineticRecipeHelper;
import org.leodreamer.sftcore.api.machine.kinetics.WorkableKineticMultiblockMachine;
import org.leodreamer.sftcore.common.machine.multiblock.CommonFactoryMachine;

import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.CoilWorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.OverclockingLogic;
import com.gregtechceu.gtceu.api.recipe.content.ContentModifier;
import com.gregtechceu.gtceu.api.recipe.modifier.ModifierFunction;
import com.gregtechceu.gtceu.api.recipe.modifier.ParallelLogic;
import com.gregtechceu.gtceu.api.recipe.modifier.RecipeModifier;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.chat.Component;

import javax.annotation.ParametersAreNonnullByDefault;

import static com.gregtechceu.gtceu.api.recipe.OverclockingLogic.STD_VOLTAGE_FACTOR;
import static com.gregtechceu.gtceu.api.recipe.OverclockingLogic.create;
import static com.gregtechceu.gtceu.common.data.GTRecipeModifiers.ELECTRIC_OVERCLOCK;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class SFTRecipeModifiers {

    public static final OverclockingLogic HALF_PERFECT_OVERCLOCK = create(0.33, 4.0, false);
    public static final RecipeModifier OC_HALF_PERFECT = ELECTRIC_OVERCLOCK.apply(HALF_PERFECT_OVERCLOCK);

    public static double HALF_DURATION_FACTOR = 0.33;

    public static final OverclockingLogic HALF_PERFECT_OVERCLOCK_SUBTICK = create(
        HALF_DURATION_FACTOR,
        STD_VOLTAGE_FACTOR, true
    );
    public static final RecipeModifier OC_HALF_PERFECT_SUBTICK = ELECTRIC_OVERCLOCK
        .apply(HALF_PERFECT_OVERCLOCK_SUBTICK);

    public record SimpleMultiplierModifier(double eutMultiplier, double durationMultiplier)
        implements RecipeModifier {

        @Override
        public ModifierFunction getModifier(MetaMachine machine, GTRecipe recipe) {
            return ModifierFunction.builder()
                .eutMultiplier(eutMultiplier)
                .durationMultiplier(durationMultiplier)
                .build();
        }
    }

    public static final double GCYM_EUT_MULTIPLIER = 0.8;
    public static final double GCYM_DURATION_MULTIPLIER = 0.6;
    public static final RecipeModifier GCYM_MACHINE_REDUCE = new SFTRecipeModifiers.SimpleMultiplierModifier(
        GCYM_EUT_MULTIPLIER, GCYM_DURATION_MULTIPLIER
    );

    public record CoilReductionModifier(
        int coilTempLevel, double eutMultiplier, double durationMultiplier
    )
        implements RecipeModifier {

        @Override
        public ModifierFunction getModifier(MetaMachine machine, GTRecipe recipe) {
            if (!(machine instanceof CoilWorkableElectricMultiblockMachine coilMachine)) {
                return RecipeModifier.nullWrongType(CoilWorkableElectricMultiblockMachine.class, machine);
            }
            var temp = coilMachine.getCoilType().getCoilTemperature();
            var tier = Math.floor((float) temp / coilTempLevel);

            return ModifierFunction.builder()
                .eutMultiplier(Math.pow(eutMultiplier, tier))
                .durationMultiplier(Math.pow(durationMultiplier, tier))
                .build();
        }
    }

    public static final int MEGA_COIL_TEMP_LEVEL = 1200;
    public static final double MEGA_COIL_EUT_MULTIPLIER = 0.9;
    public static final double MEGA_COIL_DURATION_MULTIPLIER = 0.9;
    public static final RecipeModifier MEGA_COIL_MACHINE_REDUCE = new CoilReductionModifier(
        MEGA_COIL_TEMP_LEVEL, MEGA_COIL_EUT_MULTIPLIER, MEGA_COIL_DURATION_MULTIPLIER
    );

    public static ModifierFunction largeCrackerOverclock(MetaMachine machine, GTRecipe ignored) {
        if (!(machine instanceof CoilWorkableElectricMultiblockMachine coilMachine)) {
            return RecipeModifier.nullWrongType(CoilWorkableElectricMultiblockMachine.class, machine);
        }

        return ModifierFunction.builder()
            .eutMultiplier(1.0 - coilMachine.getCoilTier() * 0.1)
            .durationMultiplier(1.0 - coilMachine.getCoilTier() * 0.1)
            .build();
    }

    /** Parallel runs multiply both the recipe contents and the stress required per tick. */
    public static ModifierFunction stressParallel(MetaMachine machine, GTRecipe recipe) {
        if (!(machine instanceof WorkableKineticMultiblockMachine kinetic)) {
            return RecipeModifier.nullWrongType(WorkableKineticMultiblockMachine.class, machine);
        }
        float required = KineticRecipeHelper.getRequiredStress(recipe);
        if (required <= 0) {
            return ModifierFunction.IDENTITY;
        }
        int limit = (int) (KineticRecipeHelper.getTotalAvailableStress(kinetic.getRecipeLogic()) / required);
        if (limit <= 1) {
            return ModifierFunction.IDENTITY;
        }
        int parallels = ParallelLogic.getParallelAmount(kinetic, recipe, limit);
        if (parallels == 1) {
            return ModifierFunction.IDENTITY;
        }
        return ModifierFunction.builder()
            .modifyAllContents(ContentModifier.multiplier(parallels))
            .parallels(parallels)
            .build();
    }

    public static ModifierFunction commonFactoryParallel(MetaMachine machine, GTRecipe recipe) {
        if (!(machine instanceof CommonFactoryMachine cMachine)) {
            return RecipeModifier.nullWrongType(CommonFactoryMachine.class, machine);
        }
        if (!cMachine.isVoltageValid()) {
            return ModifierFunction.cancel(Component.translatable(CommonFactoryMachine.VOLTAGE_INVALID));
        }

        int maxParallels = cMachine.getMaxParallels();
        int parallels = ParallelLogic.getParallelAmount(machine, recipe, maxParallels);

        if (parallels == 1) {

            return ModifierFunction.IDENTITY;

        }
        return ModifierFunction.builder()
            .modifyAllContents(ContentModifier.multiplier(parallels))
            .eutMultiplier(parallels)
            .parallels(parallels)
            .build();
    }

    public static ModifierFunction infiniteParallel(MetaMachine machine, GTRecipe recipe) {
        int parallels = ParallelLogic.getParallelAmount(machine, recipe, Integer.MAX_VALUE);
        return ModifierFunction.builder()
            .modifyAllContents(ContentModifier.multiplier(parallels))
            .eutMultiplier(parallels)
            .parallels(parallels)
            .build();
    }
}
