package org.leodreamer.sftcore.api.registry;

import org.leodreamer.sftcore.common.data.lang.SFTTooltipsBuilder;

import com.gregtechceu.gtceu.api.cover.CoverDefinition;
import com.gregtechceu.gtceu.api.item.ComponentItem;
import com.gregtechceu.gtceu.api.item.component.IItemComponent;
import com.gregtechceu.gtceu.api.registry.registrate.GTRegistrate;
import com.gregtechceu.gtceu.client.model.item.CustomItemRendererWrapperModel;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.item.behavior.CoverPlaceBehavior;
import com.gregtechceu.gtceu.common.item.behavior.TooltipBehavior;

import net.minecraft.client.color.item.ItemColor;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;

import com.tterrag.registrate.builders.ItemBuilder;
import com.tterrag.registrate.util.entry.ItemEntry;
import com.tterrag.registrate.util.nullness.NonNullBiConsumer;
import com.tterrag.registrate.util.nullness.NonNullSupplier;
import com.tterrag.registrate.util.nullness.NonNullUnaryOperator;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;
import java.util.function.UnaryOperator;

/** Keep Registrate's item defaults while exposing GT behaviors only on component items. */
public abstract class SFTItemBuilder<T extends Item, B extends SFTItemBuilder<T, B>> {

    final ItemBuilder<T, GTRegistrate> builder;
    private @Nullable ResourceLocation texture;
    private @Nullable ResourceLocation overlay;
    private boolean customRenderer;

    private SFTItemBuilder(ItemBuilder<T, GTRegistrate> builder) {
        this.builder = builder;
    }

    abstract B self();

    public B lang(String name) {
        builder.lang(name);
        return self();
    }

    public B properties(NonNullUnaryOperator<Item.Properties> properties) {
        builder.properties(properties);
        return self();
    }

    public B stacksTo(int count) {
        return properties(properties -> properties.stacksTo(count));
    }

    public B rarity(Rarity rarity) {
        return properties(properties -> properties.rarity(rarity));
    }

    public B tag(TagKey<Item> tag) {
        builder.tag(tag);
        return self();
    }

    public B color(NonNullSupplier<Supplier<ItemColor>> color) {
        builder.color(color);
        return self();
    }

    public B texture(ResourceLocation texture) {
        this.texture = texture;
        return self();
    }

    public B overlay(ResourceLocation overlay) {
        this.overlay = overlay;
        return self();
    }

    public B renderer(NonNullSupplier<Supplier<IClientItemExtensions>> renderer) {
        builder.clientExtension(renderer);
        customRenderer = true;
        return self();
    }

    public B existingModel() {
        builder.model(NonNullBiConsumer.noop());
        return self();
    }

    public ItemEntry<T> register() {
        if (texture != null || overlay != null || customRenderer) {
            builder.model((ctx, provider) -> {
                var model = texture == null ? provider.generated(ctx::getEntry) :
                    provider.generated(ctx::getEntry, texture);
                if (overlay != null) {
                    model.texture("layer1", overlay);
                }
                if (customRenderer) {
                    model.customLoader(CustomItemRendererWrapperModel.Builder::begin);
                }
            });
        }
        return builder.register();
    }

    public static final class Custom<T extends Item> extends SFTItemBuilder<T, Custom<T>> {

        Custom(ItemBuilder<T, GTRegistrate> builder) {
            super(builder);
        }

        @Override
        Custom<T> self() {
            return this;
        }
    }

    public static final class Component extends SFTItemBuilder<ComponentItem, Component> {

        Component(ItemBuilder<ComponentItem, GTRegistrate> builder) {
            super(builder);
        }

        @Override
        Component self() {
            return this;
        }

        public Component attach(IItemComponent... components) {
            builder.onRegister(GTItems.attach(components));
            return this;
        }

        public Component cover(Holder<CoverDefinition> cover) {
            return attach(new CoverPlaceBehavior(cover));
        }

        public Component tooltips(SFTTooltipsBuilder tips) {
            return attach(new TooltipBehavior(tips.array()));
        }

        public Component tooltips(UnaryOperator<SFTTooltipsBuilder> configure) {
            var id = builder.getParent().makeResourceLocation(builder.getName());
            return tooltips(configure.apply(SFTTooltipsBuilder.item(id)));
        }
    }
}
