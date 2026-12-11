package org.leodreamer.sftcore.mixin.vanilla;

import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Ingredient.class)
public abstract class IngredientMixin {

    @Shadow
    @Final
    private Ingredient.Value[] values;

    @Inject(
        method = "test(Lnet/minecraft/world/item/ItemStack;)Z",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/item/crafting/Ingredient;getItems()[Lnet/minecraft/world/item/ItemStack;"
        ),
        cancellable = true
    )
    private void sftcore$testSingleItem(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        // Vanilla has already handled null stacks, custom ingredients and empty ingredients here.
        if (values.length == 1 && values[0] instanceof Ingredient.ItemValue(ItemStack item)) {
            cir.setReturnValue(stack.getItem() == item.getItem());
        } else if (values.length == 1 && values[0] instanceof Ingredient.TagValue(TagKey<Item> tag)) {
            cir.setReturnValue(stack.is(tag));
        }
    }
}
