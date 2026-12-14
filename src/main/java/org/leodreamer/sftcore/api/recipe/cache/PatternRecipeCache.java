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

    private record Entry(int slot, ResourceLocation id) {

        private static final Codec<Entry> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                ExtraCodecs.NON_NEGATIVE_INT.fieldOf("slot").forGetter(Entry::slot),
                ResourceLocation.CODEC.fieldOf("id").forGetter(Entry::id)
            ).apply(instance, Entry::new)
        );
    }

    private static final Codec<List<Entry>> CODEC = Entry.CODEC.listOf().fieldOf("recipes").codec();

    private GTRecipe[] recipes = new GTRecipe[0];
    private long generation = -1;
    // GT loads fields before the machine knows its generated patterns or has a recipe manager.
    private @Nullable List<Entry> pending;

    public void clear(int size) {
        if (recipes.length == size) {
            Arrays.fill(recipes, null);
        } else {
            recipes = new GTRecipe[size];
        }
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
                recipes[entry.slot] = recipe;
            }
        }
    }

    @Nullable
    public GTRecipe get(int slot, RecipeManager manager) {
        if (slot < 0 || slot >= recipes.length) {
            return null;
        }
        if (generation != RecipeSearchCache.generation()) {
            restore(manager, recipes.length);
        }
        return recipes[slot];
    }

    public boolean put(int slot, GTRecipe recipe) {
        if (slot < 0 || slot >= recipes.length || recipes[slot] == recipe) {
            return false;
        }
        recipes[slot] = recipe;
        return true;
    }

    private List<Entry> snapshot() {
        if (pending != null) {
            return pending;
        }
        var entries = new ArrayList<Entry>();
        for (int slot = 0; slot < recipes.length; slot++) {
            var recipe = recipes[slot];
            var id = recipe == null ? null : recipe.getId();
            if (id != null) {
                entries.add(new Entry(slot, id));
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
