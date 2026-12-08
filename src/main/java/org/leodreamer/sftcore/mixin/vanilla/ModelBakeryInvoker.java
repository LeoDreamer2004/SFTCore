package org.leodreamer.sftcore.mixin.vanilla;

import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.resources.ResourceLocation;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(ModelBakery.class)
public interface ModelBakeryInvoker {

    @Invoker("getModel")
    UnbakedModel sftcore$getModel(ResourceLocation location);
}
