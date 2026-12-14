package org.leodreamer.sftcore.mixin.gregtech.machine;

import org.leodreamer.sftcore.api.feature.IBlockChangeVersion;
import org.leodreamer.sftcore.api.feature.IMultiblockUpdateCache;

import com.gregtechceu.gtceu.api.multiblock.MultiblockWorldSavedData;
import com.gregtechceu.gtceu.api.multiblock.pattern.IStructureChangeIgnored;
import com.gregtechceu.gtceu.api.multiblock.pattern.PatternState;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import org.spongepowered.asm.mixin.Mixin;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(value = PatternState.class, remap = false)
public abstract class PatternStateMixin {

    @WrapMethod(method = "onBlockStateChanged")
    private void sftcore$mergeStructureNotifications(
        BlockPos pos, BlockState oldState, BlockState newState, Operation<Void> original
    ) {
        var state = (PatternState) (Object) this;
        var controller = state.getController();
        var controllerPos = state.getControllerPos();
        if (
            controller == null || controllerPos == null || pos.equals(controllerPos) ||
                controller.getStructureNames().size() < 2 ||
                oldState.getBlock() == newState.getBlock() && newState.getBlock() instanceof IStructureChangeIgnored ||
                !(state.getContext().getCurrentBlockInfo().getLevel() instanceof ServerLevel level)
        ) {
            original.call(pos, oldState, newState);
            return;
        }
        long version = ((IBlockChangeVersion) level).sftcore$getBlockChangeVersion();
        if (version < 0) {
            original.call(pos, oldState, newState);
            return;
        }
        var data = MultiblockWorldSavedData.getOrCreate(level);
        var updateCache = (IMultiblockUpdateCache) data;
        if (!updateCache.sftcore$beginStructureCheck(controllerPos, version)) {
            return;
        }
        // One upstream callback already checks every substructure, synchronously.
        original.call(pos, oldState, newState);
        if (!controller.isRemoved()) {
            for (String name : controller.getStructureNames()) {
                var checked = controller.getPatternState(name);
                // Upstream indexes `this` inside that loop; index the actual checked substructure as well.
                data.addMapping(checked);
            }
            if (((IBlockChangeVersion) level).sftcore$getBlockChangeVersion() == version) {
                // Invalidating the default structure can remove the controller's previous index and token.
                updateCache.sftcore$beginStructureCheck(controllerPos, version);
            }
        }
    }
}
