package org.leodreamer.sftcore.integration.ponder.scene.gregtech.hv;

import org.leodreamer.sftcore.common.data.SFTItems;
import org.leodreamer.sftcore.integration.ponder.api.SFTSceneBuilder;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderScene;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderSceneScanned;
import org.leodreamer.sftcore.integration.ponder.api.annotation.WithPonderTags;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderCleanroom;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderGTRecipePanel;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderMultiblock;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.item.tool.GTToolType;
import com.gregtechceu.gtceu.api.item.tool.ToolHelper;
import com.gregtechceu.gtceu.api.machine.property.GTMachineModelProperties;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.gregtechceu.gtceu.common.machine.multiblock.electric.CleanroomMachine;
import com.gregtechceu.gtceu.common.machine.multiblock.part.DiodePartMachine;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuildingUtil;

import javax.annotation.ParametersAreNonnullByDefault;

import static com.gregtechceu.gtceu.api.GTValues.HV;
import static org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderCleanroom.*;
import static org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderPowerLine.placeMachine;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup.CLEANROOM;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderTag.GT_MACHINES;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@PonderSceneScanned
@WithPonderTags(GT_MACHINES)
public class CleanroomScenes {

    @PonderScene(groups = CLEANROOM, file = "ponder_gt_base", order = 1)
    public static void structure(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("hv_cleanroom", "Building and Purifying a Cleanroom");
        var room = new PonderCleanroom(scene, util);
        var select = util.select();
        room.show(room.floor);
        scene.text(90, "Some wafer recipes require a cleanroom. Start with a 5 × 5 floor of Plascrete.")
            .pointAt(room.floor.getCenter());
        scene.idle(100);
        room.show(room.walls);
        scene.text(90, "Build three layers of walls with Plascrete or Cleanroom Glass. Leave room for your machines.");
        scene.idle(100);
        scene.rotateCameraY(25);
        scene.focus(Vec3.atCenterOf(DOOR.above()), 1.45f);
        scene.overlay().showOutlineWithText(select.fromTo(DOOR, DOOR.above()), 80)
            .text("Use a door for access. Opening it does not reduce cleanliness.");
        scene.idle(90);
        scene.overlay().showOutlineWithText(select.position(ENERGY).add(select.position(MAINTENANCE)), 100)
            .text(
                "Install an energy hatch and a maintenance hatch. This power cleans the room, not the machines inside."
            );
        scene.idle(110);
        scene.resetFocus();

        scene.addKeyframe();
        room.show(room.rim);
        room.show(select.position(CONTROLLER));
        scene.focus(Vec3.atCenterOf(CONTROLLER), 1.3f);
        scene.overlay().showOutlineWithText(select.position(CONTROLLER), 85)
            .text("Put the controller in the center of the roof, level with its outer rim.");
        scene.idle(95);
        room.show(room.filters);
        scene.overlay().showOutlineWithText(room.filters, 100)
            .text("Fill the other eight spaces with Filter Casings. Keep the rim solid and use just one filter type.");
        scene.idle(110);
        PonderMultiblock.form(scene, CONTROLLER);
        scene.effects().indicateSuccess(CONTROLLER);
        scene.resetFocus();

        scene.addKeyframe();
        scene.overlay().showControls(util.vector().blockSurface(MAINTENANCE, Direction.NORTH), Pointing.DOWN, 55)
            .rightClick().withItem(GTItems.DUCT_TAPE.asStack());
        scene.text(80, "Fix maintenance faults and supply steady power. An LV energy hatch is enough to start.");
        scene.idle(35);
        scene.world().setMachineProperty(MAINTENANCE, GTMachineModelProperties.IS_TAPED, true);
        var line = room.powerRoom();
        line.transmit(scene, 40);
        scene.text(
            115, "Time-lapse: forming the room is not enough. Cleanroom recipes become available at 95%% cleanliness."
        );
        room.purify();
        scene.text(90, "Keep the power on. A blackout lowers cleanliness and can prevent the next batch from starting.")
            .colored(PonderPalette.RED);
        scene.idle(100);
        scene.markAsFinished();
    }

    @PonderScene(groups = CLEANROOM, file = "ponder_gt_base", order = 2)
    public static void connections(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("hv_cleanroom_connections", "Cleanroom Power and ME Connections");
        var room = new PonderCleanroom(scene, util);
        var select = util.select();
        room.cutaway();
        scene.text(
            85, "In this cutaway, the HV laser engraver is inside the room. The walls must stay intact in your build."
        );
        scene.idle(95);
        var dirty = ENGRAVER.east();
        placeMachine(scene, dirty, GTMachines.MUFFLER_HATCH[HV].getBlock(), Direction.UP);
        room.show(select.position(dirty));
        scene.effects().emitParticles(
            Vec3.atCenterOf(dirty.above()),
            scene.effects().simpleParticleEmitter(ParticleTypes.SMOKE, new Vec3(0, 0.06, 0)), 1, 45
        );
        scene.overlay().showOutlineWithText(select.position(dirty), 95).colored(PonderPalette.RED)
            .text("Never put a muffler hatch inside. It is far too dirty! The cleanroom will not form.");
        scene.idle(105);
        placeMachine(scene, dirty, GTMachines.STEAM_TURBINE[HV].getBlock(), Direction.NORTH);
        scene.overlay().showOutlineWithText(select.position(dirty), 100).colored(PonderPalette.RED)
            .text("GregTech generators also prevent formation. Generate power outside and bring it through the wall.");
        scene.idle(110);
        scene.world().hideSection(select.position(dirty), Direction.UP);
        scene.idle(20);
        scene.world().setBlock(dirty, Blocks.AIR.defaultBlockState());

        scene.addKeyframe();
        var line = room.powerEngraver();
        scene.overlay().showOutlineWithText(select.position(POWER_PORT), 100)
            .text(
                "Replace one wall block with an HV Machine Hull. Point its output face inward, towards the engraver."
            );
        line.transmit(scene, 110);
        scene.text(
            100, "A hull accepts only 1 A. Match its voltage to the supply and the machine. It is not a transformer."
        );
        line.transmit(scene, 110);

        scene.addKeyframe();
        placeMachine(scene, POWER_PORT, GTMachines.DIODE[HV].getBlock(), Direction.EAST);
        scene.focus(Vec3.atCenterOf(POWER_PORT), 1.85f);
        scene.overlay().showOutlineWithText(select.position(POWER_PORT), 90)
            .text("For more current, use a diode with its output facing in. It starts at 1 A.");
        scene.idle(100);
        scene.overlay().showControls(util.vector().blockSurface(POWER_PORT, Direction.UP), Pointing.DOWN, 45)
            .rightClick().withItem(ToolHelper.get(GTToolType.SOFT_MALLET, GTMaterials.Rubber));
        scene.text(
            110, "Right-click with a soft mallet to cycle through 1, 2, 4, 8 and 16 A. Check the cable rating as well."
        );
        scene.idle(30);
        scene.world()
            .setMachineProperty(POWER_PORT, GTMachineModelProperties.DIODE_AMP_MODE, DiodePartMachine.AmpMode.MODE_2A);
        scene.idle(90);
        scene.focus(Vec3.atCenterOf(ENGRAVER.west()), 1.4f);

        scene.addKeyframe();
        scene.text(
            100,
            "With the room clean and the engraver powered, a phosphorus wafer and a red lens yield four ILC wafers."
        );
        var recipe = new PonderGTRecipePanel(GTRecipeTypes.LASER_ENGRAVER_RECIPES, GTCEu.id("engrave_ilc_phosphorus"));
        recipe.show(scene, Vec3.atBottomCenterOf(ENGRAVER.above()), 30);
        line.transmit(scene, recipe.insertTicks());
        scene.world().setMachineWorking(ENGRAVER, true);
        line.transmit(scene, recipe.workTicks());
        scene.world().setMachineWorking(ENGRAVER, false);
        scene.idle(40);

        scene.addKeyframe();
        room.connectME();
        scene.overlay().showOutlineWithText(select.position(ME_PORT), 105)
            .text("For ME, use another Machine Hull, not a diode. Connect ME cables to both sides of the hull.");
        scene.idle(115);
        scene.overlay().showOutlineWithText(select.position(ENGRAVER.south()), 100)
            .text(
                "The outside network can now reach the Pattern Provider next to the engraver. Leave the wall sealed."
            );
        scene.idle(110);
        scene.overlay().showControls(Vec3.atCenterOf(ENGRAVER.above()), Pointing.DOWN, 75)
            .withItem(SFTItems.WIRELESS_ENERGY_RECEIVE_COVERS[HV].asStack());
        scene.text(
            100, "Later, put a wireless energy receiver on the engraver to skip the power cable through the wall."
        );
        scene.idle(110);
        scene.overlay().showControls(Vec3.atCenterOf(ENGRAVER.above()), Pointing.DOWN, 75)
            .withItem(GTMachines.CLEANING_MAINTENANCE_HATCH.asStack());
        scene.text(
            110,
            "A Cleaning Maintenance Hatch supplies a regular cleanroom to its own multiblock only, not to nearby machines."
        );
        scene.idle(120);
        scene.markAsFinished();
    }

    @PonderScene(groups = CLEANROOM, file = "ponder_gt_base", order = 3)
    public static void sterile(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("hv_cleanroom_sterile", "Converting a Cleanroom to a Sterile Cleanroom");
        var room = new PonderCleanroom(scene, util);
        var select = util.select();
        var world = scene.world();
        room.show(room.floor.copy().add(room.walls));
        room.show(room.rim.copy().add(room.filters).add(select.position(CONTROLLER)));
        PonderMultiblock.form(scene, CONTROLLER);
        world.setMachineProperty(MAINTENANCE, GTMachineModelProperties.IS_TAPED, true);
        var power = room.powerRoom();
        world.modifyBlockEntity(CONTROLLER, CleanroomMachine.class, machine -> machine.adjustCleanAmount(100));
        scene.overlay().showControls(util.vector().topOf(CONTROLLER), Pointing.DOWN, 95)
            .withItem(GTItems.TOOL_DATA_MODULE.asStack());
        scene.text(
            105,
            "JEI lists a Sterile Cleanroom for the Data Module. Even at 100%% cleanliness, a regular cleanroom cannot run this recipe."
        );
        power.transmit(scene, 115);

        scene.addKeyframe();
        scene.focus(Vec3.atCenterOf(CONTROLLER), 1.45f);
        var first = CONTROLLER.north();
        var sterile = GTBlocks.FILTER_CASING_STERILE.getDefaultState();
        world.setMachineWorking(CONTROLLER, false);
        world.modifyBlockEntity(CONTROLLER, CleanroomMachine.class, CleanroomMachine::invalidateStructure);
        world.setBlock(first, sterile, true);
        scene.overlay().showOutlineWithText(select.position(first), 85).colored(PonderPalette.RED)
            .text("Replacing just one filter breaks the structure. All ceiling filters must be of the same type.");
        scene.idle(95);
        scene.overlay().showControls(util.vector().topOf(first), Pointing.DOWN, 90)
            .withItem(GTBlocks.FILTER_CASING_STERILE.asStack(8));
        scene.text(
            100,
            "Keep the controller and roof rim. Replace all eight filters around the controller with Sterilizing Filter Casings."
        );
        for (var pos : room.filters.copy().substract(select.position(first))) {
            scene.idle(9);
            world.setBlock(pos.immutable(), sterile, true);
        }
        PonderMultiblock.form(scene, CONTROLLER);
        world.setMachineWorking(CONTROLLER, true);
        scene.idle(47);
        scene.resetFocus();

        scene.addKeyframe();
        scene.text(
            115, "Keep the room powered. At 95%% cleanliness it meets the sterile requirement for the Data Module."
        );
        room.purify();
        scene.overlay().showControls(util.vector().topOf(CONTROLLER), Pointing.DOWN, 105)
            .withItem(GTItems.INTEGRATED_LOGIC_CIRCUIT_WAFER.asStack(4));
        scene.text(
            115,
            "A sterile room cannot replace a regular cleanroom. Engraving four ILC wafers from a phosphorus wafer still needs a regular room."
        ).colored(PonderPalette.RED);
        scene.idle(125);
        scene.markAsFinished();
    }
}
