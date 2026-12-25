package org.leodreamer.sftcore.mixin.gregtech.blockentity;

import com.gregtechceu.gtceu.api.sync_system.managed.ManagedSyncBlockEntity;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(value = ManagedSyncBlockEntity.class, remap = false)
public abstract class ManagedSyncBlockEntityMixin extends BlockEntity {

    @Unique
    private @Nullable LevelChunk sftcore$ownerChunk;

    protected ManagedSyncBlockEntityMixin(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @WrapWithCondition(
        method = "setChanged", at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;blockEntityChanged(Lnet/minecraft/core/BlockPos;)V"
        )
    )
    private boolean sftcore$needsChunkMark(Level level, BlockPos pos) {
        if (!(level instanceof ServerLevel server) || isRemoved() || !server.getServer().isSameThread()) {
            return true;
        }
        var chunk = sftcore$ownerChunk;
        if (chunk == null) {
            chunk = server.getChunkSource().getChunkNow(
                SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ())
            );
            if (chunk == null || chunk.getBlockEntities().get(pos) != this) {
                return true;
            }
            sftcore$ownerChunk = chunk;
        }
        // Saving clears this flag, even within a tick. Let vanilla perform the first mark after each save.
        return !chunk.isUnsaved();
    }

    @Override
    public void setLevel(Level level) {
        sftcore$ownerChunk = null;
        super.setLevel(level);
    }

    @Override
    public void setRemoved() {
        sftcore$ownerChunk = null;
        super.setRemoved();
    }
}
