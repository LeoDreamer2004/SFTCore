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
            .and(StringRepresentable.fromEnum(FieldProfile::values).fieldOf("profile").forGetter(val -> val.profile))
            .and(Codec.INT.fieldOf("min").forGetter(val -> val.min))
            .and(Codec.INT.optionalFieldOf("max", MagneticField.MAX_TESLA).forGetter(val -> val.max))
            .apply(instance, MagneticFieldCondition::new)
    );

    @RegisterLanguage("Magnetic field: %1$s (center %2$s T)")
    private static final String FIELD = "recipe_condition.sftcore.magnetic_field";
    @RegisterLanguage("Uniform")
    private static final String UNIFORM = "recipe_condition.sftcore.uniform_field";
    @RegisterLanguage("Gradient")
    private static final String GRADIENT = "recipe_condition.sftcore.gradient_field";

    private final FieldProfile profile;
    private final int min;
    private final int max;

    public MagneticFieldCondition(boolean reverse, FieldProfile profile, int min, int max) {
        super(reverse);
        if (min <= 0 || min > max || max > MagneticField.MAX_TESLA) {
            throw new IllegalArgumentException("Invalid magnetic field window " + min + ".." + max);
        }
        this.profile = profile;
        this.min = min;
        this.max = max;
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
        return new MagneticFieldCondition(false, FieldProfile.UNIFORM, 6, MagneticField.MAX_TESLA);
    }

    @Override
    public Component getTooltips() {
        return format(profile == FieldProfile.UNIFORM ? 0x60A5FA : 0x2DD4BF);
    }

    public Component getPanelTooltips() {
        return format(profile == FieldProfile.UNIFORM ? 0x1D4ED8 : 0x0F766E);
    }

    private Component format(int accent) {
        var kind = Component.translatable(profile == FieldProfile.UNIFORM ? UNIFORM : GRADIENT).withColor(accent);
        String range = max == MagneticField.MAX_TESLA ? "≥ " + min : min + "–" + max;
        return Component.translatable(FIELD, kind, range);
    }

    @Override
    public boolean testCondition(GTRecipe recipe, RecipeLogic logic) {
        var machine = logic.getMachine();
        var level = machine.getLevel();
        if (level == null) {
            return false;
        }
        var hall = MagneticFields.controllerAt(level, machine.getBlockPos());
        return hall != null && hall.checkField(recipe, logic, this);
    }
}
