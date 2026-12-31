package org.leodreamer.sftcore.common.machine.multiblock;

import org.leodreamer.sftcore.api.machine.kinetics.WorkableKineticMultiblockMachine;
import org.leodreamer.sftcore.common.data.recipe.SFTRecipeTypes;
import org.leodreamer.sftcore.common.data.recipe.builder.SFTRecipeBuilder;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.content.Content;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MaterialRegistryEntry;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.world.item.crafting.Ingredient;

import net.neoforged.neoforge.common.crafting.SizedIngredient;

import java.util.Iterator;
import java.util.List;

import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;

import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.oreEndstone;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class MechanicalMinerMachine extends WorkableKineticMultiblockMachine {

    public static final int REQUIRED_RPM = 128;
    public static final int REQUIRED_STRESS = 65_536;
    public static final int ORES_PER_CYCLE = 10;
    public static final int CYCLE_SECONDS = 1;

    private static final List<MaterialRegistryEntry> ORES = List.of(
        Almandine, Alunite, Amethyst, Apatite, Asbestos, Barite, BasalticMineralSand, Bastnasite, Bauxite,
        Bentonite, Beryllium, BlueTopaz, Bornite, Calcite, Cassiterite, CassiteriteSand, CertusQuartz,
        Chalcocite, Chalcopyrite, Chromite, Cinnabar, Coal, Cobalt, Cobaltite, Cooperite, Copper,
        Diamond, Diatomite, Electrotine, Emerald, FullersEarth, Galena, GarnetSand, Garnierite,
        GlauconiteSand, Goethite, Gold, GraniticMineralSand, Graphite, GreenSapphire, Grossular,
        Gypsum, Hematite, Ilmenite, Iron, Kyanite, Lapis, Lazurite, Lead, Lepidolite, Lithium,
        Magnesite, Magnetite, Malachite, Mica, Molybdenite, Molybdenum, Monazite, Naquadah,
        Neodymium, NetherQuartz, Nickel, Oilsands, Olivine, Opal, Palladium, Pentlandite,
        Pitchblende, Platinum, Pollucite, Powellite, Pyrite, Pyrochlore, Pyrolusite, Pyrope,
        Quartzite, Realgar, GarnetRed, Redstone, RockSalt, Ruby, Salt, Saltpeter, Sapphire,
        Scheelite, Silver, Soapstone, Sodalite, Spessartine, Sphalerite, Spodumene, Stibnite,
        Sulfur, Talc, Tantalite, Tetrahedrite, Thorium, Tin, Topaz, TricalciumPhosphate,
        Trona, Tungstate, Uraninite, VanadiumMagnetite, Wulfenite, GarnetYellow, YellowLimonite, Zeolite
    );

    public MechanicalMinerMachine(BlockEntityCreationInfo info) {
        super(info, new MinerRecipeLogic());
    }

    public static SFTRecipeBuilder recipeBuilder() {
        var ores = Ingredient.of(ORES.stream().map(material -> ChemicalHelper.get(oreEndstone, material)));
        return SFTRecipeBuilder.of("random_ore", SFTRecipeTypes.MECHANICAL_MINER_RECIPES)
            .duration(CYCLE_SECONDS * 20)
            .inputRPM(REQUIRED_RPM)
            .inputStress(REQUIRED_STRESS)
            .output(ItemRecipeCapability.CAP, new SizedIngredient(ores, ORES_PER_CYCLE));
    }

    @Override
    public @Nullable GTRecipe doModifyRecipe(GTRecipe recipe) {
        var modified = super.doModifyRecipe(recipe);
        var level = getLevel();
        if (modified == null || level == null) {
            return null;
        }

        // Keep the display recipe's alternatives intact; roll one concrete output per cycle.
        modified = modified.copy();
        var material = ORES.get(level.random.nextInt(ORES.size()));
        var output = ChemicalHelper.get(oreEndstone, material, ORES_PER_CYCLE);
        modified.outputs.put(
            ItemRecipeCapability.CAP,
            List.of(new Content(SizedIngredient.of(output.getItem(), output.getCount()), 10000, 10000))
        );
        return modified;
    }

    private static final class MinerRecipeLogic extends RecipeLogic {

        @Override
        public Iterator<GTRecipe> searchRecipe() {
            // The ordinary input-indexed lookup cannot find a recipe with no searchable inputs.
            return List.of(recipeBuilder().build()).iterator();
        }
    }
}
