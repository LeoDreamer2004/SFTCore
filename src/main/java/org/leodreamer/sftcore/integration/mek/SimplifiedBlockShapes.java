package org.leodreamer.sftcore.integration.mek;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.common.config.SFTStartupConfig;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import mekanism.common.content.blocktype.BlockShapes;
import mekanism.common.util.VoxelShapeUtils;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.NewRegistryEvent;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@EventBusSubscriber(modid = SFTCore.MOD_ID)
public final class SimplifiedBlockShapes {

    // Mekanism can build its shapes before SFTCore registers the startup config.
    private static final List<Runnable> RESTORE_ORIGINALS = new ArrayList<>(3);

    private SimplifiedBlockShapes() {}

    public static VoxelShape[] digitalMiner(VoxelShape[] parts) {
        RESTORE_ORIGINALS.add(
            () -> VoxelShapeUtils.setShape(VoxelShapeUtils.combine(parts), BlockShapes.DIGITAL_MINER)
        );
        return new VoxelShape[] {
            // Body, display, front port, side ports and underside connector.
            Block.box(-8, 3, -9, 24, 32, 31.99),
            Block.box(-14, 16.5, -13, 30, 27, -9),
            Block.box(3, 10, -16, 13, 13, -9),
            Block.box(-16, 4, 4, 32, 12, 12),
            Block.box(4, 0, -6, 12, 3, 12),
            // Leave the gaps between the four legs open.
            Block.box(-15, 0, -8, -8, 30, 2),
            Block.box(24, 0, -8, 31, 30, 2),
            Block.box(-15, 0, 21, -8, 30, 31),
            Block.box(24, 0, 21, 31, 30, 31)
        };
    }

    public static VoxelShape[] seismicVibrator(VoxelShape[] parts) {
        RESTORE_ORIGINALS.add(
            () -> VoxelShapeUtils.setShape(VoxelShapeUtils.combine(parts), BlockShapes.SEISMIC_VIBRATOR)
        );
        return enclosingBox(parts);
    }

    public static VoxelShape[] logisticalSorter(VoxelShape[] parts) {
        RESTORE_ORIGINALS.add(() -> {
            // Mekanism rotates the sorter to north before generating the six inverted facings.
            var shape = VoxelShapeUtils.rotate(VoxelShapeUtils.combine(parts), Direction.NORTH);
            VoxelShapeUtils.setShape(shape, BlockShapes.LOGISTICAL_SORTER, true, true);
        });
        return enclosingBox(parts);
    }

    private static VoxelShape[] enclosingBox(VoxelShape[] parts) {
        var bounds = Arrays.stream(parts)
            .filter(part -> !part.isEmpty())
            .map(VoxelShape::bounds)
            .reduce(AABB::minmax)
            .map(Shapes::create)
            .orElseGet(Shapes::empty);
        return new VoxelShape[] { bounds };
    }

    // All mod constructors have finished, but no block state has cached its collision shape yet.
    @SubscribeEvent
    public static void applyConfig(NewRegistryEvent event) {
        if (!SFTStartupConfig.SIMPLIFY_COLLISION_SHAPES.getAsBoolean()) {
            RESTORE_ORIGINALS.forEach(Runnable::run);
        }
        RESTORE_ORIGINALS.clear();
    }
}
