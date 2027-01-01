package org.leodreamer.sftcore.integration.ponder.scene.gregtech.uev;

import org.leodreamer.sftcore.api.optics.OpticalBand;
import org.leodreamer.sftcore.common.block.OpticalFiberBlock;
import org.leodreamer.sftcore.common.machine.multiblock.part.OpticalPortMachine;
import org.leodreamer.sftcore.integration.ponder.api.SFTSceneBuilder;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderScene;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderSceneScanned;
import org.leodreamer.sftcore.integration.ponder.api.annotation.WithPonderTags;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderMultiblock;

import com.gregtechceu.gtceu.api.item.tool.GTToolType;
import com.gregtechceu.gtceu.api.item.tool.ToolHelper;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.data.machines.GCYMMachines;
import com.gregtechceu.gtceu.common.machine.multiblock.part.ParallelHatchPartMachine;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;

import static com.gregtechceu.gtceu.api.GTValues.IV;
import static com.gregtechceu.gtceu.api.GTValues.UEV;
import static org.leodreamer.sftcore.api.optics.OpticalBand.IR;
import static org.leodreamer.sftcore.api.optics.OpticalFlux.SOURCE_FLUX;
import static org.leodreamer.sftcore.common.data.SFTBlocks.OPTICAL_FIBER_PIPE;
import static org.leodreamer.sftcore.common.data.machine.misc.SFTOpticalMachines.*;
import static org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderPowerLine.placeMachine;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup.*;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderTag.OPTICS;
import static org.leodreamer.sftcore.integration.ponder.scene.gregtech.uev.OpticalLayout.facing;

@PonderSceneScanned
@WithPonderTags(OPTICS)
public final class OpticalBasicsScenes {

    private static final int CAPTION = 88;
    private final SFTSceneBuilder scene;
    private final SceneBuildingUtil util;
    private final OpticalDemo demo;

    private OpticalBasicsScenes(SFTSceneBuilder scene, SceneBuildingUtil util) {
        this.scene = scene;
        this.util = util;
        demo = new OpticalDemo(scene, util);
    }

    @PonderScene(groups = { OPTICAL_LASER, OPTICAL_OUTPUT, OPTICAL_PANEL }, file = "ponder_gt_base", order = 1)
    public static void firstLight(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("optics_first_light", "Starting the Master Oscillator");
        new OpticalBasicsScenes(scene, util).startLaser();
        scene.markAsFinished();
    }

    @PonderScene(
        groups = { OPTICAL_FIBER, OPTICAL_INPUT, OPTICAL_OUTPUT, OPTICAL_LASER }, file = "ponder_gt_base", order = 2
    )
    public static void fiberLink(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("optics_first_link", "Connecting the First Fiber");
        new OpticalBasicsScenes(scene, util).connect();
        scene.markAsFinished();
    }

    @PonderScene(
        groups = { OPTICAL_INPUT, OPTICAL_OUTPUT, OPTICAL_PANEL, OPTICAL_FIBER, OPTICAL_TOWER, OPTICAL_TEST_SOURCE },
        file = "ponder_gt_base", order = 3
    )
    public static void spectrum(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("optics_spectrum", "Reading Flux, Frequency and Range");
        new OpticalBasicsScenes(scene, util).compareBands();
        scene.markAsFinished();
    }

    @PonderScene(groups = { OPTICAL_LASER, OPTICAL_OUTPUT }, file = "ponder_gt_base", order = 4)
    public static void laserPower(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("optics_laser_power", "Parallel Beams or Overclocking?");
        new OpticalBasicsScenes(scene, util).amplify();
        scene.markAsFinished();
    }

    private OpticalDemo.Rig oscillator() {
        demo.start(19, 8, .39f, -2.25f);
        return demo.machine(MASTER_OSCILLATOR_LASER.get(), new BlockPos(11, 2, 6), Direction.NORTH);
    }

    private void startLaser() {
        var laser = oscillator();
        var front = laser.controller();
        var output = laser.output();
        laser.place();
        var bottom = util.select().fromTo(5, 1, 6, 17, 3, 12);
        scene.world().showSection(bottom, Direction.DOWN);
        scene.idle(20);
        mark(front, PonderPalette.WHITE, "Start with the Master Oscillator. It turns electricity into infrared light.");
        scene.world().showSection(util.select().fromTo(5, 4, 6, 17, 4, 12), Direction.DOWN);
        scene.idle(16);
        outline(
            util.select().fromTo(output.east(2), output.east(10)), PonderPalette.GREEN,
            "Follow the gain rods across the middle of the chamber."
        );
        mark(output, PonderPalette.OUTPUT, "Leave room for a straight fiber outside the optical output, on your left.");
        scene.world().showSection(util.select().fromTo(5, 5, 6, 17, 7, 12), Direction.DOWN);
        scene.idle(18);

        scene.addKeyframe();
        scene.focus(front.getCenter(), 1.7f);
        mark(laser.energy(), PonderPalette.INPUT, "Fit one energy hatch. The basic recipe needs UHV power.");
        scene.overlay().showControls(util.vector().topOf(laser.fluidsIn()), Pointing.DOWN, 46)
            .withItem(GTMaterials.DistilledWater.value().getBucket().getDefaultInstance());
        mark(
            laser.fluidsIn(), PonderPalette.INPUT,
            "Feed distilled water, 1,000 mB per cycle. A full hatch keeps the beam on."
        );
        scene.resetFocus();
        demo.fiber(output.west(), output.west(4));
        scene.idle(18);
        demo.light(output.west(), output.west(4), IR, SOURCE_FLUX);
        laser.run(IR);
        scene.effects().indicateSuccess(output);
        mark(
            output.west(2), PonderPalette.OUTPUT, "The window now shows a red beam carrying 64 Φ of IR."
        );
        scene.focus(front.getCenter(), 1.65f);
        mark(front.east(3), PonderPalette.GREEN, "While the laser runs, the monitor shows the band of the beam.");
        scene.addKeyframe();
        laser.stop();
        demo.dark(output.west(), output.west(4));
        mark(laser.fluidsIn(), PonderPalette.RED, "Out of water? The beam disappears when the last cycle ends.");
        scene.resetFocus();
        demo.light(output.west(), output.west(4), IR, SOURCE_FLUX);
        laser.run(IR);
        mark(
            output, PonderPalette.GREEN,
            "Restore water and power to resume. The port delivers light continuously, not in batches."
        );
    }

    private void connect() {
        demo.start(11, 4, .67f, -1f);
        var source = new BlockPos(9, 2, 5);
        var target = new BlockPos(1, 2, 5);
        var gap = new BlockPos(5, 2, 5);
        demo.face(source, Direction.WEST, false);
        demo.signal(source, IR);
        scene.idle(18);
        mark(
            source, PonderPalette.OUTPUT,
            "Here is the laser's output face. These ports carry light, not EU or research data."
        );
        demo.face(target, Direction.EAST, true);
        scene.idle(18);
        mark(target, PonderPalette.INPUT, "Point the receiving machine's optical input straight at the output.");
        demo.fiber(source.west(), gap.east());
        demo.fiber(target.east(), gap.west());
        scene.idle(18);
        demo.light(source.west(), gap.east(), IR, SOURCE_FLUX);
        mark(gap, PonderPalette.RED, "Follow the bright line to the break. Light cannot cross even one block of air.");
        scene.addKeyframe();
        scene.overlay().showControls(util.vector().topOf(gap), Pointing.DOWN, 35)
            .rightClick().withItem(OPTICAL_FIBER_PIPE.asStack());
        scene.idle(16);
        demo.fiber(gap, gap);
        scene.idle(16);
        for (int i = 0; i <= 3; i++) {
            demo.light(gap.west(i), Direction.WEST, IR, SOURCE_FLUX);
            scene.idle(4);
        }
        demo.signal(target, IR);
        scene.effects().indicateSuccess(target);
        mark(
            gap, PonderPalette.GREEN, "Extend the pipe along its axis. The moving streaks show the direction of travel."
        );
        mark(
            target, PonderPalette.INPUT,
            "Jade now reads the full 64 Φ at the input. A straight pipe spends range, not flux."
        );

        scene.addKeyframe();
        scene.focus(gap.getCenter(), 1.5f);
        useTool(gap, GTToolType.WRENCH);
        scene.world().modifyBlock(gap, state -> state.cycle(OpticalFiberBlock.WINDOWED));
        mark(gap, PonderPalette.WHITE, "A wrench closes the viewing window. The beam still reaches the other end.");
        useTool(gap, GTToolType.WRENCH);
        scene.world().modifyBlock(gap, state -> state.cycle(OpticalFiberBlock.WINDOWED));
        useTool(gap, GTToolType.WIRE_CUTTER);
        scene.world().modifyBlock(gap, state -> state.cycle(OpticalFiberBlock.SLIM));
        mark(gap, PonderPalette.WHITE, "Wire cutters change the pipe diameter. Both sizes carry the same beam.");
        scene.resetFocus();

        scene.addKeyframe();
        useTool(target, GTToolType.SCREWDRIVER);
        demo.signal(target, null);
        scene.world().setMachineProperty(target, OpticalPortMachine.PORT_MODE, OpticalPortMachine.Mode.CLOSED);
        mark(
            target, PonderPalette.RED,
            "A screwdriver closes the input shutter. The fiber stays lit, but the machine gets no light."
        );
        useTool(target, GTToolType.SCREWDRIVER);
        demo.signal(target, IR);
        scene.effects().indicateSuccess(target);
        mark(
            target, PonderPalette.GREEN,
            "Open it again to resume. If the whole line is dark, check the output shutter too."
        );
    }

    private void useTool(BlockPos pos, GTToolType tool) {
        scene.overlay().showControls(util.vector().topOf(pos), Pointing.DOWN, 27)
            .rightClick().withItem(ToolHelper.get(tool, GTMaterials.Bronze));
        scene.idle(17);
    }

    private void compareBands() {
        demo.start(13, 3, .58f, -1f);
        var source = new BlockPos(10, 1, 1);
        var tip = source.west(8);
        for (var band : OpticalBand.values()) {
            var out = source.south(2 * band.ordinal());
            var in = out.west(8);
            placeMachine(scene, out, CREATIVE_LIGHT_SOURCE.getBlock(), Direction.WEST);
            demo.port(in, Direction.EAST, true);
            scene.world().showSection(util.select().position(out).add(util.select().position(in)), Direction.DOWN);
            demo.fiber(out.west(), in.east());
            scene.idle(14);
            scene.world().setMachineProperty(out, OpticalPortMachine.PORT_MODE, OpticalPortMachine.Mode.lit(band));
            demo.light(out.west(), in.east(), band, 4);
            demo.signal(in, band);
            if (band == IR) {
                mark(
                    out, PonderPalette.WHITE,
                    "On this test bench, each creative source supplies 4 Φ. Its controls set the band and flux."
                );
                mark(
                    out.west(2), PonderPalette.INPUT,
                    "Φ measures flux: how much light arrives at once. It is not a stockpile of energy."
                );
            }
        }

        scene.addKeyframe();
        outline(
            util.select().fromTo(tip, tip.south(10)), PonderPalette.WHITE,
            "From red to white: IR, VIS, NUV, DUV, EUV and SXR. Frequency rises as wavelength falls."
        );
        scene.mui(util.vector().topOf(source.west()), CAPTION, (world, tick) -> OpticalReadout.spectrum());
        caption("Each step up gives four times the power per Φ and twice the range. IR starts at 32 m.");
        mark(tip.east(), PonderPalette.GREEN, "Here Jade shows 25 m left: seven fibers have used seven of the 32 m.");
        scene.addKeyframe();
        mark(
            tip.south(2), PonderPalette.GREEN,
            "Read both parts of the JEI requirement. The minimum sign in 2 Φ ≥ VIS also admits NUV."
        );
        mark(
            tip.south(4), PonderPalette.INPUT,
            "Without that sign, 1 Φ NUV means exactly NUV. Extra flux at the wrong frequency cannot replace it."
        );
        mark(
            tip.south(6), PonderPalette.RED, "Even DUV fails that exact match. Change the band with a conversion tower."
        );
    }

    private void amplify() {
        var laser = oscillator();
        var output = laser.output();
        var hatch = laser.controller().east(4);
        laser.show();
        demo.fiber(output.west(), output.west(4));
        scene.idle(22);
        fire(laser, 1, 0, "Start with one UHV recipe. Watch the water per cycle, EU/t and the 64 Φ output.");

        scene.addKeyframe();
        changeHatch(laser, laser.energy(), facing(GTMachines.ENERGY_INPUT_HATCH[UEV].getBlock(), Direction.NORTH));
        mark(
            laser.energy(), PonderPalette.INPUT,
            "Replace the energy hatch with UEV. Leave the parallel hatch out for now."
        );
        fire(laser, 1, 1, "One overclock quadruples EU/t, halves the cycle and doubles the flux to 128 Φ.");
        mark(output, PonderPalette.OUTPUT, "Still 1064 nm. More power makes a stronger beam, not a higher frequency.");

        scene.addKeyframe();
        changeHatch(laser, hatch, facing(GCYMMachines.PARALLEL_HATCH[IV].getBlock(), Direction.NORTH));
        scene.overlay().showControls(util.vector().topOf(hatch), Pointing.DOWN, 34).rightClick();
        scene.world().modifyBlockEntity(hatch, ParallelHatchPartMachine.class, part -> part.setCurrentParallel(4));
        mark(hatch, PonderPalette.INPUT, "Now set the optional parallel hatch to 4. Keep the same UEV supply.");
        fire(laser, 4, 0, "Four recipes share that power. Each cycle uses four buckets and gives 256 Φ of IR.");
        scene.effects().indicateSuccess(output);
        mark(
            laser.fluidsIn(), PonderPalette.WHITE,
            "Parallel runs use water for every copy. Power and available water limit the actual count."
        );
        mark(
            hatch, PonderPalette.GREEN,
            "Parallel runs take priority. Any power left for a full overclock can still double the flux."
        );
    }

    private void changeHatch(OpticalDemo.Rig laser, BlockPos pos, BlockState replacement) {
        laser.stop();
        demo.dark(laser.output().west(), laser.output().west(4));
        scene.world().modifyBlockEntity(
            laser.controller(), MultiblockControllerMachine.class,
            MultiblockControllerMachine::invalidateStructure
        );
        var part = util.select().position(pos);
        scene.world().hideSection(part, Direction.UP);
        scene.idle(18);
        scene.world().setBlock(pos, replacement);
        scene.world().showSection(part, Direction.DOWN);
        scene.idle(18);
        PonderMultiblock.form(scene, laser.controller());
    }

    private void fire(OpticalDemo.Rig laser, int copies, int overclocks, String text) {
        var output = laser.output();
        int flux = SOURCE_FLUX * copies << overclocks;
        demo.light(output.west(), output.west(4), IR, flux);
        laser.run(IR);
        scene.mui(
            util.vector().topOf(laser.controller()), CAPTION,
            (level, tick) -> OpticalReadout.oscillator(level, tick, copies, overclocks, flux)
        );
        caption(text);
    }

    private void mark(BlockPos pos, PonderPalette color, String text) {
        outline(util.select().position(pos), color, text);
    }

    private void outline(Selection blocks, PonderPalette color, String text) {
        scene.overlay().showOutlineWithText(blocks, CAPTION).colored(color).text(text);
        scene.idle(CAPTION + 10);
    }

    private void caption(String text) {
        scene.text(CAPTION, text);
        scene.idle(CAPTION + 10);
    }
}
