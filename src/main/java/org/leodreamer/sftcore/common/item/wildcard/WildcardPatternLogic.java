package org.leodreamer.sftcore.common.item.wildcard;

import org.leodreamer.sftcore.common.data.SFTDataComponents;
import org.leodreamer.sftcore.common.item.wildcard.feature.WildcardFilterComponent;
import org.leodreamer.sftcore.common.item.wildcard.feature.WildcardIOComponent;

import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.registry.GTRegistries;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;

import appeng.api.crafting.IPatternDetails;
import appeng.api.crafting.PatternDetailsHelper;
import appeng.api.stacks.GenericStack;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

public class WildcardPatternLogic {

    private final ItemStack stack;
    @Getter
    private final HolderLookup.Provider registries;

    public enum IO {

        IN("in"),
        OUT("out");

        public final String key;

        IO(String key) {
            this.key = key;
        }
    }

    private WildcardPatternLogic(ItemStack stack, HolderLookup.Provider registries) {
        this.stack = stack;
        this.registries = registries;
    }

    public static WildcardPatternLogic on(ItemStack stack) {
        return on(stack, RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY));
    }

    public static WildcardPatternLogic on(ItemStack stack, HolderLookup.Provider registries) {
        return new WildcardPatternLogic(stack, registries);
    }

    public CompoundTag getData() {
        return stack.getOrDefault(SFTDataComponents.WILDCARD_PATTERN, CustomData.EMPTY).copyTag();
    }

    public void setData(CompoundTag data) {
        stack.set(SFTDataComponents.WILDCARD_PATTERN, CustomData.of(data));
    }

    public @NotNull List<WildcardIOComponent> getIOComponents(IO io) {
        return WildcardComponentCodecs.readIO(getData(), io, registries);
    }

    public void setIOComponents(IO io, @NotNull List<? extends WildcardIOComponent> components) {
        var data = getData();
        WildcardComponentCodecs.writeIO(data, io, components, registries);
        setData(data);
    }

    public @NotNull List<WildcardFilterComponent> getFilterComponents() {
        return WildcardComponentCodecs.readFilters(getData(), registries);
    }

    public void setFilterComponents(@NotNull List<? extends WildcardFilterComponent> components) {
        var data = getData();
        WildcardComponentCodecs.writeFilters(data, components, registries);
        setData(data);
    }

    public @Nullable GenericStack[] getIOStacks(IO io, Material material) {
        var components = getIOComponents(io);

        if (components.isEmpty()) {
            return null;
        }

        var stacks = new ArrayList<GenericStack>();

        for (var component : components) {
            var stack = component.apply(material);

            if (stack != null && stack.what() != null && stack.amount() > 0) {
                stacks.add(stack);
            }
        }

        return stacks.toArray(new GenericStack[0]);
    }

    public boolean test(@Nullable Material material) {
        if (material == null) {
            return false;
        }

        for (var component : getFilterComponents()) {
            if (!component.test(material)) {
                return false;
            }
        }

        return true;
    }

    public Stream<IPatternDetails> generateAllPatterns(Level level) {
        return generateAllPatterns(level, false);
    }

    public Stream<IPatternDetails> generateAllPatterns(Level level, boolean stable) {
        var stream = GTRegistries.MATERIALS.stream();
        if (stable) {
            stream = stream.sorted(Comparator.comparing(GTRegistries.MATERIALS::getKey));
        }
        return stream.filter(this::test)
            .map(material -> {
                var input = getIOStacks(IO.IN, material);
                var output = getIOStacks(IO.OUT, material);

                if (input == null || output == null || input.length == 0 || output.length == 0) {
                    return null;
                }

                var encodedPattern = PatternDetailsHelper
                    .encodeProcessingPattern(Arrays.asList(input), Arrays.asList(output));
                return PatternDetailsHelper.decodePattern(encodedPattern, level);
            })
            .filter(Objects::nonNull);
    }
}
