package org.leodreamer.sftcore.mixin.gregtech.xei;

import org.leodreamer.sftcore.SFTCore;

import com.gregtechceu.gtceu.api.capability.GTCapabilityHelper;
import com.gregtechceu.gtceu.common.recipe.type.EquipmentFoundryRecipe;
import com.gregtechceu.gtceu.integration.recipeviewer.emi.recipe.GTModuleEMIRecipe;

import net.minecraft.world.item.ItemStack;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Arrays;
import java.util.stream.Stream;

@Mixin(value = GTModuleEMIRecipe.class, remap = false)
public abstract class GTModuleEMIRecipeMixin {

    @ModifyExpressionValue(
        method = "addRecipes",
        at = @At(value = "INVOKE", target = "Ljava/util/List;stream()Ljava/util/stream/Stream;")
    )
    private static Stream<EquipmentFoundryRecipe> sftcore$filterUnavailablePreviews(
        Stream<EquipmentFoundryRecipe> recipes
    ) {
        return recipes.flatMap(recipe -> {
            var equipment = recipe.getEquipment().getItems();
            var entries = recipe.getEntries().stream()
                .filter(entry -> sftcore$hasPreview(entry, equipment))
                .toList();
            if (entries.size() == recipe.getEntries().size()) {
                return Stream.of(recipe);
            }
            SFTCore.LOGGER.warn(
                "Equipment foundry preview {}: omitted {} unavailable module tiers",
                recipe.getId(), recipe.getEntries().size() - entries.size()
            );
            if (entries.isEmpty()) {
                return Stream.empty();
            }
            return Stream.of(new EquipmentFoundryRecipe(recipe.getId(), recipe.getEquipment(), entries));
        });
    }

    @Unique
    private static boolean sftcore$hasPreview(EquipmentFoundryRecipe.TierEntry entry, ItemStack[] equipment) {
        if (entry.ingredient().getItems().length == 0) {
            return false;
        }
        return Arrays.stream(equipment).anyMatch(stack -> {
            var modularItem = GTCapabilityHelper.getModularItem(stack);
            return modularItem != null && modularItem.attach(entry.moduleForTier(), ItemStack.EMPTY, true) != null;
        });
    }
}
