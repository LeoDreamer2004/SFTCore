package org.leodreamer.sftcore.api.kinetics;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

import org.jetbrains.annotations.Nullable;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public interface IKineticNetwork {

    Long sftcore$getId();

    void sftcore$addStressConsumer(
        @Nullable Level level,
        @Nullable BlockPos pos,
        float stressImpact,
        float speed,
        @Nullable IKineticConsumer consumer
    );

    void sftcore$updateStressConsumer(
        @Nullable Level level,
        @Nullable BlockPos pos,
        float stressImpact,
        float speed,
        @Nullable IKineticConsumer consumer
    );

    default void sftcore$removeStressConsumer(@Nullable Level level, @Nullable BlockPos pos) {
        sftcore$removeStressConsumer(level, pos, true);
    }

    void sftcore$removeStressConsumer(@Nullable Level level, @Nullable BlockPos pos, boolean updateNetwork);

    boolean sftcore$isOverstressed();
}
