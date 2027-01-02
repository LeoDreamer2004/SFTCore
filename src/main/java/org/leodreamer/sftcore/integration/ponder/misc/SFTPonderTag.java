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
    MOLECULAR_CHEMISTRY("molecular_chemistry"),
    OPTICS("optics"),
    SPACEFLIGHT("spaceflight"),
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
            .description("Build your ME network from the ground up")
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

        var storage = iHelper.addToTag(AE_STORAGE.rl);
        storage
            .add(AEBlocks.DRIVE)
            .add(AEItems.ITEM_CELL_1K)
            .add(AEItems.FLUID_CELL_1K);
        SFTPonderGroup.AE_STORAGE_PORTS.representatives().forEach(storage::add);

        helper
            .registerTag(AE_AUTOMATION.rl)
            .addToIndex()
            .item(AEBlocks.PATTERN_PROVIDER, true, false)
            .title("Automation with Applied Energistics 2")
            .description("Automate crafting and leave manual work behind")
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
            .description("Practical setups to master AE2 automation")
            .register();

        SFTPonderGroup.AE_AUTOMATION_EXAMPLES.representatives()
            .forEach(iHelper.addToTag(AE_AUTOMATION_EXAMPLES.rl)::add);

        helper
            .registerTag(MEK_MULTIBLOCK.rl)
            .addToIndex()
            .item(MekanismBlocks.THERMAL_EVAPORATION_CONTROLLER, true, false)
            .title("Mekanism Multiblock Structures")
            .description("Build the structures, fit their internal parts and connect the ports")
            .register();

        SFTPonderGroup.MEK_MULTIBLOCKS.representatives().forEach(iHelper.addToTag(MEK_MULTIBLOCK.rl)::add);

        helper
            .registerTag(GT_MACHINES.rl)
            .addToIndex()
            .item(SFTMultiMachines.WHALE_CULTIVATION_TANK, true, false)
            .title("GregTech Machines")
            .description("Build machines, supply power and start production")
            .register();

        var machines = iHelper.addToTag(GT_MACHINES.rl);
        machines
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
            .add(SFTPonderGroup.FUSION_REACTORS.representative());
        SFTPonderGroup.GT_RESEARCH.representatives().forEach(machines::add);
        machines
            .add(SFTPonderGroup.WIRELESS_POWER.representative())
            .add(SFTSingleMachines.WIRELESS_ENERGY_MONITOR)
            .add(SFTItems.WIRELESS_ENERGY_TERMINAL)
            .add(GTMultiMachines.POWER_SUBSTATION)
            .add(GTMultiMachines.ACTIVE_TRANSFORMER)
            .add(SFTPonderGroup.LASER_POWER.representative())
            .add(SFTPonderGroup.PARALLEL_HATCHES.representative());
        SFTPonderGroup.ME_PORTS.representatives().forEach(machines::add);
        machines
            .add(SFTMultiMachines.COMMON_FACTORY)
            .add(GTMachines.TRANSFORMER[GTValues.LV])
            .add(GTMachines.BATTERY_BUFFER_4[GTValues.LV])
            .add(ChemicalHelper.getBlockOrThrow(TagPrefix.pipeNormalItem, GTMaterials.Brass))
            .add(ChemicalHelper.getBlockOrThrow(TagPrefix.pipeNormalFluid, GTMaterials.Bronze))
            .add(GTItems.CONVEYOR_MODULE_LV)
            .add(GTItems.ROBOT_ARM_LV)
            .add(GTItems.ELECTRIC_PUMP_LV)
            .add(GTItems.ITEM_FILTER)
            .add(SFTMultiMachines.WHALE_CULTIVATION_TANK)
            .add(SFTMultiMachines.MECHANICAL_MINER)
            .add(SFTItems.ORDER)
            .add(SFTItems.WILDCARD_PATTERN)
            .add(SFTMultiMachines.MECHANICAL_BOX)
            .add(SFTSingleMachines.ORE_REPLICATOR);
        SFTPonderGroup.MAINTENANCE_HATCHES.representatives().forEach(machines::add);
        for (var buffer : SFTPonderGroup.PATTERN_BUFFERS.getComponents()) {
            iHelper.addToTag(AE_AUTOMATION.rl).add(buffer);
            machines.add(buffer);
        }

        helper.registerTag(MOLECULAR_CHEMISTRY.rl)
            .addToIndex()
            .item(SFTPonderGroup.CHEMICAL_PLANT.representative(), true, false)
            .title("[UHV] Molecular Chemistry")
            .description("Connect process modules to the chemical control core")
            .register();
        var chemistry = iHelper.addToTag(MOLECULAR_CHEMISTRY.rl);
        for (var part : SFTPonderGroup.CHEMICAL_PLANT.getComponents()) {
            chemistry.add(part);
        }
        for (var part : SFTPonderGroup.CHEMICAL_DOCKING.getComponents()) {
            chemistry.add(part);
        }

        helper.registerTag(OPTICS.rl)
            .addToIndex()
            .item(SFTPonderGroup.OPTICAL_LASER.representative(), true, false)
            .title("[UEV] Industrial Optics")
            .description("Generate light, route beams and supply optical machines")
            .register();
        SFTPonderGroup.OPTICAL_NETWORK.representatives().forEach(iHelper.addToTag(OPTICS.rl)::add);

        helper.registerTag(SPACEFLIGHT.rl)
            .addToIndex()
            .item(SFTPonderGroup.CREW_LAUNCH.representative(), true, false)
            .title("[UIV] Space Exploration")
            .description("Launch a rocket, open celestial gates and connect stations and outposts")
            .register();
        var space = iHelper.addToTag(SPACEFLIGHT.rl);
        SFTPonderGroup.GROUND_FACILITIES.representatives().forEach(space::add);
        SFTPonderGroup.SPACE_STATION.representatives().forEach(space::add);
        SFTPonderGroup.PLANETARY_OUTPOST.representatives().forEach(space::add);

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
