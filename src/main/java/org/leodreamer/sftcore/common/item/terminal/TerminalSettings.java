package org.leodreamer.sftcore.common.item.terminal;

import org.leodreamer.sftcore.common.data.SFTDataComponents;

import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public record TerminalSettings(List<Integer> dimensions, Set<Option> options, Map<String, Integer> tiers) {

    private static final TerminalSettings DEFAULT = new TerminalSettings(List.of(), Set.of(), Map.of());

    public static final Codec<TerminalSettings> CODEC = RecordCodecBuilder.create(
        instance -> instance.group(
            ExtraCodecs.NON_NEGATIVE_INT.listOf().fieldOf("dimensions").forGetter(TerminalSettings::dimensions),
            StringRepresentable.fromEnum(Option::values).listOf()
                .xmap(Set::copyOf, options -> options.stream().sorted().toList())
                .fieldOf("options").forGetter(TerminalSettings::options),
            Codec.unboundedMap(Codec.STRING, ExtraCodecs.POSITIVE_INT).fieldOf("tiers")
                .forGetter(TerminalSettings::tiers)
        ).apply(instance, TerminalSettings::new)
    );

    public TerminalSettings {
        dimensions = List.copyOf(dimensions);
        options = Set.copyOf(options);
        tiers = Map.copyOf(tiers);
    }

    public enum Option implements StringRepresentable {

        REPLACE,
        USE_AE,
        FLIP,
        DISMANTLE;

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    static TerminalSettings read(ItemStack stack) {
        return stack.getOrDefault(SFTDataComponents.TERMINAL_SETTINGS, DEFAULT);
    }

    static void setDimensions(ItemStack stack, List<Integer> dimensions) {
        var current = read(stack);
        stack
            .set(SFTDataComponents.TERMINAL_SETTINGS, new TerminalSettings(dimensions, current.options, current.tiers));
    }

    boolean enabled(Option option) {
        return options.contains(option);
    }

    static void setEnabled(ItemStack stack, Option option, boolean enabled) {
        var current = read(stack);
        var modes = EnumSet.noneOf(Option.class);
        modes.addAll(current.options);
        if (enabled) {
            modes.add(option);
        } else {
            modes.remove(option);
        }
        stack.set(SFTDataComponents.TERMINAL_SETTINGS, new TerminalSettings(current.dimensions, modes, current.tiers));
    }

    int tier(TierBlockCategory category) {
        int value = tiers.getOrDefault(category.getId(), category.getDefaultTier());
        return value > 0 && value <= category.getBlocks().size() ? value : category.getDefaultTier();
    }

    @Nullable
    Block selected(TierBlockCategory category) {
        int value = tier(category);
        return value == 0 ? null : category.getBlocks().get(value - 1);
    }

    static void setTier(ItemStack stack, TierBlockCategory category, int value) {
        var current = read(stack);
        var tiers = new HashMap<>(current.tiers);
        if (value > 0 && value <= category.getBlocks().size()) {
            tiers.put(category.getId(), value);
        } else {
            tiers.remove(category.getId());
        }
        stack
            .set(SFTDataComponents.TERMINAL_SETTINGS, new TerminalSettings(current.dimensions, current.options, tiers));
    }
}
