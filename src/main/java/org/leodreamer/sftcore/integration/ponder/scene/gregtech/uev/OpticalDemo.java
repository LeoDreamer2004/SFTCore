package org.leodreamer.sftcore.integration.ponder.scene.gregtech.uev;

import org.leodreamer.sftcore.api.optics.OpticalBand;
import org.leodreamer.sftcore.api.optics.OpticalFlux;
import org.leodreamer.sftcore.client.renderer.OpticalFiberRenderer;
import org.leodreamer.sftcore.common.block.OpticalComponentBlock;
import org.leodreamer.sftcore.common.block.OpticalFiberBlock;
import org.leodreamer.sftcore.common.block.OpticalFiberBlockEntity;
import org.leodreamer.sftcore.common.machine.multiblock.part.OpticalMonitorMachine;
import org.leodreamer.sftcore.common.machine.multiblock.part.OpticalPortMachine;
import org.leodreamer.sftcore.common.optics.OpticalBeam;
import org.leodreamer.sftcore.integration.ponder.api.SFTSceneBuilder;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderMultiblock;

import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import net.createmod.ponder.api.level.PonderLevel;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.createmod.ponder.foundation.element.AnimatedSceneElementBase;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

import static com.gregtechceu.gtceu.api.block.property.GTBlockStateProperties.ACTIVE;
import static com.gregtechceu.gtceu.api.machine.property.GTMachineModelProperties.IS_ACTIVE;
import static org.leodreamer.sftcore.common.data.SFTBlocks.CLEANROOM_LITHOGRAPHY_CASING;
import static org.leodreamer.sftcore.common.data.SFTBlocks.OPTICAL_FIBER_PIPE;
import static org.leodreamer.sftcore.common.data.SFTBlocks.OPTICAL_ISOLATION_CASING;
import static org.leodreamer.sftcore.common.data.machine.misc.SFTOpticalMachines.*;
import static org.leodreamer.sftcore.common.machine.multiblock.part.OpticalPortMachine.PORT_MODE;
import static org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderPowerLine.placeMachine;

final class OpticalDemo {

    private final SFTSceneBuilder scene;
    private final SceneBuildingUtil util;
    private final Beams beams = new Beams();

    OpticalDemo(SFTSceneBuilder scene, SceneBuildingUtil util) {
        this.scene = scene;
        this.util = util;
    }

    void start(int size, int height, float scale, float offsetY) {
        scene.batchSectionLayers();
        scene.scaleSceneView(scale);
        scene.setSceneOffsetY(offsetY);
        scene.showBasePlate(size, height);
        scene.addInstruction(ponder -> {
            beams.windows.clear();
            ponder.addElement(beams);
        });
    }

    Rig machine(MultiblockMachineDefinition machine, BlockPos controller, Direction front) {
        return new Rig(machine, controller, front);
    }

    void port(BlockPos pos, Direction side, boolean input) {
        placeMachine(scene, pos, (input ? INPUT_PORT : OUTPUT_PORT).getBlock(), side);
    }

    void face(BlockPos pos, Direction facing, boolean input) {
        var side = facing.getClockWise();
        var face = util.select().fromTo(pos.below().relative(side), pos.above().relative(side.getOpposite()));
        var casing = input ? CLEANROOM_LITHOGRAPHY_CASING : OPTICAL_ISOLATION_CASING;
        scene.world().setBlocks(face, casing.getDefaultState());
        port(pos, facing, input);
        scene.world().showSection(face, Direction.DOWN);
    }

    Selection fiber(BlockPos first, BlockPos last) {
        var axis = first.equals(last) ? Direction.Axis.X : towards(first, last).getAxis();
        var line = util.select().fromTo(first, last);
        var pipe = OPTICAL_FIBER_PIPE.getDefaultState().setValue(OpticalFiberBlock.AXIS, axis);
        scene.world().setBlocks(line, pipe);
        refreshFibers();
        scene.world().showSection(line, Direction.DOWN);
        return line;
    }

    void toggleFiber(BlockPos pos, BooleanProperty property) {
        scene.world().modifyBlock(pos, state -> state.cycle(property));
        refreshFibers();
    }

    // Ponder skips neighbor updates. Reuse the block's shape rules on both sides of each edited joint.
    private void refreshFibers() {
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

    void light(BlockPos first, BlockPos last, OpticalBand band, int flux) {
        illuminate(first, last, towards(first, last), new OpticalFlux(band, flux));
    }

    void light(BlockPos pos, Direction direction, OpticalBand band, int flux) {
        illuminate(pos, pos, direction, new OpticalFlux(band, flux));
    }

    void dark(BlockPos first, BlockPos last) {
        scene.addInstruction(ponder -> BlockPos.betweenClosed(first, last).forEach(beams.windows::remove));
    }

    private void illuminate(BlockPos first, BlockPos last, Direction side, OpticalFlux light) {
        scene.addInstruction(ponder -> {
            for (var pos : BlockPos.betweenClosed(first, last)) {
                beams.windows.put(pos.immutable(), new OpticalFiberRenderer.Segment(pos, side, light));
            }
        });
    }

    void signal(BlockPos pos, @Nullable OpticalBand band) {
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

    final class Rig extends OpticalLayout {

        private Rig(MultiblockMachineDefinition machine, BlockPos controller, Direction front) {
            super(machine, controller, front);
        }

        Selection body() {
            var box = BoundingBox.encapsulatingPositions(blocks.keySet()).orElseThrow();
            return util.select().fromTo(box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ());
        }

        void place() {
            scene.addInstruction(ponder -> blocks.forEach(ponder.getWorld()::setBlockAndUpdate));
            refreshFibers();
            PonderMultiblock.form(scene, controller);
        }

        void show() {
            place();
            scene.world().showSection(body(), Direction.DOWN);
        }

        void run(OpticalBand band) {
            run(band, band);
        }

        void run(OpticalBand in, OpticalBand out) {
            positions(INPUT_PORT.getBlock()).forEach(pos -> signal(pos, in));
            positions(OUTPUT_PORT.getBlock()).forEach(pos -> signal(pos, out));
            indicate(in);
        }

        void stop() {
            positions(INPUT_PORT.getBlock()).forEach(pos -> signal(pos, null));
            positions(OUTPUT_PORT.getBlock()).forEach(pos -> signal(pos, null));
            indicate(null);
        }

        void indicate(@Nullable OpticalBand band) {
            boolean on = band != null;
            scene.world().setMachineProperty(controller, IS_ACTIVE, on);
            scene.world().setMachineWorking(controller, on);
            for (var panel : positions(OPTICAL_MONITOR.getBlock())) {
                scene.world().setMachineProperty(panel, OpticalMonitorMachine.LIGHT, on ? band.ordinal() + 1 : 0);
            }
            blocks.forEach((pos, state) -> {
                if (state.getBlock() instanceof OpticalComponentBlock optical && optical.lightsUp(state)) {
                    scene.world().modifyBlock(pos, current -> current.trySetValue(ACTIVE, on));
                }
            });
        }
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
