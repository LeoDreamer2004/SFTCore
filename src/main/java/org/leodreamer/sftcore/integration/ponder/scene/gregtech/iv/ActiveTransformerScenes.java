package org.leodreamer.sftcore.integration.ponder.scene.gregtech.iv;

import org.leodreamer.sftcore.integration.ponder.api.SFTSceneBuilder;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderScene;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderSceneScanned;
import org.leodreamer.sftcore.integration.ponder.api.annotation.WithPonderTags;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderEnergyBuffer;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderMultiblock;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderPipeNetwork;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderPowerLine;

import com.gregtechceu.gtceu.api.capability.GTCapabilityHelper;
import com.gregtechceu.gtceu.api.item.capability.ElectricItem;
import com.gregtechceu.gtceu.api.item.tool.GTToolType;
import com.gregtechceu.gtceu.api.item.tool.ToolHelper;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.data.machines.GTMultiMachines;
import com.gregtechceu.gtceu.common.machine.electric.BatteryBufferMachine;
import com.gregtechceu.gtceu.common.pipelike.laser.LaserPipeType;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;

import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import org.jetbrains.annotations.Nullable;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

import static com.gregtechceu.gtceu.api.GTValues.EV;
import static com.gregtechceu.gtceu.api.GTValues.IV;
import static com.gregtechceu.gtceu.api.GTValues.V;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.wireGtSingle;
import static org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderPowerLine.placeMachine;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup.ACTIVE_TRANSFORMER;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup.LASER_POWER;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderTag.GT_MACHINES;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@PonderSceneScanned
@WithPonderTags(GT_MACHINES)
public final class ActiveTransformerScenes {

    private static final int TRANSFER_TICKS = 13 * PonderPowerLine.PULSE_TICKS;
    private static final int POWER = (int) V[IV];

    private final SFTSceneBuilder scene;
    private final SceneBuildingUtil util;
    private final PonderMultiblock sender;
    private final BlockPos head;
    private final BlockPos input;
    private final BlockPos output;

    private ActiveTransformerScenes(SFTSceneBuilder scene, SceneBuildingUtil util, int size) {
        this.scene = scene;
        this.util = util;
        scene.scaleSceneView(size == 11 ? 0.68f : 0.47f);
        scene.setSceneOffsetY(-0.6f);
        scene.showBasePlate(size, 4);
        sender = transformer(size == 11 ? 4 : 3, size / 2 - 1);
        head = sender.getController();
        input = head.below().west();
        output = head.below().south().east();
    }

    private PonderMultiblock transformer(int x, int z) {
        return new PonderMultiblock(
            GTMultiMachines.ACTIVE_TRANSFORMER.get(), util.grid().at(x, 1, z),
            Direction.NORTH, GTBlocks.HIGH_POWER_CASING.get()
        );
    }

    @PonderScene(groups = ACTIVE_TRANSFORMER, file = "ponder_gt_base", order = 1)
    public static void conversion(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("iv_active_transformer", "Combining Power with an Active Transformer");
        var demo = new ActiveTransformerScenes(scene, util, 11);
        demo.build();
        demo.stepUp();
        scene.markAsFinished();
    }

    @PonderScene(groups = { ACTIVE_TRANSFORMER, LASER_POWER }, file = "ponder_gt_base", order = 2)
    public static void laser(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("iv_laser_power", "Sending Power through Laser Pipes");
        var demo = new ActiveTransformerScenes(scene, util, 17);
        demo.linkTransformers();
        scene.markAsFinished();
    }

    private void build() {
        var select = util.select();
        var coil = head.south();
        sender.placeBlocks(scene);
        scene.focus(Vec3.atCenterOf(coil), 1.5f);
        reveal(select.fromTo(input, output.south()));
        reveal(select.position(coil));
        scene.overlay().showControls(util.vector().topOf(coil), Pointing.DOWN, 85)
            .withItem(GTBlocks.SUPERCONDUCTING_COIL.asStack());
        say("Build a 3 × 3 base of High Power Casings. Set a Superconducting Coil on the center block.");
        reveal(select.fromTo(head.west(), head.east().south(2)).substract(select.position(coil)));
        reveal(select.fromTo(head.above().west(), head.above().east().south(2)));
        mark(
            select.position(head), PonderPalette.WHITE,
            "Put the controller in the middle of the front face. Keep at least 12 High Power Casings on the shell."
        );

        scene.addKeyframe();
        installInputs();
        var inputs = select.position(input).add(select.position(input.south(2)));
        mark(
            inputs, PonderPalette.INPUT,
            "Energy Hatches bring power in. Here two EV hatches face west, each accepting up to 2 A."
        );
        placeMachine(scene, output, GTMachines.ENERGY_OUTPUT_HATCH[IV].getBlock(), Direction.EAST);
        sender.form(scene);
        scene.effects().indicateSuccess(head);
        scene.rotateCameraY(65);
        mark(
            select.position(output), PonderPalette.OUTPUT,
            "An IV Dynamo Hatch sets the output to 8192 V. The transformer needs at least one input and one output. It needs no maintenance hatch."
        );
        scene.rotateCameraY(-65);
        scene.resetFocus();
    }

    private void installInputs() {
        for (var port : List.of(input, input.south(2))) {
            placeMachine(scene, port, GTMachines.ENERGY_INPUT_HATCH[EV].getBlock(), Direction.WEST);
        }
    }

    private void stepUp() {
        scene.addKeyframe();
        var feeds = supply(3);
        var sink = output.east(3);
        var load = storage(output, sink, IV);
        scene.world().setMachineWorking(head, true);
        scene.mui(
            util.vector().topOf(input.west(3)), TRANSFER_TICKS,
            new PonderEnergyBuffer(2 * 10_240_000, -POWER / 2).withBatteries(GTItems.BATTERY_EV_VANADIUM, 2)
        );
        scene.text(
            100,
            "Two charged batteries in each EV buffer supply 2 A at 2048 V. Together the two feeds deliver 8192 EU/t over superconductors."
        );
        transmit(feeds, null, load, 1);
        scene.mui(
            util.vector().topOf(sink), TRANSFER_TICKS,
            new PonderEnergyBuffer(POWER * TRANSFER_TICKS, POWER).withBatteries(GTItems.BATTERY_IV_VANADIUM, 1)
        );
        scene
            .text(100, "Four EV packets of 2048 EU make one IV packet of 8192 EU. The transformer itself loses no EU.");
        transmit(feeds, null, load, 1);
        scene.text(
            100,
            "The IV Dynamo Hatch can send 2 A, but this supply sustains only 1 A. A full output buffer stops further transfers."
        );
        transmit(feeds, null, load, 1);

        scene.addKeyframe();
        scene.focus(Vec3.atCenterOf(head), 1.4f);
        mark(
            util.select().position(input).add(util.select().position(input.south(2))), PonderPalette.INPUT,
            "Inputs can have different voltage tiers. Match each supply to its own hatch and check the wire rating on each side."
        );
        scene.resetFocus();
        say(
            "You can add more hatches. The transformer fills ordinary dynamos first, then substation dynamos, then laser sources."
        );
        scene.overlay().showControls(util.vector().blockSurface(head, Direction.NORTH), Pointing.DOWN, 85)
            .rightClick().withItem(ToolHelper.get(GTToolType.SOFT_MALLET, GTMaterials.Rubber));
        scene.text(
            110,
            "Right-click the controller with a soft mallet to stop it before changing hatches. Breaking the structure during a transfer can cause an explosion."
        )
            .colored(PonderPalette.RED);
        scene.idle(35);
        scene.world().setMachineWorking(head, false);
        scene.idle(85);
    }

    private void linkTransformers() {
        var select = util.select();
        var receiver = transformer(11, 7);
        var other = receiver.getController();
        var target = other.below().south().west();
        var dynamo = target.east(2);
        sender.placeBlocks(scene);
        receiver.placeBlocks(scene);
        installInputs();
        placeMachine(scene, output, GTMachines.LASER_OUTPUT_HATCH_256[IV].getBlock(), Direction.EAST);
        placeMachine(scene, target, GTMachines.LASER_INPUT_HATCH_256[IV].getBlock(), Direction.WEST);
        placeMachine(scene, dynamo, GTMachines.ENERGY_OUTPUT_HATCH_4A[EV].getBlock(), Direction.EAST);
        reveal(select.fromTo(input, output.south().above(2)));
        reveal(select.fromTo(target.north(), dynamo.south().above(2)));
        sender.form(scene);
        receiver.form(scene);
        scene.idle(14);
        say(
            "Use two Active Transformers to send power between factories. The first steps EV up to IV. The second converts it back to EV."
        );

        scene.focus(Vec3.atCenterOf(output.east(3)), 1.65f);
        scene.overlay().showControls(util.vector().blockSurface(output, Direction.EAST), Pointing.DOWN, 85)
            .withItem(GTMachines.LASER_OUTPUT_HATCH_256[IV].asStack());
        say("Install an IV Laser Source Hatch on the sending end. It takes the place of the IV Dynamo Hatch.");
        scene.overlay().showControls(util.vector().blockSurface(target, Direction.WEST), Pointing.DOWN, 85)
            .withItem(GTMachines.LASER_INPUT_HATCH_256[IV].asStack());
        say(
            "Face an IV Laser Target Hatch directly towards the source. Check the voltage and amperage ratings at both ends."
        );

        scene.addKeyframe();
        var pipe = GTBlocks.LASER_PIPES[LaserPipeType.NORMAL.ordinal()];
        var network = new PonderPipeNetwork(pipe.get());
        network.route(output, target);
        network.show(scene, util);
        scene.idle(16);
        mark(
            select.fromTo(output.east(), target.west()), PonderPalette.GREEN,
            "Connect the two faces with a straight run of Laser Pipes. The path cannot turn or branch."
        );
        var beam = new PonderPowerLine(output, target);
        scene.resetFocus();
        var feeds = supply(2);
        var sink = dynamo.east(2);
        var load = storage(dynamo, sink, EV);
        scene.world().setMachineWorking(head, true);
        scene.world().setMachineWorking(other, true);
        network.setActive(scene, true);
        scene.text(
            100, "The 256 A label is a limit. These two EV inputs supply enough for just 1 A of IV over the laser link."
        );
        transmit(feeds, beam, load, 4);
        scene.text(
            100,
            "The second transformer sends 4 A of EV through a 4 A Dynamo Hatch. Use an EV line rated for at least 4 A."
        );
        transmit(feeds, beam, load, 4);
        scene.mui(
            util.vector().topOf(sink), TRANSFER_TICKS,
            new PonderEnergyBuffer(2 * POWER * TRANSFER_TICKS, POWER).withBatteries(GTItems.BATTERY_EV_VANADIUM, 2)
        );
        scene.text(
            100,
            "The receiving batteries gain 8192 EU/t. The laser advancement requires an actual transfer, so leave room for energy at the destination."
        );
        transmit(feeds, beam, load, 4);
        scene.effects().indicateSuccess(sink);
        scene.idle(12);
    }

    private PonderPowerLine[] supply(int distance) {
        var lines = new PonderPowerLine[2];
        for (int i = 0; i < lines.length; i++) {
            var port = input.south(2 * i);
            var source = port.west(distance);
            batteryBuffer(source, EV, 2, true);
            var line = new PonderPowerLine(source, port);
            reveal(
                line.connect(scene, util, wireGtSingle, GTMaterials.UraniumTriplatinum)
                    .add(util.select().position(source))
            );
            lines[i] = line;
        }
        return lines;
    }

    private PonderPowerLine storage(BlockPos dynamo, BlockPos sink, int tier) {
        batteryBuffer(sink, tier, tier == IV ? 1 : 2, false);
        var line = new PonderPowerLine(dynamo, sink);
        var wire = tier == IV ? GTMaterials.SamariumIronArsenicOxide : GTMaterials.UraniumTriplatinum;
        reveal(line.connect(scene, util, wireGtSingle, wire).add(util.select().position(sink)));
        return line;
    }

    private void batteryBuffer(BlockPos pos, int tier, int count, boolean charged) {
        placeMachine(scene, pos, GTMachines.BATTERY_BUFFER_4[tier].getBlock(), Direction.EAST);
        scene.world().modifyBlockEntity(pos, BatteryBufferMachine.class, buffer -> {
            var cell = tier == IV ? GTItems.BATTERY_IV_VANADIUM : GTItems.BATTERY_EV_VANADIUM;
            for (int i = 0; i < count; i++) {
                var stack = cell.asStack();
                if (charged && GTCapabilityHelper.getElectricItem(stack) instanceof ElectricItem battery) {
                    battery.setCharge(battery.getMaxCharge());
                }
                buffer.getBatteryInventory().setStackInSlot(i, stack);
            }
        });
    }

    private void transmit(PonderPowerLine[] feeds, @Nullable PonderPowerLine beam, PonderPowerLine load, int amps) {
        for (int tick = 0; tick < TRANSFER_TICKS; tick += PonderPowerLine.PULSE_TICKS) {
            for (var feed : feeds) {
                feed.pulse(scene, 2);
            }
            if (beam != null) {
                beam.pulse(scene, 1);
            }
            load.pulse(scene, amps);
            scene.idle(PonderPowerLine.PULSE_TICKS);
        }
    }

    private void reveal(Selection selection) {
        scene.world().showSection(selection, Direction.DOWN);
        scene.idle(16);
    }

    private void say(String text) {
        scene.text(100, text);
        scene.idle(110);
    }

    private void mark(Selection target, PonderPalette color, String text) {
        scene.overlay().showOutlineWithText(target, 100).colored(color).text(text);
        scene.idle(110);
    }
}
