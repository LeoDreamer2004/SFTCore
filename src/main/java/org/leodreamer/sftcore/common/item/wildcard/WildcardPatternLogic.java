package org.leodreamer.sftcore.common.item.wildcard;

import org.leodreamer.sftcore.common.data.SFTDataComponents;
import org.leodreamer.sftcore.integration.ae2.logic.ProcessingPatternCache;

import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.registry.GTRegistries;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import appeng.api.crafting.IPatternDetails;
import appeng.api.crafting.PatternDetailsHelper;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class WildcardPatternLogic {

    private final ItemStack stack;
    private WildcardPatternData materialData = WildcardPatternData.EMPTY;
    private List<WildcardMaterialPattern> materials = List.of();
    @Nullable
    private List<WildcardMaterialPattern> stableMaterials;

    private WildcardPatternLogic(ItemStack stack) {
        this.stack = stack;
    }

    public static WildcardPatternLogic on(ItemStack stack) {
        return new WildcardPatternLogic(stack);
    }

    public WildcardPatternData getData() {
        return stack.getOrDefault(SFTDataComponents.WILDCARD_PATTERN, WildcardPatternData.EMPTY);
    }

    public void setData(WildcardPatternData data) {
        stack.set(SFTDataComponents.WILDCARD_PATTERN, data);
    }

    public List<WildcardMaterialPattern> getMaterialPatterns(boolean stable) {
        var data = getData();
        if (!materialData.inputs().equals(data.inputs()) || !materialData.outputs().equals(data.outputs())) {
            materials = data.inputs().isEmpty() || data.outputs().isEmpty() ? List.of() :
                GTRegistries.MATERIALS.stream()
                    .map(material -> WildcardMaterialPattern.create(material, data))
                    .filter(Objects::nonNull)
                    .toList();
            stableMaterials = null;
            materialData = data;
        }
        if (!stable) {
            return materials;
        }
        if (stableMaterials == null) {
            stableMaterials = materials.stream()
                .sorted(Comparator.comparing(pattern -> pattern.material().getResourceLocation()))
                .toList();
        }
        return stableMaterials;
    }

    public boolean isMaterialEnabled(WildcardMaterialPattern pattern) {
        return !getData().blacklist().contains(pattern.material());
    }

    public boolean setMaterialEnabled(Material material, boolean enabled) {
        var data = getData();
        var blacklist = new HashSet<>(data.blacklist());
        boolean changed = enabled ? blacklist.remove(material) : blacklist.add(material);
        if (changed) {
            setData(new WildcardPatternData(data.inputs(), data.outputs(), blacklist));
        }
        return changed;
    }

    public List<IPatternDetails> generateAllPatterns(Level level) {
        return generateAllPatterns(level, false);
    }

    public List<IPatternDetails> generateAllPatterns(Level level, boolean stable) {
        return ProcessingPatternCache.of(level).expand(
            getData(), stable, () -> getMaterialPatterns(stable).stream()
                .filter(this::isMaterialEnabled)
                .map(pattern -> {
                    var encoded = PatternDetailsHelper.encodeProcessingPattern(pattern.inputs(), pattern.outputs());
                    return PatternDetailsHelper.decodePattern(encoded, level);
                })
                .filter(Objects::nonNull)
                .toList()
        );
    }
}
