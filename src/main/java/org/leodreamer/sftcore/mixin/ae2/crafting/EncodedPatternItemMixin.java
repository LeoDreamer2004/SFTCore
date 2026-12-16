package org.leodreamer.sftcore.mixin.ae2.crafting;

import org.leodreamer.sftcore.integration.ae2.logic.ProcessingPatternCache;

import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;

import appeng.api.crafting.EncodedPatternDecoder;
import appeng.api.crafting.IPatternDetails;
import appeng.api.stacks.AEItemKey;
import appeng.core.definitions.AEItems;
import appeng.crafting.pattern.EncodedPatternItem;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = EncodedPatternItem.class, remap = false)
public abstract class EncodedPatternItemMixin implements ItemLike {

    @WrapOperation(
        method = {
            "decode(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/level/Level;)Lappeng/api/crafting/IPatternDetails;",
            "decode(Lappeng/api/stacks/AEItemKey;Lnet/minecraft/world/level/Level;)Lappeng/api/crafting/IPatternDetails;",
            "appendHoverText"
        },
        at = @At(
            value = "INVOKE",
            target = "Lappeng/api/crafting/EncodedPatternDecoder;decode(Lappeng/api/stacks/AEItemKey;Lnet/minecraft/world/level/Level;)Lappeng/api/crafting/IPatternDetails;"
        )
    )
    private IPatternDetails sftcore$reuseProcessingPattern(
        EncodedPatternDecoder<?> decoder, AEItemKey key, Level level, Operation<IPatternDetails> original
    ) {
        // Other decoders may retain recipes or mutable substitution state.
        if (level == null || key == null || key.getItem() != asItem() || !AEItems.PROCESSING_PATTERN.is(key)) {
            return original.call(decoder, key, level);
        }
        return ProcessingPatternCache.of(level).decode(key, () -> original.call(decoder, key, level));
    }
}
