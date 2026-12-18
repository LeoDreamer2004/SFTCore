package org.leodreamer.sftcore.api.recipe.cache;

import com.gregtechceu.gtceu.api.recipe.GTRecipe;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.crafting.RecipeManager;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.neoforged.neoforge.common.util.INBTSerializable;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

/** Server-side recipe hints by worker slot. Only occupied slots need a persistent recipe ID. */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class PatternRecipeCache implements INBTSerializable<CompoundTag> {

    private record Entry(int slot, ResourceLocation id, int patternMask) {

        private static final Codec<Entry> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                ExtraCodecs.NON_NEGATIVE_INT.fieldOf("slot").forGetter(Entry::slot),
                ResourceLocation.CODEC.fieldOf("id").forGetter(Entry::id),
                ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("patterns", 0).forGetter(Entry::patternMask)
            ).apply(instance, Entry::new)
        );
    }

    private static final Codec<List<Entry>> CODEC = Entry.CODEC.listOf().fieldOf("recipes").codec();

    private record CachedRecipe(GTRecipe recipe, int patternMask) {}

    private CachedRecipe[] recipes = new CachedRecipe[0];
    private int cachedCount;
    private long generation = -1;
    // GT loads fields before the machine knows its generated patterns or has a recipe manager.
    private @Nullable List<Entry> pending;

    public void clear(int size) {
        if (recipes.length == size) {
            Arrays.fill(recipes, null);
        } else {
            recipes = new CachedRecipe[size];
        }
        cachedCount = 0;
        pending = null;
        generation = RecipeSearchCache.generation();
    }

    public void restore(RecipeManager manager, int size) {
        var entries = snapshot();
        clear(size);
        for (var entry : entries) {
            if (entry.slot >= size) {
                continue;
            }
            var holder = manager.byKey(entry.id).orElse(null);
            if (holder != null && holder.value() instanceof GTRecipe recipe) {
                put(entry.slot, recipe, entry.patternMask);
            }
        }
    }

    private void ensureCurrent(RecipeManager manager) {
        if (generation != RecipeSearchCache.generation()) {
            restore(manager, recipes.length);
        }
    }

    public int cachedCount(RecipeManager manager) {
        ensureCurrent(manager);
        return cachedCount;
    }

    @Nullable
    public GTRecipe get(int slot, RecipeManager manager) {
        if (slot < 0 || slot >= recipes.length) {
            return null;
        }
        ensureCurrent(manager);
        var cached = recipes[slot];
        return cached == null ? null : cached.recipe;
    }

    public int cachedPatterns(RecipeManager manager, int workers, int installed) {
        int mask = 0;
        for (int slot = 0; slot < workers; slot++) {
            if (get(slot, manager) != null) {
                int patterns = recipes[slot].patternMask;
                // A worker without a recorded source is unambiguous only in a single-pattern buffer.
                mask |= patterns == 0 && Integer.bitCount(installed) == 1 ? installed : patterns;
            }
        }
        return mask & installed;
    }

    public boolean put(int slot, GTRecipe recipe) {
        return put(slot, recipe, 0);
    }

    public boolean put(int slot, GTRecipe recipe, int patternMask) {
        if (slot < 0 || slot >= recipes.length) {
            return false;
        }
        var cached = recipes[slot];
        if (cached != null && cached.recipe == recipe && cached.patternMask == patternMask) {
            return false;
        }
        if (cached == null) {
            cachedCount++;
        }
        recipes[slot] = new CachedRecipe(recipe, patternMask);
        return true;
    }

    private List<Entry> snapshot() {
        if (pending != null) {
            return pending;
        }
        var entries = new ArrayList<Entry>();
        for (int slot = 0; slot < recipes.length; slot++) {
            var cached = recipes[slot];
            // GTRecipe accepts a nullable ID for transient recipes.
            var id = cached == null ? null : cached.recipe.getId();
            if (id != null) {
                entries.add(new Entry(slot, id, cached.patternMask));
            }
        }
        return entries;
    }

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider registries) {
        return (CompoundTag) CODEC.encodeStart(NbtOps.INSTANCE, snapshot()).getOrThrow();
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider registries, CompoundTag tag) {
        pending = CODEC.parse(NbtOps.INSTANCE, tag).getOrThrow();
        generation = -1;
    }
}
