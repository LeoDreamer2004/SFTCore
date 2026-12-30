package org.leodreamer.sftcore.common.data;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.api.registry.SFTBlockBuilder;
import org.leodreamer.sftcore.common.block.*;
import org.leodreamer.sftcore.common.data.lang.SFTTooltipsBuilder;
import org.leodreamer.sftcore.integration.Integrations;
import org.leodreamer.sftcore.integration.ftbquests.QuestDetectorBlock;
import org.leodreamer.sftcore.integration.mek.PrismaticPipe;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.GTCEuAPI;
import com.gregtechceu.gtceu.api.block.SimpleCoilType;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MaterialRegistryEntry;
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

import com.glodblock.github.extendedae.common.blocks.BlockMascot;
import com.tterrag.registrate.util.entry.BlockEntry;
import com.tterrag.registrate.util.nullness.NonNullSupplier;
import mekanism.common.util.text.TextUtils;
import net.neoforged.neoforge.common.Tags;

import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

import javax.annotation.ParametersAreNonnullByDefault;

import static net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT;
import static org.leodreamer.sftcore.api.registry.SFTRegistrate.REGISTRATE;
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
        LAMINAR_FLOW_GLASS = glassCasing("laminar_flow_glass", () -> RenderType::cutout),
        CRYOGENIC_INSULATION_CASING = casing("cryogenic_insulation_casing"),
        SINTERED_CATALYST_SUPPORT = casing("sintered_catalyst_support"),
        ZIRCONIA_CERAMIC_CASING = casing("zirconia_ceramic_high_strength_bending_resistance_mechanical_block", GTO_CREDIT),
        CHEMICAL_GRADE_GLASS = glassCasing("chemical_grade_glass", GTO_CREDIT),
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
        // INDEXED_CARRIER_TRACK = createAssemblyCasing("indexed_carrier_track", "_up", "_east"),
        // FLIP_CHIP_BONDER = createAssemblyCasing("flip_chip_bonder", "_down", "_up"),
        FUSION_MAGNET_CASING = casing("fusion_magnet_casing", "Fusion Magnet Casing"),
        FUSION_MAGNET_CASING_MK2 = casing("fusion_magnet_casing_mk2", "Fusion Magnet Casing MK II"),
        FUSION_MAGNET_CASING_MK3 = casing("fusion_magnet_casing_mk3", "Fusion Magnet Casing MK III"),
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

    // public static final BlockEntry<ActiveBlock>
    //     OPTICAL_TRUNK = createActiveCasing("optical_trunk"),
    //     INDEXED_ASSEMBLY_UNIT = createActiveCasing("indexed_assembly_unit");

    public static final BlockEntry<CoilBlock> COIL_TUNGSTEN_RHENIUM = coil(SFTMaterials.TUNGSTEN_RHENIUM, 12_600, 16, 16, 8);
    // spotless:on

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

    public static final BlockEntry<MirrorMonitorBlock> FUSION_MONITOR_PANEL = REGISTRATE
        .block("fusion_monitor_panel", MirrorMonitorBlock::new)
        .lang("Fusion Monitor Panel")
        .tooltips(UnaryOperator.identity())
        .initialProperties(() -> Blocks.IRON_BLOCK)
        .addLayer(() -> RenderType::cutoutMipped)
        .blockstate((ctx, provider) -> {
            var casing = CASING_TEXTURES.apply(FUSION_MAGNET_CASING.getId().getPath());
            provider.horizontalBlock(ctx.getEntry(), state -> {
                int panel = state.getValue(MirrorMonitorBlock.PANEL);
                int tier = state.getValue(MirrorMonitorBlock.TIER);
                String name = ctx.getName() + (tier == 0 && panel == 2 ? "" : "_" + tier + "_" + panel);
                var front = CASING_TEXTURES.apply(ctx.getName() + "_base_" + panel);
                if (tier == 0) {
                    return provider.models().orientable(name, casing, front, casing);
                }
                return provider.models().withExistingParent(name, GTCEu.id("block/overlay/2_layer/front_emissive"))
                    .texture("particle", casing).texture("side", casing).texture("top", casing)
                    .texture("bottom", casing)
                    .texture("overlay", front)
                    .texture(
                        "overlay_emissive", CASING_TEXTURES.apply(ctx.getName() + "_mk" + tier + "_emissive_" + panel)
                    );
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

    static BlockEntry<CoilBlock> coil(
        MaterialRegistryEntry material, int temperature, int coilLevel, int energyDiscount, int tier
    ) {
        String name = material.getName();
        var coil = new SimpleCoilType(
            name, temperature, coilLevel, energyDiscount, tier, material, CASING_TEXTURES.apply("machine_coil_" + name)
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

    static BlockEntry<Block> glassCasing(String name, Supplier<Supplier<RenderType>> type) {
        return glassCasing(name, type, UnaryOperator.identity());
    }

    static BlockEntry<Block> glassCasing(String name, UnaryOperator<SFTTooltipsBuilder> tooltips) {
        return glassCasing(name, () -> RenderType::translucent, tooltips);
    }

    static BlockEntry<Block> glassCasing(
        String name, Supplier<Supplier<RenderType>> type, UnaryOperator<SFTTooltipsBuilder> tooltips
    ) {
        return casing(
            REGISTRATE.block(name, TransparentBlock::new), () -> Blocks.GLASS, type, tooltips
        );
    }

    static BlockEntry<Block> columnCasing(String name) {
        return REGISTRATE.block(name, Block::new)
            .tooltips(UnaryOperator.identity())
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

    /*
     * static BlockEntry<ActiveBlock> createActiveCasing(String name) {
     * return REGISTRATE.block(name, ActiveBlock::new)
     * .tooltips(UnaryOperator.identity())
     * .initialProperties(() -> Blocks.IRON_BLOCK)
     * .addLayer(() -> RenderType::cutoutMipped)
     * .blockstate((ctx, provider) -> {
     * var model = provider.models().cubeAll(name, CASING_TEXTURES.apply(name));
     * var active = provider.models().cubeAll(name + "_active", CASING_TEXTURES.apply(name + "_active"));
     * provider.getVariantBuilder(ctx.getEntry())
     * .partialState().with(GTBlockStateProperties.ACTIVE, false).modelForState().modelFile(model).addModel()
     * .partialState().with(GTBlockStateProperties.ACTIVE, true).modelForState().modelFile(active).addModel();
     * })
     * .tag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WRENCH)
     * .register();
     * }
     * static BlockEntry<Block> createAssemblyCasing(String name, String bottom, String side) {
     * return REGISTRATE.block(name, Block::new)
     * .tooltips(UnaryOperator.identity())
     * .initialProperties(() -> Blocks.IRON_BLOCK)
     * .blockstate((ctx, provider) -> {
     * var face = CASING_TEXTURES.apply(name);
     * var end = face.withSuffix("_north");
     * var edge = face.withSuffix(side);
     * var model = provider.models().cube(
     * name, face.withSuffix(bottom), face.withSuffix("_up"), end, end, edge, edge
     * ).texture("particle", end);
     * provider.simpleBlock(ctx.getEntry(), model);
     * })
     * .tag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WRENCH)
     * .register();
     * }
     */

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
