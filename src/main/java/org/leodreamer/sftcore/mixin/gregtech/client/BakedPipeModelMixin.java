package org.leodreamer.sftcore.mixin.gregtech.client;

import com.gregtechceu.gtceu.api.pipenet.IPipeNode;
import com.gregtechceu.gtceu.client.model.GTModelProperties;
import com.gregtechceu.gtceu.client.model.pipe.BakedPipeModel;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.createmod.ponder.api.level.PonderLevel;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(value = BakedPipeModel.class, remap = false)
public abstract class BakedPipeModelMixin {

    @ModifyReturnValue(method = "getModelData", at = @At("RETURN"))
    private ModelData sftcore$ponderConnections(ModelData data, BlockAndTintGetter level, BlockPos pos) {
        // Ponder has no client chunk model data cache. Read the scene's connections directly.
        if (level instanceof PonderLevel && level.getBlockEntity(pos) instanceof IPipeNode<?, ?> pipe) {
            return data.derive()
                .with(GTModelProperties.PIPE_CONNECTION_MASK, pipe.getVisualConnections())
                .with(GTModelProperties.PIPE_BLOCKED_MASK, pipe.getBlockedConnections())
                .build();
        }
        return data;
    }
}
