package org.leodreamer.sftcore.integration.ponder.misc;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.common.data.SFTItems;
import org.leodreamer.sftcore.common.data.machine.SFTMultiMachines;
import org.leodreamer.sftcore.common.data.machine.SFTSingleMachines;
import org.leodreamer.sftcore.util.RLUtils;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.data.machines.GTMultiMachines;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.resources.ResourceLocation;

import appeng.api.util.AEColor;
import appeng.core.definitions.*;
import lombok.Getter;
import mekanism.common.registries.MekanismBlocks;
import mekanism.generators.common.registries.GeneratorsBlocks;
import net.createmod.ponder.api.registration.PonderTagRegistrationHelper;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Getter
public enum SFTPonderTag {

    AE_NETWORK("ae2_network"),
    AE_STORAGE("ae_storage"),
    AE_AUTOMATION("ae2_automation"),
    AE_AUTOMATION_EXAMPLES("ae2_automation_examples"),
    MEK_MULTIBLOCK("mek_multiblock"),
    GT_MACHINES("gt_machines"),
    GT_TOOLS("gt_tools"),
    GT_COVERS("gt_covers");

    private final ResourceLocation rl;

    SFTPonderTag(String name) {
        rl = SFTCore.id(name);
    }

    public static void register(PonderTagRegistrationHelper<ResourceLocation> helper) {
        var iHelper = helper.withKeyFunction(RLUtils::getItemRL);
        var cHelper = helper
            .withKeyFunction((ColoredItemDefinition<?> definition) -> definition.id(AEColor.TRANSPARENT));

        helper
            .registerTag(AE_NETWORK.rl)
            .addToIndex()
            .item(AEBlocks.CONTROLLER)
            .title("Networks in Applied Energistics 2")
            .description("Building a powerful ME Network starts from here")
            .register();

        iHelper
            .addToTag(AE_NETWORK.rl)
            .add(AEBlocks.ENERGY_ACCEPTOR)
            .add(AEBlocks.ENERGY_CELL)
            .add(AEParts.QUARTZ_FIBER)
            .add(AEBlocks.CONTROLLER)
            .add(AEBlocks.QUANTUM_LINK);

        cHelper
            .addToTag(AE_NETWORK.rl)
            .add(AEParts.GLASS_CABLE)
            .add(AEParts.COVERED_CABLE)
            .add(AEParts.SMART_CABLE)
            .add(AEParts.COVERED_DENSE_CABLE)
            .add(AEParts.SMART_DENSE_CABLE);

        helper
            .registerTag(AE_STORAGE.rl)
            .addToIndex()
            .item(AEItems.ITEM_CELL_1K, true, false)
            .title("Storage Solutions in Applied Energistics 2")
            .description("Store massive amounts of items and fluids with ease")
            .register();

        iHelper
            .addToTag(AE_STORAGE.rl)
            .add(AEBlocks.DRIVE)
            .add(AEItems.ITEM_CELL_1K)
            .add(AEItems.FLUID_CELL_1K)
            .add(AEParts.IMPORT_BUS)
            .add(AEParts.EXPORT_BUS)
            .add(AEParts.STORAGE_BUS)
            .add(AEBlocks.IO_PORT);

        helper
            .registerTag(AE_AUTOMATION.rl)
            .addToIndex()
            .item(AEBlocks.PATTERN_PROVIDER, true, false)
            .title("Automation with Applied Energistics 2")
            .description("Get rid of the pain of Manual Crafting from now on")
            .register();

        iHelper
            .addToTag(AE_AUTOMATION.rl)
            .add(AEBlocks.INTERFACE)
            .add(AEBlocks.PATTERN_PROVIDER)
            .add(AEBlocks.CRAFTING_STORAGE_1K)
            .add(AEBlocks.MOLECULAR_ASSEMBLER)
            .add(GTMultiMachines.ASSEMBLY_LINE)
            .add(AEParts.ANNIHILATION_PLANE)
            .add(AEParts.FORMATION_PLANE);
        for (var dust : SFTPonderGroup.PLATINUM_GROUP.getComponents()) {
            iHelper.addToTag(AE_AUTOMATION.rl).add(dust);
        }

        helper
            .registerTag(AE_AUTOMATION_EXAMPLES.rl)
            .addToIndex()
            .item(MekanismBlocks.METALLURGIC_INFUSER, true, false)
            .title("Automation Examples in Applied Energistics 2")
            .description("To master AE2 automation")
            .register();

        iHelper.addToTag(AE_AUTOMATION_EXAMPLES.rl)
            .add(MekanismBlocks.METALLURGIC_INFUSER)
            .add(SFTItems.ORDER)
            .add(SFTItems.WILDCARD_PATTERN)
            .add(SFTMultiMachines.MECHANICAL_BOX);

        helper
            .registerTag(MEK_MULTIBLOCK.rl)
            .addToIndex()
            .item(MekanismBlocks.THERMAL_EVAPORATION_CONTROLLER, true, false)
            .title("Mekanism Multiblock Structures")
            .description("Build and play with multiblock structures!")
            .register();

        iHelper
            .addToTag(MEK_MULTIBLOCK.rl)
            .add(MekanismBlocks.THERMAL_EVAPORATION_CONTROLLER)
            .add(MekanismBlocks.BOILER_CASING)
            .add(MekanismBlocks.INDUCTION_CASING)
            .add(GeneratorsBlocks.TURBINE_CASING)
            .add(GeneratorsBlocks.FISSION_REACTOR_CASING)
            .add(GeneratorsBlocks.FUSION_REACTOR_CONTROLLER)
            .add(MekanismBlocks.SPS_CASING);

        helper
            .registerTag(GT_MACHINES.rl)
            .addToIndex()
            .item(SFTMultiMachines.FISHBIG_MAKER, true, false)
            .title("GregTech Machines")
            .description("Build machines, supply power and start production")
            .register();

        iHelper
            .addToTag(GT_MACHINES.rl)
            .add(GTMachines.STEAM_SOLID_BOILER.left())
            .add(GTMachines.STEAM_EXTRACTOR.left())
            .add(GTMachines.STEAM_TURBINE[GTValues.LV])
            .add(GTMachines.LATHE[GTValues.LV])
            .add(GTMachines.STEAM_TURBINE[GTValues.MV])
            .add(GTMachines.LATHE[GTValues.MV])
            .add(GTMultiMachines.ELECTRIC_BLAST_FURNACE)
            .add(GTMultiMachines.CLEANROOM)
            .add(GTBlocks.FILTER_CASING)
            .add(GTBlocks.FILTER_CASING_STERILE)
            .add(GTMultiMachines.DISTILLATION_TOWER)
            .add(GTMultiMachines.LARGE_CHEMICAL_REACTOR)
            .add(GTMultiMachines.ASSEMBLY_LINE)
            .add(SFTPonderGroup.DATA_BANK.representative())
            .add(SFTPonderGroup.FUSION_REACTORS.representative())
            .add(SFTPonderGroup.HPCA.representative())
            .add(SFTPonderGroup.RESEARCH_STATION.representative())
            .add(SFTPonderGroup.NETWORK_SWITCH.representative())
            .add(SFTPonderGroup.WIRELESS_POWER.representative())
            .add(SFTSingleMachines.WIRELESS_ENERGY_MONITOR)
            .add(SFTItems.WIRELESS_ENERGY_TERMINAL)
            .add(GTMultiMachines.POWER_SUBSTATION)
            .add(GTMultiMachines.ACTIVE_TRANSFORMER)
            .add(SFTPonderGroup.LASER_POWER.representative())
            .add(SFTPonderGroup.PARALLEL_HATCHES.representative())
            .add(SFTPonderGroup.ME_INPUTS.representative())
            .add(SFTPonderGroup.ME_STOCKING_INPUTS.representative())
            .add(SFTPonderGroup.ME_OUTPUTS.representative())
            .add(SFTPonderGroup.CHEMICAL_HATCHES.representative())
            .add(SFTMultiMachines.COMMON_FACTORY)
            .add(GTMachines.TRANSFORMER[GTValues.LV])
            .add(GTMachines.BATTERY_BUFFER_4[GTValues.LV])
            .add(ChemicalHelper.getBlockOrThrow(TagPrefix.pipeNormalItem, GTMaterials.Brass))
            .add(ChemicalHelper.getBlockOrThrow(TagPrefix.pipeNormalFluid, GTMaterials.Bronze))
            .add(GTItems.CONVEYOR_MODULE_LV)
            .add(GTItems.ROBOT_ARM_LV)
            .add(GTItems.ELECTRIC_PUMP_LV)
            .add(GTItems.ITEM_FILTER)
            .add(SFTMultiMachines.FISHBIG_MAKER)
            .add(SFTMultiMachines.MECHANICAL_MINER)
            .add(SFTItems.ORDER)
            .add(SFTItems.WILDCARD_PATTERN)
            .add(SFTMultiMachines.MECHANICAL_BOX)
            .add(SFTSingleMachines.ORE_REPLICATOR);
        SFTPonderGroup.MAINTENANCE_HATCHES.representatives().forEach(iHelper.addToTag(GT_MACHINES.rl)::add);
        for (var buffer : SFTPonderGroup.PATTERN_BUFFERS.getComponents()) {
            iHelper.addToTag(AE_AUTOMATION.rl).add(buffer);
            iHelper.addToTag(GT_MACHINES.rl).add(buffer);
        }

        helper.registerTag(GT_TOOLS.rl)
            .addToIndex()
            .item(SFTPonderGroup.TOOL_WRENCH.representative(), true, false)
            .title("GregTech Tools")
            .description("Connect machines, maintain tools and use field equipment")
            .register();
        SFTPonderGroup.GT_TOOLS.representatives().forEach(iHelper.addToTag(GT_TOOLS.rl)::add);

        helper.registerTag(GT_COVERS.rl)
            .addToIndex()
            .item(GTItems.CONVEYOR_MODULE_LV, true, false)
            .title("GregTech Covers")
            .description("Install covers, move resources and control machines")
            .register();
        var covers = iHelper.addToTag(GT_COVERS.rl);
        SFTPonderGroup.GT_COVERS.representatives().forEach(covers::add);
    }
}
