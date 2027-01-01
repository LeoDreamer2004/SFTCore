package org.leodreamer.sftcore.mixin.gregtech.client;

import org.leodreamer.sftcore.client.model.OpticalMonitorConnections;
import org.leodreamer.sftcore.common.machine.multiblock.part.OpticalMonitorMachine;

import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.client.model.ctm.CTMMeshBuilder;
import com.gregtechceu.gtceu.client.model.machine.MachineModel;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(value = MachineModel.class, remap = false)
public abstract class MachineModelMixin {

    @WrapOperation(
        method = "renderMachine",
        at = @At(
            value = "INVOKE",
            target = "Lcom/gregtechceu/gtceu/client/model/ctm/CTMMeshBuilder;buildCTMQuads(Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Ljava/util/List;Lnet/minecraft/core/Direction;)Ljava/util/List;"
        )
    )
    private List<BakedQuad> sftcore$connectMonitor(
        BlockAndTintGetter level, BlockPos pos, BlockState state, List<BakedQuad> quads, Direction side,
        Operation<List<BakedQuad>> original, @Local(argsOnly = true) @Nullable MetaMachine machine
    ) {
        if (
            !(machine instanceof OpticalMonitorMachine monitor) || side != monitor.getFrontFacing() || quads.isEmpty()
        ) {
            return original.call(level, pos, state, quads, side);
        }
        // The hull joins the machine wall, but the light strip only joins matching displays.
        var housing = new ArrayList<BakedQuad>(quads.size());
        var panel = new ArrayList<BakedQuad>(2);
        for (var quad : quads) {
            (OpticalMonitorConnections.isPanel(quad) ? panel : housing).add(quad);
        }
        var result = original.call(level, pos, state, housing, side);
        if (!panel.isEmpty()) {
            var connections = new OpticalMonitorConnections(monitor);
            connections.fillSubmapCache(level, pos, state, side);
            result.addAll(CTMMeshBuilder.buildCTMQuads(connections, panel, side));
        }
        return result;
    }
}
