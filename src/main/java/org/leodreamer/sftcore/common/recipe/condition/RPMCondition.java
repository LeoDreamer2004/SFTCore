package org.leodreamer.sftcore.common.recipe.condition;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.api.machine.kinetics.KineticRecipeHelper;
import org.leodreamer.sftcore.common.data.SFTRecipeConditions;

import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.RecipeCondition;
import com.gregtechceu.gtceu.api.recipe.condition.RecipeConditionType;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.chat.Component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Getter
@NoArgsConstructor
@DataGenScanned
public class RPMCondition extends RecipeCondition<RPMCondition> {

    public static final MapCodec<RPMCondition> CODEC = RecordCodecBuilder.mapCodec(
        instance -> RecipeCondition.isReverse(instance)
            .and(Codec.FLOAT.fieldOf("rpm").forGetter(val -> val.rpm))
            .apply(instance, RPMCondition::new)
    );
    public static final RPMCondition INSTANCE = new RPMCondition();
    private float rpm;

    public RPMCondition(boolean isReverse, float rpm) {
        super(isReverse);
        this.rpm = rpm;
    }

    public RPMCondition(float rpm) {
        this.rpm = rpm;
    }

    @Override
    public RecipeConditionType<RPMCondition> getType() {
        return SFTRecipeConditions.RPM.get();
    }

    @RegisterLanguage("Requires Input RPM: %s RPM")
    static final String TOOLTIP = "recipe_condition.sftcore.rpm";

    @Override
    public Component getTooltips() {
        return Component.translatable(TOOLTIP, KineticRecipeHelper.format(rpm));
    }

    @Override
    public boolean testCondition(GTRecipe recipe, RecipeLogic recipeLogic) {
        return KineticRecipeHelper.getMaxInputRPM(recipeLogic) >= rpm;
    }

    @Override
    public RPMCondition createTemplate() {
        return new RPMCondition();
    }
}
