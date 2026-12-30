package org.leodreamer.sftcore.common.data.recipe.machine;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.common.data.SFTCovers;
import org.leodreamer.sftcore.common.data.SFTItems;
import org.leodreamer.sftcore.common.data.machine.SFTPartMachines;
import org.leodreamer.sftcore.common.data.machine.SFTSingleMachines;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.CleanroomType;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MachineEntry;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.gregtechceu.gtceu.common.data.machines.GTMultiMachines;
import com.gregtechceu.gtceu.common.data.machines.GTResearchMachines;
import com.gregtechceu.gtceu.data.recipe.CustomTags;
import com.gregtechceu.gtceu.data.recipe.GTCraftingComponents;

import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;

import java.util.List;
import java.util.Locale;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.wireGtDouble;
import static com.gregtechceu.gtceu.common.data.GTItems.COVER_ENERGY_DETECTOR_ADVANCED;
import static com.gregtechceu.gtceu.common.data.GTItems.EMITTER_UHV;
import static com.gregtechceu.gtceu.common.data.GTItems.SENSOR_UHV;
import static com.gregtechceu.gtceu.common.data.GTMachines.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.RutheniumTriniumAmericiumNeutronate;
import static com.gregtechceu.gtceu.common.data.GTMaterials.SolderingAlloy;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.ASSEMBLER_RECIPES;
import static com.gregtechceu.gtceu.data.recipe.GTCraftingComponents.CABLE_QUAD;
import static com.gregtechceu.gtceu.data.recipe.GTCraftingComponents.SENSOR;
import static com.gregtechceu.gtceu.data.recipe.GTCraftingComponents.VOLTAGE_COIL;
import static net.minecraft.world.item.Items.ENDER_PEARL;
import static org.leodreamer.sftcore.common.data.SFTItems.FLEXIBLE_PRINTED_CIRCUIT_BOARD;
import static org.leodreamer.sftcore.common.data.SFTItems.WIRELESS_ENERGY_RECEIVE_COVERS_4A;
import static org.leodreamer.sftcore.common.data.machine.SFTPartMachines.*;

public final class WirelessRecipes {

    private WirelessRecipes() {}

    public static void init(RecipeOutput provider) {
        energyDevices(provider);
        receiverCovers(provider);
        energyHatches(provider);
        bankedEnergyHatches(provider);
        laserHatches(provider);
        computation(provider);
    }

    private static void energyDevices(RecipeOutput provider) {
        GTRecipeTypes.ASSEMBLER_RECIPES.recipeBuilder(SFTCore.id("wireless_energy_monitor"))
            .inputItems(GTMachines.HULL[GTValues.LV].asStack())
            .inputItems(GTItems.COVER_SCREEN)
            .inputItems(Items.ENDER_PEARL, 16)
            .inputItems(GTItems.TERMINAL)
            .inputItems(CustomTags.LV_CIRCUITS, 4)
            .inputItems(TagPrefix.foil, GTMaterials.Steel, 16)
            .inputFluids(GTMaterials.SolderingAlloy.getFluid(144))
            .outputItems(SFTSingleMachines.WIRELESS_ENERGY_MONITOR.asStack())
            .duration(400)
            .EUt(GTValues.VA[GTValues.LV])
            .save(provider);

        GTRecipeTypes.ASSEMBLER_RECIPES.recipeBuilder(SFTCore.id("wireless_energy_terminal"))
            .inputItems(SFTSingleMachines.WIRELESS_ENERGY_MONITOR.asStack())
            .inputItems(SFTItems.WIRELESS_ENERGY_BINDING_TOOL)
            .inputItems(GTItems.COVER_SCREEN)
            .inputItems(Items.ENDER_PEARL, 16)
            .inputItems(GTItems.TERMINAL)
            .inputItems(CustomTags.LV_CIRCUITS, 4)
            .inputItems(TagPrefix.foil, GTMaterials.Steel, 16)
            .inputFluids(GTMaterials.SolderingAlloy.getFluid(144))
            .outputItems(SFTItems.WIRELESS_ENERGY_TERMINAL)
            .duration(400)
            .EUt(GTValues.VA[GTValues.LV])
            .save(provider);

        GTRecipeTypes.ASSEMBLER_RECIPES.recipeBuilder(SFTCore.id("wireless_energy_interface"))
            .inputItems(GTMachines.ENERGY_INPUT_HATCH[1].asStack())
            .inputItems(SFTItems.WIRELESS_ENERGY_RECEIVE_COVERS[GTValues.LV].asStack())
            .inputItems(Items.ENDER_PEARL, 16)
            .inputItems(CustomTags.LV_CIRCUITS, 4)
            .inputItems(TagPrefix.spring, GTMaterials.Iron, 4)
            .inputItems(TagPrefix.foil, GTMaterials.Steel, 16)
            .inputFluids(GTMaterials.SolderingAlloy.getFluid(144))
            .outputItems(SFTPartMachines.WIRELESS_ENERGY_INTERFACE.asStack())
            .duration(400)
            .EUt(GTValues.VA[GTValues.LV])
            .save(provider);
    }

    private static void receiverCovers(RecipeOutput provider) {
        for (int tier : SFTCovers.WIRELESS_COVER_TIERS) {
            String id = "wireless_energy_receive_cover_" + VNL[tier];
            var receiver = SFTItems.WIRELESS_ENERGY_RECEIVE_COVERS[tier];

            ASSEMBLER_RECIPES.recipeBuilder(SFTCore.id(id))
                .inputItems(SENSOR.get(tier))
                .inputItems(VOLTAGE_COIL.get(tier))
                .inputItems(CustomTags.CIRCUITS_ARRAY[tier], 2)
                .inputItems(ENDER_PEARL, 2)
                .inputFluids(SolderingAlloy.getFluid(L))
                .outputItems(receiver)
                .duration(200)
                .EUt(VA[tier])
                .save(provider);

            ASSEMBLER_RECIPES.recipeBuilder(SFTCore.id(id + "_4a"))
                .inputItems(receiver, 2)
                .inputItems(VOLTAGE_COIL.get(tier), 2)
                .inputItems(CABLE_QUAD.get(tier))
                .inputFluids(SolderingAlloy.getFluid(L))
                .outputItems(SFTItems.WIRELESS_ENERGY_RECEIVE_COVERS_4A[tier])
                .duration(200)
                .EUt(VA[tier])
                .save(provider);
        }
    }

    private static void energyHatches(RecipeOutput provider) {
        for (int tier : GTValues.tiersBetween(GTValues.LV, GTValues.UV)) {
            GTRecipeTypes.ASSEMBLER_RECIPES
                .recipeBuilder(
                    SFTCore.id("wireless_energy_input_hatch_" + GTValues.VN[tier].toLowerCase(Locale.ROOT))
                )
                .inputItems(GTMachines.ENERGY_INPUT_HATCH[tier].asStack())
                .inputItems(SFTItems.WIRELESS_ENERGY_RECEIVE_COVERS[tier].asStack())
                .inputItems(GTItems.COVER_ENERGY_DETECTOR_ADVANCED.asStack())
                .inputFluids(GTMaterials.SolderingAlloy.getFluid(144))
                .outputItems(SFTPartMachines.WIRELESS_ENERGY_INPUT_HATCH[tier].asStack())
                .duration(200)
                .EUt(GTValues.VA[tier])
                .save(provider);

            GTRecipeTypes.ASSEMBLER_RECIPES
                .recipeBuilder(
                    SFTCore.id("wireless_energy_output_hatch_" + GTValues.VN[tier].toLowerCase(Locale.ROOT))
                )
                .inputItems(GTMachines.ENERGY_OUTPUT_HATCH[tier].asStack())
                .inputItems(SFTItems.WIRELESS_ENERGY_RECEIVE_COVERS[tier].asStack())
                .inputItems(GTItems.COVER_ENERGY_DETECTOR_ADVANCED.asStack())
                .inputFluids(GTMaterials.SolderingAlloy.getFluid(144))
                .outputItems(SFTPartMachines.WIRELESS_ENERGY_OUTPUT_HATCH[tier].asStack())
                .duration(200)
                .EUt(GTValues.VA[tier])
                .save(provider);
        }
        for (int tier : GTValues.tiersBetween(GTValues.EV, GTValues.UV)) {
            GTRecipeTypes.ASSEMBLER_RECIPES
                .recipeBuilder(
                    SFTCore
                        .id("wireless_energy_input_hatch_" + GTValues.VN[tier].toLowerCase(Locale.ROOT) + "_4a")
                )
                .inputItems(GTMachines.ENERGY_INPUT_HATCH_4A[tier].asStack())
                .inputItems(SFTItems.WIRELESS_ENERGY_RECEIVE_COVERS[tier].asStack(2))
                .inputItems(GTItems.COVER_ENERGY_DETECTOR_ADVANCED.asStack(1))
                .inputFluids(GTMaterials.SolderingAlloy.getFluid(144))
                .outputItems(SFTPartMachines.WIRELESS_ENERGY_INPUT_HATCH_4A[tier].asStack())
                .duration(200)
                .EUt(GTValues.VA[tier])
                .save(provider);

            GTRecipeTypes.ASSEMBLER_RECIPES.recipeBuilder(
                SFTCore.id("wireless_energy_input_hatch_" + GTValues.VN[tier].toLowerCase(Locale.ROOT) + "_16a")
            )
                .inputItems(GTMachines.ENERGY_INPUT_HATCH_16A[tier].asStack())
                .inputItems(SFTItems.WIRELESS_ENERGY_RECEIVE_COVERS_4A[tier].asStack(2))
                .inputItems(GTItems.COVER_ENERGY_DETECTOR_ADVANCED.asStack(1))
                .inputFluids(GTMaterials.SolderingAlloy.getFluid(144))
                .outputItems(SFTPartMachines.WIRELESS_ENERGY_INPUT_HATCH_16A[tier].asStack())
                .duration(200)
                .EUt(GTValues.VA[tier])
                .save(provider);

            GTRecipeTypes.ASSEMBLER_RECIPES.recipeBuilder(
                SFTCore.id("wireless_energy_input_hatch_" + GTValues.VN[tier].toLowerCase(Locale.ROOT) + "_64a")
            )
                .inputItems(GTMachines.SUBSTATION_ENERGY_INPUT_HATCH[tier].asStack())
                .inputItems(SFTItems.WIRELESS_ENERGY_RECEIVE_COVERS_4A[tier].asStack(4))
                .inputItems(GTItems.COVER_ENERGY_DETECTOR_ADVANCED.asStack(2))
                .inputFluids(GTMaterials.SolderingAlloy.getFluid(144))
                .outputItems(SFTPartMachines.WIRELESS_ENERGY_INPUT_HATCH_64A[tier].asStack())
                .duration(200)
                .EUt(GTValues.VA[tier])
                .save(provider);

            GTRecipeTypes.ASSEMBLER_RECIPES.recipeBuilder(
                SFTCore.id("wireless_energy_output_hatch_" + GTValues.VN[tier].toLowerCase(Locale.ROOT) + "_4a")
            )
                .inputItems(GTMachines.ENERGY_OUTPUT_HATCH_4A[tier].asStack())
                .inputItems(SFTItems.WIRELESS_ENERGY_RECEIVE_COVERS[tier].asStack(2))
                .inputItems(GTItems.COVER_ENERGY_DETECTOR_ADVANCED.asStack(1))
                .inputFluids(GTMaterials.SolderingAlloy.getFluid(144))
                .outputItems(SFTPartMachines.WIRELESS_ENERGY_OUTPUT_HATCH_4A[tier].asStack())
                .duration(200)
                .EUt(GTValues.VA[tier])
                .save(provider);

            GTRecipeTypes.ASSEMBLER_RECIPES
                .recipeBuilder(
                    SFTCore.id(
                        "wireless_energy_output_hatch_" + GTValues.VN[tier].toLowerCase(Locale.ROOT) + "_16a"
                    )
                )
                .inputItems(GTMachines.ENERGY_OUTPUT_HATCH_16A[tier].asStack())
                .inputItems(SFTItems.WIRELESS_ENERGY_RECEIVE_COVERS_4A[tier].asStack(2))
                .inputItems(GTItems.COVER_ENERGY_DETECTOR_ADVANCED.asStack(1))
                .inputFluids(GTMaterials.SolderingAlloy.getFluid(144))
                .outputItems(SFTPartMachines.WIRELESS_ENERGY_OUTPUT_HATCH_16A[tier].asStack())
                .duration(200)
                .EUt(GTValues.VA[tier])
                .save(provider);

            GTRecipeTypes.ASSEMBLER_RECIPES
                .recipeBuilder(
                    SFTCore.id(
                        "wireless_energy_output_hatch_" + GTValues.VN[tier].toLowerCase(Locale.ROOT) + "_64a"
                    )
                )
                .inputItems(GTMachines.SUBSTATION_ENERGY_OUTPUT_HATCH[tier].asStack())
                .inputItems(SFTItems.WIRELESS_ENERGY_RECEIVE_COVERS_4A[tier].asStack(4))
                .inputItems(GTItems.COVER_ENERGY_DETECTOR_ADVANCED.asStack(2))
                .inputFluids(GTMaterials.SolderingAlloy.getFluid(144))
                .outputItems(SFTPartMachines.WIRELESS_ENERGY_OUTPUT_HATCH_64A[tier].asStack())
                .duration(200)
                .EUt(GTValues.VA[tier])
                .save(provider);
        }
    }

    private static void bankedEnergyHatches(RecipeOutput provider) {
        banked(provider, 1, SENSOR_UHV, ENERGY_INPUT_HATCH[UHV], WIRELESS_ENERGY_INPUT_HATCH[UHV]);
        banked(provider, 2, SENSOR_UHV, ENERGY_INPUT_HATCH_4A[UHV], WIRELESS_ENERGY_INPUT_HATCH_4A[UHV]);
        banked(provider, 4, SENSOR_UHV, ENERGY_INPUT_HATCH_16A[UHV], WIRELESS_ENERGY_INPUT_HATCH_16A[UHV]);
        banked(provider, 8, SENSOR_UHV, SUBSTATION_ENERGY_INPUT_HATCH[UHV], WIRELESS_ENERGY_INPUT_HATCH_64A[UHV]);

        banked(provider, 1, EMITTER_UHV, ENERGY_OUTPUT_HATCH[UHV], WIRELESS_ENERGY_OUTPUT_HATCH[UHV]);
        banked(provider, 2, EMITTER_UHV, ENERGY_OUTPUT_HATCH_4A[UHV], WIRELESS_ENERGY_OUTPUT_HATCH_4A[UHV]);
        banked(provider, 4, EMITTER_UHV, ENERGY_OUTPUT_HATCH_16A[UHV], WIRELESS_ENERGY_OUTPUT_HATCH_16A[UHV]);
        banked(provider, 8, EMITTER_UHV, SUBSTATION_ENERGY_OUTPUT_HATCH[UHV], WIRELESS_ENERGY_OUTPUT_HATCH_64A[UHV]);
    }

    private static void banked(
        RecipeOutput provider, int banks, ItemLike transducer,
        MachineEntry<MachineDefinition> wired, MachineEntry<MachineDefinition> wireless
    ) {
        ASSEMBLER_RECIPES.recipeBuilder(wireless.getId())
            .inputItems(wired)
            .inputItems(WIRELESS_ENERGY_RECEIVE_COVERS_4A[UHV], banks)
            .inputItems(COVER_ENERGY_DETECTOR_ADVANCED)
            .inputItems(transducer, banks)
            .inputItems(FLEXIBLE_PRINTED_CIRCUIT_BOARD, banks)
            .inputItems(wireGtDouble, RutheniumTriniumAmericiumNeutronate, banks)
            .inputFluids(SolderingAlloy, 2 * L * banks)
            .outputItems(wireless)
            .duration(200 * banks)
            .EUt(VA[UHV])
            .save(provider);
    }

    private static void laserHatches(RecipeOutput provider) {
        var covers = SFTItems.WIRELESS_ENERGY_RECEIVE_COVERS_4A;
        for (int tier = IV; tier < covers.length; tier++) {
            var cover = covers[tier];
            for (var io : List.of(IO.IN, IO.OUT)) {
                boolean input = io == IO.IN;
                var hatch256 = input ? SFTPartMachines.WIRELESS_LASER_INPUT_HATCH_256A[tier] :
                    SFTPartMachines.WIRELESS_LASER_OUTPUT_HATCH_256A[tier];
                var hatch1024 = input ? SFTPartMachines.WIRELESS_LASER_INPUT_HATCH_1024A[tier] :
                    SFTPartMachines.WIRELESS_LASER_OUTPUT_HATCH_1024A[tier];
                var hatch4096 = input ? SFTPartMachines.WIRELESS_LASER_INPUT_HATCH_4096A[tier] :
                    SFTPartMachines.WIRELESS_LASER_OUTPUT_HATCH_4096A[tier];

                ASSEMBLER_RECIPES.recipeBuilder(hatch256.getId())
                    .inputItems(input ? LASER_INPUT_HATCH_256[tier] : LASER_OUTPUT_HATCH_256[tier])
                    .inputItems(GTCraftingComponents.SENSOR.get(tier), 2)
                    .inputItems(cover)
                    .circuitMeta(1)
                    .outputItems(hatch256)
                    .duration(300)
                    .EUt(GTValues.VA[tier])
                    .save(provider);

                ASSEMBLER_RECIPES.recipeBuilder(hatch1024.getId())
                    .inputItems(input ? LASER_INPUT_HATCH_1024[tier] : LASER_OUTPUT_HATCH_1024[tier])
                    .inputItems(GTCraftingComponents.SENSOR.get(tier), 4)
                    .inputItems(GTCraftingComponents.EMITTER.get(tier), 2)
                    .inputItems(GTCraftingComponents.CABLE.get(tier), 2)
                    .inputItems(cover, 4)
                    .circuitMeta(2)
                    .outputItems(hatch1024)
                    .duration(300)
                    .EUt(GTValues.VA[tier])
                    .save(provider);

                ASSEMBLER_RECIPES.recipeBuilder(hatch4096.getId())
                    .inputItems(input ? LASER_INPUT_HATCH_4096[tier] : LASER_OUTPUT_HATCH_4096[tier])
                    .inputItems(GTCraftingComponents.SENSOR.get(tier), 8)
                    .inputItems(GTCraftingComponents.EMITTER.get(tier), 4)
                    .inputItems(GTCraftingComponents.CABLE_DOUBLE.get(tier), 4)
                    .inputItems(cover, 16)
                    .inputItems(GTMultiMachines.ACTIVE_TRANSFORMER)
                    .circuitMeta(3)
                    .outputItems(hatch4096)
                    .duration(300)
                    .EUt(GTValues.VA[tier])
                    .save(provider);
            }
        }
    }

    private static void computation(RecipeOutput provider) {
        for (var direction : List.of(IO.OUT, IO.IN)) {
            boolean transmitter = direction == IO.OUT;
            var optical = transmitter ? GTResearchMachines.COMPUTATION_HATCH_TRANSMITTER :
                GTResearchMachines.COMPUTATION_HATCH_RECEIVER;
            var linked = transmitter ? SFTPartMachines.LINKED_CWU_TRANSMITTER : SFTPartMachines.LINKED_CWU_RECEIVER;
            var team = transmitter ? SFTPartMachines.TEAM_CWU_TRANSMITTER : SFTPartMachines.TEAM_CWU_RECEIVER;

            GTRecipeTypes.ASSEMBLER_RECIPES.recipeBuilder(linked.getId())
                .inputItems(optical)
                .inputItems(CustomTags.ZPM_CIRCUITS)
                .inputItems(transmitter ? GTItems.EMITTER_ZPM : GTItems.SENSOR_ZPM)
                .inputFluids(GTMaterials.Polybenzimidazole.getFluid(288))
                .outputItems(linked)
                .cleanroom(CleanroomType.CLEANROOM)
                .duration(200)
                .EUt(GTValues.VA[GTValues.ZPM])
                .save(provider);

            GTRecipeTypes.ASSEMBLER_RECIPES.recipeBuilder(team.getId())
                .inputItems(linked)
                .inputItems(CustomTags.UV_CIRCUITS, 2)
                .inputItems(transmitter ? GTItems.EMITTER_UV : GTItems.SENSOR_UV)
                .inputItems(GTItems.FIELD_GENERATOR_ZPM)
                .inputFluids(GTMaterials.Polybenzimidazole.getFluid(576))
                .outputItems(team)
                .cleanroom(CleanroomType.CLEANROOM)
                .duration(400)
                .EUt(GTValues.VA[GTValues.UV])
                .save(provider);
        }

        GTRecipeTypes.ASSEMBLER_RECIPES.recipeBuilder(SFTSingleMachines.WIRELESS_CWU_MONITOR.getId())
            .inputItems(SFTSingleMachines.WIRELESS_ENERGY_MONITOR)
            .inputItems(GTItems.COVER_SCREEN)
            .inputItems(GTItems.SENSOR_ZPM)
            .inputItems(CustomTags.ZPM_CIRCUITS)
            .inputFluids(GTMaterials.SolderingAlloy.getFluid(288))
            .outputItems(SFTSingleMachines.WIRELESS_CWU_MONITOR)
            .duration(200)
            .EUt(GTValues.VA[GTValues.ZPM])
            .save(provider);
    }
}
