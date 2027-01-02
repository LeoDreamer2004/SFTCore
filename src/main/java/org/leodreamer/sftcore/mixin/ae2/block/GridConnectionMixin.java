package org.leodreamer.sftcore.mixin.ae2.block;

import org.leodreamer.sftcore.common.machine.simple.me.WirelessGridHolder;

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
        IGridNode aNode, IGridNode bNode, @Nullable Direction fromAtoB, CallbackInfoReturnable<GridConnection> cir
    ) {
        if (fromAtoB != null) {
            WirelessGridHolder.beforeCableConnection(aNode);
            WirelessGridHolder.beforeCableConnection(bNode);
        }
    }
}
