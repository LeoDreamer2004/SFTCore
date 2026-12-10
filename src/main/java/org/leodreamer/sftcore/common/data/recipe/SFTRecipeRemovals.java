package org.leodreamer.sftcore.common.data.recipe;

import org.leodreamer.sftcore.api.recipe.remove.RecipeRemoval;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.machines.GCYMMachines;
import com.gregtechceu.gtceu.common.data.machines.GTAEMachines;

import net.minecraft.world.level.ItemLike;

import appeng.core.definitions.AEItems;
import com.glodblock.github.extendedae.common.EAESingletons;
import gripe._90.megacells.definition.MEGAItems;
import mekanism.common.registries.MekanismBlocks;
import mekanism.generators.common.registries.GeneratorsBlocks;
import net.pedroksl.advanced_ae.common.definitions.AAEBlocks;

import static org.leodreamer.sftcore.integration.IntegrateMods.*;
import static org.leodreamer.sftcore.util.RLUtils.getItemById;

public final class SFTRecipeRemovals {

    public static void init(RecipeRemoval registry) {
        var ITEMS = new ItemLike[] {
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
            getItemById(TORCHERINO, "torcherino"),
            getItemById(IDS, "facade")
        };
        for (var item : ITEMS) {
            registry.output(item);
        }

        registry.input(GTItems.NAN_CERTIFICATE);

        var AAE_ITEMS = new ItemLike[] {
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

        for (var item : AAE_ITEMS) {
            registry.output(AAE, item);
        }
    }
}
