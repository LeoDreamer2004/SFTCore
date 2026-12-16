package org.leodreamer.sftcore.mixin.balm;

import net.minecraft.client.resources.model.ModelBakery;

import net.blay09.mods.balm.neoforge.client.rendering.NeoForgeBalmModels;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = NeoForgeBalmModels.class, remap = false)
public interface NeoForgeBalmModelsAccessor {

    @Accessor("modelBakery")
    static ModelBakery sftcore$getModelBakery() {
        throw new AssertionError();
    }

    @Accessor("textureGetter")
    static void sftcore$setTextureGetter(@Nullable ModelBakery.TextureGetter getter) {
        throw new AssertionError();
    }
}
