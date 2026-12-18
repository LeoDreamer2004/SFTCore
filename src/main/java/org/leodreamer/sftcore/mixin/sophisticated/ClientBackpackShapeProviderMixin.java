package org.leodreamer.sftcore.mixin.sophisticated;

import org.leodreamer.sftcore.client.model.BackpackShapeCache;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.p3pp3rf1y.sophisticatedbackpacks.client.render.ClientBackpackShapeProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

@Pseudo
@Mixin(value = ClientBackpackShapeProvider.class, remap = false)
public abstract class ClientBackpackShapeProviderMixin {

    @WrapMethod(method = "rebuildShapes")
    private void sftcore$scopeShapeCache(Operation<Void> original) {
        BackpackShapeCache.duringRebuild(original::call);
    }
}
