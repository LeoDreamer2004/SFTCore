package org.leodreamer.sftcore.integration.ponder.scene.gregtech.tool;

import org.leodreamer.sftcore.integration.ponder.api.SFTSceneBuilder;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderScene;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderSceneScanned;
import org.leodreamer.sftcore.integration.ponder.api.annotation.WithPonderTags;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderCoverDemo;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderPipeNetwork;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderPowerLine;
import org.leodreamer.sftcore.integration.ponder.misc.SFTPonderTag;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.item.tool.GTToolType;
import com.gregtechceu.gtceu.api.machine.property.GTMachineModelProperties;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMachines;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuildingUtil;

import javax.annotation.ParametersAreNonnullByDefault;

import static com.gregtechceu.gtceu.api.GTValues.LV;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderPowerDemo.LATHE;
import static org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderPowerDemo.TURBINE;
import static org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderPowerDemo.setup;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup.*;
import static org.leodreamer.sftcore.integration.ponder.scene.gregtech.tool.ToolDemo.tool;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@PonderSceneScanned
@WithPonderTags(SFTPonderTag.GT_TOOLS)
public final class MachineToolScenes {

    @PonderScene(groups = TOOL_WIRE_CUTTER, file = "ponder_gt_base")
    public static void wireCutter(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("tool_wire_cutter", "Connecting and disconnecting cables and wires");
        var line = setup(scene, util, LV, LV);
        var joint = TURBINE.west(2);
        var cable = new PonderPipeNetwork(ChemicalHelper.getBlockOrThrow(cableGtSingle, Tin));
        cable.route(TURBINE, LATHE);
        cable.show(scene, util);
        cable.setConnected(scene, joint, Direction.WEST, false);
        scene.idle(10);
        PonderPowerLine.stall(scene, LATHE);
        scene.text(52, "The lathe has no power. Two cables touch, but their ends are disconnected.");
        scene.overlay().showOutline(PonderPalette.RED, joint, util.select().fromTo(joint, joint.west()), 48);
        scene.idle(58);

        scene.addKeyframe();
        var top = Vec3.atCenterOf(joint).add(0, 0.14, 0);
        var edge = top.add(-0.37, 0, 0);
        var cutters = tool(GTToolType.WIRE_CUTTER);
        scene.focus(top.add(-0.25, 0, 0), 3.3f);
        scene.showTopGrid(top, 108);
        scene.text(
            56, "Hold wire cutters over the top. The center selects the top, edges the sides and corners the bottom."
        );
        scene.idle(62);
        scene.text(45, "Aim at the edge facing the gap and right-click to join both ends.");
        scene.overlay().showLine(PonderPalette.GREEN, edge.add(0, 0, -0.22), edge.add(0, 0, 0.22), 30);
        scene.overlay().showControls(edge.add(-0.16, 0, 0), Pointing.LEFT, 24).rightClick().withItem(cutters);
        scene.idle(20);
        cable.setConnected(scene, joint, Direction.WEST, true);
        scene.effects().indicateSuccess(joint);
        scene.idle(29);
        scene.resetFocus();
        scene.world().setMachineWorking(TURBINE, true);
        scene.world().setMachineWorking(LATHE, true);
        line.transmit(scene, 30);

        scene.addKeyframe();
        scene.focus(top, 2.4f);
        scene.text(52, "Right-click the same edge again to isolate the line. Both cable blocks stay in place.");
        scene.overlay().showControls(edge.add(-0.16, 0, 0), Pointing.LEFT, 24).rightClick().withItem(cutters);
        scene.idle(20);
        cable.setConnected(scene, joint, Direction.WEST, false);
        scene.world().setMachineWorking(TURBINE, false);
        scene.world().setMachineWorking(LATHE, false);
        scene.idle(37);

        scene.addKeyframe();
        var wire = new PonderPipeNetwork(ChemicalHelper.getBlockOrThrow(wireGtSingle, Tin));
        wire.route(TURBINE, LATHE);
        scene.world().hideSection(util.select().fromTo(TURBINE.west(), LATHE.east()), Direction.UP);
        scene.idle(14);
        wire.show(scene, util);
        wire.setConnected(scene, joint, Direction.WEST, false);
        scene.idle(14);
        scene.text(49, "Bare wires use the same gesture. Reconnect the line with manual or electric wire cutters.");
        scene.showTopGrid(top, 36);
        scene.overlay().showLine(PonderPalette.GREEN, edge.add(0, 0, -0.22), edge.add(0, 0, 0.22), 30);
        scene.overlay().showControls(edge.add(-0.16, 0, 0), Pointing.LEFT, 24).rightClick()
            .withItem(tool(GTToolType.WIRE_CUTTER_LV));
        scene.idle(20);
        wire.setConnected(scene, joint, Direction.WEST, true);
        scene.idle(31);
        scene.resetFocus();
        scene.world().setMachineWorking(TURBINE, true);
        scene.world().setMachineWorking(LATHE, true);
        line.transmit(scene, 32);
        scene.markAsFinished();
    }

    @PonderScene(groups = TOOL_WRENCH, file = "ponder_gt_base")
    public static void wrench(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("tool_wrench", "Setting the front and output faces");
        var d = new ToolDemo(scene, util);
        d.machine(d.center);
        d.zoom();
        var wrench = tool(GTToolType.WRENCH);
        var west = d.top.add(-0.38, 0.02, 0);
        scene.showTopGrid(d.top.add(0, 0.02, 0), 112);
        scene.text(
            52,
            "Look down at the grid. The center selects the top, the edges select sides and corners select the bottom."
        );
        scene.idle(58);
        scene.text(52, "Sneak and right-click an edge to turn the front of the machine towards that side.");
        scene.overlay().showControls(west.add(-0.22, 0, 0), Pointing.LEFT, 24).withItem(wrench).rightClick()
            .whileSneaking();
        scene.idle(23);
        PonderPowerLine.placeMachine(scene, d.center, GTMachines.MACERATOR[LV].getBlock(), Direction.WEST);
        scene.idle(34);
        scene.addKeyframe();
        scene.text(
            56, "Right-click the center without sneaking to put the output on top. Choose a face other than the front."
        );
        d.use(d.top, wrench).rightClick();
        scene.idle(23);
        d.output(d.center, Direction.UP, false);
        scene.effects().indicateSuccess(d.center);
        scene.idle(37);
        scene.text(52, "Sneak and right-click in the air to cycle between item, fluid and combined output settings.");
        d.use(d.top.add(0, 0.8, 0), wrench).rightClick().whileSneaking();
        scene.idle(58);
        scene.addKeyframe();
        scene.text(45, "Hold the left mouse button with the wrench to dismantle the machine.");
        d.use(d.top, wrench).leftClick();
        scene.idle(23);
        scene.world().destroyBlock(d.center);
        scene.world().createItemEntity(Vec3.atCenterOf(d.center), GTMachines.MACERATOR[LV].asStack());
        d.finish();
    }

    @PonderScene(groups = TOOL_SCREWDRIVER, file = "ponder_gt_base")
    public static void screwdriver(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("tool_screwdriver", "Configuring an output or a machine");
        var d = new ToolDemo(scene, util);
        d.machine(d.center);
        d.output(d.center, Direction.WEST, false);
        d.place(d.center.west(), Blocks.CHEST.defaultBlockState());
        scene.focus(d.top.add(-0.5, -0.35, 0), 1.85f);
        var driver = tool(GTToolType.SCREWDRIVER);
        scene.showTopGrid(d.top.add(0, 0.02, 0), 44);
        scene.text(56, "Right-click the output face with a screwdriver to toggle automatic export into the chest.");
        d.use(d.top.add(-0.38, 0, 0), driver).rightClick();
        scene.idle(23);
        d.output(d.center, Direction.WEST, true);
        d.sample(d.center.west(), ChemicalHelper.get(dust, Iron));
        scene.idle(37);
        scene.text(52, "Sneak and right-click that face to allow or block input through the output.");
        d.use(d.top.add(-0.38, 0, 0), driver).rightClick().whileSneaking();
        scene.idle(58);
        scene.addKeyframe();
        scene.world().hideSection(util.select().position(d.center.west()), Direction.UP);
        PonderPowerLine.placeMachine(scene, d.center, GTMachines.TRANSFORMER[LV].getBlock(), Direction.NORTH);
        d.zoom();
        scene.text(52, "Other machines have their own settings. Right-click a transformer to reverse the conversion.");
        d.use(d.top, driver).rightClick();
        scene.idle(23);
        scene.world().setMachineProperty(d.center, GTMachineModelProperties.IS_TRANSFORM_UP, true);
        d.finish();
    }

    @PonderScene(groups = TOOL_CROWBAR, file = "ponder_gt_base")
    public static void crowbar(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("tool_crowbar", "Recovering a cover");
        var d = new PonderCoverDemo(scene, util, GTItems.CONVEYOR_MODULE_LV, Direction.UP);
        d.machine(GTMachines.MACERATOR[LV]);
        d.attach(d.host, d.item, IO.OUT);
        scene.showTopGrid(d.face.add(0, 0.02, 0), 52);
        scene.text(55, "Select the covered face. For this conveyor, aim at the center of the top grid.");
        scene.idle(62);
        scene.addKeyframe();
        scene.text(55, "Right-click with a crowbar to recover the conveyor. The machine stays in place.");
        scene.overlay().showControls(d.face, Pointing.DOWN, 22).rightClick().withItem(tool(GTToolType.CROWBAR));
        scene.idle(24);
        d.remove();
        var cover = scene.world().createItemEntity(d.face.add(0, 0.25, 0), d.item);
        scene.idle(37);
        scene.world().killEntity(cover);
        scene.text(52, "Right-click the free face with the recovered cover to install it again.");
        scene.overlay().showControls(d.face, Pointing.DOWN, 24).rightClick().withItem(d.item);
        scene.idle(23);
        d.attach(d.host, d.item, IO.OUT);
        scene.idle(34);
        scene.markAsFinished();
    }

    @PonderScene(groups = TOOL_SOFT_MALLET, file = "ponder_gt_base")
    public static void mallet(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("tool_mallet", "Stopping and restarting a machine");
        var d = new ToolDemo(scene, util);
        d.machine(d.center);
        d.zoom();
        var mallet = tool(GTToolType.SOFT_MALLET);
        scene.world().setMachineWorking(d.center, true);
        scene.text(56, "Right-click the working macerator with a soft mallet. It will finish the current batch first.");
        d.use(d.top, mallet).rightClick();
        scene.idle(34);
        scene.world().setMachineStatus(d.center, RecipeLogic.Status.SUSPEND);
        d.sample(d.center, ChemicalHelper.get(dust, Iron));
        scene.idle(31);
        scene.text(45, "While paused, it will not start the next batch even if there are materials inside.");
        scene.idle(51);
        scene.addKeyframe();
        scene.text(45, "Right-click again to resume processing.");
        d.use(d.top, mallet).rightClick();
        scene.idle(20);
        scene.world().setMachineWorking(d.center, true);
        scene.effects().indicateSuccess(d.center);
        d.finish();
    }

    @PonderScene(groups = TOOL_HARD_HAMMER, file = "ponder_gt_base")
    public static void hammer(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("tool_hammer", "Muting a running machine");
        var d = new ToolDemo(scene, util);
        d.machine(d.center);
        d.zoom();
        scene.world().setMachineWorking(d.center, true);
        var hammer = tool(GTToolType.HARD_HAMMER);
        var notes = scene.effects().simpleParticleEmitter(ParticleTypes.NOTE, Vec3.ZERO);
        scene.effects().emitParticles(d.top, notes, 6, 10);
        scene.text(56, "Right-click a noisy machine with a forge hammer to mute it. Watch the front panel.");
        scene.idle(20);
        d.use(d.top, hammer).rightClick();
        scene.idle(41);
        scene.addKeyframe();
        scene.text(56, "The machine is still working. Right-click again to restore its sound.");
        d.use(d.top, hammer).rightClick();
        scene.idle(23);
        scene.effects().emitParticles(d.top, notes, 6, 8);
        d.finish();
    }

    @PonderScene(groups = TOOL_PLUNGER, file = "ponder_gt_base")
    public static void plunger(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("tool_plunger", "Discarding unwanted fluid");
        var d = new PonderCoverDemo(scene, util, GTItems.ELECTRIC_PUMP_LV);
        d.machine(GTMachines.SUPER_TANK[LV]);
        d.volume(d.host, 1500);
        scene.text(55, "The wrong fluid is in the tank. Use a plunger only if you can afford to lose it.");
        scene.idle(61);
        var plunger = tool(GTToolType.PLUNGER);
        scene.text(55, "Sneak and right-click a drainable face to discard up to 1,000 mB.");
        scene.overlay().showControls(d.face, Pointing.UP, 23).rightClick().whileSneaking().withItem(plunger);
        scene.idle(26);
        d.volume(d.host, 500);
        scene.idle(37);
        scene.addKeyframe();
        scene.text(55, "Repeat to remove the last 500 mB. No fluid is collected.");
        scene.overlay().showControls(d.face, Pointing.UP, 23).rightClick().whileSneaking().withItem(plunger);
        scene.idle(26);
        d.volume(d.host, 0);
        scene.idle(37);
        scene.markAsFinished();
    }
}
