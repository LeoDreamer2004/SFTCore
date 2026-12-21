package org.leodreamer.sftcore.integration.ponder.api.mekanism;

import org.leodreamer.sftcore.integration.ponder.api.SFTSceneBuilder;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.material.Fluids;

import mekanism.common.content.network.FluidNetwork;
import mekanism.common.lib.transmitter.ConnectionType;
import mekanism.common.registries.MekanismBlocks;
import mekanism.common.tile.transmitter.TileEntityMechanicalPipe;
import net.createmod.ponder.api.element.WorldSectionElement;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.UUID;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public record PonderMechanicalPipe(BlockPos start, Direction direction, int length) {

    public void place(SFTSceneBuilder scene, SceneBuildingUtil util) {
        var pipes = util.select().fromTo(start, start.relative(direction, length - 1));
        scene.world().setBlocks(pipes, MekanismBlocks.BASIC_MECHANICAL_PIPE.get().defaultBlockState());
        connect(scene);
        scene.world().showSection(pipes, Direction.DOWN);
    }

    public void connect(SFTSceneBuilder scene) {
        scene.addInstruction(ponder -> {
            // Connection masks and the rendered fluid belong to the client network, not the saved pipe.
            var network = new FluidNetwork(UUID.randomUUID());
            for (int i = 0; i < length; i++) {
                if (
                    ponder.getWorld()
                        .getBlockEntity(start.relative(direction, i)) instanceof TileEntityMechanicalPipe tile
                ) {
                    var pipe = tile.getTransmitter();
                    pipe.setTransmitterNetwork(network);
                    int back = 1 << direction.getOpposite().ordinal();
                    int forward = 1 << direction.ordinal();
                    int ends = (i == 0 ? back : 0) | (i == length - 1 ? forward : 0);
                    pipe.getAcceptorCache().currentAcceptorConnections = (byte) ends;
                    pipe.currentTransmitterConnections = (byte) ((back | forward) & ~ends);
                }
            }
        });
    }

    public void inlet(SFTSceneBuilder scene, ConnectionType mode) {
        scene.addInstruction(ponder -> {
            if (ponder.getWorld().getBlockEntity(start) instanceof TileEntityMechanicalPipe tile) {
                tile.getTransmitter().setConnectionTypeRaw(direction.getOpposite(), mode);
                ponder.forEach(WorldSectionElement.class, WorldSectionElement::queueRedraw);
            }
        });
    }

    public void waterLevel(SFTSceneBuilder scene, float level) {
        fluidLevel(scene, new FluidStack(Fluids.WATER, 1), level);
    }

    public void fluidLevel(SFTSceneBuilder scene, FluidStack fluid, float level) {
        scene.world().modifyBlockEntity(start, TileEntityMechanicalPipe.class, tile -> {
            var network = tile.getTransmitter().getTransmitterNetwork();
            if (network != null) {
                network.setLastFluid(level > 0 ? fluid : FluidStack.EMPTY);
                network.currentScale = level;
            }
        });
    }
}
