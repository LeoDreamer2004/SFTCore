package org.leodreamer.sftcore.common.item.cepattern;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.common.data.SFTDataComponents;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class CEPatternData {

    public static final int MAX_STEPS = 9;
    public static final int MAX_MULTIPLIER = 999;

    public static final Codec<CEPatternData> CODEC = RecordCodecBuilder.create(
        instance -> instance.group(
            ResourceLocation.CODEC.listOf()
                .optionalFieldOf("recipes", List.of())
                .forGetter(CEPatternData::recipeIds),
            Codec.INT.listOf()
                .optionalFieldOf("multipliers", List.of())
                .forGetter(CEPatternData::multipliers)
        ).apply(instance, CEPatternData::new)
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, CEPatternData> STREAM_CODEC = ByteBufCodecs
        .fromCodecWithRegistries(CODEC);

    // always make sure that these two lists keep the same length
    private final ArrayList<ResourceLocation> recipeIds;
    private final ArrayList<Integer> multipliers;

    public static CEPatternData empty() {
        return new CEPatternData(List.of(), List.of());
    }

    public CEPatternData(List<ResourceLocation> recipeIds, List<Integer> multipliers) {
        int size = Math.min(Math.min(recipeIds.size(), multipliers.size()), MAX_STEPS);
        this.recipeIds = new ArrayList<>(recipeIds.subList(0, size));
        this.multipliers = new ArrayList<>(multipliers.subList(0, size));
    }

    public List<ResourceLocation> recipeIds() {
        return Collections.unmodifiableList(recipeIds);
    }

    public List<Integer> multipliers() {
        return Collections.unmodifiableList(multipliers);
    }

    public int size() {
        return recipeIds.size();
    }

    public boolean isEmpty() {
        return recipeIds.isEmpty();
    }

    public CEPatternData copy() {
        return new CEPatternData(recipeIds, multipliers);
    }

    public static CEPatternData read(ItemStack stack) {
        var data = stack.get(SFTDataComponents.CE_PATTERN);
        return data == null ? empty() : data.copy();
    }

    public void save(ItemStack stack) {
        stack.set(SFTDataComponents.CE_PATTERN, copy());
    }

    @Override
    public int hashCode() {
        return 31 * recipeIds.hashCode() + multipliers.hashCode();
    }

    @Override
    public boolean equals(@Nullable Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof CEPatternData other)) {
            return false;
        }
        return recipeIds.equals(other.recipeIds) && multipliers.equals(other.multipliers);
    }

    public static CEPatternData read(CompoundTag tag) {
        return CEPatternData.CODEC.parse(NbtOps.INSTANCE, tag)
            .resultOrPartial(SFTCore.LOGGER::error)
            .orElseGet(CEPatternData::empty);
    }

    public CompoundTag write() {
        return CEPatternData.CODEC.encodeStart(NbtOps.INSTANCE, this)
            .resultOrPartial(SFTCore.LOGGER::error)
            .filter(CompoundTag.class::isInstance)
            .map(CompoundTag.class::cast)
            .orElse(new CompoundTag());
    }

    public boolean addRecipe(ResourceLocation id) {
        if (recipeIds.size() >= MAX_STEPS) {
            return false;
        }
        recipeIds.add(id);
        multipliers.add(1);
        return true;
    }

    public boolean removeRecipe(int index) {
        if (index < 0 || index >= recipeIds.size()) {
            return false;
        }
        recipeIds.remove(index);
        multipliers.remove(index);
        return true;
    }

    public boolean setMultiplier(int index, int multiplier) {
        if (index < 0 || index >= multipliers.size()) {
            return false;
        }
        int clamped = Math.clamp(multiplier, 1, MAX_MULTIPLIER);
        if (multipliers.get(index) == clamped) {
            return false;
        }
        multipliers.set(index, clamped);
        return true;
    }

    /**
     * Compile the data into a {@link CECompiledRecipe}
     */
    public CECompiledRecipe compile(Level level) {
        return new CECompiledRecipe(level, this);
    }
}
