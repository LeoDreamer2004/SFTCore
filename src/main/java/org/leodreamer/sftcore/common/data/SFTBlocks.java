package org.leodreamer.sftcore.common.data;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.api.optics.OpticalBand;
import org.leodreamer.sftcore.api.registry.SFTBlockBuilder;
import org.leodreamer.sftcore.client.model.OpticalFiberModel;
import org.leodreamer.sftcore.common.block.*;
import org.leodreamer.sftcore.common.block.OpticalComponentBlock.Profile;
import org.leodreamer.sftcore.common.data.lang.SFTTooltipsBuilder;
import org.leodreamer.sftcore.integration.Integrations;
import org.leodreamer.sftcore.integration.ftbquests.QuestDetectorBlock;
import org.leodreamer.sftcore.integration.mek.PrismaticPipe;

import com.gregtechceu.gtceu.api.GTCEuAPI;
import com.gregtechceu.gtceu.api.block.ActiveBlock;
import com.gregtechceu.gtceu.api.block.SimpleCoilType;
import com.gregtechceu.gtceu.common.block.CoilBlock;
import com.gregtechceu.gtceu.common.data.models.GTModels;
import com.gregtechceu.gtceu.data.recipe.CustomTags;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

import com.glodblock.github.extendedae.common.blocks.BlockMascot;
import com.tterrag.registrate.util.entry.BlockEntry;
import com.tterrag.registrate.util.nullness.NonNullFunction;
import com.tterrag.registrate.util.nullness.NonNullSupplier;
import mekanism.common.util.text.TextUtils;
import net.neoforged.neoforge.common.Tags;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

import javax.annotation.ParametersAreNonnullByDefault;

import static net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT;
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
        IMPROVED_SUPERCONDUCTOR_COIL = casing("improved_superconductor_coil", GTL_CREDIT),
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
        OPTICAL_RAIL_BASE = optical("optical_rail_base", X, Y, Z),
        ANNEALING_HEARTH_BLOCK = litOptical("annealing_hearth_block"),
        OPTICAL_QUARTZ_GLASS = litOptical("optical_quartz_glass", PLAIN, FLOW),
        HIGH_REFLECTIVITY_MIRROR = optical("high_reflectivity_mirror", X, XY_NEG, XY_POS, XZ_NEG, XZ_POS, YZ_NEG),
        DICHROIC_SPLITTER_MIRROR = optical("dichroic_splitter_mirror", XZ_POS),
        COLLIMATING_LENS_BLOCK = litOptical("collimating_lens_block", X, Y, Z),
        NONLINEAR_CRYSTAL_BLOCK = optical("nonlinear_crystal_block", NonlinearCrystalBlock::new),
        LASER_PUMP_RING = litOptical("laser_pump_ring", TILE_0, TILE_1, TILE_2, TILE_3, TILE_5, TILE_6, TILE_7, TILE_8),
        OPTICAL_BREADBOARD = optical("optical_breadboard"),
        OPTICAL_FRAME = optical("optical_frame", p -> new TransparentBlock(p.noOcclusion())),
        KINEMATIC_MIRROR_MOUNT = optical("kinematic_mirror_mount", FRONT, LEFT, RIGHT),
        PIEZO_FLEXURE_STAGE = optical("piezo_flexure_stage", FRONT),
        CRYSTAL_OVEN_MOUNT = optical("crystal_oven_mount", BACK, FRONT, LEFT, RIGHT),
        IRIS_DIAPHRAGM = optical("iris_diaphragm", X, Y, Z),
        OBJECTIVE_BARREL = optical("objective_barrel", Y),
        MOTORIZED_FILTER_WHEEL = optical("motorized_filter_wheel", Y),
        COOLED_BEAM_DUMP = optical("cooled_beam_dump", FRONT, LEFT),
        LASER_GAIN_ROD = litOptical("laser_gain_rod", X),
        WAFER_STAGE = optical("wafer_stage", TILE_0, TILE_1, TILE_2, TILE_3, TILE_4, TILE_5, TILE_6, TILE_7, TILE_8),
        INFRARED_FOCUS_RING = litOptical("infrared_focus_ring", TILE_0, TILE_1, TILE_2, TILE_3, TILE_5, TILE_6, TILE_7, TILE_8),
        BEAM_HOMOGENIZER = litOptical("beam_homogenizer", GREEN, IR),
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
        EXTREME_STRENGTH_TRITANIUM_CASING = casing("extreme_strength_tritanium_casing", GTL_CREDIT),
        TUNGSTEN_ALLOY_IMPACT_RESISTANT_CASING = casing("tungsten_alloy_impact_resistant_casing", GTO_CREDIT),
        TUNGSTEN_ALLOY_RADIATION_SHIELDING_CASING = casing("tungsten_alloy_radiation_shielding_casing", GTO_CREDIT),
        TUNGSTENSTEEL_IMPACT_ANVIL = columnCasing("tungstensteel_impact_anvil"),
        DUAL_PULSE_DISTRIBUTOR = columnCasing("dual_pulse_distributor"),
        TUNGSTENSTEEL_SHOCKPROOF_GLASS = glassCasing("tungstensteel_shockproof_glass"),
        FOCUSING_CRYSTAL_CONDUIT = glassCasing("focusing_crystal_conduit");

    public static final BlockEntry<CoilBlock> COIL_TUNGSTEN_RHENIUM = tungstenRheniumCoil();
    // spotless:on

    public static final Map<OpticalBand, BlockEntry<TunedCrystalBlock>> TUNED_CRYSTALS = tunedCrystals();

    private static Map<OpticalBand, BlockEntry<TunedCrystalBlock>> tunedCrystals() {
        var crystals = new EnumMap<OpticalBand, BlockEntry<TunedCrystalBlock>>(OpticalBand.class);
        for (var band : OpticalBand.values()) {
            String name = band.name().toLowerCase(Locale.ROOT) + "_nonlinear_crystal_block";
            var crystal = REGISTRATE.block(name, p -> new TunedCrystalBlock(p, band))
                .lang(band.name() + " Nonlinear Crystal Block")
                .initialProperties(() -> Blocks.IRON_BLOCK)
                .properties(p -> p.isValidSpawn((state, level, pos, entity) -> false))
                .addLayer(() -> RenderType::translucent)
                .exBlockstate(GTModels.cubeAllModel(SFTCore.id("block/optical/" + name)))
                .tag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WRENCH)
                .simpleItem()
                .register();
            crystals.put(band, crystal);
        }
        return Collections.unmodifiableMap(crystals);
    }

    private static BlockEntry<Block> optical(String name, Profile... profiles) {
        return optical(name, false, profiles);
    }

    private static BlockEntry<Block> litOptical(String name, Profile... profiles) {
        return optical(name, true, profiles);
    }

    private static BlockEntry<Block> optical(String name, boolean animated, Profile... profiles) {
        return optical(name, properties -> {
            if (profiles.length == 0) {
                return animated ? new ActiveBlock(properties) : new Block(properties);
            }
            return OpticalComponentBlock.create(properties.noOcclusion(), animated, profiles);
        });
    }

    private static BlockEntry<Block> optical(String name, NonNullFunction<BlockBehaviour.Properties, Block> factory) {
        return REGISTRATE.block(name, factory)
            .tooltips(UnaryOperator.identity())
            .initialProperties(() -> Blocks.IRON_BLOCK)
            .properties(properties -> properties.isValidSpawn((state, level, pos, entity) -> false))
            .blockstate((ctx, provider) -> {
                String model = "infrared_focus_ring".equals(name) ? "infrared_focus_ring_1" : name;
                provider.models().getBuilder(name).parent(
                    provider.models().getExistingFile(
                        ctx.getId().withPath("block/optical/" + model)
                    )
                );
            })
            .tag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WRENCH)
            .register();
    }

    public static final BlockEntry<OpticalFiberBlock> OPTICAL_FIBER_PIPE = REGISTRATE
        .block("optical_fiber_pipe", OpticalFiberBlock::new)
        .tooltips(
            tips -> tips.description(OpticalFiberBlock.RANGE_HINT, OpticalBand.IR.maxRange())
                .description(OpticalFiberBlock.WINDOW_HINT)
        )
        .initialProperties(() -> Blocks.IRON_BLOCK)
        .properties(properties -> properties.noOcclusion().isValidSpawn((state, level, pos, entity) -> false))
        .blockstate(OpticalFiberModel::generate)
        .tag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WRENCH)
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
        .tooltips(UnaryOperator.identity())
        .initialProperties(() -> Blocks.IRON_BLOCK)
        .properties(p -> p.isValidSpawn((state, level, pos, ent) -> false))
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
        .tag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WRENCH)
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
        .tooltips(UnaryOperator.identity())
        .initialProperties(() -> Blocks.IRON_BLOCK)
        .properties(p -> p.lightLevel(state -> state.getValue(LIT) ? 8 : 0))
        .blockstate((ctx, provider) -> {
            var casing = CASING_TEXTURES.apply(THREE_PROOF_COMPUTER_CASING.getId().getPath());
            provider.horizontalBlock(ctx.getEntry(), state -> {
                int panel = state.getValue(ChemicalPanelBlock.Display.PANEL);
                boolean lit = state.getValue(LIT);
                String variant = (lit ? "_" : "_idle_") + (panel == 0 ? "single" : panel - 1);
                String model = ctx.getName() + (panel == 0 && !lit ? "" : variant);
                return provider.models()
                    .orientable(model, casing, CASING_TEXTURES.apply(ctx.getName() + variant), casing);
            });
        })
        .tag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WRENCH)
        .register();

    public static void init() {}
}

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
final class BlockUtilities {

    static final Function<String, ResourceLocation> BLOCK_TEXTURES = texture("");
    static final Function<String, ResourceLocation> CASING_TEXTURES = texture("casings");

    static final UnaryOperator<SFTTooltipsBuilder> GTO_CREDIT = tips -> tips
        .textureComeFrom(Integrations.GTO_NAME);
    static final UnaryOperator<SFTTooltipsBuilder> GTL_CREDIT = tips -> tips
        .textureComeFrom(Integrations.GTL_NAME);

    private BlockUtilities() {}

    private static Function<String, ResourceLocation> texture(String prefix) {
        String path = prefix.isEmpty() ? "block/" : "block/" + prefix + "/";
        return name -> SFTCore.id(path + name);
    }

    static BlockEntry<CoilBlock> tungstenRheniumCoil() {
        var material = SFTMaterials.TUNGSTEN_RHENIUM;
        String name = material.getName();
        var coil = new SimpleCoilType(
            name, 12_600, 16, 16, 8, material, CASING_TEXTURES.apply("machine_coil_" + name)
        );
        var block = REGISTRATE.block(name + "_coil_block", properties -> new CoilBlock(properties, coil))
            .initialProperties(() -> Blocks.IRON_BLOCK)
            .properties(p -> p.isValidSpawn((state, level, pos, ent) -> false))
            .addLayer(() -> RenderType::cutoutMipped)
            .blockstate(GTModels.createCoilModel(coil))
            .tag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WRENCH)
            .item(BlockItem::new)
            .build()
            .register();
        GTCEuAPI.HEATING_COILS.put(coil, block);
        return block;
    }

    static BlockEntry<Block> casing(String name) {
        return casing(name, UnaryOperator.identity());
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
            .initialProperties(() -> Blocks.IRON_BLOCK)
            .properties(p -> p.isValidSpawn((state, level, pos, ent) -> false))
            .blockstate((ctx, provider) -> {
                var face = CASING_TEXTURES.apply(ctx.getName());
                provider.simpleBlock(
                    ctx.getEntry(), provider.models().cubeColumn(ctx.getName(), face, face.withSuffix("_end"))
                );
            })
            .tag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WRENCH)
            .register();
    }

    static BlockEntry<Block> casing(String name, String label) {
        return casing(
            REGISTRATE.block(name, Block::new).lang(label), () -> Blocks.IRON_BLOCK,
            () -> RenderType::solid, UnaryOperator.identity()
        );
    }

    static BlockEntry<Block> assemblyCasing(String name, String bottom, String side) {
        return REGISTRATE.block(name, Block::new)
            .tooltips(UnaryOperator.identity())
            .initialProperties(() -> Blocks.IRON_BLOCK)
            .properties(p -> p.isValidSpawn((state, level, pos, ent) -> false))
            .blockstate((ctx, provider) -> {
                var face = CASING_TEXTURES.apply(name);
                var end = face.withSuffix("_north");
                var edge = face.withSuffix(side);
                var model = provider.models().cube(
                    name, face.withSuffix(bottom), face.withSuffix("_up"), end, end, edge, edge
                ).texture("particle", end);
                provider.simpleBlock(ctx.getEntry(), model);
            })
            .tag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WRENCH)
            .register();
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
            .initialProperties(properties)
            .properties(p -> p.isValidSpawn((state, level, pos, ent) -> false))
            .addLayer(type)
            .exBlockstate(GTModels.cubeAllModel(CASING_TEXTURES.apply(builder.getName())))
            .tag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WRENCH)
            .register();
    }
}
