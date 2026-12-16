package org.leodreamer.sftcore.mixin.xaero;

import net.minecraft.client.multiplayer.ClientLevel;

import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import xaero.map.MapProcessor;

@Pseudo
@Mixin(value = MapProcessor.class, remap = false)
public abstract class MapProcessorMixin {

    @Shadow
    @Nullable
    private ClientLevel world;
    @Shadow
    @Nullable
    private ClientLevel newWorld;
    @Shadow
    @Nullable
    public ClientLevel mainWorld;

    // The map runner finishes saving asynchronously after logout, not on dimension changes.
    @Inject(method = "run", at = @At("RETURN"))
    private void sftcore$releaseWorlds(CallbackInfo ci) {
        world = newWorld = mainWorld = null;
        var processor = (MapProcessor) (Object) this;
        processor.getWorldDataHandler().prepareSingleplayer(null, processor);
    }
}
