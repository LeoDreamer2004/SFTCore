package org.leodreamer.sftcore.mixin.curios;

import org.leodreamer.sftcore.client.gui.ItemTooltipCache;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import top.theillusivec4.curios.client.ClientEventHandler;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

@Pseudo
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(value = ClientEventHandler.class, remap = false)
public abstract class ClientEventHandlerMixin {

    // Curios checks the same slots in both onAttributeTooltip and onTooltip.
    @WrapMethod(method = "getItemStackSlots")
    private static List<String> sftcore$reuseSlots(
        ItemStack stack, @Nullable Player player, Operation<List<String>> original
    ) {
        return ItemTooltipCache.curioSlots(stack, player, () -> original.call(stack, player));
    }
}
