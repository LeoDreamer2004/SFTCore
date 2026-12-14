package org.leodreamer.sftcore.mixin.ftbultimine;

import org.leodreamer.sftcore.integration.ftbultimine.DeferredDrops;

import net.minecraft.world.entity.item.ItemEntity;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.neoforged.neoforge.common.CommonHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

@Mixin(value = CommonHooks.class, remap = false)
public abstract class CommonHooksMixin {

    @ModifyExpressionValue(
        method = "handleBlockDrops", at = @At(
            value = "INVOKE",
            target = "Lnet/neoforged/neoforge/event/level/BlockDropsEvent;getDrops()Ljava/util/List;"
        )
    )
    private static List<ItemEntity> sftcore$collectAfterEvent(List<ItemEntity> drops) {
        return drops instanceof DeferredDrops deferred && deferred.collect() ? List.of() : drops;
    }
}
