package org.leodreamer.sftcore.mixin.ae2.block;

import org.leodreamer.sftcore.integration.ae2.feature.IPatternClear;
import org.leodreamer.sftcore.integration.ae2.item.MemoryCardUtils;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import appeng.parts.AEBasePart;
import appeng.parts.crafting.PatternProviderPart;
import com.glodblock.github.extendedae.common.parts.PartExPatternProvider;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(AEBasePart.class)
public class AEBasePartMixin {

    @WrapMethod(method = "useMemoryCard", remap = false)
    private boolean sftcore$copyOrCutPatterns(ItemStack memCardIS, Player player, Operation<Boolean> original) {
        var cutting = MemoryCardUtils.isCutting(player);
        if (cutting == MemoryCardUtils.CuttingResult.DANGER) {
            MemoryCardUtils.sendDangerousWarning(player);
            return true;
        }
        boolean handled = original.call(memCardIS, player);
        if (handled && !player.level().isClientSide && cutting == MemoryCardUtils.CuttingResult.YES) {
            var self = (Object) this;
            if (self instanceof PatternProviderPart patternProvider) {
                ((IPatternClear) patternProvider.getLogic()).sftcore$clearPatterns(player);
            } else if (self instanceof PartExPatternProvider patternProvider) {
                ((IPatternClear) patternProvider.getLogic()).sftcore$clearPatterns(player);
            }
        }
        return handled;
    }
}
