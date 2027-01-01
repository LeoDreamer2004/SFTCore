package org.leodreamer.sftcore.integration.ponder.scene.gregtech.uev;

import org.leodreamer.sftcore.integration.ponder.api.SFTSceneBuilder;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderScene;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderSceneScanned;
import org.leodreamer.sftcore.integration.ponder.api.annotation.WithPonderTags;

import com.gregtechceu.gtceu.api.item.tool.GTToolType;
import com.gregtechceu.gtceu.api.item.tool.ToolHelper;
import com.gregtechceu.gtceu.common.data.GTMaterials;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;

import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.foundation.instruction.RotateSceneInstruction;

import static org.leodreamer.sftcore.api.optics.OpticalBand.IR;
import static org.leodreamer.sftcore.api.optics.OpticalFlux.SOURCE_FLUX;
import static org.leodreamer.sftcore.common.data.SFTBlocks.ELECTROMAGNETIC_SHIELDING_GLASS;
import static org.leodreamer.sftcore.common.data.SFTBlocks.HIGH_REFLECTIVITY_MIRROR;
import static org.leodreamer.sftcore.common.data.SFTBlocks.MU_METAL_SHIELDING_CASING;
import static org.leodreamer.sftcore.common.data.machine.misc.SFTMagneticMachines.OPTICAL_PASSTHROUGH_HATCH;
import static org.leodreamer.sftcore.common.data.machine.misc.SFTOpticalMachines.COLLIMATING_STATION;
import static org.leodreamer.sftcore.common.data.machine.misc.SFTOpticalMachines.TURNING_MIRROR;
import static org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderPowerLine.placeMachine;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup.OPTICAL_COLLIMATOR;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup.OPTICAL_FIBER;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup.OPTICAL_MIRROR;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup.OPTICAL_PASSTHROUGH;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderTag.OPTICS;

@PonderSceneScanned
@WithPonderTags(OPTICS)
public final class OpticalRoutingScenes {

    private static final int CAPTION = 90;

    private final SFTSceneBuilder scene;
    private final SceneBuildingUtil util;
    private final OpticalDemo demo;

    private OpticalRoutingScenes(SFTSceneBuilder scene, SceneBuildingUtil util) {
        this.scene = scene;
        this.util = util;
        demo = new OpticalDemo(scene, util);
    }

    @PonderScene(groups = { OPTICAL_MIRROR, OPTICAL_FIBER }, file = "ponder_gt_base", order = 20)
    public static void turningMirror(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("optics_turning_mirror", "Turning a Beam Through 90°");
        new OpticalRoutingScenes(scene, util).bend();
        scene.markAsFinished();
    }

    @PonderScene(groups = { OPTICAL_COLLIMATOR, OPTICAL_FIBER }, file = "ponder_gt_base", order = 21)
    public static void collimation(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("optics_collimation", "Reaching Beyond the Last Lit Fiber");
        new OpticalRoutingScenes(scene, util).extend();
        scene.markAsFinished();
    }

    @PonderScene(groups = OPTICAL_PASSTHROUGH, file = "ponder_gt_base", order = 22)
    public static void passthrough(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("optics_passthrough", "Taking Light Through the Magnetic Hall Wall");
        new OpticalRoutingScenes(scene, util).crossWall();
        scene.markAsFinished();
    }

    private void bend() {
        demo.start(11, 4, 0.64f, -1.25f);
        var mirror = demo.machine(TURNING_MIRROR.get(), new BlockPos(6, 1, 7), Direction.WEST);
        var corner = mirror.input().east();
        var source = mirror.input().west(5);
        var receiver = mirror.output().north(5);
        ends(source, Direction.EAST, receiver, Direction.SOUTH);
        demo.fiber(source.east(), corner);
        demo.fiber(mirror.output(), receiver.south());
        scene.idle(18);
        demo.light(source.east(), corner, IR, SOURCE_FLUX);
        mark(receiver, PonderPalette.RED, "The laser sends 64 Φ of IR, but the input around the corner is dark.");
        scene.focus(Vec3.atCenterOf(corner), 1.65f);
        mark(corner, PonderPalette.RED, "A fiber only connects at its ends. Light cannot leave through its side.");

        scene.addKeyframe();
        var elbow = util.select().position(corner).add(util.select().position(mirror.input()))
            .add(util.select().position(mirror.output()));
        demo.dark(mirror.input(), corner);
        scene.world().hideSection(elbow, Direction.UP);
        scene.idle(18);
        mirror.show();
        scene.idle(18);
        mark(mirror.input(), PonderPalette.INPUT, "Aim the inlet above the Turning Mirror controller at the laser.");
        var roof = util.select().fromTo(corner.above().north().west(), corner.above().south().east());
        scene.addInstruction(new RotateSceneInstruction(-65, 145, false));
        scene.world().hideSection(roof, Direction.UP);
        scene.idle(18);
        scene.overlay().showControls(util.vector().topOf(corner), Pointing.DOWN, 55)
            .withItem(HIGH_REFLECTIVITY_MIRROR.asStack());
        mark(corner, PonderPalette.WHITE, "The central mirror turns the beam by 90°. It needs no EU.");
        scene.addInstruction(new RotateSceneInstruction(-35, 145, false));
        scene.world().showSection(roof, Direction.DOWN);
        scene.idle(18);
        mark(mirror.output(), PonderPalette.OUTPUT, "Align the outlet. Mirror the build to turn the other way.");

        scene.addKeyframe();
        scene.resetFocus();
        mirror.run(IR);
        demo.light(mirror.output().north(), receiver.south(), IR, SOURCE_FLUX);
        demo.signal(receiver, IR);
        scene.effects().indicateSuccess(receiver);
        mark(receiver, PonderPalette.GREEN, "All 64 Φ arrive as IR. Rotate the whole build for a vertical turn.");
        mark(receiver.south(), PonderPalette.WHITE, "Four fibers per side leave 24 of 32 m. A turn adds no range.");
    }

    private void extend() {
        demo.start(27, 4, 0.28f, -1.25f);
        var mirror = demo.machine(TURNING_MIRROR.get(), new BlockPos(18, 1, 24), Direction.WEST);
        var source = mirror.input().west(17);
        var last = mirror.output().north(16);
        var receiver = last.north(6);
        ends(source, Direction.EAST, receiver, Direction.SOUTH);
        mirror.show();
        var firstRun = demo.fiber(source.east(), mirror.input().west());
        scene.idle(18);
        demo.light(source.east(), mirror.input().west(), IR, SOURCE_FLUX);
        mirror.run(IR);
        scene.overlay().showOutlineWithText(firstRun, CAPTION).colored(PonderPalette.INPUT)
            .text("IR starts with 32 m of range. Each fiber uses 1 m, not 1 Φ.");
        scene.idle(CAPTION + 10);
        mark(mirror.output(), PonderPalette.WHITE, "After 16 fibers and a turn: 64 Φ with 16 m left.");

        scene.addKeyframe();
        demo.fiber(mirror.output().north(), receiver.south());
        scene.idle(18);
        demo.light(mirror.output().north(), last, IR, SOURCE_FLUX);
        scene.focus(Vec3.atCenterOf(last), 3.25f);
        mark(last, PonderPalette.OUTPUT, "Jade shows 0 / 32 m here. Fiber 32 can still feed an adjacent port.");
        mark(last.north(), PonderPalette.RED, "Fiber 33 is dark. More flux will not carry this beam any farther.");

        scene.addKeyframe();
        var station = demo.machine(COLLIMATING_STATION.get(), last.north().below(), Direction.SOUTH);
        var segment = util.select().fromTo(station.input(), station.output());
        scene.world().hideSection(segment, Direction.UP);
        scene.idle(18);
        station.show();
        scene.addInstruction(new RotateSceneInstruction(-24, 55, false));
        scene.focus(Vec3.atCenterOf(station.input()), 3.7f);
        mark(station.input(), PonderPalette.INPUT, "Put the Collimating Station inlet against the last lit fiber.");
        station.run(IR);
        demo.light(station.output().north(), receiver.south(), IR, SOURCE_FLUX);
        demo.signal(receiver, IR);
        scene.addInstruction(new RotateSceneInstruction(-25, 135, false));
        scene.focus(Vec3.atCenterOf(station.output().north()), 3.3f);
        mark(station.output(), PonderPalette.OUTPUT, "The same 64 Φ of IR leave with a fresh 32 m. No EU needed.");
        scene.effects().indicateSuccess(receiver);
        mark(receiver.south(), PonderPalette.GREEN, "Two more fibers leave 30 m. Repeat as needed on longer runs.");
        scene.resetFocus();
        scene.text(CAPTION, "Range doubles per band: 64 m for VIS, 128 m for NUV, up to 1024 m for SXR.");
        scene.idle(CAPTION + 10);
    }

    private void crossWall() {
        demo.start(11, 4, 0.64f, -1.25f);
        var wall = new BlockPos(5, 2, 5);
        var source = wall.west(4);
        var receiver = wall.east(4);
        ends(source, Direction.EAST, receiver, Direction.WEST);
        var window = util.select().fromTo(wall.below().north(2), wall.above().south());
        var frame = util.select().fromTo(wall.below().south(2), wall.above().south(2));
        scene.world().setBlocks(window, ELECTROMAGNETIC_SHIELDING_GLASS.getDefaultState());
        scene.world().setBlocks(frame, MU_METAL_SHIELDING_CASING.getDefaultState());
        scene.world().showSection(window.add(frame), Direction.DOWN);
        demo.fiber(source.east(), wall.west());
        demo.fiber(wall.east(), receiver.west());
        scene.idle(18);
        demo.light(source.east(), wall.west(), IR, SOURCE_FLUX);
        mark(wall, PonderPalette.RED, "Glass blocks the beam. Ordinary fiber would break the Magnetic Hall wall.");
        scene.focus(Vec3.atCenterOf(wall), 1.65f);
        scene.overlay().showControls(util.vector().blockSurface(wall, Direction.WEST), Pointing.DOWN, 60)
            .withItem(OPTICAL_PASSTHROUGH_HATCH.asStack());
        scene.text(CAPTION, "Fit an Optical Passthrough Hatch at a suitable position in the structure preview.");
        scene.idle(40);
        placeMachine(scene, wall, OPTICAL_PASSTHROUGH_HATCH.getBlock(), Direction.NORTH);
        scene.idle(60);
        mark(wall.east(), PonderPalette.RED, "The hatch is sideways. Only its front and back pass light.");

        scene.addKeyframe();
        var face = util.vector().blockSurface(wall, Direction.WEST);
        scene.overlay().showControls(face, Pointing.DOWN, 50).rightClick().whileSneaking()
            .withItem(ToolHelper.get(GTToolType.WRENCH, GTMaterials.Bronze));
        scene.text(CAPTION, "Sneak and right-click the wall face with a wrench to line up both ends.");
        scene.idle(40);
        placeMachine(scene, wall, OPTICAL_PASSTHROUGH_HATCH.getBlock(), Direction.WEST);
        demo.light(wall.east(), receiver.west(), IR, SOURCE_FLUX);
        demo.signal(receiver, IR);
        scene.effects().indicateSuccess(receiver);
        scene.idle(60);
        scene.resetFocus();
        mark(receiver.west(), PonderPalette.GREEN, "Six fibers and one hatch use 7 m. Jade shows 25 / 32 m here.");

        scene.addKeyframe();
        demo.dark(source.east(), wall.west());
        demo.dark(wall.east(), receiver.west());
        demo.port(source, Direction.EAST, true);
        demo.port(receiver, Direction.WEST, false);
        scene.idle(20);
        demo.signal(receiver, IR);
        demo.light(receiver.west(), wall.east(), IR, SOURCE_FLUX);
        scene.idle(12);
        demo.light(wall.west(), source.east(), IR, SOURCE_FLUX);
        demo.signal(source, IR);
        scene.effects().indicateSuccess(source);
        mark(wall, PonderPalette.GREEN, "Swap the source and receiver. The same hatch works in reverse.");
    }

    // Only the faces of the running laser and the receiving machine are shown.
    private void ends(BlockPos source, Direction out, BlockPos receiver, Direction in) {
        demo.face(source, out, false);
        demo.face(receiver, in, true);
        demo.signal(source, IR);
        scene.idle(18);
    }

    private void mark(BlockPos pos, PonderPalette color, String text) {
        scene.overlay().showOutlineWithText(util.select().position(pos), CAPTION).colored(color).text(text);
        scene.idle(CAPTION + 10);
    }
}
