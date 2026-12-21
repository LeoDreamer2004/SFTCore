package org.leodreamer.sftcore.api.kinetics;

import org.leodreamer.sftcore.api.recipe.capability.StressRecipeCapability;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.utils.lang.FormattingUtil;

import net.minecraft.MethodsReturnNonnullByDefault;

import java.util.Locale;
import java.util.stream.Stream;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class KineticRecipeHelper {

    private KineticRecipeHelper() {}

    private static Stream<IKineticInput> inputs(RecipeLogic recipeLogic) {
        if (!(recipeLogic.getMachine() instanceof WorkableMultiblockMachine controller)) {
            return Stream.empty();
        }
        return controller.getParts().stream()
            .filter(IKineticInput.class::isInstance)
            .map(IKineticInput.class::cast)
            .filter(part -> part.getIO() == IO.IN);
    }

    public static float getMaxInputRPM(RecipeLogic recipeLogic) {
        return (float) inputs(recipeLogic)
            .mapToDouble(part -> Math.abs(part.getShaftSpeed()))
            .max()
            .orElse(0.0);
    }

    public static float getTotalAvailableStress(RecipeLogic recipeLogic) {
        return (float) inputs(recipeLogic).mapToDouble(IKineticInput::getAvailableStress).sum();
    }

    public static float getRequiredStress(GTRecipe recipe) {
        double stress = 0;
        for (var content : recipe.getTickInputContents(StressRecipeCapability.CAP)) {
            stress += StressRecipeCapability.CAP.of(content.content());
        }
        return (float) stress;
    }

    public static String format(float value) {
        if (!Float.isFinite(value)) {
            return "0";
        }

        long rounded = Math.round(value);
        if (Math.abs(value - rounded) < 0.001F) {
            return FormattingUtil.formatNumbers(rounded);
        }
        return String.format(Locale.ROOT, "%.2f", value);
    }
}
