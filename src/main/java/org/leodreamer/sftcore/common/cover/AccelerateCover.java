package org.leodreamer.sftcore.common.cover;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.common.data.lang.SFTTooltipsBuilder;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.capability.ICoverable;
import com.gregtechceu.gtceu.api.cover.CoverDefinition;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.feature.IOverclockMachine;
import com.gregtechceu.gtceu.api.machine.feature.IRecipeLogicMachine;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;
import com.gregtechceu.gtceu.common.cover.detector.DetectorCover;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.Direction;

import lombok.Getter;
import org.apache.commons.lang3.math.Fraction;
import org.jetbrains.annotations.Nullable;

import javax.annotation.ParametersAreNonnullByDefault;

import static org.leodreamer.sftcore.common.data.lang.TooltipEntry.*;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
public class AccelerateCover extends DetectorCover {

    public static final int[] TIERS = GTValues.tiersBetween(GTValues.LV, GTValues.LuV);

    @Getter
    private final int tier;

    public AccelerateCover(
        CoverDefinition definition,
        ICoverable coverHolder,
        Direction attachedSide,
        int tier
    ) {
        super(definition, coverHolder, attachedSide);
        this.tier = tier;
    }

    @Override
    public boolean canAttach() {
        var machine = MetaMachine.getMachine(coverHolder.getLevel(), coverHolder.getBlockPos());
        return super.canAttach() && machine instanceof IOverclockMachine &&
            machine.getCoverContainer().getCovers().stream()
                .noneMatch(AccelerateCover.class::isInstance);
    }

    private static Fraction getAccelerationRate(int tier) {
        return tier < GTValues.IV ? Fraction.getFraction(tier, 2) :
            Fraction.getFraction(tier * 2, 3);
    }

    @Override
    protected void update() {
        // Each cycle skips the first tick and advances the recipe on every other tick in the cycle.
        var rate = getAccelerationRate(tier);
        if (coverHolder.getOffsetTimer() % rate.getDenominator() == 0) {
            return;
        }

        var logic = getRecipeLogic();
        if (logic == null || !logic.isWorking()) {
            return;
        }
        var recipe = logic.getLastOriginRecipe();
        if (recipe == null || recipe.getOutputEUt().getTotalEU() > 0) {
            return;
        }
        logic.setProgress(logic.getProgress() + rate.getNumerator());
    }

    @Nullable
    private RecipeLogic getRecipeLogic() {
        if (coverHolder.getHolder() instanceof IRecipeLogicMachine rlm) {
            return rlm.getRecipeLogic();
        }
        return null;
    }

    @RegisterLanguage("Speeds up processing recipes without accelerating power generation")
    private static final String DESCRIPTION = "item.sftcore.accelerate_cover.tooltip.description";

    @Accent(SAND)
    @RegisterLanguage("Install one per overclockable machine")
    private static final String INSTALLATION = "item.sftcore.accelerate_cover.tooltip.installation";

    @Accent(MINT)
    @RegisterLanguage("Recipe speed bonus: +%s%%")
    private static final String TOOLTIP = "item.sftcore.accelerate_cover.tooltip";

    public static SFTTooltipsBuilder getTooltips(int tier) {
        var rate = getAccelerationRate(tier);
        int period = rate.getDenominator();
        int bonusPercent = 100 * rate.getNumerator() * (period - 1) / period;
        return SFTTooltipsBuilder.of()
            .description(DESCRIPTION)
            .component(TOOLTIP, bonusPercent)
            .component(INSTALLATION)
            .textureComeFrom("Thermal Expansion");
    }
}
