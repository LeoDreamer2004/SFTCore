package org.leodreamer.sftcore.mixin.gregtech.jade;

import org.leodreamer.sftcore.common.machine.multiblock.part.WildcardMEPatternBufferPartMachine;

import com.gregtechceu.gtceu.integration.ae2.machine.MEPatternBufferPartMachine;
import com.gregtechceu.gtceu.integration.jade.provider.GTItemStorageProvider;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.world.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import snownee.jade.api.Accessor;
import snownee.jade.api.view.ViewGroup;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(value = GTItemStorageProvider.class, remap = false)
public abstract class GTItemStorageProviderMixin {

    @Inject(method = "getGroups", at = @At("HEAD"), cancellable = true)
    private void sftcore$skipUnusedBusInventory(
        Accessor<?> accessor, CallbackInfoReturnable<List<ViewGroup<ItemStack>>> cir
    ) {
        // These buses disable their normal item inventory. Dedicated providers handle the buffer and patterns.
        var target = accessor.getTarget();
        if (target instanceof MEPatternBufferPartMachine || target instanceof WildcardMEPatternBufferPartMachine) {
            cir.setReturnValue(List.of());
        }
    }
}
