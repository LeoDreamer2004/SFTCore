package org.leodreamer.sftcore.integration.ponder.scene.gregtech.optics;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.api.optics.OpticalFlux;
import org.leodreamer.sftcore.common.machine.multiblock.part.OpticalPortMachine;
import org.leodreamer.sftcore.integration.ponder.api.SFTSceneBuilder;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderScene;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderSceneScanned;
import org.leodreamer.sftcore.integration.ponder.api.annotation.WithPonderTags;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderGTRecipePanel;

import com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.item.tool.GTToolType;
import com.gregtechceu.gtceu.api.item.tool.ToolHelper;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;

import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.foundation.instruction.RotateSceneInstruction;

import static com.gregtechceu.gtceu.api.GTValues.UEV;
import static com.gregtechceu.gtceu.api.GTValues.ZPM;
import static org.leodreamer.sftcore.api.optics.OpticalBand.IR;
import static org.leodreamer.sftcore.api.optics.OpticalBand.NUV;
import static org.leodreamer.sftcore.api.optics.OpticalBand.VIS;
import static org.leodreamer.sftcore.api.optics.OpticalFlux.SOURCE_FLUX;
import static org.leodreamer.sftcore.common.data.SFTBlocks.OPTICAL_BREADBOARD;
import static org.leodreamer.sftcore.common.data.SFTBlocks.TUNED_CRYSTALS;
import static org.leodreamer.sftcore.common.data.SFTItems.GRATING_COUPLER;
import static org.leodreamer.sftcore.common.data.SFTItems.PATTERNED_PHOTONIC_WAFER;
import static org.leodreamer.sftcore.common.data.SFTItems.PHOTONIC_CIRCUIT_PHOTOMASK;
import static org.leodreamer.sftcore.common.data.SFTItems.PHOTONIC_WAFER_BLANK;
import static org.leodreamer.sftcore.common.data.SFTItems.POLISHED_LANTHANUM_GLASS;
import static org.leodreamer.sftcore.common.data.machine.misc.SFTOpticalMachines.FREQUENCY_CONVERSION_TOWER;
import static org.leodreamer.sftcore.common.data.machine.misc.SFTOpticalMachines.INTERFERENCE_WRITER;
import static org.leodreamer.sftcore.common.data.machine.misc.SFTOpticalMachines.LASER_DIRECT_WRITER;
import static org.leodreamer.sftcore.common.data.machine.misc.SFTOpticalMachines.MASTER_OSCILLATOR_LASER;
import static org.leodreamer.sftcore.common.data.machine.misc.SFTOpticalMachines.PROJECTION_STEPPER;
import static org.leodreamer.sftcore.common.data.recipe.SFTRecipeTypes.INTERFERENCE_WRITER_RECIPES;
import static org.leodreamer.sftcore.common.data.recipe.SFTRecipeTypes.LASER_DIRECT_WRITER_RECIPES;
import static org.leodreamer.sftcore.common.data.recipe.SFTRecipeTypes.PROJECTION_STEPPER_RECIPES;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup.OPTICAL_DIRECT;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup.OPTICAL_FIBER;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup.OPTICAL_INTERFERENCE;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup.OPTICAL_LASER;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup.OPTICAL_MASK;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup.OPTICAL_STEPPER;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup.OPTICAL_TOWER;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderTag.OPTICS;

@PonderSceneScanned
@WithPonderTags(OPTICS)
public final class OpticalLithographyScenes {

    private static final int CAPTION = 100;

    private final SFTSceneBuilder scene;
    private final SceneBuildingUtil util;
    private final OpticalDemo demo;

    private OpticalLithographyScenes(SFTSceneBuilder scene, SceneBuildingUtil util) {
        this.scene = scene;
        this.util = util;
        demo = new OpticalDemo(scene, util);
    }

    @PonderScene(groups = OPTICAL_INTERFERENCE, file = "ponder_gt_base", order = 40)
    public static void interference(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("optics_interference", "Balancing the Two Arms of an Interference Writer");
        new OpticalLithographyScenes(scene, util).balance();
        scene.markAsFinished();
    }

    @PonderScene(groups = OPTICAL_DIRECT, file = "ponder_gt_base", order = 41)
    public static void directWriter(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("optics_direct_writer", "Writing the First Wafer Without a Mask");
        new OpticalLithographyScenes(scene, util).write();
        scene.markAsFinished();
    }

    @PonderScene(groups = { OPTICAL_STEPPER, OPTICAL_MASK }, file = "ponder_gt_base", order = 42)
    public static void stepper(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("optics_stepper", "Repeating a Pattern with a Photomask");
        new OpticalLithographyScenes(scene, util).expose();
        scene.markAsFinished();
    }

    @PonderScene(
        groups = { OPTICAL_LASER, OPTICAL_FIBER, OPTICAL_TOWER, OPTICAL_DIRECT }, file = "ponder_gt_base", order = 60
    )
    public static void writingLine(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("optics_writing_line", "A Complete Four-Wafer Writing Line");
        new OpticalLithographyScenes(scene, util).buildLine();
        scene.markAsFinished();
    }

    private void buildLine() {
        demo.start(35, 11, .235f, -3.5f);
        var writer = demo.machine(LASER_DIRECT_WRITER.get(), new BlockPos(5, 2, 17), Direction.WEST);
        writer.energyTier(UEV);
        var socket = writer.input();
        var tower = demo.machine(FREQUENCY_CONVERSION_TOWER.get(), socket.east(7).below(2), Direction.EAST);
        tower.energyTier(ZPM);
        for (int y = -1; y <= 1; y++) {
            tower.replace(tower.input().west().above(y), TUNED_CRYSTALS.get(IR).getDefaultState());
            tower.replace(tower.output().east().above(y), TUNED_CRYSTALS.get(NUV).getDefaultState());
        }
        var laser = demo
            .machine(MASTER_OSCILLATOR_LASER.get(), tower.input().east(9).north(3).below(2), Direction.NORTH);
        view(socket.west(3), 2.4f, -23, 39);
        writer.show();
        scene.idle(20);
        mark(socket, PonderPalette.INPUT, "Plan backwards. Writing four wafer blanks at once needs 4 Φ of NUV here.");

        scene.addKeyframe();
        view(tower.output(), 2.25f, -24, 150);
        var footing = util.select().fromTo(14, 1, 16, 18, 3, 18);
        scene.world().setBlocks(footing, OPTICAL_BREADBOARD.getDefaultState());
        scene.world().showSection(footing, Direction.DOWN);
        scene.idle(18);
        tower.show();
        scene.idle(18);
        mark(
            tower.output(), PonderPalette.OUTPUT,
            "Raise the tower three blocks. Its rear NUV output now lines up with the writer."
        );
        demo.fiber(tower.output().west(), socket.east());
        scene.idle(18);
        mark(
            tower.input(), PonderPalette.INPUT,
            "Set the front column to IR and power the tower at ZPM. Each Φ of NUV needs 16 Φ of IR."
        );
        view(laser.controller().above(2), 1.8f, -26, 167);
        var plinth = util.select().fromTo(21, 1, 14, 33, 2, 20);
        scene.world().setBlocks(plinth, OPTICAL_BREADBOARD.getDefaultState());
        scene.world().showSection(plinth, Direction.DOWN);
        scene.idle(18);
        laser.show();
        scene.idle(18);
        mark(
            laser.output(), PonderPalette.OUTPUT,
            "Raise the laser two blocks. Point its side outlet at the front of the tower."
        );
        scene.addKeyframe();
        view(tower.input(), 1.5f, -24, 163);
        demo.fiber(laser.output().west(), tower.input().east());
        scene.idle(18);
        demo.light(laser.output().west(), tower.input().east(), IR, SOURCE_FLUX);
        laser.run(IR);
        demo.signal(tower.input(), IR);
        mark(
            laser.output().west(), PonderPalette.GREEN,
            "Distilled water and UHV power give the 64 Φ of IR we need, without a parallel hatch."
        );
        demo.light(tower.output().west(), socket.east(), NUV, 4);
        tower.run(IR, NUV);
        demo.signal(socket, NUV);
        mark(
            socket.east(), PonderPalette.GREEN, "The second pipe glows violet. All four shares of NUV reach the writer."
        );
        scene.addKeyframe();
        view(writer.controller().east(2).above(2), 1.95f, -23, 242);
        scene.overlay().showControls(util.vector().topOf(writer.itemsIn()), Pointing.DOWN, 50)
            .withItem(PHOTONIC_WAFER_BLANK.asStack(4));
        mark(
            writer.energy(), PonderPalette.INPUT,
            "Give the writer its own UEV supply and load four blanks. The optical cable supplies no EU."
        );
        var batch = new PonderGTRecipePanel(LASER_DIRECT_WRITER_RECIPES, SFTCore.id("photonic_wafer"), 16, 94, 4);
        batch.show(scene, writer.controller().above().getCenter(), 25);
        scene.idle(batch.insertTicks());
        writer.indicate(NUV);
        scene.idle(batch.workTicks());
        writer.indicate(null);
        scene.effects().indicateSuccess(writer.itemsOut());
        scene.idle(28);
        scene.overlay().showControls(util.vector().topOf(writer.itemsOut()), Pointing.DOWN, 56)
            .withItem(PATTERNED_PHOTONIC_WAFER.asStack(4));
        mark(
            writer.itemsOut(), PonderPalette.OUTPUT,
            "Four written wafers, one batch. Changing flux alone cannot compensate for a smaller energy hatch."
        );
        scene.addInstruction(new RotateSceneInstruction(-24, 174, false));
        scene.resetFocus();
        scene.idle(30);
    }

    private void balance() {
        demo.start(15, 9, 0.48f, -3);
        var writer = demo.machine(INTERFERENCE_WRITER.get(), new BlockPos(7, 2, 1), Direction.NORTH);
        writer.show();
        scene.idle(20);
        var controller = writer.controller();
        view(controller.above(), 1.55f, -19, 155);
        scene.overlay().showControls(Vec3.atCenterOf(writer.itemsIn()), Pointing.DOWN, 65)
            .withItem(POLISHED_LANTHANUM_GLASS.asStack());
        mark(
            writer.itemsIn(), PonderPalette.INPUT,
            "Feed polished lanthanum glass. The grating coupler recipe needs UHV power and 4 Φ of VIS in total."
        );

        scene.addKeyframe();
        var first = writer.input(0);
        var second = writer.input(1);
        var center = new BlockPos(controller.getX(), first.getY(), first.getZ());
        view(center, 1.35f, -23, 18);
        var both = util.select().position(first).add(util.select().position(second));
        scene.overlay().showOutlineWithText(both, CAPTION).colored(PonderPalette.INPUT)
            .text("Run a separate fiber into each rear port. The two beams must meet on the same glass substrate.");
        connect(first, Direction.SOUTH);
        scene.idle(14);
        connect(second, Direction.SOUTH);
        scene.idle(CAPTION - 4);
        compare(
            first, second, new OpticalFlux(VIS, 2), new OpticalFlux(NUV, 2),
            "Both arms carry 2 Φ, but their bands differ. Check the band on each input."
        );
        compare(
            first, second, new OpticalFlux(VIS, 1), new OpticalFlux(VIS, 3),
            "Now both are green. The total is right, but 1 Φ and 3 Φ still leave the arms out of sync."
        );
        compare(
            first, second, new OpticalFlux(VIS, 2), new OpticalFlux(VIS, 2),
            "Split an even 4 Φ equally. Each arm now supplies 2 Φ of VIS and the writer can start."
        );

        scene.addKeyframe();
        var batch = new PonderGTRecipePanel(INTERFERENCE_WRITER_RECIPES, SFTCore.id("grating_coupler"), 16, 100);
        int pauseAt = batch.insertTicks() + batch.workTicks() / 2;
        int pause = CAPTION + 20;
        // Keep the same recipe and progress bar on screen while the second shutter is closed.
        scene.mui(
            util.vector().topOf(first), batch.insertTicks() + batch.workTicks() + pause + 32,
            (level, tick) -> batch.build(level, () -> tick.getAsInt() - Math.clamp(tick.getAsInt() - pauseAt, 0, pause))
        );
        scene.idle(batch.insertTicks());
        writer.run(VIS);
        scene.idle(batch.workTicks() / 2 - 24);
        screwdriver(second);
        scene.idle(24);
        writer.stop();
        demo.signal(first, VIS);
        scene.world().setMachineProperty(second, OpticalPortMachine.PORT_MODE, OpticalPortMachine.Mode.CLOSED);
        scene.overlay().showOutline(PonderPalette.RED, second, util.select().position(second), CAPTION);
        scene.text(CAPTION, "Close one shutter with a screwdriver. Progress freezes and the batch stops drawing EU.")
            .colored(PonderPalette.RED);
        scene.idle(pause - 24);
        screwdriver(second);
        scene.idle(24);
        writer.run(VIS);
        scene.effects().indicateSuccess(second);
        scene.text(78, "Reopen the shutter. The same batch resumes, with no extra glass.").colored(PonderPalette.GREEN);
        scene.idle(batch.workTicks() / 2);
        writer.stop();
        scene.idle(40);
        view(controller.above(), 1.45f, -18, 150);
        scene.overlay().showControls(Vec3.atCenterOf(writer.itemsOut()), Pointing.DOWN, 65)
            .withItem(GRATING_COUPLER.asStack());
        mark(
            writer.itemsOut(), PonderPalette.OUTPUT,
            "This grating coupler is one of the components of a photonic wafer blank."
        );
    }

    private void write() {
        demo.start(13, 8, 0.56f, -2.7f);
        var writer = demo.machine(LASER_DIRECT_WRITER.get(), new BlockPos(6, 2, 2), Direction.NORTH);
        writer.show();
        scene.idle(20);
        var controller = writer.controller();
        view(controller.above(), 1.45f, -20, 155);
        scene.overlay().showControls(Vec3.atCenterOf(writer.itemsIn()), Pointing.DOWN, 65)
            .withItem(PHOTONIC_WAFER_BLANK.asStack());
        mark(
            writer.itemsIn(), PonderPalette.INPUT,
            "No photomask yet? Start here with a photonic wafer blank. Direct writing needs no photoresist."
        );

        scene.addKeyframe();
        var port = writer.input();
        view(port, 1.55f, -23, 30);
        connect(port, Direction.SOUTH);
        scene.idle(16);
        supply(port, Direction.SOUTH, new OpticalFlux(VIS, 4));
        mark(
            port, PonderPalette.RED,
            "The rear input is lit, but 4 Φ of VIS cannot write this pattern. Direct writing needs the exact band."
        );
        scene.overlay().showControls(Vec3.atCenterOf(port.south(4)), Pointing.DOWN, 60)
            .withItem(FREQUENCY_CONVERSION_TOWER.asStack());
        scene.text(CAPTION, "Use a frequency conversion tower upstream. Convert those 4 Φ of VIS into 1 Φ of NUV.");
        scene.idle(40);
        supply(port, Direction.SOUTH, new OpticalFlux(NUV, 1));
        scene.effects().indicateSuccess(port);
        scene.idle(70);

        scene.addKeyframe();
        view(controller.south(3).above(2), 1.1f, -16, 114);
        var write = new PonderGTRecipePanel(LASER_DIRECT_WRITER_RECIPES, SFTCore.id("photonic_wafer"), 16, 100);
        scene.text(
            110, "Maintain UHV power and 1 Φ of NUV throughout the exposure. The laser writes directly onto the blank."
        );
        write.show(scene, Vec3.atCenterOf(controller.above()), 26);
        scene.idle(write.insertTicks());
        writer.run(NUV);
        scene.idle(write.workTicks());
        writer.stop();
        scene.idle(32);
        view(controller.above(), 1.5f, -20, 164);
        scene.overlay().showControls(Vec3.atCenterOf(writer.itemsOut()), Pointing.DOWN, 65)
            .withItem(PATTERNED_PHOTONIC_WAFER.asStack());
        mark(
            writer.itemsOut(), PonderPalette.OUTPUT,
            "You can anneal this patterned wafer now, or reserve the first one to make a reusable photomask."
        );

        scene.addKeyframe();
        var mask = new PonderGTRecipePanel(GTRecipeTypes.ASSEMBLER_RECIPES, PHOTONIC_CIRCUIT_PHOTOMASK.getId());
        scene.text(112, "Assemble one patterned wafer into a photonic circuit photomask at UHV in a cleanroom.");
        mask.show(scene, Vec3.atCenterOf(writer.itemsOut()), 28);
        scene.idle(126);
        scene.overlay().showControls(Vec3.atCenterOf(controller), Pointing.DOWN, 70)
            .withItem(PROJECTION_STEPPER.asStack());
        scene.text(90, "Take the mask to a projection stepper to copy the pattern onto more blanks.")
            .colored(PonderPalette.GREEN);
        scene.idle(100);
    }

    private void expose() {
        demo.start(11, 13, 0.49f, -4.8f);
        var stepper = demo.machine(PROJECTION_STEPPER.get(), new BlockPos(5, 2, 2), Direction.NORTH);
        stepper.energyTier(UEV);
        stepper.show();
        scene.idle(20);
        var controller = stepper.controller();
        var mask = stepper.mask();
        view(controller.above(), 1.9f, -14, 161);
        scene.overlay().showControls(Vec3.atCenterOf(mask), Pointing.DOWN, 55)
            .withItem(PHOTONIC_CIRCUIT_PHOTOMASK.asStack());
        mark(
            mask, PonderPalette.INPUT,
            "Install one optical mask hatch. For photonic wafers, use the mask made from the first direct-written wafer."
        );
        scene.overlay().showControls(Vec3.atCenterOf(mask), Pointing.DOWN, 26).rightClick();
        scene.idle(30);
        scene.text(
            CAPTION, "The four slots accept only photomasks. Leave them in place or automate insertion and extraction."
        );
        scene.mui(Vec3.atCenterOf(mask), CAPTION, LithographyPanels::masks);
        scene.idle(CAPTION + 10);
        var first = new PonderGTRecipePanel(PROJECTION_STEPPER_RECIPES, SFTCore.id("photonic_wafer"), 16, 80);
        scene.text(
            CAPTION, "Supply blanks through an item bus and 50 mB of photoresist per wafer through a fluid hatch."
        );
        scene.overlay().showControls(Vec3.atCenterOf(stepper.itemsIn()), Pointing.DOWN, 47)
            .withItem(PHOTONIC_WAFER_BLANK.asStack());
        scene.idle(50);
        var fluid = scene.overlay().showControls(Vec3.atCenterOf(stepper.fluidsIn()), Pointing.DOWN, 50);
        scene
            .addInstruction(ponder -> first.showContent(ponder.getWorld(), IO.IN, FluidRecipeCapability.CAP, 0, fluid));
        scene.idle(60);

        scene.addKeyframe();
        var port = stepper.input();
        view(port, 1.6f, -37, 136);
        mark(
            port, PonderPalette.INPUT,
            "Feed the center of the roof from above. This mask needs 16 Φ of VIS, not the NUV used for direct writing."
        );
        connect(port, Direction.UP);
        scene.idle(18);
        supply(port, Direction.UP, new OpticalFlux(VIS, 16));
        scene.effects().indicateSuccess(port);
        view(controller.south(2).above(3), 1.18f, -12, 158);
        scene.text(
            114,
            "Watch the mask stay in its slot as the blank and photoresist are used up. The resulting pattern is the same."
        );
        first.show(scene, Vec3.atCenterOf(controller.above()), 28);
        scene.idle(first.insertTicks());
        stepper.run(VIS);
        scene.idle(first.workTicks() + 34);

        scene.addKeyframe();
        mark(
            controller, PonderPalette.GREEN,
            "Keep feeding the stepper. Each full second of uninterrupted work adds 1% speed to the next batch."
        );
        scene.text(CAPTION, "After 100 seconds the next batch runs at 2× speed. Going idle resets the bonus.");
        var fast = new PonderGTRecipePanel(PROJECTION_STEPPER_RECIPES, SFTCore.id("photonic_wafer"), 16, 40);
        fast.show(scene, Vec3.atCenterOf(controller.above()), 34);
        scene.idle(CAPTION + 10);
        stepper.stop();

        scene.addKeyframe();
        view(port, 1.4f, -29, 146);
        supply(port, Direction.UP, new OpticalFlux(VIS, 32));
        mark(
            port, PonderPalette.INPUT,
            "More flux raises the parallel limit instead. With 32 Φ of VIS, two wafers can be exposed together."
        );
        view(controller.above(), 1.75f, -17, 161);
        mark(
            stepper.energy(), PonderPalette.WHITE,
            "Use a UEV energy hatch for two UHV recipes. Supply enough power, blanks and resist, and keep the output clear."
        );
        var pair = new PonderGTRecipePanel(PROJECTION_STEPPER_RECIPES, SFTCore.id("photonic_wafer"), 16, 80, 2);
        scene.text(110, "Two blanks, 100 mB of resist and a single reusable mask yield two patterned wafers.");
        pair.show(scene, Vec3.atCenterOf(controller.above()), 28);
        scene.idle(pair.insertTicks());
        stepper.run(VIS);
        scene.idle(pair.workTicks());
        stepper.stop();
        scene.effects().indicateSuccess(stepper.itemsOut());
        scene.idle(38);
    }

    private void compare(BlockPos first, BlockPos second, OpticalFlux a, OpticalFlux b, String text) {
        supply(first, Direction.SOUTH, a);
        supply(second, Direction.SOUTH, b);
        var color = a.equals(b) ? PonderPalette.GREEN : PonderPalette.RED;
        scene.text(CAPTION, text).colored(color);
        var middle = Vec3.atCenterOf(first).lerp(Vec3.atCenterOf(second), 0.5);
        scene.mui(middle, CAPTION, LithographyPanels.arms(a, b));
        scene.idle(CAPTION + 10);
    }

    private void connect(BlockPos port, Direction side) {
        var source = port.relative(side, 4);
        demo.port(source, side.getOpposite(), false);
        scene.world().showSection(util.select().position(source), Direction.DOWN);
        demo.fiber(port.relative(side, 3), port.relative(side));
    }

    private void supply(BlockPos port, Direction side, OpticalFlux light) {
        demo.light(port.relative(side, 3), port.relative(side), light.band(), light.flux());
        demo.signal(port.relative(side, 4), light.band());
        demo.signal(port, light.band());
    }

    private void screwdriver(BlockPos port) {
        scene.overlay().showControls(util.vector().topOf(port), Pointing.DOWN, 24)
            .rightClick().withItem(ToolHelper.get(GTToolType.SCREWDRIVER, GTMaterials.Bronze));
    }

    private void view(BlockPos position, float zoom, int pitch, int yaw) {
        scene.addInstruction(new RotateSceneInstruction(pitch, yaw, false));
        scene.focus(Vec3.atCenterOf(position), zoom);
        scene.idle(14);
    }

    private void mark(BlockPos pos, PonderPalette color, String text) {
        scene.overlay().showOutlineWithText(util.select().position(pos), CAPTION).colored(color).text(text);
        scene.idle(CAPTION + 10);
    }
}
