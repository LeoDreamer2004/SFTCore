package org.leodreamer.sftcore.common.data.recipe;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.api.recipe.remove.RecipeRemoval;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.machines.GCYMMachines;
import com.gregtechceu.gtceu.common.data.machines.GTAEMachines;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.ItemLike;

import appeng.core.definitions.AEItems;
import com.glodblock.github.extendedae.common.EAESingletons;
import gripe._90.megacells.definition.MEGAItems;
import mekanism.common.registries.MekanismBlocks;
import mekanism.generators.common.registries.GeneratorsBlocks;
import net.pedroksl.advanced_ae.common.definitions.AAEBlocks;

import javax.annotation.ParametersAreNonnullByDefault;

import static org.leodreamer.sftcore.integration.IntegrateMods.*;
import static org.leodreamer.sftcore.util.RLUtils.getItemById;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class SFTRecipeRemovals {

    private static final RecipeRemoval RULES = createRules();

    private SFTRecipeRemovals() {}

    public static boolean shouldRemove(ResourceLocation id, Recipe<?> recipe, HolderLookup.Provider registries) {
        return !SFTCore.MOD_ID.equals(id.getNamespace()) && RULES.test(id, recipe, registries);
    }

    private static RecipeRemoval createRules() {
        var registry = new RecipeRemoval();
        var outputs = new ItemLike[] {
            GTMachines.HULL[GTValues.LV].asItem(),
            GTMachines.CLEANING_MAINTENANCE_HATCH.asItem(),
            GTAEMachines.ME_PATTERN_BUFFER.asItem(),
            GCYMMachines.ROTARY_HEARTH_FURNACE.asItem(),
            GCYMMachines.MEGA_VACUUM_FREEZER.asItem(),
            GTItems.TERMINAL,
            GTItems.NAQUADAH_BOULE,
            GTItems.NEUTRONIUM_BOULE,
            EAESingletons.INFINITY_WATER_CELL,
            EAESingletons.INFINITY_COBBLESTONE_CELL,
            EAESingletons.WIRELESS_CONNECTOR,
            EAESingletons.FISHBIG,
            MekanismBlocks.SPS_CASING,
            GeneratorsBlocks.TURBINE_CASING,
            getItemById(TORCHERINO, "torcherino")
        };
        for (var item : outputs) {
            registry.output(item);
        }

        registry.input(GTItems.NAN_CERTIFICATE);

        var advancedAEOutputs = new ItemLike[] {
            AEItems.FLUIX_CRYSTAL,
            MEGAItems.SKY_STEEL_INGOT,
            AEItems.CERTUS_QUARTZ_CRYSTAL,
            AEItems.CERTUS_QUARTZ_CRYSTAL_CHARGED,
            AEItems.CALCULATION_PROCESSOR,
            AEItems.LOGIC_PROCESSOR,
            AEItems.ENGINEERING_PROCESSOR,
            MEGAItems.ACCUMULATION_PROCESSOR,
            AAEBlocks.REACTION_CHAMBER
        };

        for (var item : advancedAEOutputs) {
            registry.output(AAE, item);
        }
        return registry;
    }
}
