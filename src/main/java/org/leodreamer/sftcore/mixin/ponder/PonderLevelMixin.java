package org.leodreamer.sftcore.mixin.ponder;

import org.leodreamer.sftcore.integration.ponder.api.PonderSectionBuffers;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

import appeng.blockentity.AEBaseBlockEntity;
import mekanism.common.tile.transmitter.TileEntityMechanicalPipe;
import net.createmod.catnip.levelWrappers.SchematicLevel;
import net.createmod.ponder.api.level.PonderLevel;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(value = PonderLevel.class, remap = false)
public abstract class PonderLevelMixin extends SchematicLevel implements PonderSectionBuffers.Level {

    @Unique
    private boolean sftcore$batchedLayers;

    protected PonderLevelMixin(Level original) {
        super(original);
    }

    @Override
    public void sftcore$enableBatchedLayers() {
        sftcore$batchedLayers = true;
    }

    @Override
    public boolean sftcore$hasBatchedLayers() {
        return sftcore$batchedLayers;
    }

    @Override
    public ModelData getModelData(BlockPos pos) {
        // Ponder has no client chunk model-data cache for pipe ports, ME connections or drive cells.
        var entity = getBlockEntity(pos);
        if (entity instanceof TileEntityMechanicalPipe || entity instanceof AEBaseBlockEntity) {
            return entity.getModelData();
        }
        return super.getModelData(pos);
    }
}
