package org.leodreamer.sftcore.mixin.mekanism;

import net.minecraft.core.Direction;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import mekanism.client.render.MekanismRenderer.Model3D;
import mekanism.client.render.transmitter.RenderMechanicalPipe;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Slice;

@Mixin(value = RenderMechanicalPipe.class, remap = false)
public abstract class RenderMechanicalPipeMixin {

    // In 10.7.19 the center and horizontal arms return before the cache write for vertical arms.
    // The center's six visibility flags are all reset by render() before each use.
    @ModifyReturnValue(
        method = "getModel(Lnet/minecraft/core/Direction;Lnet/neoforged/neoforge/fluids/FluidStack;IZ)" +
            "Lmekanism/client/render/MekanismRenderer$Model3D;",
        at = @At("RETURN"),
        slice = @Slice(
            to = @At(
                value = "INVOKE",
                target = "Lit/unimi/dsi/fastutil/ints/Int2ObjectMap;put(ILjava/lang/Object;)Ljava/lang/Object;"
            )
        )
    )
    private Model3D sftcore$cacheMissingModels(
        Model3D model, @Nullable Direction side, FluidStack fluid, int stage, boolean renderBase,
        @Local(name = "modelMap") Int2ObjectMap<Model3D> modelMap
    ) {
        modelMap.put(stage, model);
        return model;
    }
}
