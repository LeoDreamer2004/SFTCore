package org.leodreamer.sftcore.integration.ponder.scene.gregtech.uev;

import org.leodreamer.sftcore.api.optics.OpticalBand;
import org.leodreamer.sftcore.common.block.OpticalComponentBlock;
import org.leodreamer.sftcore.common.machine.multiblock.part.OpticalMonitorMachine;
import org.leodreamer.sftcore.integration.ponder.api.SFTSceneBuilder;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderMultiblock;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderOptics;

import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import org.jetbrains.annotations.Nullable;

import static com.gregtechceu.gtceu.api.block.property.GTBlockStateProperties.ACTIVE;
import static com.gregtechceu.gtceu.api.machine.property.GTMachineModelProperties.IS_ACTIVE;
import static org.leodreamer.sftcore.common.data.SFTBlocks.CLEANROOM_LITHOGRAPHY_CASING;
import static org.leodreamer.sftcore.common.data.SFTBlocks.OPTICAL_ISOLATION_CASING;
import static org.leodreamer.sftcore.common.data.machine.misc.SFTOpticalMachines.*;

final class OpticalDemo extends PonderOptics {

    OpticalDemo(SFTSceneBuilder scene, SceneBuildingUtil util) {
        super(scene, util);
    }

    void start(int size, int height, float scale, float offsetY) {
        scene.batchSectionLayers();
        scene.scaleSceneView(scale);
        scene.setSceneOffsetY(offsetY);
        scene.showBasePlate(size, height);
    }

    Rig machine(MultiblockMachineDefinition machine, BlockPos controller, Direction front) {
        return new Rig(machine, controller, front);
    }

    void face(BlockPos pos, Direction facing, boolean input) {
        var side = facing.getClockWise();
        var face = util.select().fromTo(pos.below().relative(side), pos.above().relative(side.getOpposite()));
        var casing = input ? CLEANROOM_LITHOGRAPHY_CASING : OPTICAL_ISOLATION_CASING;
        scene.world().setBlocks(face, casing.getDefaultState());
        port(pos, facing, input);
        scene.world().showSection(face, Direction.DOWN);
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
}
