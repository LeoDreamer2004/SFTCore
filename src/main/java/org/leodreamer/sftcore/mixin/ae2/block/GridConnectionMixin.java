package org.leodreamer.sftcore.mixin.ae2.block;

import org.leodreamer.sftcore.common.machine.trait.WirelessGridHolder;

import net.minecraft.core.Direction;

import appeng.api.networking.IGridNode;
import appeng.me.GridConnection;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = GridConnection.class, remap = false)
public abstract class GridConnectionMixin {

    // AE merges the grids before notifying the endpoints. Do not bridge two ME networks even for one tick.
    @Inject(method = "create", at = @At("HEAD"))
    private static void sftcore$preferCable(
        IGridNode a, IGridNode b, @Nullable Direction direction, CallbackInfoReturnable<GridConnection> cir
    ) {
        if (direction != null) {
            WirelessGridHolder.beforeCableConnection(a);
            WirelessGridHolder.beforeCableConnection(b);
        }
    }
}
