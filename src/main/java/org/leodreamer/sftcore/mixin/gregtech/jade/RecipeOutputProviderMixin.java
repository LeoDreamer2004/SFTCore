package org.leodreamer.sftcore.mixin.gregtech.jade;

import com.gregtechceu.gtceu.integration.jade.provider.RecipeOutputProvider;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.ItemStack;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(value = RecipeOutputProvider.class, remap = false)
public abstract class RecipeOutputProviderMixin {

    // A parallel recipe reports its total output, which can exceed ItemStack.CODEC's limit of 99.
    @Unique
    private static final Codec<ItemStack> SFTCORE_OUTPUT_CODEC = RecordCodecBuilder.create(
        instance -> instance.group(
            ItemStack.ITEM_NON_AIR_CODEC.fieldOf("id").forGetter(ItemStack::getItemHolder),
            ExtraCodecs.POSITIVE_INT.fieldOf("count").orElse(1).forGetter(ItemStack::getCount),
            DataComponentPatch.CODEC.optionalFieldOf("components", DataComponentPatch.EMPTY)
                .forGetter(ItemStack::getComponentsPatch)
        ).apply(instance, ItemStack::new)
    );

    @ModifyExpressionValue(
        method = {
            "write(Lcom/gregtechceu/gtceu/api/machine/trait/recipe/RecipeLogic;)Lnet/minecraft/nbt/CompoundTag;",
            "addTooltip(Lnet/minecraft/nbt/CompoundTag;Lsnownee/jade/api/ITooltip;Lnet/minecraft/world/entity/player/Player;Lsnownee/jade/api/BlockAccessor;Lnet/minecraft/world/level/block/entity/BlockEntity;Lsnownee/jade/api/config/IPluginConfig;)V"
        },
        at = @At(
            value = "FIELD", opcode = Opcodes.GETSTATIC,
            target = "Lnet/minecraft/world/item/ItemStack;CODEC:Lcom/mojang/serialization/Codec;"
        ),
        require = 2
    )
    private Codec<ItemStack> sftcore$useRecipeOutputCodec(Codec<ItemStack> original) {
        return SFTCORE_OUTPUT_CODEC;
    }
}
