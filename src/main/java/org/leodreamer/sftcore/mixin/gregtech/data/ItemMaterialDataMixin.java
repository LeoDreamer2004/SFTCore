package org.leodreamer.sftcore.mixin.gregtech.data;

import org.leodreamer.sftcore.integration.gregtech.FluidMaterialLookupCache;

import com.gregtechceu.gtceu.api.data.chemical.material.ItemMaterialData;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.chemical.material.stack.MaterialEntry;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(value = ItemMaterialData.class, remap = false)
public class ItemMaterialDataMixin {

    @Inject(method = "reinitializeMaterialData", at = @At("HEAD"))
    private static void sftcore$invalidateFluidLookup(CallbackInfo ci) {
        FluidMaterialLookupCache.invalidate();
    }

    @WrapOperation(
        method = "registerItemEntry",
        at = @At(
            value = "INVOKE",
            target = "Lcom/gregtechceu/gtceu/api/data/tag/TagPrefix;getAllItemTags(Lcom/gregtechceu/gtceu/api/data/chemical/material/Material;)Ljava/util/List;"
        )
    )
    private static List<TagKey<Item>> sftcore$indexTags(
        TagPrefix prefix, Material material, Operation<List<TagKey<Item>>> original,
        @Local(argsOnly = true) MaterialEntry entry
    ) {
        if (prefix.getClass() != TagPrefix.class) {
            return original.call(prefix, material);
        }
        // Consume the tags here so the original loop needs no intermediate stream or list.
        for (var type : ((TagPrefixAccessor) prefix).sftcore$getTags()) {
            var tag = type.getTag(prefix, material);
            if (tag != null) {
                ItemMaterialData.TAG_MATERIAL_ENTRY.putIfAbsent(tag, entry);
            }
        }
        return List.of();
    }
}
