package org.leodreamer.sftcore.common.data;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.api.optics.OpticalBand;
import org.leodreamer.sftcore.api.registry.SFTBlockBuilder;
import org.leodreamer.sftcore.client.model.OpticalFiberModel;
import org.leodreamer.sftcore.common.block.*;
import org.leodreamer.sftcore.common.block.OpticalComponentBlock.Profile;
import org.leodreamer.sftcore.common.block.ParamagneticSaltCoreBlock.Phase;
import org.leodreamer.sftcore.common.data.lang.SFTTooltipsBuilder;
import org.leodreamer.sftcore.integration.Integrations;
import org.leodreamer.sftcore.integration.ftbquests.QuestDetectorBlock;
import org.leodreamer.sftcore.integration.mek.PrismaticPipe;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.GTCEuAPI;
import com.gregtechceu.gtceu.api.block.ActiveBlock;
import com.gregtechceu.gtceu.api.block.SimpleCoilType;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MaterialRegistryEntry;
import com.gregtechceu.gtceu.common.block.CoilBlock;
import com.gregtechceu.gtceu.common.data.models.GTModels;
import com.gregtechceu.gtceu.data.recipe.CustomTags;
import com.gregtechceu.gtceu.utils.TagUtil;
import com.gregtechceu.gtceu.utils.lang.FormattingUtil;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.DoubleHighBlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

import com.glodblock.github.extendedae.common.blocks.BlockMascot;
import com.google.common.collect.Maps;
import com.tterrag.registrate.util.entry.BlockEntry;
import com.tterrag.registrate.util.entry.FluidEntry;
import com.tterrag.registrate.util.nullness.NonNullBiConsumer;
import com.tterrag.registrate.util.nullness.NonNullFunction;
import com.tterrag.registrate.util.nullness.NonNullSupplier;
import mekanism.common.util.text.TextUtils;
import net.neoforged.neoforge.client.model.generators.loaders.DynamicFluidContainerModelBuilder;
import net.neoforged.neoforge.common.SoundActions;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

import javax.annotation.ParametersAreNonnullByDefault;

import static com.gregtechceu.gtceu.api.block.property.GTBlockStateProperties.ACTIVE;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.VERTICAL_DIRECTION;
import static org.leodreamer.sftcore.api.registry.SFTRegistrate.REGISTRATE;
import static org.leodreamer.sftcore.common.block.OpticalComponentBlock.Profile.*;
import static org.leodreamer.sftcore.common.data.BlockUtilities.*;
import static org.leodreamer.sftcore.common.data.lang.TooltipEntry.*;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@SuppressWarnings("unused")
public final class SFTBlocks {

    // spotless:off
    public static final BlockEntry<Block>
        MULTI_FUNCTIONAL_CASING = casing("multi_functional_casing", GTO_CREDIT),
        PRECISION_SERVO_CASING = casing("precision_servo_casing"),
        LAMINAR_FLOW_GLASS = glassCasing("laminar_flow_glass", () -> RenderType::cutout, UnaryOperator.identity()),
        CRYOGENIC_INSULATION_CASING = casing("cryogenic_insulation_casing"),
        SINTERED_CATALYST_SUPPORT = casing("sintered_catalyst_support"),
        ZIRCONIA_CERAMIC_CASING = casing("zirconia_ceramic_high_strength_bending_resistance_mechanical_block", GTO_CREDIT),
        CHEMICAL_GRADE_GLASS = glassCasing("chemical_grade_glass", () -> RenderType::translucent, GTO_CREDIT),
        IRIDIUM_CASING = casing("iridium_casing", GTO_CREDIT),
        NEUTRONIUM_STABLE_CASING = casing("neutronium_stable_casing", GTO_CREDIT),
        NAQUADAH_ALLOY_CASING = casing("naquadah_alloy_casing", GTO_CREDIT),
        ALUMINUM_2090_CASING = casing("aluminum_alloy_2090_leather_covered_mechanical_block", GTO_CREDIT),
        STERILE_WATER_CASING = casing("sterile_water_plant_casing", GTO_CREDIT),
        COOLANT_PIPE_CASING = casing("coolant_pip_casing", GTO_CREDIT),
        HIGH_PRESSURE_PIPE_CASING = casing("high_pressure_pipe_casing", GTO_CREDIT),
        PRECISION_PROCESSING_CASING = casing("precision_processing_mechanical_casing", GTO_CREDIT),
        PRESSURE_CONTAINMENT_CASING = casing("pressure_containment_casing", GTO_CREDIT),
        THREE_PROOF_COMPUTER_CASING = casing("three_proof_computer_casing", GTO_CREDIT),
        HEAT_SINK_CASING = casing("heat_sink_casing", GTO_CREDIT),
        GAS_TANK_CASING = casing("high_pressure_gas_storage_tanks_casing", GTO_CREDIT),
        CORROSION_RESISTANT_PIPE_CASING = casing("chemical_corrosion_resistant_pipe_casing", GTO_CREDIT),
        INCONEL_625_PIPE = casing("inconel_625_pipe", GTO_CREDIT),
        HIGH_STRENGTH_SUPPORT_CASING = casing("high_strength_support_mechanical_casing", GTO_CREDIT),
        POWER_TRANSMISSION_CASING = casing("electric_power_transmission_casing", GTO_CREDIT),
        MAGTECH_CASING = casing("magtech_casing", GTO_CREDIT),
        CHEMICAL_DOCKING_FRAME = casing("chemical_docking_frame"),
        LOAD_BEAM = casing("load_beam"),
        LINEAR_MOTOR_STATOR = casing("linear_motor_stator"),
        FIELD_WINDING = casing("field_winding"),
        LINE_SHROUD = casing("line_shroud"),
        DRIVE_GRILLE = casing("drive_grille"),
        BUS_COVER = casing("bus_cover"),
        LIGHT_GUIDE_RAIL = casing("light_guide_rail"),
        INDEXED_CARRIER_TRACK = assemblyCasing("indexed_carrier_track", "_up", "_east"),
        FLIP_CHIP_BONDER = assemblyCasing("flip_chip_bonder", "_down", "_up"),
        OPTICAL_TRUNK = casing("optical_trunk"),
        OPTICAL_ISOLATION_CASING = optical("optical_isolation_casing"),
        LASER_CAVITY_CASING = optical("laser_cavity_casing"),
        CLEANROOM_LITHOGRAPHY_CASING = optical("cleanroom_lithography_casing"),
        OPTICAL_BREADBOARD = optical("optical_breadboard"),
        OPTICAL_FRAME = optical("optical_frame", p -> new TransparentBlock(p.noOcclusion())),
        INDEXED_ASSEMBLY_UNIT = casing("indexed_assembly_unit"),
        FUSION_MAGNET_CASING = casing("fusion_magnet_casing", "Fusion Magnet Casing"),
        FUSION_MAGNET_CASING_MK2 = casing("fusion_magnet_casing_mk2", "Fusion Magnet Casing MK II"),
        FUSION_MAGNET_CASING_MK3 = casing("fusion_magnet_casing_mk3", "Fusion Magnet Casing MK III"),
        FUSION_MONITOR_PANEL = casing("fusion_monitor_panel", "Fusion Monitor Panel"),
        SUPERCONDUCTING_MAGNET = columnCasing("superconducting_magnet", GTO_CREDIT),
        SUPERCRITICAL_TURBINE_CASING = casing("supercritical_turbine_casing", GTO_CREDIT),
        SUPERCONDUCTING_BUSBAR = casing("superconducting_busbar", "Superconducting Busbar"),
        SUPERCONDUCTING_BUSBAR_MK2 = casing("superconducting_busbar_mk2", "Superconducting Busbar MK II"),
        SUPERCONDUCTING_BUSBAR_MK3 = casing("superconducting_busbar_mk3", "Superconducting Busbar MK III"),
        CRYOGENIC_RADIATOR_CASING = casing("cryogenic_radiator_casing", "Cryogenic Radiator Casing"),
        CRYOGENIC_CHAMBER_CASING = magneticCasing("cryogenic_chamber_casing", "Insulated Cryogenic Chamber Casing"),
        SUPERCONDUCTING_POLE_CASING = magneticCasing("superconducting_pole_casing", "Superconducting Magnetic Pole"),
        ACCELERATOR_PROTECTION_CASING = casing("accelerator_protection_casing", GTO_CREDIT),
        MU_METAL_SHIELDING_CASING = muMetalCasing(),
        BORON_CARBIDE_CASING = casing("boron_carbide_casing", GTO_CREDIT),
        ELECTROMAGNETIC_SHIELDING_GLASS = glassCasing("electromagnetic_shielding_glass", () -> RenderType::translucent, GTO_CREDIT),
        ENERGY_CONTROL_CASING_MK1 = energyControlCasing("energy_control_casing_mk1", "Energy Control Casing MK I"),
        ENERGY_CONTROL_CASING_MK2 = energyControlCasing("energy_control_casing_mk2", "Energy Control Casing MK II"),
        EXTREME_STRENGTH_TRITANIUM_CASING = casing("extreme_strength_tritanium_casing", GTL_CREDIT),
        TUNGSTEN_ALLOY_IMPACT_RESISTANT_CASING = casing("tungsten_alloy_impact_resistant_casing", GTO_CREDIT),
        TUNGSTEN_ALLOY_RADIATION_SHIELDING_CASING = casing("tungsten_alloy_radiation_shielding_casing", GTO_CREDIT),
        TUNGSTENSTEEL_IMPACT_ANVIL = columnCasing("tungstensteel_impact_anvil"),
        DUAL_PULSE_DISTRIBUTOR = columnCasing("dual_pulse_distributor"),
        TUNGSTENSTEEL_SHOCKPROOF_GLASS = glassCasing("tungstensteel_shockproof_glass"),
        FOCUSING_CRYSTAL_CONDUIT = glassCasing("focusing_crystal_conduit"),
        PRESSURE_ICE = ice("pressure_ice", "High-Pressure Ice"),
        LINEA_ICE = ice("linea_ice", "Linea Ice"),
        FROZEN_SALT = ice("frozen_salt", "Frozen Salt"),
        BRINE_STRATA = ice("brine_strata", "Brine Strata"),
        ICE_BRECCIA = ice("ice_breccia", "Ice Breccia"),
        OCEAN_FISSURE = terrain("ocean_fissure", "Ocean Fissure", Blocks.PACKED_ICE, 5),
        ICE_SPIRES = planet("ice_spires", "Ice Spires", PlanetClusterBlock::new).register(),
        SALT_BLOOM = planet("salt_bloom", "Salt Bloom", PlanetClusterBlock::new).register(),
        VITRIFIED_BASALT = basalt("vitrified_basalt", "Vitrified Basalt"),
        MELT_CRUST = terrain("melt_crust", "Melt Crust", Blocks.BASALT, 8),
        MANTLE_ORE = basalt("mantle_ore", "Mantle Ore"),
        TWILIGHT_BASALT = basalt("twilight_basalt", "Twilight Basalt"),
        MIDNIGHT_BASALT = basalt("midnight_basalt", "Midnight Basalt"),
        RIMED_BASALT = basalt("rimed_basalt", "Rimed Basalt"),
        POLAR_WATER_ICE = ice("polar_water_ice", "Polar Water Ice"),
        TITANIUM_ALUMINIUM_CASING = space("titanium_aluminium_casing", "Aerospace Titanium-Aluminium Casing"),
        TITANIUM_SPAR = space("titanium_spar", "Dark Titanium Spar"),
        MLI_FOIL = space("mli_foil", "Multilayer Insulating Gold Foil"),
        ORBITAL_TRUSS = space("orbital_truss", "Open-Frame Orbital Truss", p -> new TransparentBlock(p.noOcclusion())),
        STORM_ARMOR = space("storm_armor", "Outpost Radiation Armor"),
        THERMAL_CERAMIC_CASING = space("thermal_ceramic_casing", "Thermal Shock-Resistant Ceramic Casing"),
        OUTPOST_GIRDER = space("outpost_girder", "Reinforced Outpost Girder"),
        SOLAR_LINING = space("solar_lining", "Solar Furnace Refractory Lining"),
        ELECTROMAGNETIC_RAIL = space("electromagnetic_rail", "Electromagnetic Acceleration Rail"),
        ORBITAL_DOCKING_FRAME = space("orbital_docking_frame", "Orbital Docking Frame"),
        ORBITAL_DOCKING_PORT = spacePort("orbital_docking_port", "Orbital Docking Port", 2),
        OUTPOST_DOCKING_FRAME = space("outpost_docking_frame", "Armored Outpost Docking Frame"),
        OUTPOST_DOCKING_PORT = spacePort("outpost_docking_port", "Outpost Docking Port", OUTPOST_GIRDER, 2),
        UPLINK_FRAME = space("uplink_frame", "Orbital Uplink Frame"),
        UPLINK_PORT = spacePort("uplink_port", "Orbital Uplink Port", 3),
        PANORAMA_GLASS = spaceGlass("panorama_glass", "Panoramic Viewport Glass"),
        SHIELDING_GLASS = spaceGlass("shielding_glass", "Shielded Observation Glass"),
        FLIGHT_TANK = space("flight_tank", "Main Propellant Tank Wall"),
        ABLATIVE_TILE = space("ablative_tile", "Ablative Heat Shield Tile"),
        STRAP_BOOSTER = space("strap_booster", "Strap-On Booster"),
        PAYLOAD_FAIRING = space("payload_fairing", "Payload Fairing"),
        ENGINE_BELL = space("engine_bell", "Rocket Engine Bell", EngineBellBlock::new),
        ION_COLLECTOR = space("ion_collector", "Solar Wind Reflective Film", SpacePanelBlock.Collector::new),
        HELIOSTAT = space("heliostat", "Stellar Concentrator Heliostat", SpacePanelBlock.Heliostat::new),
        PHASED_ARRAY = space("phased_array", "Phased Array Transmitter Panel"),
        CORE_DRILL = space("core_drill", "Deep Core Drill Rod"),
        MAGMA_CONDUIT = space("magma_conduit", "Molten Metal Conduit"),
        PULSE_CAPACITOR = space("pulse_capacitor", "Pulse Capacitor Bank"),
        CREW_WINDOW = space("crew_window", "Reentry Capsule Thermal Viewport"),
        OBSERVATION_CONSOLE = spacePanel("observation_console", "Navigation Display"),
        OBSERVATION_CONSOLE_TRACKING = spacePanel("observation_console_tracking", "Tracking Display"),
        OBSERVATION_CONSOLE_PRESSURE = spacePanel("observation_console_pressure", "Pressure Display"),
        OBSERVATION_CONSOLE_POWER = spacePanel("observation_console_power", "Power Display"),
        OBSERVATION_CONSOLE_HEAT = spacePanel("observation_console_heat", "Thermal Display"),
        OBSERVATION_CONSOLE_FLIGHT = space("observation_console_flight", "Flight Display", p -> new SpacePanelBlock.FlightDisplay(p, TITANIUM_SPAR)),
        OBSERVATION_CONSOLE_FIELD = spacePanel("observation_console_field", "Field Display"),
        OBSERVATION_CONSOLE_DEPTH = spacePanel("observation_console_depth", "Depth Display"),
        OBSERVATION_CONSOLE_PHASE = spacePanel("observation_console_phase", "Phase Display"),
        CAPTURE_FIELD = space("capture_field", "Magnetic Capture Field", p -> new TransparentBlock(p.noCollission()));

    public static final BlockEntry<CasingPanelBlock>
        MAGNETIC_POLE_FACE = magneticPanel("magnetic_pole_face", "Magnetic Pole Face", true),
        FIELD_DISPLAY_BLOCK = magneticPanel("field_display_block", "Magnetic Field Display", false,
            tips -> tips.entry(TEAL, "Displays the live field distribution on a 21×21 grid")
                .entry(LILAC, "Right-click a cell empty-handed to read field strength and mark its floor position, click again to clear"));

    public static final BlockEntry<ActiveBlock>
        ANNEALING_HEARTH_BLOCK = optical("annealing_hearth_block", ActiveBlock::new),
        IMPROVED_SUPERCONDUCTOR_COIL = magneticCoil("improved_superconductor_coil", "Improved Superconductor Coil", GTL_CREDIT, false),
        MAGNETIC_CONSTRAINT_COIL_UV = magneticCoil("magnetic_constraint_coil_uv", "UV Magnetic Confinement Coil", GTO_CREDIT, true),
        MAGNETIC_CONSTRAINT_COIL_UHV = magneticCoil("magnetic_constraint_coil_uhv", "UHV Magnetic Confinement Coil", GTO_CREDIT, true),
        HEAT_RADIATOR = activeSpaceBlock("heat_radiator", "High-Temperature Radiator", 7),
        ACCELERATION_COIL = activeSpaceBlock("acceleration_coil", "Superconducting Acceleration Ring", 8),
        ORBITAL_LIGHT = activeSpaceBlock("orbital_light", "Orbital Light Strip", 12),
        OUTPOST_BEACON = activeSpaceBlock("outpost_beacon", "Sealed Amber Outpost Beacon", 12),
        AURORA_LIGHT = activeSpaceBlock("aurora_light", "Aurora Light Strip", 12),
        SOLAR_LIGHT = activeSpaceBlock("solar_light", "Solar Light Strip", 12),
        FLUX_COIL = activeSpaceBlock("flux_coil", "Aurora Flux Winding", 9),
        FURNACE_CORE = activeSpaceBlock("furnace_core", "Incandescent Concentrator Core", 15),
        COLD_FOCUS = activeSpaceBlock("cold_focus", "Coherent Focusing Crystal", 12);

    public static final BlockEntry<OpticalComponentBlock>
        OPTICAL_RAIL_BASE = optical("optical_rail_base", X, Y, Z),
        OPTICAL_QUARTZ_GLASS = litOptical("optical_quartz_glass", PLAIN, FLOW),
        HIGH_REFLECTIVITY_MIRROR = optical("high_reflectivity_mirror", X, XY_NEG, XY_POS, XZ_NEG, XZ_POS, YZ_NEG),
        DICHROIC_SPLITTER_MIRROR = optical("dichroic_splitter_mirror", XZ_POS),
        COLLIMATING_LENS_BLOCK = litOptical("collimating_lens_block", X, Y, Z),
        KINEMATIC_MIRROR_MOUNT = optical("kinematic_mirror_mount", FRONT, LEFT, RIGHT),
        PIEZO_FLEXURE_STAGE = optical("piezo_flexure_stage", FRONT),
        CRYSTAL_OVEN_MOUNT = optical("crystal_oven_mount", BACK, FRONT, LEFT, RIGHT),
        IRIS_DIAPHRAGM = optical("iris_diaphragm", X, Y, Z),
        OBJECTIVE_BARREL = optical("objective_barrel", Y),
        MOTORIZED_FILTER_WHEEL = optical("motorized_filter_wheel", Y),
        COOLED_BEAM_DUMP = optical("cooled_beam_dump", FRONT, LEFT),
        LASER_GAIN_ROD = litOptical("laser_gain_rod", X),
        WAFER_DICING_HEAD = optical("wafer_dicing_head", FRONT),
        WAFER_STAGE = optical("wafer_stage", TILES.toArray(Profile[]::new)),
        INFRARED_FOCUS_RING = opticalRing("infrared_focus_ring"),
        BEAM_HOMOGENIZER = litOptical("beam_homogenizer", GREEN, IR),
        LASER_PUMP_RING = opticalRing("laser_pump_ring");

    public static final BlockEntry<NonlinearCrystalBlock> NONLINEAR_CRYSTAL_BLOCK = optical("nonlinear_crystal_block", NonlinearCrystalBlock::new);

    public static final List<BlockEntry<BondingHeadBlock>> BONDING_HEADS = List.of(
        bondingHead("spin_bonding_head", "Spin Bonding Head I", 1),
        bondingHead("high_energy_bonding_head", "High-Energy Bonding Head II", 2),
        bondingHead("quantum_bonding_head", "Quantum Bonding Head III", 3)
    );

    public static final BlockEntry<PressureAnvilBlock>
        BORON_NITRIDE_ANVIL = pressureAnvil("boron_nitride_anvil", "Cubic Boron Nitride Anvil", 1, 6, 11, 16),
        DIAMOND_ANVIL = pressureAnvil("diamond_anvil", "Polycrystalline Diamond Anvil", 2, 4, 7, 11, 16),
        LONSDALEITE_ANVIL = pressureAnvil("lonsdaleite_anvil", "Lonsdaleite Anvil", 3, 4, 5, 9, 12, 16);

    public static final BlockEntry<CoilBlock>
        COIL_TUNGSTEN_RHENIUM = heatingCoil("tungsten_rhenium", SFTMaterials.TUNGSTEN_RHENIUM, 12_600, 16, 16, 8),
        COIL_STARWEAVE_CERMET = heatingCoil("hafnium_diboride", SFTMaterials.STARWEAVE_CERMET, 14_400, 32, 16, 9);
    // spotless:on

    public static final BlockEntry<AirlockBlock> AIRLOCK_DOOR = REGISTRATE
        .block("airlock_door", AirlockBlock::new)
        .lang("Airlock Door")
        .machineProperties(() -> Blocks.IRON_DOOR)
        .tag(BlockTags.DOORS)
        .loot((table, block) -> table.add(block, table.createDoorTable(block)))
        .blockstate(
            (ctx, provider) -> provider.doorBlockWithRenderType(
                ctx.getEntry(), SFTCore.id("block/space/airlock_door_bottom"),
                SFTCore.id("block/space/airlock_door_top"), "minecraft:cutout"
            )
        )
        .item(DoubleHighBlockItem::new)
        .tag(ItemTags.DOORS)
        .model(NonNullBiConsumer.noop())
        .build()
        .register();

    public static final BlockEntry<Block> DEEP_ICE = planet("deep_ice", "Deep Ice", TransparentBlock::new)
        .initialProperties(() -> Blocks.GLASS)
        .properties(p -> p.mapColor(MapColor.ICE).friction(0.98F).strength(1.5F).requiresCorrectToolForDrops())
        .tag(BlockTags.MINEABLE_WITH_PICKAXE).register();

    public static final BlockEntry<Block> SCORCHED_REGOLITH = planet(
        "scorched_regolith", "Scorched Regolith", Block::new
    )
        .initialProperties(() -> Blocks.GRAVEL).tag(BlockTags.MINEABLE_WITH_SHOVEL).register();

    public static final BlockEntry<Block> TIE_LOCK = REGISTRATE
        .block("tie_lock", Block::new)
        .lang("Tie Rod Lock")
        .machineProperties()
        .simpleItem()
        .blockstate(
            (ctx, provider) -> provider.simpleBlock(
                ctx.getEntry(), provider.models().cubeColumn(
                    ctx.getName(), CASING_TEXTURES.apply(ctx.getName()), CASING_TEXTURES.apply("tie_end")
                )
            )
        )
        .register();

    public static final BlockEntry<TieRodBlock> TIE_ROD = REGISTRATE
        .block("tie_rod", TieRodBlock::new)
        .lang("Prestressed Tie Rod")
        .machineProperties()
        .simpleItem()
        .blockstate((ctx, provider) -> {
            var side = CASING_TEXTURES.apply(ctx.getName());
            var model = provider.models().withExistingParent(ctx.getName(), "block/block")
                .texture("particle", side).texture("side", side).texture("end", CASING_TEXTURES.apply("tie_end"));
            model.element().from(2, 0, 2).to(14, 16, 14).allFaces(
                (dir, face) -> face.texture(dir.getAxis().isVertical() ? "#end" : "#side")
            );
            provider.simpleBlock(ctx.getEntry(), model);
        })
        .register();

    public static final BlockEntry<Block> LEVITATION_COIL_CASING = REGISTRATE
        .block("levitation_coil_casing", Block::new)
        .lang("Levitation Focusing Coil")
        .machineProperties()
        .simpleItem()
        .blockstate((ctx, provider) -> {
            var side = MAGNETIC_TEXTURES.apply(ctx.getName());
            provider.simpleBlock(
                ctx.getEntry(), provider.models().cubeColumn(ctx.getName(), side, side.withSuffix("_end"))
            );
        })
        .register();

    public static final BlockEntry<Block> LEVITATION_WINDOW_GLASS = REGISTRATE
        .<Block>block("levitation_window_glass", TransparentBlock::new)
        .lang("Heat-Resistant Quartz Observation Window")
        .machineProperties(() -> Blocks.GLASS)
        .simpleItem()
        .blockstate(
            (ctx, provider) -> provider.simpleBlock(
                ctx.getEntry(), provider.models().cubeAll(ctx.getName(), MAGNETIC_TEXTURES.apply(ctx.getName()))
                    .renderType("minecraft:translucent")
            )
        )
        .register();

    public static final BlockEntry<ParamagneticSaltCoreBlock> PARAMAGNETIC_SALT_CORE = REGISTRATE
        .block("paramagnetic_salt_core", ParamagneticSaltCoreBlock::new)
        .machineProperties()
        .simpleItem()
        .blockstate((ctx, provider) -> {
            var variants = provider.getVariantBuilder(ctx.getEntry());
            for (var phase : Phase.values()) {
                String name = ctx.getName() + (phase == Phase.IDLE ? "" : "_" + phase.getSerializedName());
                var side = MAGNETIC_TEXTURES.apply(name);
                var model = provider.models().withExistingParent(name, "block/block")
                    .renderType("minecraft:translucent")
                    .texture("particle", side).texture("side", side).texture("end", side.withSuffix("_end"));
                model.element().allFaces(
                    (dir, face) -> face.cullface(dir).texture(dir.getAxis().isVertical() ? "#end" : "#side")
                );
                if (phase != Phase.IDLE) {
                    model.texture("glow", side.withSuffix("_emissive"));
                    var glow = model.element().from(-0.01f, -0.01f, -0.01f).to(16.01f, 16.01f, 16.01f)
                        .shade(false).emissivity(15, 15).ao(false);
                    for (var dir : Direction.Plane.HORIZONTAL) {
                        glow.face(dir).texture("#glow").cullface(dir).uvs(0, 0, 16, 16);
                    }
                }
                variants.partialState().with(ParamagneticSaltCoreBlock.PHASE, phase).modelForState()
                    .modelFile(model).addModel();
            }
        })
        .register();

    public static final BlockEntry<BlockMascot> DEEPSEEK_DOLL = REGISTRATE
        .block("deepseek_doll", properties -> new BlockMascot())
        .lang("DeepSeek Fish")
        .tooltips(tips -> tips.rainbow("I'm just eating plain rice!"))
        .blockstate(
            (ctx, provider) -> provider.horizontalBlock(
                ctx.getEntry(), provider.models().getExistingFile(BLOCK_TEXTURES.apply(ctx.getName()))
            )
        )
        .register();

    public static final BlockEntry<QuestDetectorBlock> ME_QUEST_DETECTOR = REGISTRATE
        .block("me_quest_detector", QuestDetectorBlock::new)
        .lang("ME Quest Detector")
        .tooltips(
            tips -> tips
                .intro("Checks ME storage and intermediate crafting results for your team")
                .entry(TEAL, "Only unlocked, non-consuming tasks count, and amounts do not accumulate")
                .entry(SKY, "Any amount of the matching fluid counts for bucket tasks")
                .entry(ROSE, "Only one detector can be installed per ME network")
                .entry(SAND, "Right-click with an empty hand: Check the bound team")
                .textureComeFrom(Integrations.AE2_QUEST_DETECTOR_NAME)
        )
        .initialProperties(() -> Blocks.IRON_BLOCK)
        .blockstate((ctx, provider) -> {
            var name = ctx.getName();
            var texture = BLOCK_TEXTURES.apply("me_quests_detector");
            var models = provider.models();
            var off = models.cubeBottomTop(name, texture.withSuffix("_side"), texture.withSuffix("_bottom"), texture);
            var on = models.cubeBottomTop(
                name + "_on", texture.withSuffix("_on_side"), texture.withSuffix("_on_bottom"),
                texture.withSuffix("_on_top")
            );
            provider.getVariantBuilder(ctx.getEntry())
                .partialState().with(LIT, false).modelForState().modelFile(off).addModel()
                .partialState().with(LIT, true).modelForState().modelFile(on).addModel();
        })
        .tag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WRENCH, Tags.Blocks.RELOCATION_NOT_SUPPORTED)
        .register();

    public static final BlockEntry<VoidPortalBlock> VOID_PORTAL = REGISTRATE
        .block("void_portal", VoidPortalBlock::new)
        .tooltips(
            tips -> tips
                .intro("Right-click to enter your personal dimension. Choose a platform on first use")
                .entry(TEAL, "The portal belongs to whoever places it. One dimension per player, open to visitors")
                .tip("Owner: sneak and right-click with an empty hand to set the sky and daylight")
                .tip("Use a portal inside to return to your entrance")
        )
        .initialProperties(() -> Blocks.OBSIDIAN)
        .tag(BlockTags.MINEABLE_WITH_PICKAXE)
        .register();

    public static final BlockEntry<PrismaticPipe> PRISMATIC_MECHANICAL_PIPE = REGISTRATE
        .block("prismatic_mechanical_pipe", properties -> new PrismaticPipe())
        .tooltips(PrismaticPipe.PipeItem::new, tips -> {
            String rate = TextUtils.format(PrismaticPipe.RATE);
            return tips.entry(TEAL, "Transfer capacity: %s mB/t", rate)
                .entry(SKY, "Pump rate: %s mB/t", rate);
        })
        .blockstate(
            (ctx, provider) -> provider.simpleBlock(
                ctx.getEntry(), provider.models().getExistingFile(BLOCK_TEXTURES.apply(ctx.getName()))
            )
        )
        .tag(BlockTags.MINEABLE_WITH_PICKAXE, Tags.Blocks.RELOCATION_NOT_SUPPORTED)
        .register();

    public static final BlockEntry<Block> COUNTERFLOW_HEAT_EXCHANGER = REGISTRATE
        .block("counterflow_heat_exchanger", Block::new)
        .machineProperties()
        .simpleItem()
        .addLayer(() -> RenderType::solid)
        .blockstate((ctx, provider) -> {
            var face = CASING_TEXTURES.apply(ctx.getName());
            var end = face.withSuffix("_end");
            var model = provider.models().cube(
                ctx.getName(), end, end, face.withSuffix("_north"), face,
                face.withSuffix("_east"), face.withSuffix("_west")
            ).texture("particle", face);
            provider.simpleBlock(ctx.getEntry(), model);
        })
        .register();

    public static final BlockEntry<ChemicalPanelBlock> CHEMICAL_DOCKING_PORT = REGISTRATE
        .block("chemical_docking_port", ChemicalPanelBlock::new)
        .tooltips(
            tips -> tips
                .tip("Align the two 3×3 docking faces directly against each other")
                .textureComeFrom(Integrations.GTO_NAME)
        )
        .initialProperties(() -> Blocks.IRON_BLOCK)
        .blockstate((ctx, provider) -> {
            var casing = CASING_TEXTURES.apply(NAQUADAH_ALLOY_CASING.getId().getPath());
            provider.horizontalBlock(
                ctx.getEntry(), provider.models()
                    .orientable(ctx.getName(), casing, CASING_TEXTURES.apply(ctx.getName()), casing)
            );
        })
        .tag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WRENCH)
        .register();

    public static final BlockEntry<ChemicalPanelBlock.Display> CHEMICAL_DISPLAY = REGISTRATE
        .block("chemical_display", ChemicalPanelBlock.Display::new)
        .simpleItem()
        .initialProperties(() -> Blocks.IRON_BLOCK)
        .properties(p -> p.lightLevel(state -> state.getValue(LIT) ? 8 : 0))
        .blockstate((ctx, provider) -> {
            var casing = CASING_TEXTURES.apply(THREE_PROOF_COMPUTER_CASING.getId().getPath());
            provider.horizontalBlock(ctx.getEntry(), state -> {
                int panel = state.getValue(ChemicalPanelBlock.Display.PANEL);
                boolean lit = state.getValue(LIT);
                String variant = ChemicalPanelBlock.Display.textureSuffix(panel, lit);
                String model = ctx.getName() + (panel == 0 && !lit ? "" : variant);
                return provider.models()
                    .orientable(model, casing, CASING_TEXTURES.apply(ctx.getName() + variant), casing);
            });
        })
        .tag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WRENCH)
        .register();

    public static final Map<OpticalBand, BlockEntry<TunedCrystalBlock>> TUNED_CRYSTALS = Arrays
        .stream(OpticalBand.values())
        .collect(Maps.toImmutableEnumMap(band -> band, band -> {
            String name = band.name().toLowerCase(Locale.ROOT) + "_nonlinear_crystal_block";
            return REGISTRATE.block(name, p -> new TunedCrystalBlock(p, band))
                .lang(band.name() + " Nonlinear Crystal Block")
                .machineProperties()
                .addLayer(() -> RenderType::translucent)
                .exBlockstate(GTModels.cubeAllModel(SFTCore.id("block/optical/" + name)))
                .simpleItem()
                .register();
        }));

    public static final BlockEntry<OpticalFiberBlock> OPTICAL_FIBER_PIPE = REGISTRATE
        .block("optical_fiber_pipe", OpticalFiberBlock::new)
        .tooltips(
            tips -> tips.component(OpticalFiberBlock.RANGE_HINT, OpticalBand.IR.maxRange())
                .component(OpticalFiberBlock.WINDOW_HINT)
        )
        .machineProperties()
        .properties(BlockBehaviour.Properties::noOcclusion)
        .blockstate(OpticalFiberModel::generate)
        .register();

    public static final FluidEntry<BaseFlowingFluid.Flowing> LIQUID_NITROGEN = SFTCore.REGISTRATE
        .fluid(
            "liquid_nitrogen", SFTCore.id("block/planet/liquid_nitrogen_still"),
            SFTCore.id("block/planet/liquid_nitrogen_flow")
        )
        .properties(
            p -> p.temperature(77).density(808).lightLevel(6).canConvertToSource(false)
                .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
                .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY)
        )
        .renderType(() -> RenderType::translucent)
        .tag(TagUtil.createFluidTag("liquid_nitrogen"))
        .source(BaseFlowingFluid.Source::new)
        .bucket()
        .tag(Tags.Items.BUCKETS)
        .model(
            (ctx, provider) -> provider
                .withExistingParent(ctx.getName(), ResourceLocation.parse("neoforge:item/bucket"))
                .customLoader(DynamicFluidContainerModelBuilder::begin)
                .fluid(ctx.getEntry().content)
        )
        .build()
        .register();

    public static void init() {}
}

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
final class BlockUtilities {

    static final Function<String, ResourceLocation> BLOCK_TEXTURES = texture("");
    static final Function<String, ResourceLocation> CASING_TEXTURES = texture("casings");
    static final Function<String, ResourceLocation> MAGNETIC_TEXTURES = texture("magnetic");

    static final UnaryOperator<SFTTooltipsBuilder> GTO_CREDIT = tips -> tips
        .textureComeFrom(Integrations.GTO_NAME);
    static final UnaryOperator<SFTTooltipsBuilder> GTL_CREDIT = tips -> tips
        .textureComeFrom(Integrations.GTL_NAME);

    private BlockUtilities() {}

    private static Function<String, ResourceLocation> texture(String prefix) {
        String path = prefix.isEmpty() ? "block/" : "block/" + prefix + "/";
        return name -> SFTCore.id(path + name);
    }

    static BlockEntry<Block> casing(String name) {
        return casing(name, UnaryOperator.identity());
    }

    static BlockEntry<Block> casing(String name, String label) {
        return casing(
            REGISTRATE.block(name, Block::new).lang(label), () -> Blocks.IRON_BLOCK,
            () -> RenderType::solid, UnaryOperator.identity()
        );
    }

    static BlockEntry<Block> casing(
        String name, UnaryOperator<SFTTooltipsBuilder> tooltips
    ) {
        return casing(
            REGISTRATE.block(name, Block::new), () -> Blocks.IRON_BLOCK, () -> RenderType::solid, tooltips
        );
    }

    static BlockEntry<Block> casing(
        SFTBlockBuilder<Block> builder,
        NonNullSupplier<? extends Block> properties,
        Supplier<Supplier<RenderType>> type,
        UnaryOperator<SFTTooltipsBuilder> tooltips
    ) {
        return builder
            .tooltips(tooltips)
            .machineProperties(properties)
            .addLayer(type)
            .exBlockstate(GTModels.cubeAllModel(CASING_TEXTURES.apply(builder.getName())))
            .register();
    }

    static BlockEntry<Block> glassCasing(String name) {
        return glassCasing(name, () -> RenderType::translucent, UnaryOperator.identity());
    }

    static BlockEntry<Block> glassCasing(
        String name, Supplier<Supplier<RenderType>> type, UnaryOperator<SFTTooltipsBuilder> tooltips
    ) {
        return casing(
            REGISTRATE.block(name, TransparentBlock::new), () -> Blocks.GLASS, type, tooltips
        );
    }

    static BlockEntry<Block> columnCasing(String name) {
        return columnCasing(name, UnaryOperator.identity());
    }

    static BlockEntry<Block> columnCasing(String name, UnaryOperator<SFTTooltipsBuilder> tooltips) {
        return REGISTRATE.block(name, Block::new)
            .tooltips(tooltips)
            .machineProperties()
            .blockstate((ctx, provider) -> {
                var face = CASING_TEXTURES.apply(ctx.getName());
                provider.simpleBlock(
                    ctx.getEntry(), provider.models().cubeColumn(ctx.getName(), face, face.withSuffix("_end"))
                );
            })
            .register();
    }

    static BlockEntry<CoilBlock> heatingCoil(
        String name, MaterialRegistryEntry material, int temperature, int level, int energyDiscount, int tier
    ) {
        var coil = new SimpleCoilType(
            name, temperature, level, energyDiscount, tier, material, CASING_TEXTURES.apply("machine_coil_" + name)
        );
        var block = REGISTRATE.block(name + "_coil_block", properties -> new CoilBlock(properties, coil))
            .lang(FormattingUtil.toEnglishName(material.getName()) + " Coil Block")
            .machineProperties()
            .addLayer(() -> RenderType::cutoutMipped)
            .blockstate(GTModels.createCoilModel(coil))
            .simpleItem()
            .register();
        GTCEuAPI.HEATING_COILS.put(coil, block);
        return block;
    }

    static BlockEntry<Block> assemblyCasing(String name, String bottom, String side) {
        return REGISTRATE.block(name, Block::new)
            .machineProperties()
            .simpleItem()
            .blockstate((ctx, provider) -> {
                var face = CASING_TEXTURES.apply(name);
                var end = face.withSuffix("_north");
                var edge = face.withSuffix(side);
                var model = provider.models().cube(
                    name, face.withSuffix(bottom), face.withSuffix("_up"), end, end, edge, edge
                ).texture("particle", end);
                provider.simpleBlock(ctx.getEntry(), model);
            })
            .register();
    }

    static BlockEntry<BondingHeadBlock> bondingHead(String name, String label, int tier) {
        return REGISTRATE.block(name, p -> new BondingHeadBlock(p, tier))
            .lang(label)
            .machineProperties()
            .addLayer(() -> RenderType::cutoutMipped)
            .simpleItem()
            .blockstate((ctx, provider) -> {
                var path = CASING_TEXTURES.apply(name + "/");
                var idle = provider.models().cubeBottomTop(
                    name, path.withSuffix("side"), path.withSuffix("bottom"), path.withSuffix("top")
                );
                var active = provider.models()
                    .withExistingParent(name + "_active", GTCEu.id("block/cube_2_layer/bottom_top"));
                for (var face : List.of("side", "bottom", "top")) {
                    active.texture("bot_" + face, path.withSuffix(face + "_active"))
                        .texture("top_" + face, path.withSuffix(face + "_active_emissive"));
                }
                provider.getVariantBuilder(ctx.getEntry())
                    .partialState().with(ACTIVE, false).modelForState().modelFile(idle).addModel()
                    .partialState().with(ACTIVE, true).modelForState().modelFile(active).addModel();
            })
            .register();
    }

    static BlockEntry<PressureAnvilBlock> pressureAnvil(String name, String label, int tier, int... heights) {
        return REGISTRATE.block(name, p -> new PressureAnvilBlock(p, tier, heights))
            .lang(label)
            .machineProperties()
            .simpleItem()
            .blockstate((ctx, provider) -> {
                var block = ctx.getEntry();
                var side = CASING_TEXTURES.apply(name);
                var model = provider.models().withExistingParent(name, "block/block")
                    .texture("particle", side).texture("side", side).texture("end", side.withSuffix("_end"));
                for (int i = 0; i < block.steps(); i++) {
                    var step = model.element().from(i, block.height(i), i)
                        .to(16 - i, block.height(i + 1), 16 - i);
                    if (i >= 2) {
                        step.shade(false).emissivity(15, 15).ao(false);
                    }
                    for (var face : Direction.Plane.HORIZONTAL) {
                        step.face(face).texture("#side");
                    }
                    step.face(Direction.UP).texture("#end");
                    if (i == 0) {
                        step.face(Direction.DOWN).texture("#end").cullface(Direction.DOWN);
                    }
                }
                provider.getVariantBuilder(block)
                    .partialState().with(VERTICAL_DIRECTION, Direction.UP).modelForState().modelFile(model).addModel()
                    .partialState().with(VERTICAL_DIRECTION, Direction.DOWN).modelForState()
                    .modelFile(model).rotationX(180).addModel();
            })
            .register();
    }

    static BlockEntry<Block> optical(String name) {
        return optical(name, Block::new);
    }

    static BlockEntry<OpticalComponentBlock> optical(String name, Profile... profiles) {
        return optical(name, p -> OpticalComponentBlock.create(p, false, profiles));
    }

    static BlockEntry<OpticalComponentBlock> litOptical(String name, Profile... profiles) {
        return optical(name, p -> OpticalComponentBlock.create(p, true, profiles));
    }

    static BlockEntry<OpticalComponentBlock> opticalRing(String name) {
        return litOptical(name, TILES.stream().filter(tile -> tile != TILE_4).toArray(Profile[]::new));
    }

    static <B extends Block> BlockEntry<B> optical(String name, NonNullFunction<BlockBehaviour.Properties, B> factory) {
        return REGISTRATE.block(name, factory)
            .machineProperties()
            .simpleItem()
            .blockstate(
                (ctx, provider) -> provider.models().withExistingParent(name, ctx.getId().withPrefix("block/optical/"))
            )
            .register();
    }

    static BlockEntry<Block> magneticCasing(String name, String label) {
        return REGISTRATE.block(name, Block::new)
            .lang(label)
            .machineProperties()
            .simpleItem()
            .exBlockstate(GTModels.cubeAllModel(MAGNETIC_TEXTURES.apply(name)))
            .register();
    }

    static BlockEntry<Block> muMetalCasing() {
        return REGISTRATE.block("mu_metal_shielding_casing", Block::new)
            .lang("Mu-Metal Shielding Casing")
            .tooltips(GTO_CREDIT)
            .machineProperties()
            .blockstate((ctx, provider) -> {
                var texture = CASING_TEXTURES.apply(SFTBlocks.ACCELERATOR_PROTECTION_CASING.getId().getPath());
                var model = provider.models().withExistingParent(ctx.getName(), "block/block")
                    .texture("particle", texture);
                model.element().cube("#particle").color(0xFF8FBCC9);
                provider.simpleBlock(ctx.getEntry(), model);
            })
            .register();
    }

    static BlockEntry<Block> energyControlCasing(String name, String label) {
        return REGISTRATE.block(name, Block::new)
            .lang(label)
            .tooltips(GTO_CREDIT)
            .machineProperties()
            .addLayer(() -> RenderType::cutoutMipped)
            .blockstate((ctx, provider) -> {
                var side = CASING_TEXTURES.apply(name);
                var model = provider.models().withExistingParent(name, "block/block")
                    .texture("particle", side).texture("end", side.withSuffix("_end"))
                    .texture("glow", side.withSuffix("_bloom"));
                model.element().cube("#particle").face(Direction.UP).texture("#end").end()
                    .face(Direction.DOWN).texture("#end");
                var glow = model.element().shade(false).emissivity(15, 15).ao(false);
                for (var dir : Direction.Plane.HORIZONTAL) {
                    glow.face(dir).texture("#glow").cullface(dir);
                }
                provider.simpleBlock(ctx.getEntry(), model);
            })
            .register();
    }

    static BlockEntry<ActiveBlock> magneticCoil(
        String name, String label, UnaryOperator<SFTTooltipsBuilder> credit, boolean overlay
    ) {
        return REGISTRATE.block(name, ActiveBlock::new)
            .lang(label)
            .tooltips(credit)
            .machineProperties()
            .addLayer(() -> RenderType::cutoutMipped)
            .blockstate((ctx, provider) -> {
                var side = CASING_TEXTURES.apply(name);
                var idle = provider.models().cubeAll(name, side);
                // The confinement coils have a separate light mask. The support ring has a full active texture.
                var active = provider.models().withExistingParent(
                    name + "_active", overlay ? GTCEu.id("block/cube_2_layer/all") : provider.mcLoc("block/block")
                );
                if (overlay) {
                    active.texture("bot_all", side).texture("top_all", side.withSuffix("_bloom"));
                } else {
                    active.texture("particle", side.withSuffix("_active"));
                    active.element().cube("#particle").shade(false).emissivity(15, 15).ao(false);
                }
                provider.getVariantBuilder(ctx.getEntry())
                    .partialState().with(ACTIVE, false).modelForState().modelFile(idle).addModel()
                    .partialState().with(ACTIVE, true).modelForState().modelFile(active).addModel();
            })
            .register();
    }

    static BlockEntry<CasingPanelBlock> magneticPanel(String name, String label, boolean emissive) {
        return magneticPanel(name, label, emissive, null);
    }

    static BlockEntry<CasingPanelBlock> magneticPanel(
        String name, String label, boolean emissive, @Nullable UnaryOperator<SFTTooltipsBuilder> tips
    ) {
        var builder = REGISTRATE.block(name, p -> new CasingPanelBlock(p, SFTBlocks.SUPERCONDUCTING_POLE_CASING))
            .lang(label)
            .machineProperties();
        if (tips != null) {
            builder.tooltips(tips);
        } else {
            builder.simpleItem();
        }
        return builder
            .blockstate((ctx, provider) -> {
                var casing = MAGNETIC_TEXTURES.apply(SFTBlocks.SUPERCONDUCTING_POLE_CASING.getId().getPath());
                var front = MAGNETIC_TEXTURES.apply(name);
                var model = provider.models().withExistingParent(name, "block/block")
                    .texture("particle", casing).texture("side", casing).texture("front", front);
                model.element().cube("#side").face(Direction.NORTH).texture("#front");
                if (emissive) {
                    model.renderType("minecraft:cutout").texture("glow", front.withSuffix("_emissive"));
                    model.element().from(0, 0, -0.01f).to(16, 16, 15.99f)
                        .shade(false).emissivity(15, 15).ao(false)
                        .face(Direction.NORTH).texture("#glow").cullface(Direction.NORTH).uvs(0, 0, 16, 16);
                }
                provider.horizontalBlock(ctx.getEntry(), model);
            })
            .register();
    }

    static BlockEntry<Block> ice(String id, String name) {
        return terrain(id, name, Blocks.PACKED_ICE, 0);
    }

    static BlockEntry<Block> basalt(String id, String name) {
        return terrain(id, name, Blocks.BASALT, 0);
    }

    static BlockEntry<Block> terrain(String id, String name, Block base, int light) {
        return planet(id, name, Block::new)
            .initialProperties(() -> base)
            .properties(p -> p.requiresCorrectToolForDrops().lightLevel(state -> light))
            .tag(BlockTags.MINEABLE_WITH_PICKAXE)
            .register();
    }

    static SFTBlockBuilder<Block> planet(
        String id, String name, NonNullFunction<BlockBehaviour.Properties, Block> factory
    ) {
        return authoredBlock("planet/" + id, name, factory);
    }

    static BlockEntry<Block> space(String id, String name) {
        return space(id, name, Block::new);
    }

    static BlockEntry<Block> spacePanel(String id, String name) {
        return space(id, name, p -> new SpacePanelBlock.Display(p, SFTBlocks.TITANIUM_SPAR));
    }

    static BlockEntry<Block> spacePort(String id, String name, int inset) {
        return spacePort(id, name, SFTBlocks.TITANIUM_SPAR, inset);
    }

    static BlockEntry<Block> spacePort(String id, String name, BlockEntry<Block> girder, int inset) {
        return space(id, name, p -> new SpacePanelBlock.Port(p, girder, inset));
    }

    static BlockEntry<Block> spaceGlass(String id, String name) {
        return BlockUtilities.<Block>authoredBlock(id, name, TransparentBlock::new)
            .machineProperties(() -> Blocks.GLASS)
            .register();
    }

    static BlockEntry<ActiveBlock> activeSpaceBlock(String id, String name, int light) {
        return space(id, name, p -> new ActiveBlock(p.lightLevel(state -> state.getValue(ACTIVE) ? light : 0)));
    }

    static <B extends Block> BlockEntry<B> space(
        String id, String name, NonNullFunction<BlockBehaviour.Properties, B> factory
    ) {
        return authoredBlock(id, name, factory).machineProperties().register();
    }

    private static <B extends Block> SFTBlockBuilder<B> authoredBlock(
        String id, String name, NonNullFunction<BlockBehaviour.Properties, B> factory
    ) {
        // Preserve the supplied blockstates and models, including their render types and emissive layers.
        var builder = REGISTRATE.block(id, factory).lang(name);
        builder.blockstate(NonNullBiConsumer.noop()).item().model(NonNullBiConsumer.noop()).build();
        return builder;
    }
}
