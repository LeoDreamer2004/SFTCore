package org.leodreamer.sftcore.mixin.create;

import org.leodreamer.sftcore.common.config.SFTClientConfig;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.simibubi.create.foundation.item.KineticStats;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(value = KineticStats.class, remap = false)
public abstract class KineticStatsMixin {

    // Create inserts a blank line before appending the stress stats with addAll.
    @WrapOperation(
        method = "modify",
        at = @At(value = "INVOKE", target = "Ljava/util/List;add(Ljava/lang/Object;)Z")
    )
    private boolean sftcore$skipStressSeparator(List<Component> tooltip, Object line, Operation<Boolean> original) {
        if (line == CommonComponents.EMPTY && SFTClientConfig.ALLOY_TOOLTIPS.getAsBoolean()) {
            return false;
        }
        return original.call(tooltip, line);
    }
}
