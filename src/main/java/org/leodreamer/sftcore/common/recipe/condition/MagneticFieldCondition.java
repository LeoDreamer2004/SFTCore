package org.leodreamer.sftcore.common.recipe.condition;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.common.data.SFTRecipeConditions;
import org.leodreamer.sftcore.common.machine.multiblock.magnetic.FieldProfile;
import org.leodreamer.sftcore.common.machine.multiblock.magnetic.MagneticField;
import org.leodreamer.sftcore.common.machine.multiblock.magnetic.MagneticFields;

import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.RecipeCondition;
import com.gregtechceu.gtceu.api.recipe.condition.RecipeConditionType;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import lombok.Getter;

import javax.annotation.ParametersAreNonnullByDefault;

@DataGenScanned
@Getter
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class MagneticFieldCondition extends RecipeCondition<MagneticFieldCondition> {

    public static final MapCodec<MagneticFieldCondition> CODEC = RecordCodecBuilder.mapCodec(
        instance -> RecipeCondition.isReverse(instance)
            .and(
                StringRepresentable.fromEnum(FieldProfile::values).optionalFieldOf("profile", FieldProfile.ANY)
                    .forGetter(val -> val.profile)
            )
            .and(Codec.DOUBLE.fieldOf("min").forGetter(MagneticFieldCondition::getMin))
            .and(
                Codec.DOUBLE.optionalFieldOf("max", Double.POSITIVE_INFINITY)
                    .forGetter(MagneticFieldCondition::getMax)
            )
            .apply(instance, MagneticFieldCondition::new)
    );

    @RegisterLanguage("Magnetic field: %1$s (%2$s T)")
    private static final String FIELD = "recipe_condition.sftcore.magnetic_field";
    @RegisterLanguage("Magnetic field: %s T")
    private static final String STRENGTH = "recipe_condition.sftcore.field_strength";
    @RegisterLanguage("Uniform")
    private static final String UNIFORM = "recipe_condition.sftcore.uniform_field";
    @RegisterLanguage("Gradient")
    private static final String GRADIENT = "recipe_condition.sftcore.gradient_field";

    private final FieldProfile profile;
    private final int minExcitation;
    private final int maxExcitation;

    public MagneticFieldCondition(boolean reverse, FieldProfile profile, double min) {
        this(reverse, profile, min, Double.POSITIVE_INFINITY);
    }

    public MagneticFieldCondition(boolean reverse, FieldProfile profile, double min, double max) {
        super(reverse);
        minExcitation = MagneticField.fieldUnits(min);
        maxExcitation = max == Double.POSITIVE_INFINITY ? Integer.MAX_VALUE : MagneticField.fieldUnits(max);
        if (min <= 0 || min > max || min != getMin() || max != getMax()) {
            throw new IllegalArgumentException("Invalid magnetic field window " + min + ".." + max);
        }
        this.profile = profile;
    }

    public double getMin() {
        return MagneticField.toTesla(minExcitation);
    }

    public double getMax() {
        return hasUpperBound() ? MagneticField.toTesla(maxExcitation) : Double.POSITIVE_INFINITY;
    }

    public boolean hasUpperBound() {
        return maxExcitation != Integer.MAX_VALUE;
    }

    @Override
    public RecipeConditionType<MagneticFieldCondition> getType() {
        return SFTRecipeConditions.MAGNETIC_FIELD.get();
    }

    @Override
    public MagneticFieldCondition createTemplate() {
        return createDefault();
    }

    public static MagneticFieldCondition createDefault() {
        return new MagneticFieldCondition(false, FieldProfile.UNIFORM, 6);
    }

    @Override
    public Component getTooltips() {
        return format(profile == FieldProfile.UNIFORM ? 0x60A5FA : 0x2DD4BF);
    }

    public Component getPanelTooltips() {
        return format(profile == FieldProfile.UNIFORM ? 0x1D4ED8 : 0x0F766E);
    }

    private Component format(int accent) {
        String range = MagneticField.formatTesla(minExcitation);
        if (minExcitation != maxExcitation) {
            range = hasUpperBound() ? range + "–" + MagneticField.formatTesla(maxExcitation) : "≥ " + range;
        }
        if (profile == FieldProfile.ANY) {
            return Component.translatable(STRENGTH, range).withColor(accent);
        }
        var kind = Component.translatable(profile == FieldProfile.UNIFORM ? UNIFORM : GRADIENT).withColor(accent);
        return Component.translatable(FIELD, kind, range);
    }

    @Override
    public boolean testCondition(GTRecipe recipe, RecipeLogic logic) {
        return MagneticFields.check(recipe, logic, this);
    }
}
