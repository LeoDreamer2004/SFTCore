package org.leodreamer.sftcore.common.data.machine;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.client.renderer.KineticPartMachineRenderer;
import org.leodreamer.sftcore.common.block.ChemicalHatchBlock;
import org.leodreamer.sftcore.common.block.KineticMachineBlock;
import org.leodreamer.sftcore.common.data.SFTBlocks;
import org.leodreamer.sftcore.common.data.lang.TooltipEntry;
import org.leodreamer.sftcore.common.machine.multiblock.SFTPartAbility;
import org.leodreamer.sftcore.common.machine.multiblock.part.*;
import org.leodreamer.sftcore.common.machine.simple.me.MEInputBuffer;
import org.leodreamer.sftcore.integration.Integrations;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.CleanroomType;
import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MachineEntry;
import com.gregtechceu.gtceu.common.data.models.GTMachineModels;
import com.gregtechceu.gtceu.common.machine.multiblock.part.DualHatchPartMachine;
import com.gregtechceu.gtceu.common.machine.multiblock.part.ParallelHatchPartMachine;
import com.gregtechceu.gtceu.utils.lang.FormattingUtil;
import com.gregtechceu.gtceu.utils.lang.GTCommonComponents;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.world.level.block.state.BlockBehaviour;

import com.simibubi.create.api.stress.BlockStressValues;
import com.simibubi.create.foundation.item.KineticStats;
import com.simibubi.create.foundation.item.TooltipModifier;

import javax.annotation.ParametersAreNonnullByDefault;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.machine.property.GTMachineModelProperties.IS_FORMED;
import static com.gregtechceu.gtceu.api.machine.property.GTMachineModelProperties.RECIPE_LOGIC_STATUS;
import static com.gregtechceu.gtceu.common.data.machines.GTMachineUtils.DUAL_HATCH_TIERS;
import static com.gregtechceu.gtceu.common.data.machines.GTMachineUtils.DUAL_INPUT_HATCH_ABILITIES;
import static com.gregtechceu.gtceu.common.data.machines.GTMachineUtils.DUAL_OUTPUT_HATCH_ABILITIES;
import static com.gregtechceu.gtceu.common.data.machines.GTMachineUtils.MULTI_HATCH_TIERS;
import static org.leodreamer.sftcore.api.registry.SFTRegistrate.REGISTRATE;
import static org.leodreamer.sftcore.common.data.machine.MachineUtilities.*;
import static org.leodreamer.sftcore.common.machine.multiblock.part.ChemicalHatchPartMachine.*;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@SuppressWarnings("unused")
public final class SFTPartMachines {

    public static final MachineEntry<MachineDefinition>[] PARALLEL_HATCH = REGISTRATE.tieredMachines(
        "parallel_hatch", ParallelHatchPartMachine::new,
        (tier, builder) -> builder
            .lang(VNF[tier] + " Parallel Control Hatch")
            .rotationState(RotationState.ALL)
            .abilities(PartAbility.PARALLEL_HATCH)
            .modelProperty(IS_FORMED, false)
            .modelProperty(RECIPE_LOGIC_STATUS, RecipeLogic.Status.IDLE)
            .model(
                GTMachineModels.createWorkableTieredHullMachineModel(GTCEu.id("block/machines/parallel_hatch_mk4"))
                    .andThen((ctx, prov, model) -> model.addReplaceableTextures("bottom", "top", "side"))
            )
            .tooltips(
                tips -> tips.component(
                    "machine.gtceu.parallel_hatch.tooltip",
                    GTCommonComponents.formattedNumber(ParallelHatchPartMachine.getMaxParallel(tier))
                ).enableSharing().modifiedBySFT()
            )
            .register(),
        tiersBetween(UHV, MAX)
    );

    public static final MachineEntry<MachineDefinition> PROCESS_MASTER_HATCH = REGISTRATE
        .machine("process_master_hatch", ProcessMasterHatchMachine::new)
        .lang("Process Master Hatch")
        .tier(UEV).rotationState(RotationState.ALL)
        .abilities(SFTPartAbility.PROCESS_MASTER)
        .appearanceBlock(SFTBlocks.CLEANROOM_LITHOGRAPHY_CASING)
        .modelProperty(IS_FORMED, false)
        .modelProperty(RECIPE_LOGIC_STATUS, RecipeLogic.Status.IDLE)
        .modelProperty(ProcessMasterHatchMachine.LOADED, false)
        .model((ctx, provider, builder) -> {
            var front = SFTCore.id("block/machines/process_master_hatch/overlay_front");
            builder.addReplaceableTextures("bottom", "top", "side");
            builder.forAllStatesModelsExcept(state -> {
                var model = provider.models().nested()
                    .parent(GTMachineModels.tieredHullModel(provider.models(), builder));
                if (!state.getValue(ProcessMasterHatchMachine.LOADED)) {
                    return model.texture("overlay_front", front);
                }
                var lit = front.withSuffix(
                    state.getValue(RECIPE_LOGIC_STATUS) == RecipeLogic.Status.WORKING ? "_active" : "_loaded"
                );
                return model.texture("overlay_front", lit)
                    .texture("overlay_front_emissive", lit.withSuffix("_emissive"));
            }, IS_FORMED);
        })
        .tooltips(
            tips -> tips.entry(TooltipEntry.TEAL, "Holds four reusable circuit masters, supports automated exchange")
        )
        .register();

    public static final MachineEntry<MachineDefinition> WILDCARD_ME_PATTERN_BUFFER_HATCH = REGISTRATE
        .machine("wildcard_me_pattern_buffer_hatch", WildcardMEPatternBufferPartMachine::new)
        .lang("Wildcard ME Pattern Buffer")
        .tier(IV)
        .rotationState(RotationState.ALL)
        .abilities(PartAbility.IMPORT_ITEMS, PartAbility.IMPORT_FLUIDS)
        .colorOverlayTieredHullModel(SFTCore.id("block/overlay/machine/overlay_wildcard_me_buffer_hatch"))
        .tooltips(
            tips -> tips
                .tip("Publishes recipes from a Wildcard Pattern to the ME network")
                .entry(TooltipEntry.SKY, "Each generated pattern has its own inputs and recipe cache")
                .entry(TooltipEntry.LILAC, "All generated patterns share the catalyst slots")
                .enableSharing()
                .textureComeFrom(Integrations.GTO_NAME)
        )
        .allowCoverOnFront(true)
        .register();

    public static final MachineEntry<MachineDefinition> CONFIGURABLE_AUTO_MAINTENANCE_HATCH = REGISTRATE
        .machine("configurable_auto_maintenance_hatch", ConfigurableAutoMaintenanceHatchPartMachine::new)
        .rotationState(RotationState.ALL)
        .abilities(PartAbility.MAINTENANCE)
        .tooltips(
            tips -> tips
                .autoMaintenance()
                .disableSharing()
        )
        .overlayTieredHullModel("auto_maintenance_hatch")
        .tier(IV)
        .register();

    public static final MachineEntry<MachineDefinition> CONFIGURABLE_CLEANING_MAINTENANCE_HATCH = registerConfigurableCleaningHatch(
        "configurable_cleaning_maintenance_hatch", CleanroomType.CLEANROOM,
        "Cleanroom type: Standard cleanroom"
    );

    public static final MachineEntry<MachineDefinition> CONFIGURABLE_STERILE_MAINTENANCE_HATCH = registerConfigurableCleaningHatch(
        "configurable_sterile_maintenance_hatch", CleanroomType.STERILE_CLEANROOM,
        "Cleanroom types: Standard and sterile cleanrooms"
    );

    public static final MachineEntry<MachineDefinition> MECHANICAL_PATTERN_HATCH = REGISTRATE
        .machine("mechanical_pattern_hatch", MechanicalPatternHatchPartMachine::new)
        .tooltips(
            tips -> tips
                .tip("Stores Create Encapsulation Patterns for the Mechanical Box")
                .entry(TooltipEntry.LILAC, "Pattern slots: %s", MechanicalPatternHatchPartMachine.SLOT_COUNT)
                .disableSharing()
        )
        .rotationState(RotationState.ALL)
        .abilities(SFTPartAbility.MECHANICAL_PATTERN_HATCH)
        .colorOverlayTieredHullModel("overlay_machine_in_emissive", null, "overlay_machine_holder")
        .tier(LV)
        .allowCoverOnFront(true)
        .register();

    // add the dual hatch omitted in GTM
    public static final MachineEntry<MachineDefinition>[] DUAL_IMPORT_HATCH = REGISTRATE.tieredMachines(
        "dual_input_hatch", (info, tier) -> new DualHatchPartMachine(info, tier, IO.IN),
        (tier, builder) -> builder
            .lang("%s Dual Input Hatch".formatted(VNF[tier]))
            .rotationState(RotationState.ALL)
            .abilities(DUAL_INPUT_HATCH_ABILITIES)
            .overlayTieredHullModel("dual_input_hatch")
            .tooltips(
                tips -> tips
                    .component("machine.gtceu.dual_hatch.import.tooltip")
                    .dualHatchStorage(tier)
                    .enableSharing()
                    .modifiedBySFT()
            )
            .register(),
        tiersBetween(LV, IV)
    );

    public static final MachineEntry<MachineDefinition>[] DUAL_EXPORT_HATCH = REGISTRATE.tieredMachines(
        "dual_output_hatch", (info, tier) -> new DualHatchPartMachine(info, tier, IO.OUT),
        (tier, builder) -> builder
            .lang("%s Dual Output Hatch".formatted(VNF[tier]))
            .rotationState(RotationState.ALL)
            .abilities(DUAL_OUTPUT_HATCH_ABILITIES)
            .overlayTieredHullModel("dual_output_hatch")
            .tooltips(
                tips -> tips
                    .component("machine.gtceu.dual_hatch.export.tooltip")
                    .dualHatchStorage(tier)
                    .enableSharing()
                    .modifiedBySFT()
            )
            .register(),
        tiersBetween(LV, IV)
    );

    public static final MachineEntry<MachineDefinition>[] KINETIC_INPUT_BOX = registerKineticInputBoxes();

    public static final MachineEntry<MachineDefinition>[] CHEMICAL_IMPORT_HATCH = registerChemicalHatches(
        "chemical_import_hatch", "Chemical Input Hatch", IO.IN, INITIAL_TANK_CAPACITY_1X, 1,
        SFTPartAbility.IMPORT_CHEMICALS_1X
    );

    public static final MachineEntry<MachineDefinition>[] CHEMICAL_EXPORT_HATCH = registerChemicalHatches(
        "chemical_export_hatch", "Chemical Output Hatch", IO.OUT, INITIAL_TANK_CAPACITY_1X, 1,
        SFTPartAbility.EXPORT_CHEMICALS_1X
    );

    public static final MachineEntry<MachineDefinition>[] CHEMICAL_IMPORT_HATCH_4X = registerChemicalHatches(
        "chemical_import_hatch_4x", "Quadruple Chemical Input Hatch", IO.IN,
        INITIAL_TANK_CAPACITY_4X, 4, SFTPartAbility.IMPORT_CHEMICALS_4X
    );

    public static final MachineEntry<MachineDefinition>[] CHEMICAL_EXPORT_HATCH_4X = registerChemicalHatches(
        "chemical_export_hatch_4x", "Quadruple Chemical Output Hatch", IO.OUT,
        INITIAL_TANK_CAPACITY_4X, 4, SFTPartAbility.EXPORT_CHEMICALS_4X
    );

    public static final MachineEntry<MachineDefinition>[] CHEMICAL_IMPORT_HATCH_9X = registerChemicalHatches(
        "chemical_import_hatch_9x", "Nonuple Chemical Input Hatch", IO.IN,
        INITIAL_TANK_CAPACITY_9X, 9, SFTPartAbility.IMPORT_CHEMICALS_9X
    );

    public static final MachineEntry<MachineDefinition>[] CHEMICAL_EXPORT_HATCH_9X = registerChemicalHatches(
        "chemical_export_hatch_9x", "Nonuple Chemical Output Hatch", IO.OUT,
        INITIAL_TANK_CAPACITY_9X, 9, SFTPartAbility.EXPORT_CHEMICALS_9X
    );

    public static final MachineEntry<MachineDefinition> ME_CHEMICAL_OUTPUT_HATCH = REGISTRATE
        .machine("me_chemical_output_hatch", MEChemicalOutputHatchPartMachine::new)
        .block(ChemicalHatchBlock::new)
        .build()
        .tier(HV)
        .lang("ME Chemical Output Hatch")
        .tooltips(
            tips -> tips.entry(TooltipEntry.MINT, "Sends produced chemicals to the ME network")
        )
        .rotationState(RotationState.ALL)
        .abilities(SFTPartAbility.EXPORT_CHEMICALS)
        .colorOverlayTieredHullModel(GTCEu.id("block/overlay/appeng/me_output_bus"))
        .register();

    public static final MachineEntry<MachineDefinition> ME_CHEMICAL_INPUT_HATCH = REGISTRATE
        .machine("me_chemical_input_hatch", MEChemicalInputHatchPartMachine::new)
        .block(ChemicalHatchBlock::new)
        .build()
        .tier(HV)
        .lang("ME Chemical Input Hatch")
        .tooltips(
            tips -> tips
                .tip("Restocks chemicals from the ME network to the configured amounts")
                .entry(TooltipEntry.SKY, "Chemical types: %s", MEChemicalHatchPartMachine.CONFIG_SIZE)
        )
        .rotationState(RotationState.ALL)
        .abilities(SFTPartAbility.IMPORT_CHEMICALS)
        .colorOverlayTieredHullModel(GTCEu.id("block/overlay/appeng/me_input_bus"))
        .allowCoverOnFront(true)
        .register();

    public static final MachineEntry<MachineDefinition> ME_CHEMICAL_STOCKING_INPUT_HATCH = REGISTRATE
        .machine("me_chemical_stocking_input_hatch", MEChemicalStockingInputHatchPartMachine::new)
        .block(ChemicalHatchBlock::new)
        .build()
        .tier(EV)
        .lang("ME Chemical Stocking Input Hatch")
        .tooltips(
            tips -> tips
                .tip("Draws chemicals directly from the ME network as recipes need them")
                .entry(TooltipEntry.SKY, "Chemical types: %s", MEChemicalHatchPartMachine.CONFIG_SIZE)
        )
        .rotationState(RotationState.ALL)
        .abilities(SFTPartAbility.IMPORT_CHEMICALS)
        .colorOverlayTieredHullModel(GTCEu.id("block/overlay/appeng/me_input_bus"))
        .allowCoverOnFront(true)
        .register();

    public static void init() {}

    public static final MachineEntry<MachineDefinition>[] HUGE_ITEM_IMPORT_BUS = REGISTRATE.tieredMachines(
        "huge_item_import_bus", (holder, tier) -> new HugeBusPartMachine(holder, tier, IO.IN),
        (tier, builder) -> builder
            .lang(VNF[tier] + " Huge Input Bus")
            .rotationState(RotationState.ALL)
            .abilities(
                tier == 0 ? new PartAbility[] { PartAbility.IMPORT_ITEMS, PartAbility.STEAM_IMPORT_ITEMS } :
                    new PartAbility[] { PartAbility.IMPORT_ITEMS }
            )
            .colorOverlayTieredHullModel(
                GTMachineModels.OVERLAY_ITEM_HATCH_INPUT, "overlay_pipe", "overlay_pipe_in_emissive"
            )
            .tooltips(
                tips -> tips
                    .component("machine.gtceu.item_bus.import.tooltip")
                    .catalystSlots()
                    .hugeItemSlots(HugeBusPartMachine.getInventorySize(tier))
                    .enableSharing()
            )
            .register(),
        ALL_TIERS
    );

    public static final MachineEntry<MachineDefinition>[] HUGE_ITEM_EXPORT_BUS = REGISTRATE.tieredMachines(
        "huge_item_export_bus", (holder, tier) -> new HugeBusPartMachine(holder, tier, IO.OUT),
        (tier, builder) -> builder
            .lang(VNF[tier] + " Huge Output Bus")
            .rotationState(RotationState.ALL)
            .abilities(
                tier == 0 ? new PartAbility[] { PartAbility.EXPORT_ITEMS, PartAbility.STEAM_EXPORT_ITEMS } :
                    new PartAbility[] { PartAbility.EXPORT_ITEMS }
            )
            .colorOverlayTieredHullModel(
                GTMachineModels.OVERLAY_ITEM_HATCH_OUTPUT, "overlay_pipe", "overlay_pipe_out_emissive"
            )
            .tooltips(
                tips -> tips
                    .component("machine.gtceu.item_bus.export.tooltip")
                    .hugeItemSlots(HugeBusPartMachine.getInventorySize(tier))
                    .enableSharing()
            )
            .register(),
        ALL_TIERS
    );

    public static final MachineEntry<MachineDefinition>[] HUGE_INPUT_DUAL_HATCH = REGISTRATE.tieredMachines(
        "huge_dual_hatch", HugeDualHatchPartMachine::new,
        (tier, builder) -> builder
            .lang(VNF[tier] + " Huge Input Dual Hatch")
            .rotationState(RotationState.ALL)
            .overlayTieredHullModel("dual_input_hatch")
            .abilities(DUAL_INPUT_HATCH_ABILITIES)
            .tooltips(
                tips -> tips
                    .component("machine.gtceu.dual_hatch.import.tooltip")
                    .catalystSlots()
                    .hugeItemSlots(HugeBusPartMachine.getInventorySize(tier))
                    .insert(
                        GTCommonComponents.Tooltips.fluidStorageCapacity(
                            Integer.MAX_VALUE, HugeDualHatchPartMachine.getTankInventorySize(tier)
                        )
                    )
                    .enableSharing()
            )
            .register(),
        ALL_TIERS
    );

    public static final MachineEntry<MachineDefinition> ME_IMPORT_BUFFER = registerMEInputBuffer(false);
    public static final MachineEntry<MachineDefinition> ME_STOCKING_IMPORT_BUFFER = registerMEInputBuffer(true);

    private static MachineEntry<MachineDefinition> registerMEInputBuffer(boolean stocking) {
        return REGISTRATE.machine(
            stocking ? "me_stocking_import_buffer" : "me_import_buffer",
            stocking ? MEStockingInputPartMachine::new : MEInputPartMachine::new
        )
            .lang(stocking ? "ME Stocking Input Buffer" : "ME Input Buffer")
            .tier(stocking ? IV : EV)
            .rotationState(RotationState.ALL)
            .abilities(DUAL_INPUT_HATCH_ABILITIES)
            .colorOverlayTieredHullModel(SFTCore.id("block/overlay/appeng/me_input_buffer"))
            .tooltips(
                tips -> tips
                    .tip(
                        stocking ? "Draws ingredients from the ME network when a recipe runs" :
                            "Restocks ingredients from the ME network to the configured amounts"
                    )
                    .entry(TooltipEntry.SKY, "Shared item and fluid slots: %s", MEInputBuffer.SIZE)
                    .component("machine.gtceu.me.copy_paste.tooltip")
                    .enableSharing()
            )
            .register();
    }

    public static final MachineEntry<MachineDefinition> ME_EXPORT_BUFFER = REGISTRATE
        .machine("me_export_buffer", MEOutputPartMachine::new)
        .tier(EV)
        .rotationState(RotationState.ALL)
        .abilities(PartAbility.EXPORT_ITEMS, PartAbility.EXPORT_FLUIDS)
        .colorOverlayTieredHullModel(SFTCore.id("block/overlay/appeng/me_output_bus"))
        .tooltips(
            tips -> tips
                .entry(TooltipEntry.MINT, "Buffers items and fluids before sending them to the ME network")
                .enableSharing()
                .optimizedMEOutput()
        )
        .register();

    public static final MachineEntry<MachineDefinition>[] PROGRAMMABLE_HATCH = REGISTRATE.tieredMachines(
        "programmable_hatch", ProgrammableHatchPartMachine::new,
        (tier, builder) -> builder
            .lang("%s Programmable Hatch".formatted(VNF[tier]))
            .rotationState(RotationState.ALL)
            .abilities(PartAbility.IMPORT_ITEMS, PartAbility.IMPORT_FLUIDS)
            .overlayTieredHullModel("dual_input_hatch")
            .tooltips(
                tips -> tips
                    .component("machine.gtceu.dual_hatch.import.tooltip")
                    .virtualCatalysts()
                    .dualHatchStorage(tier)
                    .enableSharing()
            )
            .register(),
        DUAL_HATCH_TIERS
    );

    public static final MachineEntry<MachineDefinition>[] PROGRAMMABLE_DUAL_HATCH = REGISTRATE.tieredMachines(
        "programmable_dual_hatch", ProgrammableDualHatchPartMachine::new,
        (tier, builder) -> builder
            .lang("%s Programmable Dual Hatch".formatted(VNF[tier]))
            .rotationState(RotationState.ALL)
            .abilities(PartAbility.IMPORT_ITEMS, PartAbility.IMPORT_FLUIDS)
            .overlayTieredHullModel("dual_input_hatch")
            .tooltips(
                tips -> tips
                    .component("machine.gtceu.dual_hatch.import.tooltip")
                    .virtualCatalysts()
                    .catalystSlots()
                    .hugeItemSlots(HugeBusPartMachine.getInventorySize(tier))
                    .insert(
                        GTCommonComponents.Tooltips.fluidStorageCapacity(
                            Integer.MAX_VALUE, HugeDualHatchPartMachine.getTankInventorySize(tier)
                        )
                    )
                    .enableSharing()
            )
            .register(),
        DUAL_HATCH_TIERS
    );

    public static final MachineEntry<MachineDefinition> WIRELESS_ENERGY_INTERFACE = REGISTRATE
        .machine("wireless_energy_interface", WirelessEnergyInterfacePartMachine::new)
        .lang("Wireless Energy Interface")
        .rotationState(RotationState.ALL)
        .overlayTieredHullModel("energy_input_hatch")
        .tier(IV)
        .tooltips(
            tips -> tips
                .entry(TooltipEntry.SKY, "Sends energy received on the front face to the wireless grid")
                .wirelessBinding()
        )
        .register();

    public static final MachineEntry<MachineDefinition> LINKED_CWU_TRANSMITTER = registerLinkedCWUHatch(true);

    public static final MachineEntry<MachineDefinition> LINKED_CWU_RECEIVER = registerLinkedCWUHatch(false);

    public static final MachineEntry<MachineDefinition> TEAM_CWU_TRANSMITTER = registerTeamCWUHatch(true);

    public static final MachineEntry<MachineDefinition> TEAM_CWU_RECEIVER = registerTeamCWUHatch(false);

    public static final MachineEntry<MachineDefinition>[] WIRELESS_ENERGY_INPUT_HATCH = registerWirelessEnergyHatch(
        IO.IN, 2
    );

    public static final MachineEntry<MachineDefinition>[] WIRELESS_ENERGY_INPUT_HATCH_4A = registerWirelessEnergyHatch(
        IO.IN, 4
    );

    public static final MachineEntry<MachineDefinition>[] WIRELESS_ENERGY_INPUT_HATCH_16A = registerWirelessEnergyHatch(
        IO.IN, 16
    );

    public static final MachineEntry<MachineDefinition>[] WIRELESS_ENERGY_INPUT_HATCH_64A = registerWirelessEnergyHatch(
        IO.IN, 64
    );

    public static final MachineEntry<MachineDefinition>[] WIRELESS_LASER_INPUT_HATCH_256A = registerWirelessLaserHatch(
        IO.IN, 256
    );

    public static final MachineEntry<MachineDefinition>[] WIRELESS_LASER_INPUT_HATCH_1024A = registerWirelessLaserHatch(
        IO.IN, 1024
    );

    public static final MachineEntry<MachineDefinition>[] WIRELESS_LASER_INPUT_HATCH_4096A = registerWirelessLaserHatch(
        IO.IN, 4096
    );

    public static final MachineEntry<MachineDefinition>[] WIRELESS_ENERGY_OUTPUT_HATCH = registerWirelessEnergyHatch(
        IO.OUT, 2
    );

    public static final MachineEntry<MachineDefinition>[] WIRELESS_ENERGY_OUTPUT_HATCH_4A = registerWirelessEnergyHatch(
        IO.OUT, 4
    );

    public static final MachineEntry<MachineDefinition>[] WIRELESS_ENERGY_OUTPUT_HATCH_16A = registerWirelessEnergyHatch(
        IO.OUT, 16
    );

    public static final MachineEntry<MachineDefinition>[] WIRELESS_ENERGY_OUTPUT_HATCH_64A = registerWirelessEnergyHatch(
        IO.OUT, 64
    );

    public static final MachineEntry<MachineDefinition>[] WIRELESS_LASER_OUTPUT_HATCH_256A = registerWirelessLaserHatch(
        IO.OUT, 256
    );

    public static final MachineEntry<MachineDefinition>[] WIRELESS_LASER_OUTPUT_HATCH_1024A = registerWirelessLaserHatch(
        IO.OUT, 1024
    );

    public static final MachineEntry<MachineDefinition>[] WIRELESS_LASER_OUTPUT_HATCH_4096A = registerWirelessLaserHatch(
        IO.OUT, 4096
    );

    public static final MachineEntry<MachineDefinition> CREATIVE_FLUID_INPUT_HATCH = REGISTRATE
        .machine("creative_fluid_input_hatch", CreativeInputHatchPartMachine::new)
        .lang("Creative Input Hatch")
        .rotationState(RotationState.ALL)
        .colorOverlayTieredHullModel(
            GTMachineModels.OVERLAY_FLUID_HATCH_INPUT, "overlay_pipe_9x", "overlay_pipe_in_emissive"
        )
        .tooltips(
            tips -> tips
                .entry(
                    TooltipEntry.TEAL, "Supplies up to %s selected fluids without limit",
                    CreativeInputHatchPartMachine.SLOT_COUNT
                )
                .creativeOnly()
        )
        .abilities(PartAbility.IMPORT_FLUIDS, PartAbility.IMPORT_FLUIDS_9X)
        .tier(MAX)
        .register();

    public static final MachineEntry<MachineDefinition> CREATIVE_ITEM_INPUT_BUS = REGISTRATE
        .machine("creative_item_input_bus", CreativeInputBusPartMachine::new)
        .lang("Creative Input Bus")
        .rotationState(RotationState.ALL)
        .colorOverlayTieredHullModel(
            GTMachineModels.OVERLAY_ITEM_HATCH_INPUT, "overlay_pipe", "overlay_pipe_in_emissive"
        )
        .tooltips(
            tips -> tips
                .entry(
                    TooltipEntry.PEACH, "Supplies up to %s selected items without limit",
                    CreativeInputBusPartMachine.SLOT_COUNT
                )
                .creativeOnly()
        )
        .abilities(PartAbility.IMPORT_ITEMS)
        .tier(MAX)
        .register();

    // energy input hatch
    public static final MachineEntry<MachineDefinition> CREATIVE_ENERGY_INPUT_HATCH = REGISTRATE
        .machine("creative_energy_hatch", holder -> new CreativeEnergyHatchPartMachine(holder, false))
        .lang("§rCreative Energy Hatch")
        .rotationState(RotationState.ALL)
        .tooltips(
            tips -> tips
                .entry(TooltipEntry.SKY, "Set the voltage and amperage in the hatch")
                .enableSharing()
                .creativeOnly()
        )
        .overlayTieredHullModel("energy_input_hatch")
        .abilities(PartAbility.INPUT_ENERGY)
        .tier(MAX)
        .register();

    // laser input hatch
    public static final MachineEntry<MachineDefinition> CREATIVE_LASER_INPUT_HATCH = REGISTRATE
        .machine("creative_laser_hatch", holder -> new CreativeEnergyHatchPartMachine(holder, true))
        .lang("§rCreative Laser Target Hatch")
        .rotationState(RotationState.ALL)
        .tooltips(
            tips -> tips
                .entry(TooltipEntry.SKY, "Set the laser voltage and amperage in the hatch")
                .disableSharing()
                .creativeOnly()
        )
        .overlayTieredHullModel("laser_target_hatch")
        .abilities(PartAbility.INPUT_LASER)
        .tier(MAX)
        .register();
}

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
final class MachineUtilities {

    private MachineUtilities() {}

    static MachineEntry<MachineDefinition> registerConfigurableCleaningHatch(
        String id, CleanroomType type, String cleanroomTooltip
    ) {
        boolean sterile = type == CleanroomType.STERILE_CLEANROOM;
        return REGISTRATE.machine(id, info -> new ConfigurableCleaningMaintenanceHatchPartMachine(info, type))
            .rotationState(RotationState.ALL)
            .abilities(PartAbility.MAINTENANCE)
            .tooltips(tips -> {
                tips.autoMaintenance().entry(TooltipEntry.TEAL, cleanroomTooltip).disableSharing();
                return sterile ? tips.textureComeFrom(Integrations.GTL_NAME) : tips;
            })
            .overlayTieredHullModel(sterile ? "sterile_maintenance_hatch" : "cleaning_maintenance_hatch")
            .tier(ConfigurableCleaningMaintenanceHatchPartMachine.tierFor(type))
            .register();
    }

    static MachineEntry<MachineDefinition>[] registerKineticInputBoxes() {
        return REGISTRATE.tieredMachines("kinetic_input_box", KineticInputPartMachine::new, (tier, builder) -> {
            String tierName = VNL[tier];
            return builder
                .block(KineticMachineBlock::new)
                .properties(BlockBehaviour.Properties::dynamicShape)
                .properties(BlockBehaviour.Properties::noOcclusion)
                .onRegister(
                    block -> BlockStressValues.IMPACTS.register(
                        block, () -> KineticInputPartMachine.getStressImpactAtBaseSpeed(tier)
                    )
                )
                .build()
                .lang("%s Kinetic Input Box".formatted(VNF[tier]))
                .rotationState(RotationState.ALL)
                .abilities(SFTPartAbility.INPUT_KINETIC)
                .tooltips(tips -> tips.tip("Supplies kinetic stress to a multiblock"))
                .modelProperty(IS_FORMED, false)
                .hasBER(false)
                .item()
                .onRegister(item -> TooltipModifier.REGISTRY.register(item, new KineticStats(item.getBlock())))
                .model((ctx, prov) -> {
                    var texturePath = GTCEu.id("block/casings/voltage/" + tierName + "/");
                    prov.withExistingParent(
                        ctx.getName(), SFTCore.id("block/machine/kinetic_electric_machine_item")
                    )
                        .texture("bottom", texturePath.withSuffix("bottom"))
                        .texture("top", texturePath.withSuffix("top"))
                        .texture("side", texturePath.withSuffix("side"))
                        .texture("particle", texturePath.withSuffix("side"));
                })
                .build()
                .model((ctx, prov, modelBuilder) -> {
                    var parentModel = prov.models()
                        .getExistingFile(SFTCore.id("block/machine/kinetic_electric_machine"));
                    var model = prov.models().nested().parent(parentModel);
                    GTMachineModels.casingTextures(model, GTCEu.id("block/casings/voltage/" + tierName));
                    modelBuilder.forAllStatesModelsExcept(state -> model, IS_FORMED);
                    modelBuilder.addReplaceableTextures("bottom", "top", "side");
                })
                .onBlockEntityRegister(type -> {
                    if (GTCEu.isClientSide()) {
                        BlockEntityRenderers.register(type, KineticPartMachineRenderer::new);
                    }
                })
                .register();
        }, tiersBetween(LV, EV));
    }

    static MachineEntry<MachineDefinition>[] registerChemicalHatches(
        String name, String lang, IO io, long initialCapacity, int slots, PartAbility exactAbility
    ) {
        var commonAbility = io == IO.IN ? SFTPartAbility.IMPORT_CHEMICALS : SFTPartAbility.EXPORT_CHEMICALS;
        var pipeOverlay = slots >= 9 ? GTCEu.id("block/overlay/machine/overlay_pipe_9x") :
            slots >= 4 ? GTCEu.id("block/overlay/machine/overlay_pipe_4x") : null;
        var ioOverlay = SFTCore.id(
            "block/overlay/machine/" + (io == IO.OUT ? "overlay_chemical_hatch_output" : "overlay_chemical_hatch_input")
        );
        var emissiveOverlay = GTCEu.id(
            "block/overlay/machine/" + (io == IO.OUT ? "overlay_pipe_out_emissive" : "overlay_pipe_in_emissive")
        );
        return REGISTRATE.tieredMachines(
            name, (holder, tier) -> new ChemicalHatchPartMachine(holder, tier, io, initialCapacity, slots),
            (tier, builder) -> builder
                .block(ChemicalHatchBlock::new)
                .build()
                .lang("%s %s".formatted(VNF[tier], lang))
                .rotationState(RotationState.ALL)
                .abilities(commonAbility, exactAbility)
                .colorOverlayTieredHullModel(ioOverlay, pipeOverlay, emissiveOverlay)
                .modelProperty(IS_FORMED, false)
                .allowCoverOnFront(true)
                .tooltips(
                    tips -> tips.component(io == IO.IN ? IMPORT_TOOLTIP : EXPORT_TOOLTIP)
                        .chemicalCapacity(slots, getTankCapacity(initialCapacity, tier))
                )
                .register(),
            slots == 1 ? ALL_TIERS : MULTI_HATCH_TIERS
        );
    }

    static MachineEntry<MachineDefinition> registerLinkedCWUHatch(boolean transmitter) {
        String id = transmitter ? "wireless_computation_transmitter_hatch" : "wireless_computation_receiver_hatch";
        return REGISTRATE.machine(id, holder -> new LinkedCWUHatchPartMachine(holder, transmitter))
            .lang(transmitter ? "Linked Wireless Computation Transmitter" : "Linked Wireless Computation Receiver")
            .overlayTieredHullModel("computation_data_hatch")
            .rotationState(RotationState.ALL)
            .abilities(transmitter ? PartAbility.COMPUTATION_DATA_TRANSMISSION : PartAbility.COMPUTATION_DATA_RECEPTION)
            .tier(ZPM)
            .tooltips(
                tips -> tips
                    .tip(
                        transmitter ? "Sends computation to one paired receiver" :
                            "Draws computation from one paired transmitter"
                    )
                    .entry(
                        TooltipEntry.SAND, "Sneak-right-click either hatch with a data stick to save its position"
                    )
                    .entry(TooltipEntry.TEAL, "Right-click the other hatch in the same dimension to pair them")
                    .disableSharing()
            )
            .register();
    }

    static MachineEntry<MachineDefinition> registerTeamCWUHatch(boolean transmitter) {
        String id = transmitter ? "wireless_cwu_transmitter_hatch" : "wireless_cwu_receiver_hatch";
        return REGISTRATE.machine(id, holder -> new TeamCWUHatchPartMachine(holder, transmitter))
            .lang(transmitter ? "Team Wireless Computation Transmitter" : "Team Wireless Computation Receiver")
            .overlayTieredHullModel("computation_data_hatch")
            .rotationState(RotationState.ALL)
            .abilities(transmitter ? PartAbility.COMPUTATION_DATA_TRANSMISSION : PartAbility.COMPUTATION_DATA_RECEPTION)
            .tier(UV)
            .tooltips(
                tips -> tips
                    .tip(
                        transmitter ? "Supplies computation to your team's network on demand" :
                            "Draws computation from your team's network"
                    )
                    .wirelessBinding()
                    .disableSharing()
            )
            .register();
    }

    static MachineEntry<MachineDefinition>[] registerWirelessEnergyHatch(IO io, int amperage) {
        var ability = io == IO.IN ? PartAbility.INPUT_ENERGY : PartAbility.OUTPUT_ENERGY;
        var tiers = amperage == 64 ? MULTI_HATCH_TIERS : tiersBetween(LV, MAX);
        return registerWirelessHatch(io, amperage, ability, tiers, false);
    }

    static MachineEntry<MachineDefinition>[] registerWirelessLaserHatch(IO io, int amperage) {
        var ability = io == IO.IN ? PartAbility.INPUT_LASER : PartAbility.OUTPUT_LASER;
        return registerWirelessHatch(io, amperage, ability, tiersBetween(IV, MAX), true);
    }

    private static MachineEntry<MachineDefinition>[] registerWirelessHatch(
        IO io, int amperage, PartAbility ability, int[] tiers, boolean laser
    ) {
        boolean input = io == IO.IN;
        String name = laser ? (input ? "target" : "source") : (input ? "input" : "output");
        String overlay = laser ? "wireless_laser_hatch" :
            "wireless_energy_hatch" + (amperage == 2 ? "" : "_" + amperage + "a");
        String id = amperage + "a_wireless_" + (laser ? "laser_" : "energy_") + name + "_hatch";
        String label = laser ? "A Laser " + FormattingUtil.toEnglishName(name) + " Hatch" :
            (input ? " Energy Hatch" : " Dynamo Hatch");
        return REGISTRATE.tieredMachines(
            id, (holder, tier) -> new WirelessEnergyHatchPartMachine(holder, tier, io, amperage, laser),
            (tier, builder) -> builder
                .lang(VNF[tier] + " " + FormattingUtil.formatNumbers(amperage) + label)
                .rotationState(RotationState.ALL)
                .abilities(ability)
                .tooltips(
                    tips -> tips
                        .wirelessEnergy(io)
                        .wirelessBinding()
                        .insert(GTCommonComponents.Tooltips.voltage(io, tier))
                        .insert(GTCommonComponents.Tooltips.amperage(io, amperage))
                        .insert(
                            GTCommonComponents.Tooltips.energyCapacity(
                                WirelessEnergyHatchPartMachine.getEnergyCapacity(tier, amperage, laser)
                            )
                        )
                )
                .overlayTieredHullModel(overlay)
                .register(),
            tiers
        );
    }
}
