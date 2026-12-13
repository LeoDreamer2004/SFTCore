package org.leodreamer.sftcore.mixin.ponder;

import org.leodreamer.sftcore.integration.ponder.api.PonderCamera;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.world.phys.Vec3;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.mojang.blaze3d.vertex.PoseStack;
import net.createmod.ponder.foundation.PonderScene;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(value = PonderScene.SceneTransform.class, remap = false)
public abstract class SceneTransformMixin implements PonderCamera {

    @Unique
    private @Nullable PonderScene sftcore$scene;
    @Unique
    private int sftcore$start;
    @Unique
    private View sftcore$from = View.DEFAULT;
    @Unique
    private View sftcore$target = View.DEFAULT;

    @Override
    public void sftcore$moveTo(PonderScene scene, View target) {
        sftcore$scene = scene;
        sftcore$start = scene.getCurrentTime();
        sftcore$from = sftcore$target;
        sftcore$target = target;
    }

    @Unique
    private View sftcore$view(float partialTicks) {
        if (sftcore$scene == null || sftcore$scene.getCurrentTime() < sftcore$start) {
            return View.DEFAULT;
        }
        float elapsed = sftcore$scene.getCurrentTime() - sftcore$start + partialTicks;
        return elapsed >= MOVE_TICKS ? sftcore$target : sftcore$from.lerp(sftcore$target, elapsed / MOVE_TICKS);
    }

    @ModifyReturnValue(
        method = "apply(Lcom/mojang/blaze3d/vertex/PoseStack;F)Lcom/mojang/blaze3d/vertex/PoseStack;",
        at = @At("RETURN")
    )
    private PoseStack sftcore$focus(PoseStack result, PoseStack ms, float pt) {
        var view = sftcore$view(pt);
        if (view != View.DEFAULT) {
            var offset = view.offset();
            result.translate(offset.x, offset.y, offset.z);
            result.scale(view.zoom(), view.zoom(), view.zoom());
        }
        return result;
    }

    // Ponder computes picking rays separately from its scene-to-screen matrix.
    @ModifyReturnValue(method = "screenToScene", at = @At("RETURN"))
    private Vec3 sftcore$projectBack(Vec3 result, double x, double y, int depth, float pt) {
        var view = sftcore$view(pt);
        return view == View.DEFAULT ? result : result.subtract(view.offset()).scale(1 / view.zoom());
    }
}
