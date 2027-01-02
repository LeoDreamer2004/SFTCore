package org.leodreamer.sftcore.common.data.machine.misc;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.api.machine.pattern.MultiblockFileReader;
import org.leodreamer.sftcore.api.registry.SFTMultiblockMachineBuilder;
import org.leodreamer.sftcore.client.renderer.ChemicalMonitorRenderer;
import org.leodreamer.sftcore.common.data.lang.TooltipEntry.Accent;
import org.leodreamer.sftcore.common.machine.multiblock.chemical.*;

import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.machine.MachineInstanceFactory;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.api.multiblock.pattern.MultiblockPatternBuilder;
import com.gregtechceu.gtceu.api.multiblock.pattern.StructurePattern;
import com.gregtechceu.gtceu.api.registry.registrate.entry.GTRecipeTypeEntry;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MachineEntry;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.models.GTMachineModels;

import net.minecraft.world.level.block.Block;

import com.tterrag.registrate.util.entry.BlockEntry;

import static com.gregtechceu.gtceu.api.machine.property.GTMachineModelProperties.*;
import static com.gregtechceu.gtceu.api.multiblock.Predicates.*;
import static com.gregtechceu.gtceu.api.registry.registrate.provider.GTBlockstateProvider.TEXTURE;
import static com.gregtechceu.gtceu.common.data.GTRecipeModifiers.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.DUMMY_RECIPES;
import static org.leodreamer.sftcore.api.registry.SFTRegistrate.REGISTRATE;
import static org.leodreamer.sftcore.common.data.SFTBlocks.*;
import static org.leodreamer.sftcore.common.data.lang.TooltipEntry.*;
import static org.leodreamer.sftcore.common.data.recipe.SFTRecipeTypes.*;

@DataGenScanned
public final class SFTChemicalMachines {

    public static void init() {}

    @Accent(TEAL)
    @RegisterLanguage("Requires an enabled Chemical Control Core, directly or via a junction")
    static final String REQUIRES_CORE = "machine.sftcore.chemical_module.requires_core";

    public static final MachineEntry<MultiblockMachineDefinition> CHEMICAL_CONTROL_CORE = controllerBuilder(
        "chemical_control_core", ChemicalControlCoreMachine::new, 'C', THREE_PROOF_COMPUTER_CASING, DUMMY_RECIPES
    ).tooltips(tips -> tips.intro("Switches all connected process modules on or off"))
        .dynamicModel(model -> model.addDynamicRenderer(ChemicalMonitorRenderer::new))
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> INTEGRATED_CHEMICAL_MODULE = machine(
        "integrated_chemical_module", IntegratedChemicalModuleMachine::new, 'I', NAQUADAH_ALLOY_CASING,
        CHEMICAL_PLANT_RECIPES, "Requires the process modules listed in each integrated recipe"
    );
    public static final MachineEntry<MultiblockMachineDefinition> AUTOMATED_CATALYST_MODULE = machine(
        "automated_catalyst_module", AutomatedCatalystModuleMachine::new, 'A', IRIDIUM_CASING,
        DUMMY_RECIPES, "Integrated recipes run without catalyst cartridges or spent returns"
    );
    public static final MachineEntry<MultiblockMachineDefinition> CHEMICAL_RESEARCH_MODULE = machine(
        "chemical_research_module", ChemicalResearchModuleMachine::new, 'R', IRIDIUM_CASING, DUMMY_RECIPES,
        "Optional, not required for integrated recipes"
    );
    public static final MachineEntry<MultiblockMachineDefinition> CHEMICAL_JUNCTION_MODULE = machine(
        "chemical_junction_module", ChemicalJunctionModuleMachine::new, 'J', ALUMINUM_2090_CASING, DUMMY_RECIPES,
        "Links up to 4 docking faces, chainable"
    );
    public static final MachineEntry<MultiblockMachineDefinition> MOLECULAR_COUPLING_MODULE = machine(
        "molecular_coupling_module", ChemicalProcessMachine::new, 'U', IRIDIUM_CASING, COUPLING_RECIPES,
        "Joins two molecular fragments"
    );
    public static final MachineEntry<MultiblockMachineDefinition> MOLECULAR_CLEAVAGE_MODULE = machine(
        "molecular_cleavage_module", ChemicalProcessMachine::new, 'X', HEAT_SINK_CASING, CLEAVAGE_RECIPES,
        "Cleaves bonds to split chains or open rings"
    );
    public static final MachineEntry<MultiblockMachineDefinition> GROUP_SUBSTITUTION_MODULE = machine(
        "group_substitution_module", ChemicalProcessMachine::new, 'S', PRESSURE_CONTAINMENT_CASING,
        SUBSTITUTION_RECIPES,
        "Substitutes functional groups"
    );
    public static final MachineEntry<MultiblockMachineDefinition> MOLECULAR_CYCLIZATION_MODULE = machine(
        "molecular_cyclization_module", ChemicalProcessMachine::new, 'Y', NAQUADAH_ALLOY_CASING, CYCLIZATION_RECIPES,
        "Closes molecular chains into rings"
    );
    public static final MachineEntry<MultiblockMachineDefinition> POLYMERIZATION_MODULE = machine(
        "polymerization_module", ChemicalProcessMachine::new, 'V', ZIRCONIA_CERAMIC_CASING, POLYMERIZATION_RECIPES,
        "Polymerizes monomers into chains"
    );

    private static MachineEntry<MultiblockMachineDefinition> machine(
        String id, MachineInstanceFactory<MultiblockControllerMachine> factory, char symbol, BlockEntry<Block> casing,
        GTRecipeTypeEntry type, String description
    ) {
        return controllerBuilder(id, factory, symbol, casing, type)
            .tooltips(tips -> {
                tips.intro(description);
                if (type != DUMMY_RECIPES) {
                    tips.availableTypes(type).parallelizable().perfectOverlock().component(REQUIRES_CORE);
                }
                return tips;
            })
            .register();
    }

    private static SFTMultiblockMachineBuilder<MultiblockControllerMachine> controllerBuilder(
        String id, MachineInstanceFactory<MultiblockControllerMachine> factory, char symbol, BlockEntry<Block> casing,
        GTRecipeTypeEntry type
    ) {
        boolean passive = type == DUMMY_RECIPES;
        var machine = REGISTRATE.multiblock(id, factory)
            .rotationState(RotationState.NON_Y_AXIS)
            .allowExtendedFacing(false)
            .allowFlip(false)
            .recipeType(type)
            .appearanceBlock(casing)
            .pattern(definition -> pattern(definition, symbol, casing, passive))
            .modelProperty(IS_ACTIVE, false);
        if (!passive) {
            machine.recipeModifiers(PARALLEL_HATCH, OC_PERFECT_SUBTICK, BATCH_MODE);
        }
        machine.model((ctx, provider, builder) -> {
            var parent = provider.models().getExistingFile(GTMachineModels.CUBE_ALL_SIDED_OVERLAY_MODEL);
            var hull = casing.getId().withPrefix("block/casings/");
            var front = builder.getOwner().getId().withPrefix("block/machines/");
            var active = front.withSuffix("_active");
            var emissive = active.withSuffix("_emissive");
            boolean hasGlow = provider.getExistingFileHelper().exists(emissive, TEXTURE);
            builder.addTextureOverride("all", hull);
            builder.forAllStatesModelsExcept(state -> {
                boolean on = state.getValue(IS_ACTIVE);
                var model = provider.models().nested().parent(parent)
                    .texture("all", hull)
                    .texture("overlay_front", on ? active : front);
                return on && hasGlow ? model.texture("overlay_front_emissive", emissive) : model;
            }, RECIPE_LOGIC_STATUS, IS_FORMED);
        });
        return machine;
    }

    private static StructurePattern pattern(
        MultiblockMachineDefinition definition, char controllerSymbol, BlockEntry<Block> casing, boolean passive
    ) {
        var pattern = MultiblockFileReader.start(definition).where(controllerSymbol, controller(definition));
        if (passive) {
            pattern.where('H', blocks(casing.get()));
        } else {
            pattern.where(
                'H',
                blocks(casing.get())
                    .and(autoAbilities(definition.getRecipeTypes()))
                    .and(autoAbilities(true, false, true))
            );
        }
        return dockingAssembly(pattern)
            .where('G', blocks(GTBlocks.CASING_LAMINATED_GLASS.get()))
            .where('k', blocks(CHEMICAL_GRADE_GLASS.get()))
            .where('b', blocks(SINTERED_CATALYST_SUPPORT.get()))
            .where('u', blocks(STERILE_WATER_CASING.get()))
            .where('m', blocks(PRESSURE_CONTAINMENT_CASING.get()))
            .where('r', blocks(THREE_PROOF_COMPUTER_CASING.get()))
            .where('s', blocks(HEAT_SINK_CASING.get()))
            .where('f', blocks(GAS_TANK_CASING.get()))
            .where('a', blocks(CORROSION_RESISTANT_PIPE_CASING.get()))
            .where('n', blocks(INCONEL_625_PIPE.get()))
            .where('h', blocks(HIGH_STRENGTH_SUPPORT_CASING.get()))
            .where('e', blocks(POWER_TRANSMISSION_CASING.get()))
            .where('o', blocks(GTBlocks.COIL_TRINIUM.get()))
            .where('i', blocks(IMPROVED_SUPERCONDUCTOR_COIL.get()))
            .where('v', blocks(MAGTECH_CASING.get()))
            .where(' ', any())
            .build();
    }

    static MultiblockPatternBuilder dockingAssembly(MultiblockPatternBuilder pattern) {
        return pattern
            .where('P', blocks(CHEMICAL_DOCKING_PORT.get()))
            .where('F', blocks(CHEMICAL_DOCKING_FRAME.get()))
            .where('D', blocks(CHEMICAL_DISPLAY.get()))
            .where('w', blocks(ZIRCONIA_CERAMIC_CASING.get()))
            .where('j', blocks(IRIDIUM_CASING.get()))
            .where('l', blocks(NEUTRONIUM_STABLE_CASING.get()))
            .where('d', blocks(NAQUADAH_ALLOY_CASING.get()))
            .where('t', blocks(ALUMINUM_2090_CASING.get()))
            .where('c', blocks(COOLANT_PIPE_CASING.get()))
            .where('g', blocks(HIGH_PRESSURE_PIPE_CASING.get()))
            .where('p', blocks(PRECISION_PROCESSING_CASING.get()));
    }
}
