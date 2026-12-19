package org.leodreamer.sftcore.client.gui.tooltip;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

import mekanism.api.MekanismAPI;
import mekanism.api.chemical.ChemicalStack;
import mekanism.common.item.block.ItemBlockMekanism;
import org.jetbrains.annotations.Nullable;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
final class MekanismTooltips {

    private MekanismTooltips() {}

    @Nullable
    static TooltipStyle chemical(ChemicalStack stack) {
        var id = MekanismAPI.CHEMICAL_REGISTRY.getKey(stack.getChemical());
        if (TooltipTheme.of(id.getNamespace()) != TooltipTheme.MEKANISM) {
            return null;
        }
        return TooltipStyle.untiered(id, null, -1);
    }

    static TooltipStyle style(ResourceLocation id, Item item) {
        var tier = item instanceof ItemBlockMekanism<?> block ? block.getTier() : null;
        int color = tier == null ? 0 : tier.getBaseTier().getPackedColor();
        return TooltipStyle.untiered(id, null, color);
    }
}
