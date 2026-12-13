package org.leodreamer.sftcore.integration.ponder.api.ae2;

import org.leodreamer.sftcore.integration.ponder.api.SFTSceneBuilder;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;

import appeng.api.util.AEColor;
import appeng.blockentity.networking.CableBusBlockEntity;
import appeng.core.definitions.AEBlocks;
import appeng.core.definitions.AEParts;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class PonderMECable {

    private PonderMECable() {}

    public static void place(SFTSceneBuilder scene, BlockPos pos, Direction... connections) {
        scene.world().setBlock(pos, AEBlocks.CABLE_BUS.block().defaultBlockState());
        scene.world().modifyBlockEntity(pos, CableBusBlockEntity.class, bus -> {
            var cable = bus.addPart(AEParts.GLASS_CABLE.item(AEColor.TRANSPARENT), null, null);
            if (cable != null) {
                // AE2's visual snapshot supplies the connections normally resolved by the server grid.
                var sides = new ListTag();
                for (var side : connections) {
                    sides.add(StringTag.valueOf(side.getSerializedName()));
                }
                var visual = new CompoundTag();
                visual.put("connections", sides);
                cable.readVisualStateFromNBT(visual);
            }
        });
    }
}
