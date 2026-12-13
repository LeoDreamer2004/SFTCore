package org.leodreamer.sftcore.integration.ponder.api;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import net.createmod.ponder.foundation.PonderScene;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public interface PonderCamera {

    int MOVE_TICKS = 16;

    void sftcore$moveTo(PonderScene scene, View target);

    record View(Vec3 offset, float zoom) {

        public static final View DEFAULT = new View(Vec3.ZERO, 1);

        public View lerp(View target, float progress) {
            float t = progress * progress * (3 - 2 * progress);
            return new View(offset.lerp(target.offset, t), Mth.lerp(t, zoom, target.zoom));
        }
    }
}
