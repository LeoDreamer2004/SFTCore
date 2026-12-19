package org.leodreamer.sftcore.mixin.jei;

import org.leodreamer.sftcore.common.config.SFTClientConfig;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.world.inventory.tooltip.TooltipComponent;

import com.mojang.datafixers.util.Either;
import mezz.jei.neoforge.platform.ItemStackHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(value = ItemStackHelper.class, remap = false)
public abstract class ItemStackHelperMixin {

    // JEI detects existing attribution by reading the original text after a dry run of the render hooks.
    // NeoForge reuses an ArrayList in place, so our title and footer would hide both probe lines from JEI.
    @ModifyArg(
        method = "gatherTooltipLines",
        at = @At(
            value = "INVOKE",
            target = "Lnet/neoforged/neoforge/client/ClientHooks;gatherTooltipComponentsFromElements(Lnet/minecraft/world/item/ItemStack;Ljava/util/List;IIILnet/minecraft/client/gui/Font;)Ljava/util/List;"
        ),
        index = 1
    )
    private List<Either<FormattedText, TooltipComponent>> sftcore$copyForRendering(
        List<Either<FormattedText, TooltipComponent>> lines
    ) {
        return SFTClientConfig.ALLOY_TOOLTIPS.getAsBoolean() ? new ArrayList<>(lines) : lines;
    }
}
