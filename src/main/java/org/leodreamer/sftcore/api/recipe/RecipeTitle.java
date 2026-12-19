package org.leodreamer.sftcore.api.recipe;

import org.leodreamer.sftcore.SFTCore;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.StringRepresentable;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;

import javax.annotation.ParametersAreNonnullByDefault;

/** Localizable display metadata. The category selects an icon, independent of the machine and voltage. */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public record RecipeTitle(Category category, String translationKey) {

    private static final String KEY = SFTCore.MOD_ID + ":title";
    private static final Codec<RecipeTitle> CODEC = RecordCodecBuilder.create(
        instance -> instance.group(
            StringRepresentable.fromEnum(Category::values).fieldOf("category").forGetter(RecipeTitle::category),
            ExtraCodecs.NON_EMPTY_STRING.fieldOf("key").forGetter(RecipeTitle::translationKey)
        ).apply(instance, RecipeTitle::new)
    );

    public enum Category implements StringRepresentable {

        CIRCUIT,
        CHEMISTRY,
        PROCESSING,
        HEATING;

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    public void writeTo(CompoundTag data) {
        data.put(KEY, CODEC.encodeStart(NbtOps.INSTANCE, this).getOrThrow());
    }

    public static @Nullable RecipeTitle readFrom(CompoundTag data) {
        var tag = data.get(KEY);
        return tag == null ? null : CODEC.parse(NbtOps.INSTANCE, tag).result().orElse(null);
    }
}
