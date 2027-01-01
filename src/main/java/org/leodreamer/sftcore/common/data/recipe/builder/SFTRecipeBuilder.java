package org.leodreamer.sftcore.common.data.recipe.builder;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.api.optics.OpticalBand;
import org.leodreamer.sftcore.api.optics.OpticalFlux;
import org.leodreamer.sftcore.api.recipe.RecipeTitle;
import org.leodreamer.sftcore.api.recipe.capability.ChemicalRecipeCapability;
import org.leodreamer.sftcore.api.recipe.capability.OpticalRecipeCapability;
import org.leodreamer.sftcore.api.recipe.capability.StressRecipeCapability;
import org.leodreamer.sftcore.common.recipe.condition.RPMCondition;

import com.gregtechceu.gtceu.api.capability.recipe.RecipeCapability;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.api.registry.registrate.entry.GTRecipeTypeEntry;
import com.gregtechceu.gtceu.data.recipe.builder.GTRecipeBuilder;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

import mekanism.api.chemical.Chemical;
import mekanism.api.chemical.ChemicalStack;
import net.neoforged.neoforge.fluids.FluidStack;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class SFTRecipeBuilder extends GTRecipeBuilder {

    public SFTRecipeBuilder(ResourceLocation id, GTRecipeType recipeType) {
        super(id, recipeType);
    }

    public static SFTRecipeBuilder of(String id, GTRecipeType recipeType) {
        return new SFTRecipeBuilder(SFTCore.id(id), recipeType);
    }

    public static SFTRecipeBuilder of(ResourceLocation id, GTRecipeType recipeType) {
        return new SFTRecipeBuilder(id, recipeType);
    }

    public static SFTRecipeBuilder of(String id, GTRecipeTypeEntry recipeType) {
        return of(SFTCore.id(id), recipeType.get());
    }

    public static SFTRecipeBuilder of(ResourceLocation id, GTRecipeTypeEntry recipeType) {
        return of(id, recipeType.get());
    }

    /** The key is translated on the client and travels with copies of this recipe. */
    public SFTRecipeBuilder title(RecipeTitle title) {
        title.writeTo(data);
        return this;
    }

    @Override
    public final <T> SFTRecipeBuilder input(RecipeCapability<T> capability, T obj) {
        super.input(capability, obj);
        return this;
    }

    @SafeVarargs
    @Override
    public final <T> SFTRecipeBuilder input(RecipeCapability<T> capability, T... obj) {
        super.input(capability, obj);
        return this;
    }

    @Override
    public final <T> SFTRecipeBuilder output(RecipeCapability<T> capability, T obj) {
        super.output(capability, obj);
        return this;
    }

    @SafeVarargs
    @Override
    public final <T> SFTRecipeBuilder output(RecipeCapability<T> capability, T... obj) {
        super.output(capability, obj);
        return this;
    }

    @Override
    public SFTRecipeBuilder inputItems(ItemLike input) {
        super.inputItems(input);
        return this;
    }

    @Override
    public SFTRecipeBuilder inputItems(ItemLike input, int amount) {
        super.inputItems(input, amount);
        return this;
    }

    @Override
    public SFTRecipeBuilder inputItems(Object input) {
        super.inputItems(input);
        return this;
    }

    @Override
    public SFTRecipeBuilder inputItems(Object input, int amount) {
        super.inputItems(input, amount);
        return this;
    }

    @Override
    public SFTRecipeBuilder inputItems(ItemStack input) {
        super.inputItems(input);
        return this;
    }

    @Override
    public SFTRecipeBuilder notConsumable(Item item) {
        super.notConsumable(item);
        return this;
    }

    @Override
    public SFTRecipeBuilder outputItems(ItemLike output) {
        super.outputItems(output);
        return this;
    }

    @Override
    public SFTRecipeBuilder outputItems(ItemStack output) {
        super.outputItems(output);
        return this;
    }

    @Override
    public SFTRecipeBuilder outputItems(Object input) {
        super.outputItems(input);
        return this;
    }

    @Override
    public SFTRecipeBuilder inputFluids(FluidStack input) {
        super.inputFluids(input);
        return this;
    }

    @Override
    public SFTRecipeBuilder outputFluids(FluidStack output) {
        super.outputFluids(output);
        return this;
    }

    @Override
    public SFTRecipeBuilder duration(int duration) {
        super.duration(duration);
        return this;
    }

    @Override
    public SFTRecipeBuilder notConsumableFluid(FluidStack fluid) {
        super.notConsumableFluid(fluid);
        return this;
    }

    @Override
    public SFTRecipeBuilder notConsumable(ItemStack input) {
        super.notConsumable(input);
        return this;
    }

    @Override
    public SFTRecipeBuilder circuitMeta(int configuration) {
        super.circuitMeta(configuration);
        return this;
    }

    @Override
    public SFTRecipeBuilder EUt(long eu) {
        super.EUt(eu);
        return this;
    }

    public SFTRecipeBuilder inputLight(OpticalBand band, int flux) {
        return light(new OpticalFlux(band, flux), true);
    }

    public SFTRecipeBuilder minimumLight(OpticalBand band, int flux) {
        return light(new OpticalFlux(band, flux, true), true);
    }

    public SFTRecipeBuilder outputLight(OpticalBand band, int flux) {
        return light(new OpticalFlux(band, flux), false);
    }

    private SFTRecipeBuilder light(OpticalFlux light, boolean input) {
        boolean previous = perTick;
        perTick = true;
        try {
            return input ? input(OpticalRecipeCapability.CAP, light) : output(OpticalRecipeCapability.CAP, light);
        } finally {
            perTick = previous;
        }
    }

    public SFTRecipeBuilder inputStress(float stress) {
        boolean lastPerTick = perTick;
        perTick = true;
        input(StressRecipeCapability.CAP, stress);
        perTick = lastPerTick;
        return this;
    }

    public SFTRecipeBuilder inputRPM(float rpm, boolean reverse) {
        addCondition(new RPMCondition(rpm).setReverse(reverse));
        return this;
    }

    public SFTRecipeBuilder inputRPM(float rpm) {
        return inputRPM(rpm, false);
    }

    public SFTRecipeBuilder inputChemical(Holder<Chemical> chemical, long amount) {
        return inputChemical(new ChemicalStack(chemical, amount));
    }

    public SFTRecipeBuilder inputChemical(ChemicalStack stack) {
        return input(ChemicalRecipeCapability.CAP, stack);
    }

    public SFTRecipeBuilder outputChemical(Holder<Chemical> chemical, long amount) {
        return outputChemical(new ChemicalStack(chemical, amount));
    }

    public SFTRecipeBuilder outputChemical(ChemicalStack stack) {
        return output(ChemicalRecipeCapability.CAP, stack);
    }
}
