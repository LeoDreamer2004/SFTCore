package org.leodreamer.sftcore.mixin.gregtech.client;

import com.gregtechceu.gtceu.client.mui.schema.MutableSchema;
import com.gregtechceu.gtceu.client.renderer.PatternPreviewRenderer;

import net.minecraft.core.BlockPos;

import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = PatternPreviewRenderer.class, remap = false)
public interface PatternPreviewRendererAccessor {

    @Accessor("schema")
    @Nullable
    MutableSchema sftcore$schema();

    @Accessor("controllerPos")
    void sftcore$setControllerPos(@Nullable BlockPos pos);
}
