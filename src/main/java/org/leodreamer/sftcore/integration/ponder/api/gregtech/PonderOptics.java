package org.leodreamer.sftcore.integration.ponder.api.gregtech;

import org.leodreamer.sftcore.api.optics.OpticalBand;
import org.leodreamer.sftcore.api.optics.OpticalFlux;
import org.leodreamer.sftcore.client.renderer.OpticalFiberRenderer;
import org.leodreamer.sftcore.common.block.OpticalFiberBlock;
import org.leodreamer.sftcore.common.block.OpticalFiberBlockEntity;
import org.leodreamer.sftcore.common.machine.multiblock.part.OpticalPortMachine;
import org.leodreamer.sftcore.common.optics.OpticalBeam;
import org.leodreamer.sftcore.integration.ponder.api.SFTSceneBuilder;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

import net.createmod.ponder.api.level.PonderLevel;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.createmod.ponder.foundation.element.AnimatedSceneElementBase;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

import static org.leodreamer.sftcore.common.data.SFTBlocks.OPTICAL_FIBER_PIPE;
import static org.leodreamer.sftcore.common.data.machine.misc.SFTOpticalMachines.*;
import static org.leodreamer.sftcore.common.machine.multiblock.part.OpticalPortMachine.PORT_MODE;
import static org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderPowerLine.placeMachine;

/** Optical ports, connected fibre and live beams shared by the optics and space lessons. */
public class PonderOptics {

    protected final SFTSceneBuilder scene;
    protected final SceneBuildingUtil util;
    private final Beams beams = new Beams();

    public PonderOptics(SFTSceneBuilder scene, SceneBuildingUtil util) {
        this.scene = scene;
        this.util = util;
        scene.addInstruction(ponder -> {
            beams.windows.clear();
            ponder.addElement(beams);
        });
    }

    public void port(BlockPos pos, Direction side, boolean input) {
        placeMachine(scene, pos, (input ? INPUT_PORT : OUTPUT_PORT).getBlock(), side);
    }

    public Selection fiber(BlockPos first, BlockPos last) {
        var axis = first.equals(last) ? Direction.Axis.X : towards(first, last).getAxis();
        var line = util.select().fromTo(first, last);
        var pipe = OPTICAL_FIBER_PIPE.getDefaultState().setValue(OpticalFiberBlock.AXIS, axis);
        scene.world().setBlocks(line, pipe);
        refreshFibers();
        scene.world().showSection(line, Direction.DOWN);
        return line;
    }

    public void toggleFiber(BlockPos pos, BooleanProperty property) {
        scene.world().modifyBlock(pos, state -> state.cycle(property));
        refreshFibers();
    }

    // Ponder skips neighbor updates. Reuse the block's shape rules on both sides of each edited joint.
    protected void refreshFibers() {
        scene.addInstruction(ponder -> {
            var world = ponder.getWorld();
            for (var entity : world.getBlockEntities()) {
                if (entity instanceof OpticalFiberBlockEntity) {
                    var pos = entity.getBlockPos();
                    var state = world.getBlockState(pos);
                    var connected = Block.updateFromNeighbourShapes(state, world, pos);
                    if (connected != state) {
                        world.setBlockAndUpdate(pos, connected);
                    }
                }
            }
        });
    }

    private static Direction towards(BlockPos first, BlockPos last) {
        var delta = last.subtract(first);
        return Direction.getNearest(delta.getX(), delta.getY(), delta.getZ());
    }

    public void light(BlockPos first, BlockPos last, OpticalBand band, int flux) {
        illuminate(first, last, towards(first, last), new OpticalFlux(band, flux));
    }

    public void light(BlockPos pos, Direction direction, OpticalBand band, int flux) {
        illuminate(pos, pos, direction, new OpticalFlux(band, flux));
    }

    public void dark(BlockPos first, BlockPos last) {
        scene.addInstruction(ponder -> BlockPos.betweenClosed(first, last).forEach(beams.windows::remove));
    }

    private void illuminate(BlockPos first, BlockPos last, Direction side, OpticalFlux light) {
        scene.addInstruction(ponder -> {
            for (var pos : BlockPos.betweenClosed(first, last)) {
                beams.windows.put(pos.immutable(), new OpticalFiberRenderer.Segment(pos, side, light));
            }
        });
    }

    public void signal(BlockPos pos, @Nullable OpticalBand band) {
        var mode = band == null ? OpticalPortMachine.Mode.OPEN : OpticalPortMachine.Mode.lit(band);
        scene.world().setMachineProperty(pos, PORT_MODE, mode);
        scene.world().modifyBlockEntity(pos, OpticalPortMachine.class, port -> {
            var face = port.getFrontFacing();
            var segment = beams.windows.get(pos.relative(face));
            int flux = segment == null ? OpticalFlux.SOURCE_FLUX : segment.light().flux();
            var direction = port.isInput() ? face.getOpposite() : face;
            port.emit(band == null ? null : OpticalBeam.source(new OpticalFlux(band, flux), pos, direction));
        });
    }

    // A Ponder level never fires RenderLevelStageEvent. Keep only the lit segments of this take.
    private static final class Beams extends AnimatedSceneElementBase {

        private final Map<BlockPos, OpticalFiberRenderer.Segment> windows = new HashMap<>();

        Beams() {
            forceApplyFade(1);
        }

        @Override
        protected void renderLayer(
            PonderLevel level, MultiBufferSource buffers, RenderType layer, GuiGraphics graphics, float fade,
            float partialTicks
        ) {
            // The emissive pass writes color only. Draw over the opaque floor but before the glass.
            if (layer != RenderType.cutout() || windows.isEmpty()) {
                return;
            }
            var pose = graphics.pose().last().pose();
            windows.forEach((pos, beam) -> {
                var state = level.getBlockState(pos);
                if (state.is(OPTICAL_FIBER_PIPE.get()) && state.getValue(OpticalFiberBlock.WINDOWED)) {
                    beam.render(pose, buffers);
                }
            });
        }
    }
}
