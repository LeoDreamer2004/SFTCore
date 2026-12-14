package org.leodreamer.sftcore.common.item.advterminal;

import org.leodreamer.sftcore.util.TagUtils;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.EnumMap;
import java.util.Map;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
record ADVTerminalSettings(
    int repeats, boolean noHatches, boolean replace, boolean useAE, boolean flip,
    boolean dismantle, Map<TierBlockCategory, Block> selected
) {

    static final String REPEATS = "repeatCount";
    static final int MAX_REPEATS = 1000;
    private static final String BLOCKS = "blocks";

    @Getter
    @RequiredArgsConstructor
    enum Option {

        NO_HATCH("isNoHatchMode"),
        REPLACE("isReplaceMode"),
        USE_AE("isUseAEMode"),
        FLIP("isFlipMode"),
        DISMANTLE("isDemolitionMode");

        private final String key;

        boolean read(CompoundTag tag) {
            return tag.contains(key) ? tag.getBoolean(key) : this == NO_HATCH;
        }

        void write(ItemStack stack, boolean enabled) {
            TagUtils.updateTag(stack, tag -> tag.putBoolean(key, enabled));
        }
    }

    static ADVTerminalSettings read(ItemStack stack) {
        var tag = TagUtils.getTag(stack);
        var selected = new EnumMap<TierBlockCategory, Block>(TierBlockCategory.class);
        for (var category : TierBlockCategory.values()) {
            int tier = tier(tag, category);
            if (tier > 0) {
                selected.put(category, category.getBlocks().get(tier - 1));
            }
        }
        return new ADVTerminalSettings(
            repeats(tag), Option.NO_HATCH.read(tag), Option.REPLACE.read(tag),
            Option.USE_AE.read(tag), Option.FLIP.read(tag), Option.DISMANTLE.read(tag), Map.copyOf(selected)
        );
    }

    static int repeats(CompoundTag tag) {
        return Math.clamp(tag.getInt(REPEATS), 0, MAX_REPEATS);
    }

    static void setRepeats(ItemStack stack, int count) {
        TagUtils.updateTag(stack, tag -> tag.putInt(REPEATS, Math.clamp(count, 0, MAX_REPEATS)));
    }

    static int tier(CompoundTag tag, TierBlockCategory category) {
        int value = tag.getCompound(BLOCKS).getInt(category.getId());
        return value > 0 && value <= category.getBlocks().size() ? value : 0;
    }

    static void setTier(ItemStack stack, TierBlockCategory category, int value) {
        TagUtils.updateTag(stack, tag -> {
            var blocks = tag.getCompound(BLOCKS);
            if (value > 0 && value <= category.getBlocks().size()) {
                blocks.putInt(category.getId(), value);
            } else {
                blocks.remove(category.getId());
            }
            if (blocks.isEmpty()) {
                tag.remove(BLOCKS);
            } else {
                tag.put(BLOCKS, blocks);
            }
        });
    }
}
