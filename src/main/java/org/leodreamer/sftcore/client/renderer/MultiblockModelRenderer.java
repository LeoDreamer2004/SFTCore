package org.leodreamer.sftcore.client.renderer;

import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.client.model.machine.MachineModel;
import com.gregtechceu.gtceu.client.renderer.BlockEntityWithBERModelRenderer;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.AABB;

import javax.annotation.ParametersAreNonnullByDefault;

/** GT's default dispatcher forwards rendering to the model but culls it against just the controller block. */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class MultiblockModelRenderer extends BlockEntityWithBERModelRenderer<MultiblockControllerMachine> {

    private final BlockRenderDispatcher blocks;

    public MultiblockModelRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
        blocks = context.getBlockRenderDispatcher();
    }

    @Override
    public AABB getRenderBoundingBox(MultiblockControllerMachine machine) {
        var model = blocks.getBlockModel(machine.getBlockState());
        if (model instanceof MachineModel multiblock && multiblock.getDefinition() == machine.getDefinition()) {
            return multiblock.getRenderBoundingBox(machine);
        }
        return super.getRenderBoundingBox(machine);
    }
}
