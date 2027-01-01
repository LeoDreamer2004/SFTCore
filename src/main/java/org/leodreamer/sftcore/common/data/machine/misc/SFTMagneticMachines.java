package org.leodreamer.sftcore.common.data.machine.misc;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.api.machine.expandable.ExpandablePattern;
import org.leodreamer.sftcore.api.machine.pattern.MultiblockFileReader;
import org.leodreamer.sftcore.client.model.MagneticMachineModels;
import org.leodreamer.sftcore.client.renderer.LevitationSmelterRenderer;
import org.leodreamer.sftcore.client.renderer.MagneticFieldRenderer;
import org.leodreamer.sftcore.common.machine.multiblock.AdiabaticRefrigeratorMachine;
import org.leodreamer.sftcore.common.machine.multiblock.magnetic.MagneticHallMachine;
import org.leodreamer.sftcore.common.machine.multiblock.optical.OpticalWorkableMachine;
import org.leodreamer.sftcore.common.machine.multiblock.part.AdrStrokeSignalHatchMachine;
import org.leodreamer.sftcore.common.machine.multiblock.part.MagneticControlHatchMachine;
import org.leodreamer.sftcore.common.machine.multiblock.part.OpticalPassthroughHatchMachine;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;
import com.gregtechceu.gtceu.api.multiblock.MultiPredicate;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MachineEntry;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

import static com.gregtechceu.gtceu.api.machine.property.GTMachineModelProperties.IS_FORMED;
import static com.gregtechceu.gtceu.api.machine.property.GTMachineModelProperties.RECIPE_LOGIC_STATUS;
import static com.gregtechceu.gtceu.api.multiblock.Predicates.*;
import static com.gregtechceu.gtceu.api.multiblock.util.RelativeDirection.*;
import static com.gregtechceu.gtceu.common.data.GCYMBlocks.CASING_NONCONDUCTING;
import static com.gregtechceu.gtceu.common.data.GTBlocks.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeModifiers.BATCH_MODE;
import static com.gregtechceu.gtceu.common.data.GTRecipeModifiers.OC_NON_PERFECT;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.DUMMY_RECIPES;
import static org.leodreamer.sftcore.api.machine.pattern.RelativeBlockInfo.orientedBlock;
import static org.leodreamer.sftcore.api.registry.SFTRegistrate.REGISTRATE;
import static org.leodreamer.sftcore.common.data.SFTBlocks.*;
import static org.leodreamer.sftcore.common.data.lang.TooltipEntry.*;
import static org.leodreamer.sftcore.common.data.recipe.SFTRecipeTypes.ADIABATIC_DEMAGNETIZATION_RECIPES;
import static org.leodreamer.sftcore.common.data.recipe.SFTRecipeTypes.LEVITATION_SMELTING_RECIPES;

@DataGenScanned
@SuppressWarnings("unused")
public final class SFTMagneticMachines {

    @Accent(PEACH)
    @RegisterLanguage("Outputs a redstone signal while the poles close (orange), releases it as they open (blue)")
    private static final String SIGNAL = "sftcore.magnetics.stroke";
    @Accent(TEAL)
    @RegisterLanguage("Mount below the center of the 9×9 display on the entrance wall")
    private static final String DISPLAY = "sftcore.magnetics.display";
    @Accent(SKY)
    @RegisterLanguage("Right-click with an empty hand to raise the field, Shift-right-click to lower it")
    private static final String FIELD = "sftcore.magnetics.adjust";
    @Accent(SAND)
    @RegisterLanguage("Use a screwdriver to cycle between automatic, shimming and redstone control")
    private static final String MODE = "sftcore.magnetics.mode";
    @Accent(TEAL)
    @RegisterLanguage("Transmits light straight through a wall in either direction")
    private static final String PASSTHROUGH = "sftcore.magnetics.passthrough";
    @Accent(SKY)
    @RegisterLanguage("The salt column expels heat during magnetization and absorbs it during demagnetization")
    private static final String CYCLE = "sftcore.magnetics.cycle";
    @Accent(SAND)
    @RegisterLanguage("Move each 5×5 pole plate 3 blocks outward from its closed position")
    private static final String POLES = "sftcore.magnetics.poles";
    @Accent(TEAL)
    @RegisterLanguage("Frame each 3×3 pole face with superconducting pole casings and point it toward the chamber")
    public static final String PLATE = "sftcore.magnetics.plate";
    @Accent(LILAC)
    @RegisterLanguage("The center of the roof accepts an optical input port or a tungsten alloy casing")
    private static final String OPTICAL_CAP = "sftcore.magnetics.optical_cap";

    public static final MachineEntry<MachineDefinition> ADR_STROKE_SIGNAL_HATCH = REGISTRATE
        .machine("adr_stroke_signal_hatch", AdrStrokeSignalHatchMachine::new)
        .lang("ADR Stroke Signal Hatch")
        .tier(GTValues.UEV).rotationState(RotationState.ALL)
        .appearanceBlock(CRYOGENIC_CHAMBER_CASING)
        .modelProperty(IS_FORMED, false)
        .modelProperty(AdrStrokeSignalHatchMachine.STROKE, AdrStrokeSignalHatchMachine.Stroke.IDLE)
        .model(MagneticMachineModels.strokeSignal())
        .tooltips(tips -> tips.component(SIGNAL))
        .register();

    public static final MachineEntry<MachineDefinition> MAGNETIC_CONTROL_HATCH = REGISTRATE
        .machine("magnetic_control_hatch", MagneticControlHatchMachine::new)
        .tier(GTValues.UEV).rotationState(RotationState.NON_Y_AXIS)
        .appearanceBlock(SUPERCONDUCTING_POLE_CASING)
        .modelProperty(IS_FORMED, false)
        .modelProperty(MagneticControlHatchMachine.MODE, MagneticControlHatchMachine.Mode.AUTO)
        .modelProperty(MagneticControlHatchMachine.LEVEL, 0)
        .model(MagneticMachineModels.control())
        .dynamicModel(model -> model.addDynamicRenderer(MagneticFieldRenderer::new))
        .tooltips(
            tips -> tips.component(DISPLAY).component(FIELD).component(MODE)
                .entry(LILAC, "Right-click a cell with an empty hand to locate it, click again to clear")
        )
        .register();

    public static final MachineEntry<MachineDefinition> OPTICAL_PASSTHROUGH_HATCH = REGISTRATE
        .machine("optical_passthrough_hatch", OpticalPassthroughHatchMachine::new)
        .tier(GTValues.UEV).rotationState(RotationState.ALL)
        .abilities(PartAbility.PASSTHROUGH_HATCH)
        .appearanceBlock(TUNGSTEN_ALLOY_IMPACT_RESISTANT_CASING)
        .modelProperty(IS_FORMED, false)
        .model(MagneticMachineModels.passthrough())
        .tooltips(tips -> tips.component(PASSTHROUGH))
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> ADIABATIC_DEMAGNETIZATION_REFRIGERATOR = REGISTRATE
        .multiblock("adiabatic_demagnetization_refrigerator", AdiabaticRefrigeratorMachine::new)
        .rotationState(RotationState.NON_Y_AXIS).allowExtendedFacing(false).allowFlip(false)
        .recipeType(ADIABATIC_DEMAGNETIZATION_RECIPES)
        .recipeModifiers(OC_NON_PERFECT, BATCH_MODE)
        .tooltips(
            tips -> tips.component(CYCLE).component(POLES).component(PLATE)
                .entry(PEACH, "Sub-kelvin cycle: close on redstone power, retract when power drops")
                .entry(SKY, "The refrigerator waits for both plates without consuming EU")
        )
        .appearanceBlock(CRYOGENIC_CHAMBER_CASING)
        .partAppearance((controller, part, side) -> {
            // Only the four signal sockets at the ends of the crossbars replace tungsten alloy.
            var width = controller.getFrontFacing().getClockWise().getAxis();
            return Math.abs(part.getBlockPos().get(width) - controller.getBlockPos().get(width)) == 3 ?
                TUNGSTEN_ALLOY_IMPACT_RESISTANT_CASING.getDefaultState() : CRYOGENIC_CHAMBER_CASING.getDefaultState();
        })
        .modelProperty(RECIPE_LOGIC_STATUS, RecipeLogic.Status.IDLE)
        .model(MagneticMachineModels.controller(CRYOGENIC_CHAMBER_CASING))
        .pattern(definition -> {
            // The two 5×5 side recesses remain outside the static structure as the pole plates travel.
            var signal = blocks(ADR_STROKE_SIGNAL_HATCH.getBlock()).setExactLimit(1);
            return MultiblockFileReader.start(definition, LEFT, FRONT, UP)
                .where('@', controller(definition))
                .where(
                    'A', blocks(CRYOGENIC_CHAMBER_CASING.get())
                        .and(autoAbilities(definition.getRecipeTypes()))
                        .and(autoAbilities(true, false, false))
                        .and(signal)
                )
                .where('X', blocks(TUNGSTEN_ALLOY_IMPACT_RESISTANT_CASING.get()).and(signal))
                .where('T', blocks(TUNGSTEN_ALLOY_IMPACT_RESISTANT_CASING.get()))
                .where('C', blocks(CRYOGENIC_CHAMBER_CASING.get()))
                .where('N', blocks(NEUTRONIUM_STABLE_CASING.get()))
                .where('H', blocks(COOLANT_PIPE_CASING.get()))
                .where('R', blocks(CRYOGENIC_RADIATOR_CASING.get()))
                .where('G', blocks(LEVITATION_WINDOW_GLASS.get()))
                .where('S', blocks(PARAMAGNETIC_SALT_CORE.get()))
                .where('#', air())
                .build();
        })
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> CONTAINERLESS_LEVITATION_SMELTER = REGISTRATE
        .multiblock("containerless_levitation_smelter", OpticalWorkableMachine::new)
        .rotationState(RotationState.NON_Y_AXIS).allowExtendedFacing(false).allowFlip(false)
        .recipeType(LEVITATION_SMELTING_RECIPES)
        .recipeModifiers(OC_NON_PERFECT, BATCH_MODE)
        .tooltips(
            tips -> tips.component(OPTICAL_CAP)
                .entry(TEAL, "For gradient recipes, check the focus 3 blocks behind and 3 above the controller")
                .entry(SKY, "With 6 T and no shimming, aim 7 blocks along a horizontal axis from the hall center")
        )
        .appearanceBlock(TUNGSTEN_ALLOY_IMPACT_RESISTANT_CASING)
        .modelProperty(RECIPE_LOGIC_STATUS, RecipeLogic.Status.IDLE)
        .model(MagneticMachineModels.controller(TUNGSTEN_ALLOY_IMPACT_RESISTANT_CASING))
        .dynamicModel(model -> model.addDynamicRenderer(LevitationSmelterRenderer::new))
        .pattern(
            definition -> MultiblockFileReader.start(definition, LEFT, FRONT, UP)
                .where('@', controller(definition))
                .where(
                    'A', blocks(TUNGSTEN_ALLOY_IMPACT_RESISTANT_CASING.get())
                        .and(autoAbilities(definition.getRecipeTypes()))
                        .and(autoAbilities(true, false, false))
                )
                .where(
                    'Q', orientedBlock(SFTOpticalMachines.INPUT_PORT.getBlock(), UP).setPreviewCount(1)
                        .and(blocks(TUNGSTEN_ALLOY_IMPACT_RESISTANT_CASING.get()))
                )
                .where('T', blocks(TUNGSTEN_ALLOY_IMPACT_RESISTANT_CASING.get()))
                .where('N', blocks(NEUTRONIUM_STABLE_CASING.get()))
                .where('L', blocks(LEVITATION_COIL_CASING.get()))
                .where('G', blocks(LEVITATION_WINDOW_GLASS.get()))
                .where('#', air())
                .build()
        )
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> SUPERCONDUCTING_MAGNETIC_HALL = REGISTRATE
        .multiblock("superconducting_magnetic_hall", MagneticHallMachine::new)
        .rotationState(RotationState.NON_Y_AXIS).allowExtendedFacing(false).allowFlip(false)
        .recipeType(DUMMY_RECIPES).noRecipeModifier()
        .tooltips(
            tips -> tips.lore(
                "Mu-metal walls seal out the noise of the world as four superconducting poles energize in near-absolute-zero silence. Step into this pale realm of twelve tesla, and even gravity feels small."
            )
                .entry(SKY, "Liquid helium sustains up to 6 T, sub-kelvin coolant up to 12 T")
                .entry(TEAL, "At 6 T, use 16 mB/t of liquid helium or 1 mB/t of sub-kelvin coolant")
                .entry(SAND, "At 12 T, use 2 mB/t of sub-kelvin coolant and 1 A at UEV with standard windings")
                .entry(TEAL, "Return helium gas through a fluid output hatch")
                .entry(SKY, "Set 0 T for automatic control or use the control hatch for a redstone setpoint")
                .entry(SAND, "Upgrade all eight regulators for precise shimming or all windings to save 25% EU")
                .entry(LILAC, "Mk2 at 12 T with sub-kelvin cooling waives magnetic requirements inside")
                .entry(PEACH, "After expanding the windings, corners and roof, recheck the structure in the controller")
        )
        .appearanceBlock(CASING_TUNGSTENSTEEL_ROBUST)
        .modelProperty(RECIPE_LOGIC_STATUS, RecipeLogic.Status.IDLE)
        .model(MagneticMachineModels.magnetConsole())
        .pattern(
            definition -> ExpandablePattern.fromFiles(
                definition, 2, pattern -> pattern
                    .where('@', controller(definition))
                    .where('A', blocks(CASING_TUNGSTENSTEEL_ROBUST.get()))
                    .where('W', blocks(CASING_STAINLESS_CLEAN.get()))
                    .where('B', blocks(CASING_NONCONDUCTING.get()))
                    .where('D', blocks(BORON_CARBIDE_CASING.get()))
                    .where('E', blocks(CASING_ALUMINIUM_FROSTPROOF.get()))
                    .where('F', blocks(FILTER_CASING.get()))
                    .where('K', blocks(POWER_TRANSMISSION_CASING.get()))
                    .where('L', blocks(MAGNETIC_CONSTRAINT_COIL_UV.get()))
                    .where('O', blocks(FUSION_GLASS.get()))
                    .where('R', blocks(ELECTROMAGNETIC_SHIELDING_GLASS.get()))
                    .where('S', blocks(SUPERCONDUCTING_COIL.get(), MAGNETIC_CONSTRAINT_COIL_UHV.get()))
                    .where('U', blocks(ENERGY_CONTROL_CASING_MK1.get(), ENERGY_CONTROL_CASING_MK2.get()))
                    .where('X', blocks(MU_METAL_SHIELDING_CASING.get()))
                    .where('Y', blocks(ACCELERATOR_PROTECTION_CASING.get()))
                    .where('Z', blocks(CASING_TUNGSTENSTEEL_TURBINE.get()))
                    .where('c', blocks(COOLANT_PIPE_CASING.get()))
                    .where('i', blocks(IMPROVED_SUPERCONDUCTOR_COIL.get()))
                    .where(
                        'h', blocks(CASING_TUNGSTENSTEEL_ROBUST.get())
                            .and(abilities(PartAbility.INPUT_ENERGY).setExactLimit(1))
                            .and(abilities(PartAbility.IMPORT_FLUIDS).setMinGlobalLimited(1, 1))
                            .and(abilities(PartAbility.EXPORT_FLUIDS).setMinGlobalLimited(1, 1))
                            .and(autoAbilities(true, false, false))
                    )
                    .where(
                        'r', blocks(ELECTROMAGNETIC_SHIELDING_GLASS.get())
                            .and(abilities(PartAbility.PASSTHROUGH_HATCH).setPreviewCount(0))
                    )
                    .where(
                        'x', blocks(MU_METAL_SHIELDING_CASING.get())
                            .and(abilities(PartAbility.PASSTHROUGH_HATCH).setPreviewCount(0))
                    )
                    .where('d', orientedBlock(FIELD_DISPLAY_BLOCK.get(), BACK))
                    .where('m', orientedBlock(MAGNETIC_CONTROL_HATCH.getBlock(), BACK))
                    .where('l', door(DoubleBlockHalf.LOWER))
                    .where('u', door(DoubleBlockHalf.UPPER))
            )
        )
        .register();

    private static MultiPredicate door(DoubleBlockHalf half) {
        return builder("ShieldDoor")
            .predicate(
                context -> context.state().is(Blocks.IRON_DOOR) && context.state().getValue(DoorBlock.HALF) == half
            )
            .states(Blocks.IRON_DOOR.defaultBlockState().setValue(DoorBlock.HALF, half))
            .toMultiPredicate();
    }

    private SFTMagneticMachines() {}

    public static void init() {}
}
