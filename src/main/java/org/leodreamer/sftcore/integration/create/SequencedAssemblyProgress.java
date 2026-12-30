package org.leodreamer.sftcore.integration.create;

import com.gregtechceu.gtceu.api.item.component.IDurabilityBar;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;

import com.simibubi.create.AllDataComponents;
import net.createmod.catnip.theme.Color;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

import javax.annotation.ParametersAreNonnullByDefault;

/** Shows Create's sequenced assembly progress on GT component items. */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class SequencedAssemblyProgress implements IDurabilityBar {

    @Override
    public float getDurabilityForDisplay(ItemStack stack) {
        var assembly = stack.get(AllDataComponents.SEQUENCED_ASSEMBLY);
        return assembly == null ? 0 : assembly.progress();
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return Color.mixColors(0xFFFFC074, 0xFF46FFE0, getDurabilityForDisplay(stack));
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public boolean render(GuiGraphics graphics, Font font, ItemStack stack, int x, int y) {
        // Vanilla already drew the progress bar. Skip GT's extra durability overlay.
        return false;
    }
}
