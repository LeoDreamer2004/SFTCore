package org.leodreamer.sftcore.common.data.recipe.component;

import com.gregtechceu.gtceu.api.item.ComponentItem;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MaterialRegistryEntry;
import com.gregtechceu.gtceu.data.recipe.CustomTags;
import com.gregtechceu.gtceu.data.recipe.builder.GTRecipeBuilder;

import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;

import com.tterrag.registrate.util.entry.ItemEntry;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper.getItemOrThrow;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTItems.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.data.recipe.GTCraftingComponents.PIPE_NORMAL;

record StandardComponentBatches(
    RecipeOutput provider, int tier, MaterialRegistryEntry body, MaterialRegistryEntry cable
) {

    static void init(RecipeOutput provider) {
        var lv = new StandardComponentBatches(provider, LV, Steel, Tin);
        lv.drives(Copper, Tin);
        lv.instruments(Brass, getItemOrThrow(gem, Quartzite), Items.ENDER_PEARL, ManganesePhosphide);

        var mv = new StandardComponentBatches(provider, MV, Aluminium, Copper);
        mv.drives(Cupronickel, Bronze);
        mv.instruments(Electrum, getItemOrThrow(gemFlawless, Emerald), Items.ENDER_EYE, MagnesiumDiboride);

        var hv = new StandardComponentBatches(provider, HV, StainlessSteel, Gold);
        hv.drives(Electrum, Steel);
        hv.instruments(Chromium, Items.ENDER_EYE, QUANTUM_EYE, MercuryBariumCalciumCuprate);

        var ev = new StandardComponentBatches(provider, EV, Titanium, Aluminium);
        ev.drives(Kanthal, StainlessSteel);
        ev.instruments(Platinum, QUANTUM_EYE, Items.NETHER_STAR, UraniumTriplatinum);

        var iv = new StandardComponentBatches(provider, IV, TungstenSteel, Tungsten);
        iv.drives(Graphene, TungstenSteel);
        iv.instruments(Iridium, QUANTUM_STAR, QUANTUM_STAR, SamariumIronArsenicOxide);
    }

    private GTRecipeBuilder batch(ItemEntry<ComponentItem>[] parts) {
        return ComponentRecipes.batch(parts[tier], tier + 2, 200);
    }

    private void drives(MaterialRegistryEntry winding, MaterialRegistryEntry impeller) {
        var motor = ELECTRIC_MOTORS[tier];
        batch(ELECTRIC_MOTORS)
            .inputItems(rod, tier >= EV ? NeodymiumMagnetic : SteelMagnetic)
            .inputItems(tier == LV ? wireGtSingle : wireGtDouble, winding, 4)
            .inputItems(tier >= HV ? cableGtDouble : cableGtSingle, tier == HV ? Silver : cable, 2)
            .inputFluids(body, L)
            .save(provider);

        // Different elastomers keep a large pump order from also matching the conveyor recipe.
        batch(ELECTRIC_PUMPS)
            .inputItems(motor)
            .inputItems(cableGtSingle, cable)
            .inputItems(PIPE_NORMAL.get(tier))
            .inputFluids(impeller, 17 * L / 4 + L / 9) // One rotor and one screw per pump.
            .inputFluids(tier == IV ? StyreneButadieneRubber : SiliconeRubber, L / 2)
            .save(provider);

        batch(CONVEYOR_MODULES)
            .inputItems(motor, 2)
            .inputItems(cableGtSingle, cable)
            .inputFluids(tier == IV ? SiliconeRubber : Rubber, 6 * L)
            .save(provider);

        // Keep the gear discrete: otherwise the arm inputs would also make pistons.
        batch(ELECTRIC_PISTONS)
            .inputItems(motor)
            .inputItems(cableGtSingle, cable, 2)
            .inputItems(gearSmall, body)
            .inputFluids(body, 4 * L)
            .save(provider);

        batch(ROBOT_ARMS)
            .inputItems(motor, 2)
            .inputItems(ELECTRIC_PISTONS[tier])
            .inputItems(cableGtSingle, cable, 3)
            .inputItems(CustomTags.CIRCUITS_ARRAY[tier])
            .inputFluids(body, L)
            .save(provider);
    }

    private void instruments(
        MaterialRegistryEntry probe, ItemLike lens, ItemLike fieldCore, MaterialRegistryEntry superconductor
    ) {
        var circuit = CustomTags.CIRCUITS_ARRAY[tier];
        batch(SENSORS)
            .inputItems(lens)
            .inputItems(circuit)
            .inputFluids(probe, L / 2)
            .inputFluids(body, 4 * L)
            .save(provider);

        batch(EMITTERS)
            .inputItems(lens)
            .inputItems(circuit, 2)
            .inputItems(cableGtSingle, cable, 2)
            .inputFluids(probe, 2 * L)
            .save(provider);

        batch(FIELD_GENERATORS)
            .inputItems(fieldCore)
            .inputItems(circuit, 2)
            .inputItems(wireGtQuadruple, superconductor, 4)
            .inputFluids(body, (tier >= EV ? 4 : 2) * L)
            .save(provider);
    }
}
