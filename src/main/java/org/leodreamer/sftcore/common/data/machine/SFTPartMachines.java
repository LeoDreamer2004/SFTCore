package org.leodreamer.sftcore.common.data.machine;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.client.renderer.KineticPartMachineRenderer;
import org.leodreamer.sftcore.common.block.ChemicalHatchBlock;
import org.leodreamer.sftcore.common.block.KineticMachineBlock;
import org.leodreamer.sftcore.common.data.lang.SFTTooltipsBuilder;
import org.leodreamer.sftcore.common.machine.WirelessEnergyInterface;
import org.leodreamer.sftcore.common.machine.multiblock.SFTPartAbility;
import org.leodreamer.sftcore.common.machine.multiblock.part.*;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.CleanroomType;
import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;
import com.gregtechceu.gtceu.api.machine.property.GTMachineModelProperties;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MachineEntry;
import com.gregtechceu.gtceu.common.data.machines.GTMachineUtils;
import com.gregtechceu.gtceu.common.data.models.GTMachineModels;
import com.gregtechceu.gtceu.common.machine.multiblock.part.DualHatchPartMachine;
import com.gregtechceu.gtceu.utils.FormattingUtil;

import net.minecraft.ChatFormatting;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.world.level.block.state.BlockBehaviour;

import com.simibubi.create.api.stress.BlockStressValues;
import com.simibubi.create.foundation.item.KineticStats;
import com.simibubi.create.foundation.item.TooltipModifier;
import org.jetbrains.annotations.NotNull;

import java.util.Locale;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.machine.property.GTMachineModelProperties.IS_FORMED;
import static com.gregtechceu.gtceu.common.data.machines.GTMachineUtils.*;
import static com.gregtechceu.gtceu.common.data.machines.GTMachineUtils.ALL_TIERS;
import static org.leodreamer.sftcore.SFTCore.REGISTRATE;
import static org.leodreamer.sftcore.common.data.machine.MachineUtilities.*;
import static org.leodreamer.sftcore.common.machine.multiblock.part.ChemicalHatchPartMachine.*;

public final class SFTPartMachines {

    public static final MachineEntry<MachineDefinition> WILDCARD_ME_PATTERN_BUFFER_HATCH = REGISTRATE
        .machine("wildcard_me_pattern_buffer_hatch", WildcardMEPatternBufferPartMachine::new)
        .langValue("Wildcard ME Pattern Buffer")
        .tier(LuV)
        .rotationState(RotationState.ALL)
        .abilities(PartAbility.IMPORT_ITEMS, PartAbility.IMPORT_FLUIDS)
        .colorOverlayTieredHullModel(SFTCore.id("block/overlay/machine/overlay_wildcard_me_buffer_hatch"))
        .transform(
            SFTMachineBuilders.tooltips(
                builder -> builder
                    .tip("Pattern buffer with wildcard pattern support")
                    .intro(
                        component -> component.withStyle(ChatFormatting.GOLD),
                        "- Can put wildcard patterns to generate patterns",
                        "- Same as the pattern buffer, each recipe slot is independent",
                        "- Also optimized with recipe cache"
                    )
                    .enableSharing()
                    .textureComeFrom("GregTech Odyssey")
            )
        )
        .allowCoverOnFront(true)
        .register();

    public static final MachineEntry<MachineDefinition> CONFIGURABLE_AUTO_MAINTENANCE_HATCH = REGISTRATE
        .machine("configurable_auto_maintenance_hatch", ConfigurableAutoMaintenanceHatchPartMachine::new)
        .rotationState(RotationState.ALL)
        .abilities(PartAbility.MAINTENANCE)
        .modelProperty(IS_FORMED, false)
        .transform(
            SFTMachineBuilders.tooltips(
                tips -> tips
                    .tip("Automatically maintains multiblocks and allows adjusting recipe duration.")
                    .disableSharing()
            )
        )
        .overlayTieredHullModel(GTCEu.id("block/machine/part/auto_maintenance_hatch"))
        .tier(IV)
        .register();

    public static final MachineEntry<MachineDefinition> CONFIGURABLE_CLEANING_MAINTENANCE_HATCH = REGISTRATE
        .machine(
            "configurable_cleaning_maintenance_hatch",
            info -> new ConfigurableCleaningMaintenanceHatchPartMachine(info, CleanroomType.CLEANROOM)
        )
        .rotationState(RotationState.ALL)
        .abilities(PartAbility.MAINTENANCE)
        .modelProperty(IS_FORMED, false)
        .transform(
            SFTMachineBuilders.tooltips(
                tips -> tips
                    .tip("Automatically maintains multiblocks and provides a cleanroom environment.")
                    .intro("Allows adjusting recipe duration.")
                    .disableSharing()
            )
        )
        .overlayTieredHullModel(GTCEu.id("block/machine/part/cleaning_maintenance_hatch"))
        .tier(LuV)
        .register();

    public static final MachineEntry<MachineDefinition> MECHANICAL_PATTERN_HATCH = REGISTRATE
        .machine("mechanical_pattern_hatch", MechanicalPatternHatchPartMachine::new)
        .transform(
            SFTMachineBuilders.tooltips(
                tips -> tips
                    .tip("Holds Create encapsulation patterns for mechanical boxes.")
                    .disableSharing()
            )
        )
        .rotationState(RotationState.ALL)
        .abilities(SFTPartAbility.MECHANICAL_PATTERN_HATCH)
        .colorOverlayTieredHullModel("overlay_machine_in_emissive", null, "overlay_machine_holder")
        .tier(LV)
        .allowCoverOnFront(true)
        .register();

    // add the dual hatch omitted in GTM
    public static final MachineEntry<MachineDefinition>[] DUAL_IMPORT_HATCH = registerTieredMachines(
        REGISTRATE, "dual_input_hatch", (info, tier) -> new DualHatchPartMachine(info, tier, IO.IN),
        (tier, builder) -> builder
            .langValue("%s Dual Input Hatch".formatted(VNF[tier]))
            .rotationState(RotationState.ALL)
            .abilities(DUAL_INPUT_HATCH_ABILITIES)
            .modelProperty(GTMachineModelProperties.IS_FORMED, false)
            .overlayTieredHullModel(GTCEu.id("block/machine/part/dual_input_hatch"))
            .transform(
                SFTMachineBuilders.tooltips(
                    tips -> tips
                        .tip("Inputs items and fluids for multiblock structures.")
                        .component(
                            "gtceu.universal.tooltip.item_storage_capacity",
                            DualHatchPartMachine.getDualHatchInventorySize(tier)
                        )
                        .component(
                            "gtceu.universal.tooltip.fluid_storage_capacity_mult", tier,
                            DualHatchPartMachine.getTankCapacity(DualHatchPartMachine.INITIAL_TANK_CAPACITY, tier)
                        )
                        .enableSharing()
                        .modifiedBySFT()
                )
            )
            .register(),
        tiersBetween(LV, IV)
    );

    public static final MachineEntry<MachineDefinition>[] DUAL_EXPORT_HATCH = registerTieredMachines(
        REGISTRATE, "dual_output_hatch", (info, tier) -> new DualHatchPartMachine(info, tier, IO.OUT),
        (tier, builder) -> builder
            .langValue("%s Dual Output Hatch".formatted(VNF[tier]))
            .rotationState(RotationState.ALL)
            .abilities(DUAL_OUTPUT_HATCH_ABILITIES)
            .modelProperty(GTMachineModelProperties.IS_FORMED, false)
            .overlayTieredHullModel(GTCEu.id("block/machine/part/dual_output_hatch"))
            .transform(
                SFTMachineBuilders.tooltips(
                    tips -> tips
                        .tip("Outputs items and fluids for multiblock structures.")
                        .component(
                            "gtceu.universal.tooltip.item_storage_capacity",
                            DualHatchPartMachine.getDualHatchInventorySize(tier)
                        )
                        .component(
                            "gtceu.universal.tooltip.fluid_storage_capacity_mult", tier,
                            DualHatchPartMachine.getTankCapacity(DualHatchPartMachine.INITIAL_TANK_CAPACITY, tier)
                        )
                        .enableSharing()
                        .modifiedBySFT()
                )
            )
            .register(),
        tiersBetween(LV, IV)
    );

    public static final MachineEntry<MachineDefinition>[] KINETIC_INPUT_BOX = registerKineticInputBoxes();

    public static final MachineEntry<MachineDefinition>[] CHEMICAL_IMPORT_HATCH = registerChemicalHatches(
        "chemical_import_hatch", "Chemical Input Hatch", IO.IN, ChemicalHatchPartMachine.INITIAL_TANK_CAPACITY_1X, 1,
        SFTPartAbility.IMPORT_CHEMICALS, SFTPartAbility.IMPORT_CHEMICALS_1X, ALL_TIERS
    );

    public static final MachineEntry<MachineDefinition>[] CHEMICAL_EXPORT_HATCH = registerChemicalHatches(
        "chemical_export_hatch", "Chemical Output Hatch", IO.OUT, ChemicalHatchPartMachine.INITIAL_TANK_CAPACITY_1X, 1,
        SFTPartAbility.EXPORT_CHEMICALS, SFTPartAbility.EXPORT_CHEMICALS_1X, ALL_TIERS
    );

    public static final MachineEntry<MachineDefinition>[] CHEMICAL_IMPORT_HATCH_4X = registerChemicalHatches(
        "chemical_import_hatch_4x", "Quadruple Chemical Input Hatch", IO.IN,
        ChemicalHatchPartMachine.INITIAL_TANK_CAPACITY_4X, 4, SFTPartAbility.IMPORT_CHEMICALS,
        SFTPartAbility.IMPORT_CHEMICALS_4X, MULTI_HATCH_TIERS
    );

    public static final MachineEntry<MachineDefinition>[] CHEMICAL_EXPORT_HATCH_4X = registerChemicalHatches(
        "chemical_export_hatch_4x", "Quadruple Chemical Output Hatch", IO.OUT,
        ChemicalHatchPartMachine.INITIAL_TANK_CAPACITY_4X, 4, SFTPartAbility.EXPORT_CHEMICALS,
        SFTPartAbility.EXPORT_CHEMICALS_4X, MULTI_HATCH_TIERS
    );

    public static final MachineEntry<MachineDefinition>[] CHEMICAL_IMPORT_HATCH_9X = registerChemicalHatches(
        "chemical_import_hatch_9x", "Nonuple Chemical Input Hatch", IO.IN,
        ChemicalHatchPartMachine.INITIAL_TANK_CAPACITY_9X, 9, SFTPartAbility.IMPORT_CHEMICALS,
        SFTPartAbility.IMPORT_CHEMICALS_9X, MULTI_HATCH_TIERS
    );

    public static final MachineEntry<MachineDefinition>[] CHEMICAL_EXPORT_HATCH_9X = registerChemicalHatches(
        "chemical_export_hatch_9x", "Nonuple Chemical Output Hatch", IO.OUT,
        ChemicalHatchPartMachine.INITIAL_TANK_CAPACITY_9X, 9, SFTPartAbility.EXPORT_CHEMICALS,
        SFTPartAbility.EXPORT_CHEMICALS_9X, MULTI_HATCH_TIERS
    );

    public static final MachineEntry<MachineDefinition> ME_CHEMICAL_OUTPUT_HATCH = REGISTRATE
        .machine("me_chemical_output_hatch", MEChemicalOutputHatchPartMachine::new)
        .block(ChemicalHatchBlock::new)
        .build()
        .tier(EV)
        .langValue("ME Chemical Output Hatch")
        .rotationState(RotationState.ALL)
        .abilities(SFTPartAbility.EXPORT_CHEMICALS)
        .colorOverlayTieredHullModel(GTCEu.id("block/overlay/appeng/me_output_bus"))
        .register();

    public static final MachineEntry<MachineDefinition> ME_CHEMICAL_INPUT_HATCH = REGISTRATE
        .machine("me_chemical_input_hatch", MEChemicalInputHatchPartMachine::new)
        .block(ChemicalHatchBlock::new)
        .build()
        .tier(EV)
        .langValue("ME Chemical Input Hatch")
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
        .langValue("ME Chemical Stocking Input Hatch")
        .rotationState(RotationState.ALL)
        .abilities(SFTPartAbility.IMPORT_CHEMICALS)
        .colorOverlayTieredHullModel(GTCEu.id("block/overlay/appeng/me_input_bus"))
        .allowCoverOnFront(true)
        .register();

    public static void init() {}

    public static final int[] HUGE_BUS_TIERS = GTValues.tiersBetween(GTValues.ULV, GTValues.UV);

    public static final MachineEntry<MachineDefinition>[] HUGE_ITEM_IMPORT_BUS = GTMachineUtils.registerTieredMachines(
        REGISTRATE, "huge_item_import_bus", (holder, tier) -> new HugeBusPartMachine(holder, tier, IO.IN),
        (tier, builder) -> builder
            .langValue(GTValues.VNF[tier] + " Input Bus")
            .rotationState(RotationState.ALL)
            .abilities(
                tier == 0 ? new PartAbility[] { PartAbility.IMPORT_ITEMS, PartAbility.STEAM_IMPORT_ITEMS } :
                    new PartAbility[] { PartAbility.IMPORT_ITEMS }
            )
            .colorOverlayTieredHullModel(
                GTMachineModels.OVERLAY_ITEM_HATCH_INPUT, "overlay_pipe", "overlay_pipe_in_emissive"
            )
            .transform(
                SFTMachineBuilders.tooltips(
                    tips -> tips
                        .tip("Inputs items for multiblock structures, with each slot able to store up to 2^31-1 items.")
                        .intro("Additional catalyst slots accept non-consumable ingredients only.")
                        .component(
                            "gtceu.universal.tooltip.item_storage_capacity",
                            HugeBusPartMachine.getInventorySize(tier)
                        )
                        .enableSharing()
                )
            )
            .register(),
        HUGE_BUS_TIERS
    );

    public static final MachineEntry<MachineDefinition>[] HUGE_ITEM_EXPORT_BUS = GTMachineUtils.registerTieredMachines(
        REGISTRATE, "huge_item_export_bus", (holder, tier) -> new HugeBusPartMachine(holder, tier, IO.OUT),
        (tier, builder) -> builder
            .langValue(GTValues.VNF[tier] + " Output Bus")
            .rotationState(RotationState.ALL)
            .abilities(
                tier == 0 ? new PartAbility[] { PartAbility.EXPORT_ITEMS, PartAbility.STEAM_EXPORT_ITEMS } :
                    new PartAbility[] { PartAbility.EXPORT_ITEMS }
            )
            .colorOverlayTieredHullModel(
                GTMachineModels.OVERLAY_ITEM_HATCH_OUTPUT, "overlay_pipe", "overlay_pipe_out_emissive"
            )
            .transform(
                SFTMachineBuilders.tooltips(
                    tips -> tips
                        .tip(
                            "Outputs items for multiblock structures, with each slot able to store up to 2^31-1 items."
                        )
                        .component(
                            "gtceu.universal.tooltip.item_storage_capacity",
                            HugeBusPartMachine.getInventorySize(tier)
                        )
                        .enableSharing()
                )
            )
            .register(),
        HUGE_BUS_TIERS
    );

    public static final MachineEntry<MachineDefinition>[] HUGE_INPUT_DUAL_HATCH = GTMachineUtils.registerTieredMachines(
        REGISTRATE, "huge_dual_hatch", (holder, tier) -> new HugeDualHatchPartMachine(holder, tier, IO.IN),
        (tier, builder) -> builder
            .langValue(GTValues.VNF[tier] + " Huge Input Dual Hatch")
            .rotationState(RotationState.ALL)
            .overlayTieredHullModel("dual_input_hatch")
            .abilities(GTMachineUtils.DUAL_INPUT_HATCH_ABILITIES)
            .transform(
                SFTMachineBuilders.tooltips(
                    tips -> tips
                        .tip("Inputs items and fluids for multiblock structures.")
                        .intro(
                            "Each item and fluid slot stores up to 2^31-1 units.",
                            "Additional catalyst slots accept non-consumable ingredients only."
                        )
                        .component(
                            "gtceu.universal.tooltip.item_storage_capacity",
                            HugeBusPartMachine.getInventorySize(tier)
                        )
                        .component(
                            "gtceu.universal.tooltip.fluid_storage_capacity_mult",
                            HugeDualHatchPartMachine.getTankInventorySize(tier),
                            FormattingUtil.formatNumbers(Integer.MAX_VALUE)
                        )
                        .enableSharing()
                )
            )
            .register(),
        HUGE_BUS_TIERS
    );

    public static final MachineEntry<MachineDefinition> ME_EXPORT_BUFFER = REGISTRATE
        .machine("me_export_buffer", MEOutputPartMachine::new)
        .rotationState(RotationState.ALL)
        .abilities(PartAbility.EXPORT_ITEMS, PartAbility.EXPORT_FLUIDS)
        .colorOverlayTieredHullModel(SFTCore.id("block/overlay/appeng/me_output_bus"))
        .tier(GTValues.LuV)
        .transform(
            SFTMachineBuilders.tooltips(
                tips -> tips
                    .tip("Buffers item and fluid outputs for an ME network.")
                    .enableSharing()
            )
        )
        .register();

    public static final MachineEntry<MachineDefinition>[] PROGRAMMABLE_HATCH = GTMachineUtils.registerTieredMachines(
        REGISTRATE, "programmable_hatch", ProgrammableHatchPartMachine::new,
        (tier, builder) -> builder
            .langValue("%s Programmable Hatch".formatted(GTValues.VNF[tier]))
            .rotationState(RotationState.ALL)
            .abilities(PartAbility.IMPORT_ITEMS, PartAbility.IMPORT_FLUIDS)
            .modelProperty(GTMachineModelProperties.IS_FORMED, false)
            .overlayTieredHullModel("dual_input_hatch")
            .transform(
                SFTMachineBuilders.tooltips(
                    tips -> tips
                        .tip("Inputs items and fluids for multiblock structures.")
                        .intro("Accepts virtual catalysts in its circuit slot.")
                        .component(
                            "gtceu.universal.tooltip.item_storage_capacity",
                            DualHatchPartMachine.getDualHatchInventorySize(tier)
                        )
                        .component(
                            "gtceu.universal.tooltip.fluid_storage_capacity_mult",
                            (int) Math.sqrt(DualHatchPartMachine.getDualHatchInventorySize(tier)),
                            DualHatchPartMachine.getTankCapacity(DualHatchPartMachine.INITIAL_TANK_CAPACITY, tier)
                        )
                        .enableSharing()
                )
            )
            .register(),
        DUAL_HATCH_TIERS
    );

    public static final MachineEntry<MachineDefinition>[] PROGRAMMABLE_DUAL_HATCH = GTMachineUtils
        .registerTieredMachines(
            REGISTRATE, "programmable_dual_hatch", ProgrammableDualHatchPartMachine::new,
            (tier, builder) -> builder
                .langValue("%s Programmable Dual Hatch".formatted(GTValues.VNF[tier]))
                .rotationState(RotationState.ALL)
                .abilities(PartAbility.IMPORT_ITEMS, PartAbility.IMPORT_FLUIDS)
                .modelProperty(GTMachineModelProperties.IS_FORMED, false)
                .overlayTieredHullModel("dual_input_hatch")
                .transform(
                    SFTMachineBuilders.tooltips(
                        tips -> tips
                            .tip("Inputs items and fluids for multiblock structures.")
                            .intro(
                                "Each item and fluid slot stores up to 2^31-1 units.",
                                "Accepts virtual catalysts in its circuit slot.",
                                "Additional catalyst slots accept non-consumable ingredients only."
                            )
                            .component(
                                "gtceu.universal.tooltip.item_storage_capacity",
                                HugeBusPartMachine.getInventorySize(tier)
                            )
                            .component(
                                "gtceu.universal.tooltip.fluid_storage_capacity_mult",
                                HugeDualHatchPartMachine.getTankInventorySize(tier),
                                FormattingUtil.formatNumbers(Integer.MAX_VALUE)
                            )
                            .enableSharing()
                    )
                )
                .register(),
            DUAL_HATCH_TIERS
        );

    public static final int[] WIRELESS_ENERGY_TIERS = GTValues.tiersBetween(GTValues.LV, GTValues.UHV);

    public static final int[] WIRELESS_ENERGY_HIGH_TIERS = GTValues.tiersBetween(GTValues.EV, GTValues.UHV);

    public static final MachineEntry<MachineDefinition> WIRELESS_ENERGY_INTERFACE = REGISTRATE
        .machine("wireless_energy_interface", WirelessEnergyInterface::new)
        .langValue("Wireless Energy Interface")
        .rotationState(RotationState.ALL)
        .overlayTieredHullModel("energy_input_hatch")
        .tier(GTValues.IV)
        .transform(
            SFTMachineBuilders.tooltips(
                tips -> tips
                    .tip("Receives energy and sends it to the power network")
                    .intro(
                        "Right-click with a data stick to bind to your wireless network.",
                        "Left-click with a data stick to unbind."
                    )
            )
        )
        .register();

    public static final MachineEntry<MachineDefinition> WIRELESS_COMPUTATION_HATCH_TRANSMITTER = REGISTRATE
        .machine("wireless_computation_transmitter_hatch", (holder) -> new WirelessCWUHatchMachine(holder, true))
        .langValue("Wireless Computation Data Reception Hatch")
        .overlayTieredHullModel("computation_data_hatch")
        .rotationState(RotationState.ALL)
        .abilities(PartAbility.COMPUTATION_DATA_TRANSMISSION)
        .tier(GTValues.UV)
        .transform(
            SFTMachineBuilders.tooltips(
                tips -> tips
                    .tip("Sends computation to a bound wireless receiving hatch.")
                    .intro("Sneak-right-click one hatch with a data stick, then right-click its partner to bind.")
                    .disableSharing()
            )
        )
        .register();

    public static final MachineEntry<MachineDefinition> WIRELESS_COMPUTATION_HATCH_RECEIVER = REGISTRATE
        .machine("wireless_computation_receiver_hatch", (holder) -> new WirelessCWUHatchMachine(holder, false))
        .langValue("Wireless Computation Data Transmission Hatch")
        .overlayTieredHullModel("computation_data_hatch")
        .rotationState(RotationState.ALL)
        .abilities(PartAbility.COMPUTATION_DATA_RECEPTION)
        .tier(GTValues.UV)
        .transform(
            SFTMachineBuilders.tooltips(
                tips -> tips
                    .tip("Receives computation from a bound wireless transmitting hatch.")
                    .intro("Sneak-right-click one hatch with a data stick, then right-click its partner to bind.")
                    .disableSharing()
            )
        )
        .register();

    public static final MachineEntry<MachineDefinition> WIRELESS_CWU_HATCH_PART_TRANSMITTER = REGISTRATE
        .machine("wireless_cwu_transmitter_hatch", (holder) -> new WirelessCWUHatchPartMachine(holder, true))
        .langValue("Wireless Computation Data Reception Hatch")
        .overlayTieredHullModel("computation_data_hatch")
        .rotationState(RotationState.ALL)
        .abilities(PartAbility.COMPUTATION_DATA_TRANSMISSION)
        .tier(GTValues.UV)
        .transform(
            SFTMachineBuilders.tooltips(
                tips -> tips
                    .tip("Supplies computation to your wireless network on demand.")
                    .intro(
                        "Right-click with a data stick to bind to your wireless network.",
                        "Left-click with a data stick to unbind."
                    )
                    .disableSharing()
            )
        )
        .register();

    public static final MachineEntry<MachineDefinition> WIRELESS_CWU_HATCH_PART_RECEIVER = REGISTRATE
        .machine("wireless_cwu_receiver_hatch", (holder) -> new WirelessCWUHatchPartMachine(holder, false))
        .langValue("Wireless Computation Data Transmission Hatch")
        .overlayTieredHullModel("computation_data_hatch")
        .rotationState(RotationState.ALL)
        .abilities(PartAbility.COMPUTATION_DATA_RECEPTION)
        .tier(GTValues.UV)
        .transform(
            SFTMachineBuilders.tooltips(
                tips -> tips
                    .tip("Receives computation from your wireless network.")
                    .intro(
                        "Right-click with a data stick to bind to your wireless network.",
                        "Left-click with a data stick to unbind."
                    )
                    .disableSharing()
            )
        )
        .register();

    public static final MachineEntry<MachineDefinition>[] WIRELESS_ENERGY_INPUT_HATCH = registerWirelessEnergyHatch(
        IO.IN, 2, PartAbility.INPUT_ENERGY, WIRELESS_ENERGY_TIERS
    );

    public static final MachineEntry<MachineDefinition>[] WIRELESS_ENERGY_INPUT_HATCH_4A = registerWirelessEnergyHatch(
        IO.IN, 4, PartAbility.INPUT_ENERGY, WIRELESS_ENERGY_TIERS
    );

    public static final MachineEntry<MachineDefinition>[] WIRELESS_ENERGY_INPUT_HATCH_16A = registerWirelessEnergyHatch(
        IO.IN, 16, PartAbility.INPUT_ENERGY, WIRELESS_ENERGY_TIERS
    );

    public static final MachineEntry<MachineDefinition>[] WIRELESS_ENERGY_INPUT_HATCH_64A = registerWirelessEnergyHatch(
        IO.IN, 64, PartAbility.INPUT_ENERGY, WIRELESS_ENERGY_HIGH_TIERS
    );

    public static final MachineEntry<MachineDefinition>[] WIRELESS_ENERGY_INPUT_HATCH_256A = registerWirelessLaserHatch(
        IO.IN, 256, PartAbility.INPUT_LASER
    );

    public static final MachineEntry<MachineDefinition>[] WIRELESS_ENERGY_INPUT_HATCH_1024A = registerWirelessLaserHatch(
        IO.IN, 1024, PartAbility.INPUT_LASER
    );

    public static final MachineEntry<MachineDefinition>[] WIRELESS_ENERGY_INPUT_HATCH_4096A = registerWirelessLaserHatch(
        IO.IN, 4096, PartAbility.INPUT_LASER
    );

    public static final MachineEntry<MachineDefinition>[] WIRELESS_ENERGY_INPUT_HATCH_16384A = registerWirelessLaserHatch(
        IO.IN, 16384, PartAbility.INPUT_LASER
    );

    public static final MachineEntry<MachineDefinition>[] WIRELESS_ENERGY_INPUT_HATCH_65536A = registerWirelessLaserHatch(
        IO.IN, 65536, PartAbility.INPUT_LASER
    );

    public static final MachineEntry<MachineDefinition>[] WIRELESS_ENERGY_INPUT_HATCH_262144A = registerWirelessLaserHatch(
        IO.IN, 262144, PartAbility.INPUT_LASER
    );

    public static final MachineEntry<MachineDefinition>[] WIRELESS_ENERGY_INPUT_HATCH_1048576A = registerWirelessLaserHatch(
        IO.IN, 1048576, PartAbility.INPUT_LASER
    );

    public static final MachineEntry<MachineDefinition>[] WIRELESS_ENERGY_INPUT_HATCH_4194304A = registerWirelessLaserHatch(
        IO.IN, 4194304, PartAbility.INPUT_LASER
    );

    public static final MachineEntry<MachineDefinition>[] WIRELESS_ENERGY_INPUT_HATCH_16777216A = registerWirelessLaserHatch(
        IO.IN, 16777216, PartAbility.INPUT_LASER
    );

    public static final MachineEntry<MachineDefinition>[] WIRELESS_ENERGY_INPUT_HATCH_33554432A = registerWirelessLaserHatch(
        IO.IN, 33554432, PartAbility.INPUT_LASER
    );

    public static final MachineEntry<MachineDefinition>[] WIRELESS_ENERGY_INPUT_HATCH_67108863A = registerWirelessLaserHatch(
        IO.IN, 67108863, PartAbility.INPUT_LASER
    );

    public static final MachineEntry<MachineDefinition>[] WIRELESS_ENERGY_OUTPUT_HATCH = registerWirelessEnergyHatch(
        IO.OUT, 2, PartAbility.OUTPUT_ENERGY, WIRELESS_ENERGY_TIERS
    );

    public static final MachineEntry<MachineDefinition>[] WIRELESS_ENERGY_OUTPUT_HATCH_4A = registerWirelessEnergyHatch(
        IO.OUT, 4, PartAbility.OUTPUT_ENERGY, WIRELESS_ENERGY_TIERS
    );

    public static final MachineEntry<MachineDefinition>[] WIRELESS_ENERGY_OUTPUT_HATCH_16A = registerWirelessEnergyHatch(
        IO.OUT, 16, PartAbility.OUTPUT_ENERGY, WIRELESS_ENERGY_TIERS
    );

    public static final MachineEntry<MachineDefinition>[] WIRELESS_ENERGY_OUTPUT_HATCH_64A = registerWirelessEnergyHatch(
        IO.OUT, 64, PartAbility.OUTPUT_ENERGY, WIRELESS_ENERGY_HIGH_TIERS
    );

    public static final MachineEntry<MachineDefinition>[] WIRELESS_ENERGY_OUTPUT_HATCH_256A = registerWirelessLaserHatch(
        IO.OUT, 256, PartAbility.OUTPUT_LASER
    );

    public static final MachineEntry<MachineDefinition>[] WIRELESS_ENERGY_OUTPUT_HATCH_1024A = registerWirelessLaserHatch(
        IO.OUT, 1024, PartAbility.OUTPUT_LASER
    );

    public static final MachineEntry<MachineDefinition>[] WIRELESS_ENERGY_OUTPUT_HATCH_4096A = registerWirelessLaserHatch(
        IO.OUT, 4096, PartAbility.OUTPUT_LASER
    );

    public static final MachineEntry<MachineDefinition>[] WIRELESS_ENERGY_OUTPUT_HATCH_16384A = registerWirelessLaserHatch(
        IO.OUT, 16384, PartAbility.OUTPUT_LASER
    );

    public static final MachineEntry<MachineDefinition>[] WIRELESS_ENERGY_OUTPUT_HATCH_65536A = registerWirelessLaserHatch(
        IO.OUT, 65536, PartAbility.OUTPUT_LASER
    );

    public static final MachineEntry<MachineDefinition>[] WIRELESS_ENERGY_OUTPUT_HATCH_262144A = registerWirelessLaserHatch(
        IO.OUT, 262144, PartAbility.OUTPUT_LASER
    );

    public static final MachineEntry<MachineDefinition>[] WIRELESS_ENERGY_OUTPUT_HATCH_1048576A = registerWirelessLaserHatch(
        IO.OUT, 1048576, PartAbility.OUTPUT_LASER
    );

    public static final MachineEntry<MachineDefinition>[] WIRELESS_ENERGY_OUTPUT_HATCH_4194304A = registerWirelessLaserHatch(
        IO.OUT, 4194304, PartAbility.OUTPUT_LASER
    );

    public static final MachineEntry<MachineDefinition>[] WIRELESS_ENERGY_OUTPUT_HATCH_16777216A = registerWirelessLaserHatch(
        IO.OUT, 16777216, PartAbility.OUTPUT_LASER
    );

    public static final MachineEntry<MachineDefinition>[] WIRELESS_ENERGY_OUTPUT_HATCH_33554432A = registerWirelessLaserHatch(
        IO.OUT, 33554432, PartAbility.OUTPUT_LASER
    );

    public static final MachineEntry<MachineDefinition>[] WIRELESS_ENERGY_OUTPUT_HATCH_67108863A = registerWirelessLaserHatch(
        IO.OUT, 67108863, PartAbility.OUTPUT_LASER
    );

    public static final MachineEntry<MachineDefinition> CREATIVE_FLUID_INPUT_HATCH = REGISTRATE
        .machine("creative_fluid_input_hatch", CreativeInputHatchPartMachine::new)
        .langValue("Creative Input Hatch")
        .rotationState(RotationState.ALL)
        .colorOverlayTieredHullModel(
            GTMachineModels.OVERLAY_FLUID_HATCH_INPUT, "overlay_pipe_9x", "overlay_pipe_in_emissive"
        )
        .transform(SFTMachineBuilders.tooltips(SFTTooltipsBuilder::creativeOnly))
        .abilities(PartAbility.IMPORT_FLUIDS, PartAbility.IMPORT_FLUIDS_9X)
        .tier(GTValues.MAX)
        .register();

    public static final MachineEntry<MachineDefinition> CREATIVE_ITEM_INPUT_BUS = REGISTRATE
        .machine("creative_item_input_bus", CreativeInputBusPartMachine::new)
        .langValue("Creative Input Bus")
        .rotationState(RotationState.ALL)
        .colorOverlayTieredHullModel(
            GTMachineModels.OVERLAY_ITEM_HATCH_INPUT, "overlay_pipe", "overlay_pipe_in_emissive"
        )
        .transform(SFTMachineBuilders.tooltips(SFTTooltipsBuilder::creativeOnly))
        .abilities(PartAbility.IMPORT_ITEMS)
        .tier(GTValues.MAX)
        .register();

    // energy input hatch
    public static final MachineEntry<MachineDefinition> CREATIVE_ENERGY_INPUT_HATCH = REGISTRATE
        .machine("creative_energy_hatch", CreativeEnergyHatchPartMachine::new)
        .langValue("§rCreative Energy Hatch")
        .rotationState(RotationState.ALL)
        .transform(SFTMachineBuilders.tooltips(SFTTooltipsBuilder::creativeOnly))
        .overlayTieredHullModel("energy_input_hatch")
        .abilities(PartAbility.INPUT_ENERGY)
        .tier(GTValues.MAX)
        .register();

    // laser input hatch
    public static final MachineEntry<MachineDefinition> CREATIVE_LASER_INPUT_HATCH = REGISTRATE
        .machine("creative_laser_hatch", CreativeLaserHatchPartMachine::new)
        .langValue("§rCreative Laser Target Hatch")
        .rotationState(RotationState.ALL)
        .transform(SFTMachineBuilders.tooltips(SFTTooltipsBuilder::creativeOnly))
        .overlayTieredHullModel("laser_target_hatch")
        .abilities(PartAbility.INPUT_LASER)
        .tier(GTValues.MAX)
        .register();
}

final class MachineUtilities {

    private MachineUtilities() {}

    static MachineEntry<MachineDefinition>[] registerKineticInputBoxes() {
        @SuppressWarnings("unchecked")
        var definitions = (MachineEntry<MachineDefinition>[]) new MachineEntry<?>[TIER_COUNT];
        for (int tier : tiersBetween(LV, EV)) {
            String tierName = VN[tier].toLowerCase(Locale.ROOT);
            String id = tierName + "_kinetic_input_box";
            var builder = REGISTRATE
                .machine(id, info -> new KineticInputPartMachine(info, tier));
            builder
                .block(KineticMachineBlock::new)
                .properties(BlockBehaviour.Properties::dynamicShape)
                .properties(BlockBehaviour.Properties::noOcclusion)
                .onRegister(
                    block -> BlockStressValues.IMPACTS.register(
                        block, () -> KineticInputPartMachine.getStressImpactAtBaseSpeed(tier)
                    )
                )
                .register();
            definitions[tier] = builder
                .langValue("%s Kinetic Input Box".formatted(VNF[tier]))
                .rotationState(RotationState.ALL)
                .abilities(SFTPartAbility.INPUT_KINETIC)
                .transform(
                    SFTMachineBuilders.tooltips(tips -> tips.tip("Inputs kinetic stress for multiblock structures."))
                )
                .tier(tier)
                .modelProperty(IS_FORMED, false)
                .hasBER(false)
                .transform(machine -> {
                    machine.item()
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
                        .register();
                    return machine;
                })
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
        }
        return definitions;
    }

    static MachineEntry<MachineDefinition>[] registerChemicalHatches(
        String name, String lang, IO io, long initialCapacity, int slots, PartAbility commonAbility,
        PartAbility exactAbility, int... tiers
    ) {
        var pipeOverlay = slots >= 9 ? GTCEu.id("block/overlay/machine/overlay_pipe_9x") :
            slots >= 4 ? GTCEu.id("block/overlay/machine/overlay_pipe_4x") : null;
        var ioOverlay = SFTCore.id(
            "block/overlay/machine/" + (io == IO.OUT ? "overlay_chemical_hatch_output" : "overlay_chemical_hatch_input")
        );
        var emissiveOverlay = GTCEu.id(
            "block/overlay/machine/" + (io == IO.OUT ? "overlay_pipe_out_emissive" : "overlay_pipe_in_emissive")
        );
        return registerTieredMachines(
            REGISTRATE, name, (holder, tier) -> new ChemicalHatchPartMachine(holder, tier, io, initialCapacity, slots),
            (tier, builder) -> builder
                .block(ChemicalHatchBlock::new)
                .build()
                .langValue("%s %s".formatted(VNF[tier], lang))
                .rotationState(RotationState.ALL)
                .abilities(commonAbility, exactAbility)
                .colorOverlayTieredHullModel(ioOverlay, pipeOverlay, emissiveOverlay)
                .modelProperty(IS_FORMED, false)
                .allowCoverOnFront(true)
                .transform(
                    SFTMachineBuilders.tooltips(
                        tips -> {
                            tips.tip(
                                io == IO.IN ? "Inputs chemicals for multiblock structures." :
                                    "Outputs chemicals for multiblock structures."
                            );
                            String capacity = FormattingUtil.formatNumbers(getTankCapacity(initialCapacity, tier));
                            return slots == 1 ? tips.component(CHEMICAL_CAPACITY, capacity) :
                                tips.component(CHEMICAL_CAPACITY_MULTI, slots, capacity);
                        }
                    )
                )
                .register(),
            tiers
        );
    }

    static MachineEntry<MachineDefinition>[] registerWirelessEnergyHatch(
        IO io, int amperage, PartAbility ability, int[] tiers
    ) {
        return registerWirelessHatch(io, amperage, ability, tiers, false);
    }

    static MachineEntry<MachineDefinition>[] registerWirelessLaserHatch(IO io, int amperage, PartAbility ability) {
        return registerWirelessHatch(io, amperage, ability, SFTPartMachines.WIRELESS_ENERGY_HIGH_TIERS, true);
    }

    private static MachineEntry<MachineDefinition>[] registerWirelessHatch(
        IO io, int amperage, PartAbility ability, int[] tiers, boolean laser
    ) {
        String voltage = io == IO.IN ? "in" : "out";
        String name = laser ? (io == IO.IN ? "target" : "source") : voltage + "put";
        String id = amperage + "a_wireless_" + (laser ? "laser_" : "energy_") + name + "_hatch";
        String label = laser ? "A Laser " + FormattingUtil.toEnglishName(name) + " Hatch" :
            (io == IO.IN ? " Energy Hatch" : " Dynamo Hatch");
        return GTMachineUtils.registerTieredMachines(
            REGISTRATE, id, (holder, tier) -> new WirelessEnergyHatchPartMachine(holder, tier, io, amperage, laser),
            (tier, builder) -> builder
                .langValue(GTValues.VNF[tier] + " " + FormattingUtil.formatNumbers(amperage) + label)
                .rotationState(RotationState.ALL)
                .abilities(ability)
                .transform(
                    SFTMachineBuilders.tooltips(
                        tips -> tips
                            .tip(
                                io == IO.IN ? "Receives energy from your wireless network for multiblocks." :
                                    "Sends multiblock energy output to your wireless network."
                            )
                            .intro(
                                "Right-click with a data stick to bind to your wireless network.",
                                "Left-click with a data stick to unbind."
                            )
                            .component(
                                "gtceu.universal.tooltip.voltage_" + voltage,
                                FormattingUtil.formatNumbers(GTValues.V[tier]), GTValues.VNF[tier]
                            )
                            .component("gtceu.universal.tooltip.amperage_" + voltage, amperage)
                            .component(
                                "gtceu.universal.tooltip.energy_storage_capacity",
                                FormattingUtil.formatNumbers(
                                    WirelessEnergyHatchPartMachine.getEnergyCapacity(tier, amperage, laser)
                                )
                            )
                    )
                )
                .modelProperty(GTMachineModelProperties.IS_FORMED, false)
                .overlayTieredHullModel(getRender(amperage))
                .register(),
            tiers
        );
    }

    private static @NotNull String getRender(int amperage) {
        return switch (amperage) {
            case 2 -> "wireless_energy_hatch";
            case 4 -> "wireless_energy_hatch_4a";
            case 16 -> "wireless_energy_hatch_16a";
            case 64 -> "wireless_energy_hatch_64a";
            default -> "wireless_laser_hatch";
        };
    }
}
