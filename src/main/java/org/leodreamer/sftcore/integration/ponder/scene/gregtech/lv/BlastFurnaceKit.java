package org.leodreamer.sftcore.integration.ponder.scene.gregtech.lv;

import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderMultiblock;

import com.gregtechceu.gtceu.api.block.MetaMachineBlock;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.machines.GTMultiMachines;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.ParametersAreNonnullByDefault;

import static com.gregtechceu.gtceu.api.GTValues.LV;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
final class BlastFurnaceKit {

    // The build doubles as the packing list. Keep the controller, casings and coils in the first row.
    private final Map<BlockPos, BlockState> layout = new LinkedHashMap<>();

    BlastFurnaceKit() {
        part(BlockPos.ZERO, GTMultiMachines.ELECTRIC_BLAST_FURNACE.getBlock(), Direction.NORTH);
        var casing = GTBlocks.CASING_INVAR_HEATPROOF.getDefaultState();
        layout.put(new BlockPos(0, 0, 1), casing);
        layout.put(new BlockPos(0, 0, 2), casing);
        for (int x = -1; x <= 1; x++) {
            for (int z = 0; z <= 2; z++) {
                if (x == 0 && z == 1) {
                    continue;
                }
                var coil = GTBlocks.COIL_CUPRONICKEL.getDefaultState();
                layout.put(new BlockPos(x, 1, z), coil);
                layout.put(new BlockPos(x, 2, z), coil);
                layout.put(new BlockPos(x, 3, z), casing);
            }
        }
        part(new BlockPos(-1, 0, 0), GTMachines.ITEM_IMPORT_BUS[LV].getBlock(), Direction.NORTH);
        part(new BlockPos(1, 0, 0), GTMachines.ITEM_EXPORT_BUS[LV].getBlock(), Direction.NORTH);
        part(new BlockPos(1, 0, 1), GTMachines.FLUID_IMPORT_HATCH[LV].getBlock(), Direction.EAST);
        part(new BlockPos(-1, 0, 2), GTMachines.ENERGY_INPUT_HATCH[LV].getBlock(), Direction.SOUTH);
        part(new BlockPos(1, 0, 2), GTMachines.ENERGY_INPUT_HATCH[LV].getBlock(), Direction.SOUTH);
        part(new BlockPos(-1, 0, 1), GTMachines.MAINTENANCE_HATCH.getBlock(), Direction.WEST);
        part(new BlockPos(0, 3, 1), GTMachines.MUFFLER_HATCH[LV].getBlock(), Direction.UP);
    }

    private void part(BlockPos offset, MetaMachineBlock block, Direction face) {
        layout.put(offset, block.defaultBlockState().setValue(block.getRotationState().property, face));
    }

    List<ItemStack> materials() {
        var counts = new LinkedHashMap<Block, Integer>();
        layout.values().forEach(state -> counts.merge(state.getBlock(), 1, Integer::sum));
        return counts.entrySet().stream().map(entry -> new ItemStack(entry.getKey(), entry.getValue())).toList();
    }

    PonderMultiblock at(BlockPos controller) {
        return new PonderMultiblock(layout, controller, Direction.NORTH);
    }
}
