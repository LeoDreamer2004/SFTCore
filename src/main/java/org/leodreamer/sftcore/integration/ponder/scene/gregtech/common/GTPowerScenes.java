package org.leodreamer.sftcore.integration.ponder.scene.gregtech.common;

import org.leodreamer.sftcore.integration.ponder.api.SFTSceneBuilder;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderScene;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderSceneScanned;
import org.leodreamer.sftcore.integration.ponder.api.annotation.WithPonderTags;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderEnergyBuffer;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderPowerLine;

import com.gregtechceu.gtceu.api.item.tool.GTToolType;
import com.gregtechceu.gtceu.api.item.tool.ToolHelper;
import com.gregtechceu.gtceu.api.machine.property.GTMachineModelProperties;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMachines;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;

import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuildingUtil;

import javax.annotation.ParametersAreNonnullByDefault;

import static com.gregtechceu.gtceu.api.GTValues.LV;
import static com.gregtechceu.gtceu.api.GTValues.MV;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.cableGtDouble;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.cableGtQuadruple;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.cableGtSingle;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.wireGtSingle;
import static com.gregtechceu.gtceu.common.data.GTMaterials.AnnealedCopper;
import static com.gregtechceu.gtceu.common.data.GTMaterials.Bronze;
import static com.gregtechceu.gtceu.common.data.GTMaterials.ManganesePhosphide;
import static com.gregtechceu.gtceu.common.data.GTMaterials.Tin;
import static org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderPowerDemo.LATHE;
import static org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderPowerDemo.TURBINE;
import static org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderPowerDemo.setup;
import static org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderPowerLine.placeMachine;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup.ALL_TRANSFORMERS;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup.BATTERY_BUFFERS;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup.LV_MACHINES;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup.MV_GENERATORS;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup.TRANSFORMERS;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderTag.GT_MACHINES;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@PonderSceneScanned
@WithPonderTags(GT_MACHINES)
public class GTPowerScenes {

    @PonderScene(groups = { MV_GENERATORS, ALL_TRANSFORMERS }, file = "ponder_gt_base", order = 4)
    public static void machineVoltage(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("lv_transformer", "Protecting LV Machines from MV");
        var line = setup(scene, util, MV, LV);
        var transformer = TURBINE.west(2);
        var load = util.select().position(LATHE);
        scene.world().showSection(line.connect(scene, util, cableGtSingle, AnnealedCopper), Direction.DOWN);
        scene.idle(15);
        scene.text(80, "The MV turbine sends 128 V. Annealed copper is rated for MV, but the lathe is LV.")
            .pointAt(line.outlet());
        scene.idle(90);
        scene.overlay().showOutlineWithText(load, 70).colored(PonderPalette.RED)
            .text("Even after four blocks, 124 V exceeds the lathe's 32 V limit!");
        scene.idle(58);
        scene.world().setMachineWorking(TURBINE, true);
        line.transmit(scene, 8);
        scene.world().destroyBlock(LATHE);
        scene.effects().emitParticles(
            Vec3.atCenterOf(LATHE),
            scene.effects().particleEmitterWithinBlockSpace(ParticleTypes.EXPLOSION, Vec3.ZERO), 3, 4
        );
        scene.world().setMachineWorking(TURBINE, false);
        scene.idle(45);

        scene.addKeyframe();
        placeMachine(scene, LATHE, GTMachines.LATHE[LV].getBlock(), Direction.NORTH);
        placeMachine(scene, transformer, GTMachines.TRANSFORMER[LV].getBlock(), Direction.EAST);
        var high = new PonderPowerLine(TURBINE, transformer);
        var low = new PonderPowerLine(transformer, LATHE);
        low.connect(scene, util, cableGtDouble, Tin);
        scene.rotateCameraY(70);
        scene.focus(Vec3.atCenterOf(transformer), 1.6f);
        scene.overlay().showOutlineWithText(util.select().position(transformer), 90)
            .text("Use an LV transformer in step-down mode. Its high-voltage face must point to the MV source.");
        scene.idle(100);
        scene.world().setMachineWorking(TURBINE, true);
        scene.text(80, "The transformer receives MV on its front and sends 32 V packets from the other faces.")
            .pointAt(low.outlet());
        high.transmit(scene, 35);
        low.transmit(scene, 55);
        scene.rotateCameraY(-70);
        scene.resetFocus();
        scene.world().setMachineWorking(LATHE, true);
        scene.text(85, "The low side can supply up to 4 A. Size its cables for the loads you connect.")
            .pointAt(low.center()).colored(PonderPalette.GREEN);
        for (int i = 0; i < 6; i++) {
            high.transmit(scene, 8);
            low.transmit(scene, 8);
        }
        scene.markAsFinished();
    }

    @PonderScene(groups = { LV_MACHINES, TRANSFORMERS }, file = "ponder_gt_base", order = 7)
    public static void transformers(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("lv_transmission", "Step Up for Long Lines, Step Down at the Load");
        var select = util.select();
        var source = util.grid().at(8, 1, 5);
        var target = source.west(6);
        var line = new PonderPowerLine(source, target);
        var buffer = GTMachines.BATTERY_BUFFER_4[LV].getBlock();
        var transformer = GTMachines.TRANSFORMER[LV].getBlock();
        scene.setSceneOffsetY(-0.5f);
        scene.scaleSceneView(0.68f);
        scene.showBasePlate(11, 3);
        placeMachine(scene, source, buffer, Direction.WEST);
        placeMachine(scene, target, buffer, Direction.WEST);
        var ends = select.position(source).add(select.position(target));
        scene.world().showSection(ends, Direction.DOWN);
        scene.idle(18);
        var cables = line.connect(scene, util, cableGtQuadruple, Tin);
        scene.world().showSection(cables, Direction.DOWN);
        scene.idle(18);
        scene.text(85, "Send 4 A at 32 V from a full LV battery buffer to another buffer five cables away.");
        scene.mui(
            util.vector().blockSurface(source, Direction.UP), 90,
            new PonderEnergyBuffer(4 * 80000, -128).withBatteries(GTItems.BATTERY_LV_SODIUM, 4)
        );
        line.transmit(scene, 95, 4);
        scene.overlay().showOutlineWithText(cables, 90).colored(PonderPalette.RED)
            .text("Each packet loses 5 EU. Four packets lose 20 EU in total: only 108 of 128 EU arrive.");
        line.transmit(scene, 100, 4);
        scene.world().hideSection(ends.add(cables), Direction.UP);
        scene.idle(24);

        scene.addKeyframe();
        placeMachine(scene, source, transformer, Direction.WEST);
        scene.world().showSection(select.position(source), Direction.DOWN);
        scene.focus(Vec3.atCenterOf(source), 2.3f);
        var high = util.vector().blockSurface(source, Direction.WEST);
        var low = util.vector().blockSurface(source, Direction.NORTH);
        scene.text(80, "The front of a standard LV transformer is the MV side. By default it accepts 128 V at 1 A.")
            .pointAt(high).placeNearTarget();
        scene.idle(90);
        scene.text(75, "The other five faces share the LV output: 32 V at up to 4 A in total.")
            .pointAt(low).placeNearTarget();
        scene.idle(85);
        scene.overlay().showControls(low, Pointing.DOWN, 45).rightClick()
            .withItem(ToolHelper.get(GTToolType.SCREWDRIVER, Bronze));
        scene.text(80, "Right-click with a screwdriver to switch to step-up mode. Watch the arrows reverse.");
        scene.idle(30);
        scene.world().setMachineProperty(source, GTMachineModelProperties.IS_TRANSFORM_UP, true);
        scene.idle(60);
        scene.text(85, "The high side stays put. Now it sends one 128 EU packet for every four full LV packets.")
            .pointAt(high).colored(PonderPalette.GREEN);
        scene.idle(95);

        scene.addKeyframe();
        placeMachine(scene, source.east(), buffer, Direction.WEST);
        scene.world().showSection(select.position(source.east()), Direction.DOWN);
        scene.resetFocus();
        placeMachine(scene, target, transformer, Direction.EAST);
        scene.world().showSection(select.position(target), Direction.DOWN);
        scene.rotateCameraY(70);
        scene.focus(Vec3.atCenterOf(target), 2f);
        scene.text(85, "Leave the receiving transformer in step-down mode. Point both high-voltage faces inward.")
            .pointAt(util.vector().blockSurface(target, Direction.EAST)).placeNearTarget();
        scene.idle(95);
        placeMachine(scene, target.west(), buffer, Direction.WEST);
        scene.world().showSection(select.position(target.west()), Direction.DOWN);
        scene.rotateCameraY(-70);
        scene.resetFocus();
        scene.world().showSection(line.connect(scene, util, cableGtSingle, AnnealedCopper), Direction.DOWN);
        scene.idle(18);
        scene.overlay().showOutlineWithText(cables, 90).colored(PonderPalette.GREEN)
            .text("Five MV annealed copper cables lose just 5 EU on one packet. Now 123 of 128 EU arrive.");
        line.transmit(scene, 100);
        scene.text(85, "The receiver stores the remainder between packets and supplies LV again. No power is created.")
            .pointAt(Vec3.atCenterOf(target));
        line.transmit(scene, 95);
        scene.markAsFinished();
    }

    @PonderScene(groups = { LV_MACHINES, BATTERY_BUFFERS }, file = "ponder_gt_base", order = 8)
    public static void batteryBuffers(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("lv_battery_buffer", "Battery Capacity and Output Power");
        var select = util.select();
        var box = TURBINE.west(2);
        var charge = new PonderPowerLine(TURBINE, box);
        var discharge = new PonderPowerLine(box, LATHE);
        var top = util.vector().blockSurface(box, Direction.UP);
        var sodium = GTItems.BATTERY_LV_SODIUM;
        var lithium = GTItems.BATTERY_LV_LITHIUM;

        scene.setSceneOffsetY(-0.5f);
        scene.scaleSceneView(0.82f);
        scene.showBasePlate(8, 3);
        placeMachine(scene, box, GTMachines.BATTERY_BUFFER_4[LV].getBlock(), Direction.WEST);
        scene.world().showSection(select.position(box), Direction.DOWN);
        scene.focus(Vec3.atCenterOf(box), 1.8f);
        scene.text(75, "The marked front of a battery buffer is its only output. Connect machines here.")
            .pointAt(discharge.outlet()).placeNearTarget();
        scene.idle(85);
        scene.text(75, "Connect generators to any other side. An empty box needs batteries to store EU.")
            .pointAt(util.vector().blockSurface(box, Direction.NORTH)).placeNearTarget();
        scene.idle(85);
        scene.overlay().showControls(top, Pointing.DOWN, 40).rightClick().withItem(sodium.asStack());
        scene.idle(48);
        scene.resetFocus();

        scene.addKeyframe();
        placeMachine(scene, TURBINE, GTMachines.STEAM_TURBINE[LV].getBlock(), Direction.WEST);
        scene.world().showSection(select.position(TURBINE), Direction.DOWN);
        scene.world().showSection(charge.connect(scene, util, wireGtSingle, ManganesePhosphide), Direction.DOWN);
        scene.idle(18);
        scene.world().setMachineWorking(TURBINE, true);
        scene.text(90, "Each non-full battery can accept up to 2 A. This turbine supplies 1 A, or 32 EU/t.");
        scene.mui(top, 100, new PonderEnergyBuffer(0, 32).withBatteries(sodium, 1));
        charge.transmit(scene, 100);
        scene.text(75, "Let the battery charge for a while. One small sodium battery holds 80,000 EU.");
        charge.transmit(scene, 85);
        scene.world().setMachineWorking(TURBINE, false);
        placeMachine(scene, LATHE, GTMachines.LATHE[LV].getBlock(), Direction.NORTH);
        scene.world().showSection(select.position(LATHE), Direction.DOWN);
        scene.world().showSection(discharge.connect(scene, util, wireGtSingle, ManganesePhosphide), Direction.DOWN);
        scene.idle(18);
        scene.world().setMachineWorking(LATHE, true);
        scene.text(90, "Stop the turbine. The battery now powers the lathe from its reserve, at up to 1 A.");
        scene.mui(top, 100, new PonderEnergyBuffer(40000, -32).withBatteries(sodium, 1));
        discharge.transmit(scene, 100);

        scene.addKeyframe();
        var second = LATHE.east().north();
        placeMachine(scene, second, GTMachines.LATHE[LV].getBlock(), Direction.NORTH);
        PonderPowerLine.branch(scene, LATHE.east(), Direction.NORTH);
        scene.world().showSection(select.position(second), Direction.DOWN);
        scene.idle(18);
        scene.world().setMachineWorking(second, true);
        scene.text(85, "Two 30 EU/t jobs need 60 EU/t. A single charged battery can only send 32 EU/t.");
        discharge.transmit(scene, 80);
        PonderPowerLine.stall(scene, second);
        discharge.transmit(scene, 50);
        scene.overlay().showControls(top, Pointing.DOWN, 40).withItem(lithium.asStack());
        scene.idle(45);
        scene.text(90, "One lithium battery holds 120,000 EU. It lasts longer but still supplies only 1 A.");
        scene.mui(top, 100, new PonderEnergyBuffer(120000, -32).withBatteries(lithium, 1));
        discharge.transmit(scene, 100);

        scene.addKeyframe();
        scene.overlay().showControls(top, Pointing.DOWN, 40).withItem(lithium.asStack());
        scene.idle(45);
        scene.world().setMachineWorking(second, true);
        scene.text(90, "Add a second charged battery: up to 2 A at 32 V. Both lathes can run.")
            .colored(PonderPalette.GREEN);
        scene.mui(top, 100, new PonderEnergyBuffer(2 * 120000 - 100 * 32, -64).withBatteries(lithium, 2));
        discharge.transmit(scene, 100, 2);
        scene.overlay().showOutlineWithText(select.fromTo(box.west(), LATHE.east()), 85)
            .text("This line carries 2 A. Check the cable before adding more loads.");
        discharge.transmit(scene, 95, 2);
        scene.text(90, "Batteries cover peaks. If average demand exceeds generation, even a larger buffer runs dry.")
            .pointAt(top);
        discharge.transmit(scene, 100, 2);
        scene.markAsFinished();
    }
}
