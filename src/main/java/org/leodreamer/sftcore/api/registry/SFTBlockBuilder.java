package org.leodreamer.sftcore.api.registry;

import org.leodreamer.sftcore.common.data.lang.SFTTooltipsBuilder;

import com.gregtechceu.gtceu.api.registry.registrate.GTRegistrate;
import com.gregtechceu.gtceu.api.registry.registrate.builder.GTBlockBuilder;
import com.gregtechceu.gtceu.data.recipe.CustomTags;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;

import com.tterrag.registrate.builders.BuilderCallback;
import com.tterrag.registrate.util.nullness.NonNullFunction;
import com.tterrag.registrate.util.nullness.NonNullSupplier;

import java.util.List;
import java.util.function.UnaryOperator;

public final class SFTBlockBuilder<B extends Block> extends GTBlockBuilder<B, GTRegistrate> {

    SFTBlockBuilder(
        GTRegistrate owner,
        String name,
        BuilderCallback callback,
        NonNullFunction<BlockBehaviour.Properties, B> factory
    ) {
        super(owner, owner, name, callback, factory, BlockBehaviour.Properties::of);
        defaultBlockstate().defaultLoot().defaultLang();
    }

    @Override
    public SFTBlockBuilder<B> lang(String name) {
        super.lang(name);
        return this;
    }

    public SFTBlockBuilder<B> machineProperties() {
        return machineProperties(() -> Blocks.IRON_BLOCK);
    }

    public SFTBlockBuilder<B> machineProperties(NonNullSupplier<? extends Block> base) {
        initialProperties(base)
            .properties(p -> p.isValidSpawn((state, level, pos, entity) -> false))
            .tag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WRENCH);
        return this;
    }

    /** Also registers the block item, so no separate item().build() is needed. */
    public SFTBlockBuilder<B> tooltips(UnaryOperator<SFTTooltipsBuilder> configure) {
        return tooltips(SFTBlockBuilder::createTooltipBlockItem, configure);
    }

    public SFTBlockBuilder<B> tooltips(ItemFactory<B> factory, UnaryOperator<SFTTooltipsBuilder> configure) {
        var tips = configure.apply(SFTTooltipsBuilder.block(getParent().makeResourceLocation(getName())));
        item((block, properties) -> factory.create(block, properties, tips)).build();
        return this;
    }

    private static BlockItem createTooltipBlockItem(Block block, Item.Properties properties, SFTTooltipsBuilder tips) {
        return new BlockItem(block, properties) {

            @Override
            public void appendHoverText(
                ItemStack stack,
                TooltipContext context,
                List<Component> tooltip,
                TooltipFlag flag
            ) {
                tips.addTo(tooltip);
                super.appendHoverText(stack, context, tooltip, flag);
            }
        };
    }

    @FunctionalInterface
    public interface ItemFactory<B extends Block> {

        BlockItem create(B block, Item.Properties properties, SFTTooltipsBuilder tooltips);
    }
}
