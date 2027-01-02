package org.leodreamer.sftcore.integration.ponder.scene.gregtech.uev;

import org.leodreamer.sftcore.api.optics.OpticalBand;
import org.leodreamer.sftcore.integration.ponder.api.SFTSceneBuilder;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderScene;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderSceneScanned;
import org.leodreamer.sftcore.integration.ponder.api.annotation.WithPonderTags;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderEnergyBuffer;

import com.gregtechceu.gtceu.api.item.tool.GTToolType;
import com.gregtechceu.gtceu.api.item.tool.ToolHelper;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.GTMaterials;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;

import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.createmod.ponder.foundation.instruction.RotateSceneInstruction;

import static com.gregtechceu.gtceu.api.GTValues.EV;
import static com.gregtechceu.gtceu.api.GTValues.V;
import static com.gregtechceu.gtceu.api.GTValues.ZPM;
import static org.leodreamer.sftcore.api.optics.OpticalBand.IR;
import static org.leodreamer.sftcore.api.optics.OpticalBand.NUV;
import static org.leodreamer.sftcore.api.optics.OpticalBand.VIS;
import static org.leodreamer.sftcore.api.optics.OpticalFlux.SOURCE_FLUX;
import static org.leodreamer.sftcore.common.data.SFTBlocks.NONLINEAR_CRYSTAL_BLOCK;
import static org.leodreamer.sftcore.common.data.SFTBlocks.TUNED_CRYSTALS;
import static org.leodreamer.sftcore.common.data.machine.misc.SFTOpticalMachines.ACTIVE_BEAM_SPLITTER;
import static org.leodreamer.sftcore.common.data.machine.misc.SFTOpticalMachines.FREQUENCY_CONVERSION_TOWER;
import static org.leodreamer.sftcore.common.machine.multiblock.part.OpticalPortMachine.Mode.CLOSED;
import static org.leodreamer.sftcore.common.machine.multiblock.part.OpticalPortMachine.PORT_MODE;
import static org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderPowerLine.placeMachine;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup.OPTICAL_CRYSTALS;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup.OPTICAL_SPLITTER;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup.OPTICAL_TOWER;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderTag.OPTICS;

@PonderSceneScanned
@WithPonderTags(OPTICS)
public final class OpticalConversionScenes {

    private static final int CAPTION = 95;
    private static final BlockPos CENTER = new BlockPos(6, 3, 6);
    private static final BlockPos SPLITTER = CENTER.north().below(2);

    private final SFTSceneBuilder scene;
    private final SceneBuildingUtil util;
    private final OpticalDemo demo;

    private OpticalConversionScenes(SFTSceneBuilder scene, SceneBuildingUtil util) {
        this.scene = scene;
        this.util = util;
        demo = new OpticalDemo(scene, util);
        demo.start(13, 5, .58f, -1.5f);
    }

    @PonderScene(groups = OPTICAL_SPLITTER, file = "ponder_gt_base", order = 30)
    public static void split(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("optics_splitting", "Dividing Light by Output Weight");
        new OpticalConversionScenes(scene, util).distribute();
        scene.markAsFinished();
    }

    @PonderScene(groups = OPTICAL_SPLITTER, file = "ponder_gt_base", order = 31)
    public static void merge(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("optics_combining", "Combining Beams and Powering the Station");
        new OpticalConversionScenes(scene, util).combine();
        scene.markAsFinished();
    }

    @PonderScene(groups = { OPTICAL_TOWER, OPTICAL_CRYSTALS }, file = "ponder_gt_base", order = 32)
    public static void tower(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("optics_conversion", "Tuning a Frequency Conversion Tower");
        new OpticalConversionScenes(scene, util).convert();
        scene.markAsFinished();
    }

    private OpticalDemo.Rig station(Arm... arms) {
        var station = demo.machine(ACTIVE_BEAM_SPLITTER.get(), SPLITTER, Direction.NORTH);
        station.energyTier(EV);
        for (var arm : arms) {
            station.port(arm.port, arm.side, arm.input);
        }
        station.show();
        scene.idle(18);
        return station;
    }

    private void distribute() {
        // Face the controller: the player's left is east, as in the port table.
        var input = new Arm(CENTER.south(), Direction.SOUTH, 3, true);
        var left = new Arm(CENTER.east(), Direction.EAST, 3, false);
        var right = new Arm(CENTER.west(), Direction.WEST, 3, false);
        var station = station(input, left, right);
        scene.focus(Vec3.atCenterOf(CENTER), 1.7f);
        scene.addInstruction(new RotateSceneInstruction(-53, 167, false));
        scene.idle(18);
        var windows = util.select().position(input.port).add(util.select().position(left.port))
            .add(util.select().position(right.port)).add(util.select().position(CENTER.north()));
        mark(
            windows, PonderPalette.WHITE,
            "Fit at least one optical input and one output around the mirror. Leave casing in unused positions."
        );
        mark(
            station.energy(), PonderPalette.INPUT,
            "Fit one Energy Hatch in the base. Routing 64 Φ of infrared light needs 1 A at EV."
        );
        power(station.energy(), station.facing(station.energy()), EV);
        scene.resetFocus();
        input.show();
        left.show();
        right.show();
        input.light(IR, SOURCE_FLUX);
        mark(input.port, PonderPalette.INPUT, "Send 64 Φ of IR into the rear port. Both outputs start at weight 1.");
        station.run(IR);
        left.light(IR, 32);
        right.light(IR, 32);
        mark(
            util.select().position(left.end).add(util.select().position(right.end)), PonderPalette.GREEN,
            "Each branch gets 32 Φ. Splitting does not reset the range."
        );

        scene.addKeyframe();
        scene.addInstruction(new RotateSceneInstruction(-24, 180, false));
        scene.focus(Vec3.atCenterOf(SPLITTER.above()), 1.25f);
        var face = util.vector().blockSurface(SPLITTER, Direction.NORTH);
        scene.overlay().showControls(face, Pointing.DOWN, 35).rightClick();
        scene.idle(40);
        scene.text(CAPTION, "Face the controller and open its port table. Change the left output weight from 1 to 3.");
        scene.mui(face, CAPTION, (level, tick) -> OpticalConversionPanel.weights(tick));
        scene.idle(OpticalConversionPanel.ADJUST_TICK);
        left.light(IR, 48);
        right.light(IR, 16);
        scene.idle(CAPTION - OpticalConversionPanel.ADJUST_TICK + 10);
        scene.resetFocus();
        mark(left.end, PonderPalette.GREEN, "Three of the four shares now go left: 48 Φ.");
        mark(
            right.end, PonderPalette.OUTPUT,
            "The right branch gets the last 16 Φ. Set a weight to zero to skip a branch."
        );

        scene.addKeyframe();
        scene.addInstruction(new RotateSceneInstruction(-26, 216, false));
        scene.focus(Vec3.atCenterOf(left.port), 1.55f);
        scene.overlay().showControls(util.vector().blockSurface(left.port, left.side), Pointing.DOWN, 48)
            .rightClick().withItem(ToolHelper.get(GTToolType.SCREWDRIVER, GTMaterials.Bronze));
        scene.text(
            CAPTION, "Right-click this output with a screwdriver to close its shutter without losing the weight."
        );
        scene.idle(36);
        left.dark();
        scene.world().setMachineProperty(left.port, PORT_MODE, CLOSED);
        right.light(IR, SOURCE_FLUX);
        scene.idle(CAPTION - 36 + 10);
        scene.resetFocus();
        mark(
            right.end, PonderPalette.GREEN,
            "The only open outlet gets all 64 Φ. Reopen the shutter to restore the 3:1 split."
        );
        left.light(IR, 48);
        right.light(IR, 16);
        scene.effects().indicateSuccess(left.end);
        scene.idle(36);
    }

    private void combine() {
        var left = new Arm(CENTER.east(), Direction.EAST, 3, true);
        var right = new Arm(CENTER.west(), Direction.WEST, 1, true);
        var outlet = new Arm(CENTER.north(), Direction.NORTH, 3, false);
        var station = station(left, right, outlet);
        var buffer = power(station.energy(), station.facing(station.energy()), EV);
        scene.addInstruction(new RotateSceneInstruction(-45, 158, false));
        left.show();
        right.show();
        outlet.show();
        mark(
            util.select().position(left.port).add(util.select().position(right.port)), PonderPalette.INPUT,
            "Turn the same station into a combiner with two inlets and one outlet. Inputs need not be equally strong."
        );
        left.light(IR, SOURCE_FLUX);
        station.run(IR);
        demo.signal(right.port, null);
        outlet.light(IR, SOURCE_FLUX);
        mark(left.port, PonderPalette.GREEN, "A dark inlet is ignored. The first beam passes through alone.");

        scene.addKeyframe();
        station.stop();
        left.light(IR, SOURCE_FLUX);
        right.light(VIS, 16);
        outlet.dark();
        mark(
            right.port, PonderPalette.RED,
            "Add green light and the output goes dark. The controller reports different wavelengths."
        );
        scene.focus(Vec3.atCenterOf(right.port), 1.6f);
        scene.overlay().showControls(util.vector().blockSurface(right.port, right.side), Pointing.DOWN, 40)
            .rightClick().withItem(ToolHelper.get(GTToolType.SCREWDRIVER, GTMaterials.Bronze));
        scene.text(
            CAPTION, "Close the conflicting inlet with a screwdriver. The green line stays lit up to the shutter."
        );
        scene.idle(30);
        station.run(IR);
        demo.signal(right.port, null);
        scene.world().setMachineProperty(right.port, PORT_MODE, CLOSED);
        outlet.light(IR, SOURCE_FLUX);
        scene.idle(CAPTION - 30 + 10);
        scene.resetFocus();
        right.light(IR, SOURCE_FLUX);
        mark(
            right.port, PonderPalette.GREEN,
            "Switch that feed to IR and reopen the shutter. Now both inputs deliver 64 Φ."
        );

        scene.addKeyframe();
        scene.focus(Vec3.atCenterOf(station.energy()), 1.35f);
        battery(
            buffer, 1, "Still only 64 Φ out? One EV battery supplies just 2,048 EU/t. Check the hatch and its supply."
        );
        scene.overlay().showControls(util.vector().topOf(buffer), Pointing.DOWN, 32).rightClick()
            .withItem(GTItems.BATTERY_EV_VANADIUM.asStack());
        scene.idle(35);
        outlet.light(IR, 128);
        battery(
            buffer, 2, "With a second charged battery the EV hatch can take 2 A. The station now routes all 128 Φ."
        );
        scene.resetFocus();
        scene.addInstruction(new RotateSceneInstruction(-54, 126, false));
        scene.idle(18);
        scene.effects().indicateSuccess(outlet.end);
        mark(
            left.port, PonderPalette.WHITE,
            "Three fibers leave 29 m of IR range on this side. One fiber leaves 31 m on the other."
        );
        mark(
            outlet.port, PonderPalette.OUTPUT,
            "The shorter remaining range wins: 29 m at this outlet. Collimate before a longer run."
        );
    }

    private void battery(BlockPos buffer, int cells, String caption) {
        scene.text(CAPTION, caption);
        scene.mui(
            util.vector().topOf(buffer), CAPTION,
            new PonderEnergyBuffer(10_240_000 * cells, -(int) V[EV] * cells)
                .withBatteries(GTItems.BATTERY_EV_VANADIUM, cells)
        );
        scene.idle(CAPTION + 10);
    }

    private void convert() {
        var tower = demo.machine(FREQUENCY_CONVERSION_TOWER.get(), CENTER.east(2).below(2), Direction.EAST);
        tower.energyTier(ZPM);
        var feed = new Arm(tower.input(), Direction.EAST, 2, true);
        var exit = new Arm(tower.output(), Direction.WEST, 2, false);
        var incoming = column(CENTER.east());
        var outgoing = column(CENTER.west());
        var middle = column(CENTER);
        scene.addInstruction(new RotateSceneInstruction(-19, 198, false));
        scene.focus(Vec3.atCenterOf(CENTER), 1.9f);
        scene.world().setBlocks(middle, NONLINEAR_CRYSTAL_BLOCK.getDefaultState());
        scene.world().showSection(middle, Direction.DOWN);
        scene.idle(18);
        mark(middle, PonderPalette.WHITE, "Build three columns, three crystals high. Keep the middle column untuned.");
        scene.world().setBlocks(incoming, TUNED_CRYSTALS.get(IR).getDefaultState());
        scene.world().showSection(incoming, Direction.DOWN);
        scene.idle(18);
        mark(
            incoming, PonderPalette.INPUT,
            "The column just behind the front input selects its band. Use three IR crystals here."
        );
        var wrong = CENTER.west().above();
        scene.world().setBlocks(outgoing, TUNED_CRYSTALS.get(VIS).getDefaultState());
        scene.world().setBlock(wrong, TUNED_CRYSTALS.get(IR).getDefaultState());
        scene.world().showSection(outgoing, Direction.DOWN);
        scene.idle(18);
        mark(
            wrong, PonderPalette.RED,
            "This IR crystal breaks the VIS column. Mixing bands within one column prevents formation."
        );
        scene.overlay().showControls(util.vector().topOf(wrong), Pointing.DOWN, 35)
            .withItem(TUNED_CRYSTALS.get(VIS).asStack());
        scene.idle(20);
        scene.world().setBlock(wrong, TUNED_CRYSTALS.get(VIS).getDefaultState());
        scene.effects().indicateSuccess(wrong);
        mark(outgoing, PonderPalette.GREEN, "Three matching VIS crystals set the rear output to green.");
        scene.world().hideSection(incoming.add(middle).add(outgoing), Direction.UP);
        scene.idle(20);
        scene.resetFocus();

        scene.addKeyframe();
        tower.show();
        scene.idle(18);
        mark(
            tower.energy(), PonderPalette.INPUT, "Supply the tower separately. Converting 64 Φ of IR draws 1 A at ZPM."
        );
        power(tower.energy(), tower.facing(tower.energy()), ZPM);
        feed.show();
        exit.show();
        feed.light(IR, SOURCE_FLUX);
        tower.run(IR, VIS);
        exit.light(VIS, 16);
        conversion(
            tower.controller(), VIS, "Each step up divides flux by four. Sixteen groups of 4 Φ IR yield 16 Φ VIS."
        );
        mark(
            exit.port, PonderPalette.GREEN,
            "The tower restores the new band's full range. Green light starts with 64 m."
        );

        scene.addKeyframe();
        tower.stop();
        exit.dark();
        retune(outgoing, NUV);
        feed.light(IR, SOURCE_FLUX);
        tower.run(IR, NUV);
        exit.light(NUV, 4);
        conversion(
            tower.controller(), NUV,
            "Change the entire output column to NUV. Two steps up divide flux by 16: 64 Φ becomes 4 Φ."
        );
        tower.stop();
        feed.light(IR, 15);
        exit.dark();
        mark(
            feed.port, PonderPalette.RED,
            "At 15 Φ of IR, not even one group is complete. Waiting will not fill the missing share."
        );
        feed.light(IR, 18);
        tower.run(IR, NUV);
        exit.light(NUV, 1);
        scene.effects().indicateSuccess(exit.end);
        mark(exit.port, PonderPalette.GREEN, "18 Φ covers one group of 16. The spare 2 Φ do not carry over.");

        scene.addKeyframe();
        tower.stop();
        feed.light(NUV, 4);
        exit.dark();
        mark(
            feed.port, PonderPalette.RED,
            "To reverse the conversion, first match the input column to the new beam. IR crystals reject NUV."
        );
        retune(incoming, NUV);
        retune(outgoing, IR);
        tower.run(NUV, IR);
        exit.light(IR, SOURCE_FLUX);
        mark(
            exit.port, PonderPalette.GREEN,
            "Each step down multiplies flux by four. 4 Φ of NUV becomes 64 Φ of IR at the same optical power."
        );
    }

    private Selection column(BlockPos center) {
        return util.select().fromTo(center.below(), center.above());
    }

    private void retune(Selection column, OpticalBand band) {
        scene.overlay().showOutline(PonderPalette.INPUT, column, column, 40);
        scene.overlay().showControls(column.getCenter().add(0, 1.5, 0), Pointing.DOWN, 38)
            .withItem(TUNED_CRYSTALS.get(band).asStack());
        scene.world().hideSection(column, Direction.UP);
        scene.idle(20);
        scene.world().setBlocks(column, TUNED_CRYSTALS.get(band).getDefaultState());
        scene.world().showSection(column, Direction.DOWN);
        scene.idle(24);
    }

    private void conversion(BlockPos head, OpticalBand target, String caption) {
        scene.text(CAPTION, caption);
        scene.mui(
            util.vector().blockSurface(head, Direction.EAST), CAPTION,
            (level, tick) -> OpticalConversionPanel.conversion(target)
        );
        scene.idle(CAPTION + 10);
    }

    private BlockPos power(BlockPos hatch, Direction side, int tier) {
        var source = hatch.relative(side);
        placeMachine(scene, source, GTMachines.BATTERY_BUFFER_4[tier].getBlock(), side.getOpposite());
        scene.world().showSection(util.select().position(source), side.getOpposite());
        scene.idle(18);
        return source;
    }

    private void mark(BlockPos pos, PonderPalette color, String text) {
        mark(util.select().position(pos), color, text);
    }

    private void mark(Selection selection, PonderPalette color, String text) {
        scene.overlay().showOutlineWithText(selection, CAPTION).colored(color).text(text);
        scene.idle(CAPTION + 10);
    }

    private final class Arm {

        private final BlockPos port;
        private final Direction side;
        private final boolean input;
        private final BlockPos end;
        private final BlockPos first;
        private final BlockPos last;

        private Arm(BlockPos port, Direction side, int length, boolean input) {
            this.port = port;
            this.side = side;
            this.input = input;
            end = port.relative(side, length + 1);
            first = port.relative(side, input ? length : 1);
            last = port.relative(side, input ? 1 : length);
        }

        private void show() {
            demo.port(end, side.getOpposite(), !input);
            scene.world().showSection(util.select().position(end), Direction.DOWN);
            demo.fiber(first, last);
            scene.idle(18);
        }

        private void light(OpticalBand band, int flux) {
            if (first.equals(last)) {
                demo.light(first, input ? side.getOpposite() : side, band, flux);
            } else {
                demo.light(first, last, band, flux);
            }
            demo.signal(end, band);
            demo.signal(port, band);
        }

        private void dark() {
            demo.signal(port, null);
            demo.signal(end, null);
            demo.dark(first, last);
        }
    }
}
