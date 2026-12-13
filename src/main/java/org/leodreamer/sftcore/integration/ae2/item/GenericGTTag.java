package org.leodreamer.sftcore.integration.ae2.item;

import org.leodreamer.sftcore.util.SearchUtils;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.chemical.material.properties.PropertyKey;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.fluids.store.FluidStorageKey;
import com.gregtechceu.gtceu.api.registry.GTRegistries;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.material.Fluid;

import appeng.api.stacks.AEFluidKey;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;

/**
 * A Union for {@link TagPrefix} and {@link FluidStorageKey} to represent either an item tag or a fluid tag.
 */
public record GenericGTTag(GenericType type, String value) {

    public static final Codec<GenericGTTag> CODEC = RecordCodecBuilder.create(
        instance -> instance.group(
            GenericType.CODEC.fieldOf("type").forGetter(GenericGTTag::type),
            Codec.STRING.fieldOf("value").forGetter(GenericGTTag::value)
        ).apply(instance, GenericGTTag::new)
    );

    public static final GenericGTTag EMPTY = new GenericGTTag(GenericType.ITEM, "");

    public enum GenericType {

        ITEM,
        FLUID;

        public static final Codec<GenericType> CODEC = Codec.STRING.xmap(
            name -> GenericType.valueOf(name.toUpperCase(Locale.ROOT)),
            type -> type.name().toLowerCase(Locale.ROOT)
        );
    }

    public static GenericGTTag item(@Nullable TagPrefix prefix) {
        if (prefix == null) {
            return EMPTY;
        }
        return new GenericGTTag(GenericType.ITEM, prefix.name);
    }

    public static GenericGTTag fluid(@Nullable FluidStorageKey key) {
        if (key == null) {
            return EMPTY;
        }
        return new GenericGTTag(GenericType.FLUID, key.getResourceLocation().toString());
    }

    public @Nullable TagPrefix itemTag() {
        if (type != GenericType.ITEM || value.isBlank()) {
            return null;
        }
        return GTRegistries.TAG_PREFIXES.get(GTCEu.id(value));
    }

    public @Nullable FluidStorageKey fluidTag() {
        if (type != GenericType.FLUID) {
            return null;
        }
        return FluidStorageKey.getByName(ResourceLocation.parse(value));
    }

    public String name() {
        return switch (type) {
            case ITEM -> value;
            case FLUID -> ResourceLocation.parse(value).getPath();
        };
    }

    public @Nullable GenericStack toGenericStack(Material material, int amount) {
        return switch (type) {
            case ITEM -> {
                var prefix = itemTag();
                if (prefix == null) {
                    yield null;
                }
                yield GenericStack.fromItemStack(ChemicalHelper.get(prefix, material, amount));
            }

            case FLUID -> {
                var key = fluidTag();

                if (key == null) {
                    yield null;
                }

                var fluid = getFluidByKey(material, key);
                var stack = fluid == null ? FluidStack.EMPTY : new FluidStack(fluid, amount);
                yield GenericStack.fromFluidStack(stack);
            }
        };
    }

    public static GenericGTTag fromIngredient(Ingredient ingredient) {
        // Empty tags expand to barrier display stacks in NeoForge, so resolve their definitions first.
        if (!ingredient.isCustom()) {
            for (var value : ingredient.getValues()) {
                if (value instanceof Ingredient.TagValue tag) {
                    var entry = ChemicalHelper.getMaterialEntry(tag.tag());
                    if (entry != null) {
                        return item(entry.tagPrefix());
                    }
                }
            }
        }
        for (var item : ingredient.getItems()) {
            var stack = SearchUtils.resolveIngredientStack(item);
            if (stack.isEmpty()) {
                continue;
            }
            var tag = fromKey(AEItemKey.of(stack));
            if (!tag.equals(EMPTY)) {
                return tag;
            }
        }
        return EMPTY;
    }

    public static GenericGTTag fromKey(@Nullable AEKey ingredient) {
        if (ingredient instanceof AEItemKey item) {
            return item(ChemicalHelper.getPrefix(item.getItem()));
        }
        if (ingredient instanceof AEFluidKey fluidKey) {
            var fluid = fluidKey.getFluid();
            var material = ChemicalHelper.getMaterial(fluid);
            if (material != null) {
                for (var key : FluidStorageKey.allKeys()) {
                    // test all fluid storage keys for a match
                    if (fluid == getFluidByKey(material, key)) {
                        return fluid(key);
                    }
                }
            }
            return EMPTY;
        }
        return EMPTY;
    }

    @Nullable
    private static Fluid getFluidByKey(Material material, FluidStorageKey key) {
        try {
            return material.getProperty(PropertyKey.FLUID).getStorage().get(key);
        } catch (Exception ignored) {
            return null;
        }
    }
}
