package org.leodreamer.sftcore.mixin.ponder;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

import appeng.blockentity.networking.CableBusBlockEntity;
import mekanism.common.tile.transmitter.TileEntityMechanicalPipe;
import net.createmod.catnip.levelWrappers.SchematicLevel;
import net.createmod.ponder.api.level.PonderLevel;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.spongepowered.asm.mixin.Mixin;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(value = PonderLevel.class, remap = false)
public abstract class PonderLevelMixin extends SchematicLevel {

    protected PonderLevelMixin(Level original) {
        super(original);
    }

    @Override
    public ModelData getModelData(BlockPos pos) {
        // Ponder has no client chunk model-data cache for pipe ports or ME cable connections.
        var entity = getBlockEntity(pos);
        if (entity instanceof TileEntityMechanicalPipe || entity instanceof CableBusBlockEntity) {
            return entity.getModelData();
        }
        return super.getModelData(pos);
    }
}
