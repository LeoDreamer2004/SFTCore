package org.leodreamer.sftcore.common.item.advterminal;

import org.leodreamer.sftcore.common.data.SFTDataComponents;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public record AdvTerminalSettings(int repeats, Set<Option> options, Map<String, Integer> tiers) {

    static final int MAX_REPEATS = 1000;
    private static final AdvTerminalSettings DEFAULT = new AdvTerminalSettings(0, Set.of(Option.NO_HATCH), Map.of());

    public static final Codec<AdvTerminalSettings> CODEC = RecordCodecBuilder.create(
        instance -> instance.group(
            Codec.intRange(0, MAX_REPEATS).fieldOf("repeats").forGetter(AdvTerminalSettings::repeats),
            StringRepresentable.fromEnum(Option::values).listOf()
                .xmap(Set::copyOf, options -> options.stream().sorted().toList())
                .fieldOf("options").forGetter(AdvTerminalSettings::options),
            Codec.unboundedMap(Codec.STRING, ExtraCodecs.POSITIVE_INT).fieldOf("tiers")
                .forGetter(AdvTerminalSettings::tiers)
        ).apply(instance, AdvTerminalSettings::new)
    );

    public AdvTerminalSettings {
        options = Set.copyOf(options);
        tiers = Map.copyOf(tiers);
    }

    public enum Option implements StringRepresentable {

        NO_HATCH,
        REPLACE,
        USE_AE,
        FLIP,
        DISMANTLE;

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    static AdvTerminalSettings read(ItemStack stack) {
        return stack.getOrDefault(SFTDataComponents.ADV_TERMINAL, DEFAULT);
    }

    static void setRepeats(ItemStack stack, int count) {
        var current = read(stack);
        stack.set(
            SFTDataComponents.ADV_TERMINAL, new AdvTerminalSettings(
                Math.clamp(count, 0, MAX_REPEATS), current.options, current.tiers
            )
        );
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
        stack.set(SFTDataComponents.ADV_TERMINAL, new AdvTerminalSettings(current.repeats, modes, current.tiers));
    }

    int tier(TierBlockCategory category) {
        int value = tiers.getOrDefault(category.getId(), 0);
        return value > 0 && value <= category.getBlocks().size() ? value : 0;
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
        stack.set(SFTDataComponents.ADV_TERMINAL, new AdvTerminalSettings(current.repeats, current.options, tiers));
    }
}
