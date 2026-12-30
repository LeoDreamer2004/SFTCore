package org.leodreamer.sftcore.common.data;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.common.block.ChemicalPanelBlock;
import org.leodreamer.sftcore.common.block.VoidPortalBlock;
import org.leodreamer.sftcore.common.data.lang.SFTTooltipsBuilder;
import org.leodreamer.sftcore.integration.Integrations;
import org.leodreamer.sftcore.integration.ftbquests.QuestDetectorBlock;
import org.leodreamer.sftcore.integration.mek.PrismaticPipe;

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
import net.minecraft.world.level.block.state.BlockBehaviour;

import com.glodblock.github.extendedae.common.blocks.BlockMascot;
import com.tterrag.registrate.util.entry.BlockEntry;
import com.tterrag.registrate.util.nullness.NonNullFunction;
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
public final class SFTBlocks {

    public static final BlockEntry<BlockMascot> DEEPSEEK_DOLL = REGISTRATE
        .block("deepseek_doll", properties -> new BlockMascot())
        .lang("Big Fat Blue Fish")
        .tooltips(tips -> tips.tip("I'm just eating plain rice!"))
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

    public static final BlockEntry<Block> MULTI_FUNCTIONAL_CASING = createCasingBlock(
        "multi_functional_casing", SOLID_CASING_TEXTURES, GTO_CREDIT
    );

    public static final BlockEntry<Block> PRECISION_SERVO_CASING = createCasingBlock(
        "precision_servo_casing", SOLID_CASING_TEXTURES, UnaryOperator.identity()
    );
    public static final BlockEntry<Block> LAMINAR_FLOW_GLASS = createCasingBlock(
        "laminar_flow_glass", TransparentBlock::new, SOLID_CASING_TEXTURES, () -> Blocks.GLASS,
        () -> RenderType::cutout, UnaryOperator.identity()
    );
    public static final BlockEntry<Block> CRYOGENIC_INSULATION_CASING = createCasingBlock(
        "cryogenic_insulation_casing", SOLID_CASING_TEXTURES, UnaryOperator.identity()
    );
    public static final BlockEntry<Block> COUNTERFLOW_HEAT_EXCHANGER = REGISTRATE
        .block("counterflow_heat_exchanger", Block::new)
        .tooltips(UnaryOperator.identity())
        .initialProperties(() -> Blocks.IRON_BLOCK)
        .properties(p -> p.isValidSpawn((state, level, pos, ent) -> false))
        .addLayer(() -> RenderType::solid)
        .blockstate((ctx, provider) -> {
            var face = SOLID_CASING_TEXTURES.apply(ctx.getName());
            var end = face.withSuffix("_end");
            var model = provider.models().cube(
                ctx.getName(), end, end, face.withSuffix("_north"), face,
                face.withSuffix("_east"), face.withSuffix("_west")
            ).texture("particle", face);
            provider.simpleBlock(ctx.getEntry(), model);
        })
        .tag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WRENCH)
        .register();
    public static final BlockEntry<Block> SINTERED_CATALYST_SUPPORT = createCasingBlock(
        "sintered_catalyst_support", SOLID_CASING_TEXTURES, UnaryOperator.identity()
    );

    public static final BlockEntry<CoilBlock> COIL_TUNGSTEN_RHENIUM = createCoilBlock(
        SFTMaterials.TUNGSTEN_RHENIUM, 12_600, 16, 16, 8
    );

    public static final BlockEntry<Block> ZIRCONIA_CERAMIC_CASING = createCasingBlock(
        "zirconia_ceramic_high_strength_bending_resistance_mechanical_block", CHEMICAL_TEXTURES, GTO_CREDIT
    );
    public static final BlockEntry<Block> CHEMICAL_GRADE_GLASS = createCasingBlock(
        "chemical_grade_glass", TransparentBlock::new, CHEMICAL_TEXTURES, () -> Blocks.GLASS,
        () -> RenderType::translucent, GTO_CREDIT
    );
    public static final BlockEntry<Block> IRIDIUM_CASING = createCasingBlock(
        "iridium_casing", CHEMICAL_TEXTURES, GTO_CREDIT
    );
    public static final BlockEntry<Block> NEUTRONIUM_STABLE_CASING = createCasingBlock(
        "neutronium_stable_casing", CHEMICAL_TEXTURES, GTO_CREDIT
    );
    public static final BlockEntry<Block> NAQUADAH_ALLOY_CASING = createCasingBlock(
        "naquadah_alloy_casing", CHEMICAL_TEXTURES, GTO_CREDIT
    );
    public static final BlockEntry<Block> ALUMINUM_2090_CASING = createCasingBlock(
        "aluminum_alloy_2090_leather_covered_mechanical_block", CHEMICAL_TEXTURES, GTO_CREDIT
    );
    public static final BlockEntry<Block> STERILE_WATER_CASING = createCasingBlock(
        "sterile_water_plant_casing", CHEMICAL_TEXTURES, GTO_CREDIT
    );
    public static final BlockEntry<Block> COOLANT_PIPE_CASING = createCasingBlock(
        "coolant_pip_casing", CHEMICAL_TEXTURES, GTO_CREDIT
    );
    public static final BlockEntry<Block> HIGH_PRESSURE_PIPE_CASING = createCasingBlock(
        "high_pressure_pipe_casing", CHEMICAL_TEXTURES, GTO_CREDIT
    );
    public static final BlockEntry<Block> PRECISION_PROCESSING_CASING = createCasingBlock(
        "precision_processing_mechanical_casing", CHEMICAL_TEXTURES, GTO_CREDIT
    );
    public static final BlockEntry<Block> PRESSURE_CONTAINMENT_CASING = createCasingBlock(
        "pressure_containment_casing", CHEMICAL_TEXTURES, GTO_CREDIT
    );
    public static final BlockEntry<Block> THREE_PROOF_COMPUTER_CASING = createCasingBlock(
        "three_proof_computer_casing", CHEMICAL_TEXTURES, GTO_CREDIT
    );
    public static final BlockEntry<Block> HEAT_SINK_CASING = createCasingBlock(
        "heat_sink_casing", CHEMICAL_TEXTURES, GTO_CREDIT
    );
    public static final BlockEntry<Block> GAS_TANK_CASING = createCasingBlock(
        "high_pressure_gas_storage_tanks_casing", CHEMICAL_TEXTURES, GTO_CREDIT
    );
    public static final BlockEntry<Block> CORROSION_RESISTANT_PIPE_CASING = createCasingBlock(
        "chemical_corrosion_resistant_pipe_casing", CHEMICAL_TEXTURES, GTO_CREDIT
    );
    public static final BlockEntry<Block> INCONEL_625_PIPE = createCasingBlock(
        "inconel_625_pipe", CHEMICAL_TEXTURES, GTO_CREDIT
    );
    public static final BlockEntry<Block> HIGH_STRENGTH_SUPPORT_CASING = createCasingBlock(
        "high_strength_support_mechanical_casing", CHEMICAL_TEXTURES, GTO_CREDIT
    );
    public static final BlockEntry<Block> POWER_TRANSMISSION_CASING = createCasingBlock(
        "electric_power_transmission_casing", CHEMICAL_TEXTURES, GTO_CREDIT
    );
    public static final BlockEntry<Block> IMPROVED_SUPERCONDUCTOR_COIL = createCasingBlock(
        "improved_superconductor_coil", CHEMICAL_TEXTURES, GTO_CREDIT
    );
    public static final BlockEntry<Block> MAGTECH_CASING = createCasingBlock(
        "magtech_casing", CHEMICAL_TEXTURES, GTO_CREDIT
    );
    public static final BlockEntry<Block> CHEMICAL_DOCKING_FRAME = createCasingBlock(
        "chemical_docking_frame", CHEMICAL_TEXTURES, tip -> tip
    );

    public static final BlockEntry<ChemicalPanelBlock> CHEMICAL_DOCKING_PORT = REGISTRATE
        .block("chemical_docking_port", ChemicalPanelBlock::new)
        .tooltips(
            tips -> tips
                .tip("Align the two 3×3 docking faces directly against each other")
                .textureComeFrom(Integrations.GTO_NAME)
        )
        .initialProperties(() -> Blocks.IRON_BLOCK)
        .blockstate((ctx, provider) -> {
            var casing = CHEMICAL_TEXTURES.apply(NAQUADAH_ALLOY_CASING.getId().getPath());
            provider.horizontalBlock(
                ctx.getEntry(), provider.models()
                    .orientable(ctx.getName(), casing, CHEMICAL_TEXTURES.apply(ctx.getName()), casing)
            );
        })
        .tag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WRENCH)
        .register();

    public static final BlockEntry<ChemicalPanelBlock.Display> CHEMICAL_DISPLAY = REGISTRATE
        .block("chemical_display", ChemicalPanelBlock.Display::new)
        .tooltips(GTO_CREDIT)
        .initialProperties(() -> Blocks.IRON_BLOCK)
        .properties(p -> p.lightLevel(state -> state.getValue(LIT) ? 8 : 0))
        .blockstate((ctx, provider) -> {
            var casing = CHEMICAL_TEXTURES.apply(THREE_PROOF_COMPUTER_CASING.getId().getPath());
            provider.horizontalBlock(ctx.getEntry(), state -> {
                int panel = state.getValue(ChemicalPanelBlock.Display.PANEL);
                boolean lit = state.getValue(LIT);
                String variant = (lit ? "_" : "_idle_") + (panel == 0 ? "single" : panel - 1);
                String model = ctx.getName() + (panel == 0 && !lit ? "" : variant);
                return provider.models()
                    .orientable(model, casing, CHEMICAL_TEXTURES.apply(ctx.getName() + variant), casing);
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
    static final Function<String, ResourceLocation> SOLID_CASING_TEXTURES = texture("casings/solid");
    static final Function<String, ResourceLocation> COIL_TEXTURES = texture("casings/coils");
    static final Function<String, ResourceLocation> CHEMICAL_TEXTURES = texture("chemical");

    static final UnaryOperator<SFTTooltipsBuilder> GTO_CREDIT = tips -> tips
        .textureComeFrom(Integrations.GTO_NAME);

    private BlockUtilities() {}

    private static Function<String, ResourceLocation> texture(String prefix) {
        String path = prefix.isEmpty() ? "block/" : "block/" + prefix + "/";
        return name -> SFTCore.id(path + name);
    }

    static BlockEntry<CoilBlock> createCoilBlock(
        MaterialRegistryEntry material, int temperature, int coilLevel, int energyDiscount, int tier
    ) {
        String name = material.getName();
        var coil = new SimpleCoilType(
            name, temperature, coilLevel, energyDiscount, tier, material, COIL_TEXTURES.apply("machine_coil_" + name)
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

    static BlockEntry<Block> createCasingBlock(
        String name, Function<String, ResourceLocation> texture, UnaryOperator<SFTTooltipsBuilder> tooltips
    ) {
        return createCasingBlock(
            name, Block::new, texture, () -> Blocks.IRON_BLOCK, () -> RenderType::solid, tooltips
        );
    }

    static BlockEntry<Block> createCasingBlock(
        String name,
        NonNullFunction<BlockBehaviour.Properties, Block> blockSupplier,
        Function<String, ResourceLocation> texture,
        NonNullSupplier<? extends Block> properties,
        Supplier<Supplier<RenderType>> type,
        UnaryOperator<SFTTooltipsBuilder> tooltips
    ) {
        return REGISTRATE
            .block(name, blockSupplier)
            .tooltips(tooltips)
            .initialProperties(properties)
            .properties(p -> p.isValidSpawn((state, level, pos, ent) -> false))
            .addLayer(type)
            .exBlockstate(GTModels.cubeAllModel(texture.apply(name)))
            .tag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WRENCH)
            .register();
    }
}
