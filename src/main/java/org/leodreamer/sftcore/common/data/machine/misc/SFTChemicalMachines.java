package org.leodreamer.sftcore.common.data.machine.misc;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.api.pattern.MultiblockFileReader;
import org.leodreamer.sftcore.common.machine.multiblock.chemical.ChemicalControlCoreMachine;
import org.leodreamer.sftcore.common.machine.multiblock.chemical.ChemicalModuleMachine;
import org.leodreamer.sftcore.common.machine.multiblock.chemical.ChemicalProcessMachine;
import org.leodreamer.sftcore.integration.Integrations;

import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.machine.MachineInstanceFactory;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.api.multiblock.pattern.StructurePattern;
import com.gregtechceu.gtceu.api.registry.registrate.entry.GTRecipeTypeEntry;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MachineEntry;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.models.GTMachineModels;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.world.level.block.Block;

import com.tterrag.registrate.util.entry.BlockEntry;

import javax.annotation.ParametersAreNonnullByDefault;

import static com.gregtechceu.gtceu.api.machine.property.GTMachineModelProperties.*;
import static com.gregtechceu.gtceu.api.multiblock.Predicates.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeModifiers.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.DUMMY_RECIPES;
import static org.leodreamer.sftcore.api.registry.SFTRegistrate.REGISTRATE;
import static org.leodreamer.sftcore.common.data.SFTBlocks.*;
import static org.leodreamer.sftcore.common.data.recipe.SFTRecipeTypes.*;

@DataGenScanned
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class SFTChemicalMachines {

    public static void init() {}

    @RegisterLanguage("Runs standalone; -25%% duration when linked to a core")
    private static final String LINK_BONUS = "machine.sftcore.chemical_module.link_bonus";
    @RegisterLanguage("Requires a research module and the recipe's process modules")
    private static final String REQUIREMENTS = "machine.sftcore.chemical_control_core.requirements";

    public static final MachineEntry<MultiblockMachineDefinition> CHEMICAL_CONTROL_CORE = machine(
        "chemical_control_core", 'C', THREE_PROOF_COMPUTER_CASING, CHEMICAL_PLANT_RECIPES,
        "One core per plant; ports accept any module"
    );
    public static final MachineEntry<MultiblockMachineDefinition> CHEMICAL_RESEARCH_MODULE = machine(
        "chemical_research_module", 'R', IRIDIUM_CASING, DUMMY_RECIPES,
        "Unlocks integrated recipes when linked to a core"
    );
    public static final MachineEntry<MultiblockMachineDefinition> CHEMICAL_JUNCTION_MODULE = machine(
        "chemical_junction_module", 'J', ALUMINUM_2090_CASING, DUMMY_RECIPES,
        "Links up to 4 docking faces; chainable"
    );
    public static final MachineEntry<MultiblockMachineDefinition> MOLECULAR_COUPLING_MODULE = machine(
        "molecular_coupling_module", 'U', IRIDIUM_CASING, COUPLING_RECIPES,
        "Joins two molecular fragments"
    );
    public static final MachineEntry<MultiblockMachineDefinition> MOLECULAR_CLEAVAGE_MODULE = machine(
        "molecular_cleavage_module", 'X', HEAT_SINK_CASING, CLEAVAGE_RECIPES,
        "Cleaves bonds to split chains or open rings"
    );
    public static final MachineEntry<MultiblockMachineDefinition> GROUP_SUBSTITUTION_MODULE = machine(
        "group_substitution_module", 'S', PRESSURE_CONTAINMENT_CASING, SUBSTITUTION_RECIPES,
        "Substitutes functional groups"
    );
    public static final MachineEntry<MultiblockMachineDefinition> MOLECULAR_CYCLIZATION_MODULE = machine(
        "molecular_cyclization_module", 'Y', NAQUADAH_ALLOY_CASING, CYCLIZATION_RECIPES,
        "Closes molecular chains into rings"
    );
    public static final MachineEntry<MultiblockMachineDefinition> POLYMERIZATION_MODULE = machine(
        "polymerization_module", 'V', ZIRCONIA_CERAMIC_CASING, POLYMERIZATION_RECIPES,
        "Polymerizes monomers into chains"
    );

    private static MachineEntry<MultiblockMachineDefinition> machine(
        String id, char symbol, BlockEntry<Block> casing, GTRecipeTypeEntry type, String description
    ) {
        boolean passive = type == DUMMY_RECIPES;
        boolean core = type == CHEMICAL_PLANT_RECIPES;
        MachineInstanceFactory<MultiblockControllerMachine> factory = passive ? ChemicalModuleMachine::new :
            core ? ChemicalControlCoreMachine::new : ChemicalProcessMachine::new;
        var machine = REGISTRATE.multiblock(id, factory)
            .rotationState(RotationState.NON_Y_AXIS)
            .allowExtendedFacing(false)
            .allowFlip(false)
            .recipeType(type)
            .appearanceBlock(casing)
            .pattern(definition -> pattern(definition, symbol, casing, passive))
            .tooltips(tips -> {
                tips.tip(description);
                if (!passive) {
                    tips.availableTypes(type).parallelizable().perfectOverlock()
                        .component(core ? REQUIREMENTS : LINK_BONUS);
                }
                return tips.textureComeFrom(Integrations.GTO_NAME);
            })
            .modelProperty(IS_ACTIVE, false);
        if (core) {
            machine.recipeModifiers(PARALLEL_HATCH, OC_PERFECT_SUBTICK, BATCH_MODE);
        } else if (!passive) {
            machine
                .recipeModifiers(PARALLEL_HATCH, ChemicalProcessMachine::linkedBoost, OC_PERFECT_SUBTICK, BATCH_MODE);
        }
        return machine.model((ctx, provider, builder) -> {
            var parent = provider.models().getExistingFile(GTMachineModels.CUBE_ALL_SIDED_OVERLAY_MODEL);
            String path = "block/chemical/";
            var hull = casing.getId().withPrefix(path);
            var front = builder.getOwner().getId().withPrefix(path);
            builder.addTextureOverride("all", hull);
            builder.forAllStatesModelsExcept(
                state -> provider.models().nested()
                    .parent(parent)
                    .texture("all", hull)
                    .texture("overlay_front", state.getValue(IS_ACTIVE) ? front.withSuffix("_active") : front),
                RECIPE_LOGIC_STATUS, IS_FORMED
            );
        }).register();
    }

    private static StructurePattern pattern(
        MultiblockMachineDefinition definition, char controllerSymbol, BlockEntry<Block> casing, boolean passive
    ) {
        var pattern = MultiblockFileReader.start(definition).where(controllerSymbol, controller(definition));
        if (!passive) {
            pattern.where(
                'H',
                blocks(casing.get())
                    .or(autoAbilities(definition.getRecipeTypes()))
                    .or(autoAbilities(true, false, true))
            );
        }
        return pattern
            .where('P', blocks(CHEMICAL_DOCKING_PORT.get()))
            .where('F', blocks(CHEMICAL_DOCKING_FRAME.get()))
            .where('D', blocks(CHEMICAL_DISPLAY.get()))
            .where('G', blocks(GTBlocks.CASING_LAMINATED_GLASS.get()))
            .where('w', blocks(ZIRCONIA_CERAMIC_CASING.get()))
            .where('k', blocks(CHEMICAL_GRADE_GLASS.get()))
            .where('j', blocks(IRIDIUM_CASING.get()))
            .where('l', blocks(NEUTRONIUM_STABLE_CASING.get()))
            .where('d', blocks(NAQUADAH_ALLOY_CASING.get()))
            .where('t', blocks(ALUMINUM_2090_CASING.get()))
            .where('u', blocks(STERILE_WATER_CASING.get()))
            .where('c', blocks(COOLANT_PIPE_CASING.get()))
            .where('g', blocks(HIGH_PRESSURE_PIPE_CASING.get()))
            .where('p', blocks(PRECISION_PROCESSING_CASING.get()))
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
}
