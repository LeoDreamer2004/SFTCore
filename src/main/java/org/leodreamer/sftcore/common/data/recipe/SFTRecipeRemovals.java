package org.leodreamer.sftcore.common.data.recipe;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.resources.ResourceLocation;

import mekanism.generators.common.MekanismGenerators;

import java.util.function.Consumer;

import javax.annotation.ParametersAreNonnullByDefault;

import static org.leodreamer.sftcore.integration.IntegrateMods.*;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class SFTRecipeRemovals {

    private SFTRecipeRemovals() {}

    public static void init(Consumer<ResourceLocation> consumer) {
        remove(
            consumer, GTM,
            "assembler/hull_lv",
            "shaped/plate_copper",
            "shaped/plate_gold",
            "shaped/plate_iron",
            "shaped/lv_machine_hull",
            "shaped/basic_terminal",
            "shapeless/terminal_nbt",
            "shaped/maintenance_hatch_cleaning",
            "shaped/mega_vacuum_freezer",
            "shaped/rotary_hearth_furnace",
            "electric_blast_furnace/naquadah_boule",
            "electric_blast_furnace/neutronium_boule"
        );

        // The introductory quest awards this certificate. Keep the extruder recipe, but prevent neutronium recovery.
        remove(
            consumer, GTM,
            "macerator/macerate_nan_certificate",
            "arc_furnace/arc_nan_certificate"
        );

        remove(
            consumer, AAE,
            "certuscharger",
            "fluixcrystalfromdust",
            "fluixcrystals",
            "quartzcrystal",
            "reactionchamber",
            "skysteel"
        );
        remove(
            consumer, EAE,
            "assembler/wireless_connector",
            "cobblestone_cell",
            "fishbig",
            "water_cell"
        );
        remove(consumer, MEK, "sps_casing");
        remove(consumer, MekanismGenerators.MODID, "turbine/casing");
        remove(consumer, TORCHERINO, "torcherino", "compressed_torcherino_to_single");
    }

    private static void remove(Consumer<ResourceLocation> consumer, String namespace, String... paths) {
        for (var path : paths) {
            consumer.accept(ResourceLocation.fromNamespaceAndPath(namespace, path));
        }
    }
}
