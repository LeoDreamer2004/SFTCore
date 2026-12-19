package org.leodreamer.sftcore.common.data;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.common.block.VoidPortalBlock;
import org.leodreamer.sftcore.common.data.lang.SFTItemTooltips;
import org.leodreamer.sftcore.common.data.lang.SFTTooltipsBuilder;
import org.leodreamer.sftcore.integration.ftbquests.QuestDetectorBlock;
import org.leodreamer.sftcore.integration.mek.PrismaticPipe;

import com.gregtechceu.gtceu.common.data.models.GTModels;
import com.gregtechceu.gtceu.data.recipe.CustomTags;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import com.tterrag.registrate.providers.ProviderType;
import com.tterrag.registrate.util.entry.BlockEntry;
import com.tterrag.registrate.util.nullness.NonNullBiConsumer;
import com.tterrag.registrate.util.nullness.NonNullBiFunction;
import com.tterrag.registrate.util.nullness.NonNullFunction;
import com.tterrag.registrate.util.nullness.NonNullSupplier;
import net.neoforged.neoforge.common.Tags;

import java.util.Arrays;
import java.util.List;
import java.util.function.Supplier;

import javax.annotation.ParametersAreNonnullByDefault;

import static org.leodreamer.sftcore.SFTCore.REGISTRATE;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class SFTBlocks {

    public static final BlockEntry<QuestDetectorBlock> ME_QUEST_DETECTOR = REGISTRATE
        .block("me_quest_detector", QuestDetectorBlock::new)
        .initialProperties(() -> Blocks.IRON_BLOCK)
        .setData(ProviderType.LANG, NonNullBiConsumer.noop())
        .blockstate((ctx, provider) -> {
            var name = ctx.getName();
            var texture = SFTCore.id("block/me_quests_detector");
            var models = provider.models();
            var off = models.cubeBottomTop(name, texture.withSuffix("_side"), texture.withSuffix("_bottom"), texture);
            var on = models.cubeBottomTop(
                name + "_on", texture.withSuffix("_on_side"), texture.withSuffix("_on_bottom"),
                texture.withSuffix("_on_top")
            );
            provider.getVariantBuilder(ctx.getEntry())
                .partialState().with(BlockStateProperties.LIT, false).modelForState().modelFile(off).addModel()
                .partialState().with(BlockStateProperties.LIT, true).modelForState().modelFile(on).addModel();
        })
        .tag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WRENCH, Tags.Blocks.RELOCATION_NOT_SUPPORTED)
        .item(createTooltipBlockItem(QuestDetectorBlock.tooltips()))
        .build()
        .register();

    public static final BlockEntry<VoidPortalBlock> VOID_PORTAL = REGISTRATE
        .block("void_portal", VoidPortalBlock::new)
        .initialProperties(() -> Blocks.OBSIDIAN)
        .simpleItem()
        .register();

    public static final BlockEntry<PrismaticPipe> PRISMATIC_MECHANICAL_PIPE = REGISTRATE
        .block("prismatic_mechanical_pipe", properties -> new PrismaticPipe())
        .setData(ProviderType.LANG, NonNullBiConsumer.noop())
        .blockstate(
            (ctx, provider) -> provider.simpleBlock(
                ctx.getEntry(), provider.models().getExistingFile(SFTCore.id("block/" + ctx.getName()))
            )
        )
        .tag(BlockTags.MINEABLE_WITH_PICKAXE, Tags.Blocks.RELOCATION_NOT_SUPPORTED)
        .item(PrismaticPipe.PipeItem::new)
        .build()
        .register();

    public static final BlockEntry<Block> MULTI_FUNCTIONAL_CASING = createCasingBlock(
        "multi_functional_casing",
        SFTCore.id("block/casings/solid/multi_functional_casing"),
        SFTTooltipsBuilder.of()
            .component(SFTItemTooltips.COMMON_FACTORY_CASING)
            .textureComeFrom("GregTech Odyssey")
            .array()
    );

    public static BlockEntry<Block> createCasingBlock(String name, ResourceLocation texture, Component... tooltips) {
        return createCasingBlock(
            name, Block::new, texture, () -> Blocks.IRON_BLOCK, () -> RenderType::solid, tooltips
        );
    }

    public static BlockEntry<Block> createCasingBlock(
        String name,
        NonNullFunction<BlockBehaviour.Properties, Block> blockSupplier,
        ResourceLocation texture,
        NonNullSupplier<? extends Block> properties,
        Supplier<Supplier<RenderType>> type,
        Component... tooltips
    ) {
        return REGISTRATE
            .block(name, blockSupplier)
            .initialProperties(properties)
            .properties(p -> p.isValidSpawn((state, level, pos, ent) -> false))
            .addLayer(type)
            .exBlockstate(GTModels.cubeAllModel(texture))
            .tag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WRENCH)
            .item(createTooltipBlockItem(tooltips))
            .build()
            .register();
    }

    private static NonNullBiFunction<Block, Item.Properties, BlockItem> createTooltipBlockItem(Component... tooltips) {
        return (block, properties) -> new BlockItem(block, properties) {

            @Override
            public void appendHoverText(
                ItemStack stack,
                TooltipContext context,
                List<Component> tooltip,
                TooltipFlag flag
            ) {
                tooltip.addAll(Arrays.asList(tooltips));
                super.appendHoverText(stack, context, tooltip, flag);
            }
        };
    }

    public static void init() {}
}
