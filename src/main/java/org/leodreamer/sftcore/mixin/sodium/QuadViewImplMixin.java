package org.leodreamer.sftcore.mixin.sodium;

import net.caffeinemc.mods.sodium.client.model.quad.ModelQuadView;
import net.caffeinemc.mods.sodium.client.render.frapi.mesh.QuadViewImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;

@Pseudo
@Mixin(value = QuadViewImpl.class, remap = false)
public abstract class QuadViewImplMixin implements ModelQuadView {

    /** Restores the legacy name used by GTM's bloom renderer. */
    @Unique
    @SuppressWarnings("unused")
    public int getAccurateNormal(int vertexIndex) {
        return sodium$getAccurateNormal(vertexIndex);
    }
}
