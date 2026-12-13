package org.leodreamer.sftcore.integration.ponder.scene.gregtech.lv;

import org.leodreamer.sftcore.common.data.SFTItems;
import org.leodreamer.sftcore.common.data.machine.SFTMultiMachines;
import org.leodreamer.sftcore.common.data.machine.SFTPartMachines;
import org.leodreamer.sftcore.common.item.cepattern.CEPatternData;
import org.leodreamer.sftcore.common.item.cepattern.CEPatternRecipePreview;
import org.leodreamer.sftcore.common.machine.multiblock.part.MechanicalPatternHatchPartMachine;
import org.leodreamer.sftcore.integration.ae2.gui.AEMuiStyle;
import org.leodreamer.sftcore.integration.ponder.api.SFTSceneBuilder;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderScene;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderSceneScanned;
import org.leodreamer.sftcore.integration.ponder.api.annotation.WithPonderTags;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderMultiblock;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderPipeFlow;

import com.gregtechceu.gtceu.common.data.GTMachines;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

import appeng.block.crafting.PatternProviderBlock;
import appeng.block.crafting.PushDirection;
import appeng.core.definitions.AEBlocks;
import appeng.core.definitions.AEItems;
import brachy.modularui.screen.ModularPanel;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllItems;
import com.simibubi.create.Create;
import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

import static com.gregtechceu.gtceu.api.GTValues.LV;
import static org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderPowerLine.placeMachine;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup.MECHANICAL_BOX;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderTag.AE_AUTOMATION_EXAMPLES;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderTag.GT_MACHINES;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@PonderSceneScanned
@WithPonderTags({ GT_MACHINES, AE_AUTOMATION_EXAMPLES })
public class MechanicalBoxScenes {

    @PonderScene(groups = MECHANICAL_BOX, file = "ponder_gt_base")
    public static void brassSheets(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("mechanical_box", "Automating Brass Sheets with the Mechanical Box");
        var select = util.select();
        var box = new PonderMultiblock(
            SFTMultiMachines.MECHANICAL_BOX.get(), util.grid().at(3, 1, 4), Direction.NORTH,
            AllBlocks.BRASS_CASING.get()
        );
        var controller = box.getController();
        var input = controller.above();
        var output = controller.west();
        var hatch = controller.east().above();
        var kinetic = controller.east();
        scene.scaleSceneView(0.43f);
        scene.setSceneOffsetY(-4);
        scene.showBasePlate(15, 10);
        box.placeController(scene, util);
        scene.idle(15);
        scene.text(85, "The Mechanical Box can mix brass and press it into sheets in a single operation.");
        box.build(scene, util, 5);
        scene.rotateCameraY(25);
        scene.idle(45);

        scene.addKeyframe();
        box.focus(scene, select.fromTo(output, hatch));
        box.install(scene, select.position(input), GTMachines.ITEM_IMPORT_BUS[LV].getBlock());
        box.install(scene, select.position(output), GTMachines.ITEM_EXPORT_BUS[LV].getBlock());
        scene.overlay().showOutline(PonderPalette.OUTPUT, output, select.position(output), 80);
        scene.overlay().showOutlineWithText(select.position(input), 80).colored(PonderPalette.INPUT)
            .text("Place the input bus above the controller and the output bus beside it. Both face outwards.");
        scene.idle(90);
        box.install(scene, select.position(hatch), SFTPartMachines.MECHANICAL_PATTERN_HATCH.getBlock());
        box.install(scene, select.position(kinetic), SFTPartMachines.KINETIC_INPUT_BOX[LV].getBlock());
        scene.overlay().showOutlineWithText(select.fromTo(hatch, kinetic), 80)
            .text("Place the Mechanical Pattern Hatch above an LV Kinetic Input Box on the other side.");
        scene.idle(45);
        box.form(scene);
        scene.effects().indicateSuccess(controller);
        scene.idle(45);

        var pattern = program(scene, util, hatch);
        var shafts = box.connectShaft(scene, util, kinetic);
        box.drive(scene, kinetic, shafts, 64);
        scene.overlay().showOutlineWithText(select.position(kinetic), 95)
            .text("At the minimum 64 RPM the LV input delivers 4,096 SU. Each of our three steps costs 1,024 SU.");
        scene.idle(105);
        box.drive(scene, kinetic, shafts, 96);
        scene.text(85, "At 96 RPM we have 6,144 SU, enough for two batches of 3,072 SU in parallel.")
            .colored(PonderPalette.GREEN).pointAt(Vec3.atCenterOf(kinetic.north()));
        scene.idle(95);

        connectNetwork(scene, util, input, output, pattern);
        orderSheets(scene, controller, input, output, pattern);
        scene.resetFocus();
        scene.idle(25);
        scene.markAsFinished();
    }

    @PonderScene(groups = MECHANICAL_BOX, file = "ponder_gt_base", order = 1)
    public static void sharedStructure(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("mechanical_box_shared", "Four Mechanical Boxes, One Shared Structure");
        scene.scaleSceneView(0.43f);
        scene.setSceneOffsetY(-4);
        scene.showBasePlate(15, 10);
        var origin = util.grid().at(3, 1, 3);
        var box = new PonderMultiblock(
            SFTMultiMachines.MECHANICAL_BOX.get(), origin, Direction.NORTH, AllBlocks.BRASS_CASING.get()
        );
        var center = box.getController().south(4);
        var body = util.select().fromTo(origin, origin.offset(8, 9, 8));
        for (var front : Direction.Plane.HORIZONTAL) {
            body = body.substract(terminal(util, center.relative(front, 4), front));
        }
        box.placeBlocks(scene);
        scene.world().showSection(body, Direction.DOWN);
        scene.idle(25);
        scene.text(90, "The central structure is identical after a quarter turn. Build it just once.");
        scene.rotateCameraY(90);
        scene.idle(100);

        scene.addKeyframe();
        scene.rotateCameraY(-65);
        var north = box.getController();
        scene.focus(Vec3.atCenterOf(north), 1.9f);
        var panel = terminal(util, north, Direction.NORTH);
        scene.world().showSection(panel, Direction.SOUTH);
        scene.idle(20);
        scene.overlay().showOutlineWithText(panel, 90)
            .text("Place three Brass Casings directly behind the top row of the 3 by 3 front panel.");
        scene.idle(100);
        installTerminal(scene, north, Direction.NORTH);
        scene.text(85, "Give each controller its own buses, Mechanical Pattern Hatch and Kinetic Input Box.");
        scene.idle(95);

        scene.addKeyframe();
        scene.resetFocus();
        scene.text(95, "Turn the same panel by 90 degrees. Keep the new controller facing outwards.");
        for (var front : List.of(Direction.EAST, Direction.SOUTH, Direction.WEST)) {
            scene.rotateCameraY(90);
            scene.idle(30);
            var controller = center.relative(front, 4);
            var next = terminal(util, controller, front);
            scene.world().setBlocks(next, AllBlocks.BRASS_CASING.getDefaultState());
            scene.world().showSection(next, front.getOpposite());
            scene.idle(20);
            installTerminal(scene, controller, front);
            scene.overlay().showOutline(PonderPalette.GREEN, controller, next, 40);
            scene.idle(50);
        }
        scene.addKeyframe();
        scene.rotateCameraY(65);
        scene.text(100, "Four independent machines share the same core. Each additional machine needs just 12 blocks.");
        scene.idle(110);
        scene.markAsFinished();
    }

    private static Selection terminal(SceneBuildingUtil util, BlockPos controller, Direction front) {
        var left = front.getCounterClockWise();
        var right = front.getClockWise();
        var rear = controller.above().relative(front.getOpposite());
        var select = util.select();
        return select.fromTo(controller.below().relative(left), controller.above().relative(right))
            .add(select.fromTo(rear.relative(left), rear.relative(right)));
    }

    private static void installTerminal(SFTSceneBuilder scene, BlockPos controller, Direction front) {
        var kinetic = controller.relative(front.getClockWise());
        var output = controller.relative(front.getCounterClockWise());
        placeMachine(scene, controller, SFTMultiMachines.MECHANICAL_BOX.getBlock(), front);
        placeMachine(scene, controller.above(), GTMachines.ITEM_IMPORT_BUS[LV].getBlock(), front);
        placeMachine(scene, output, GTMachines.ITEM_EXPORT_BUS[LV].getBlock(), front);
        placeMachine(scene, kinetic, SFTPartMachines.KINETIC_INPUT_BOX[LV].getBlock(), front);
        placeMachine(scene, kinetic.above(), SFTPartMachines.MECHANICAL_PATTERN_HATCH.getBlock(), front);
        PonderMultiblock.form(scene, controller);
        scene.effects().indicateSuccess(controller);
    }

    private static CEPatternData program(SFTSceneBuilder scene, SceneBuildingUtil util, BlockPos hatch) {
        scene.addKeyframe();
        var face = util.vector().blockSurface(hatch, Direction.NORTH);
        var stack = SFTItems.CREATE_ENCAPSULATION_PATTERN.asStack();
        scene.overlay().showControls(face, Pointing.DOWN, 55).rightClick().withItem(stack.copy());
        scene.text(70, "Right-click a Create Encapsulation Pattern to open its editor.");
        scene.idle(80);

        var pattern = CEPatternData.empty();
        pattern.addRecipe(Create.asResource("mixing/brass_ingot"));
        preview(
            scene, face, pattern.copy(), 1, "Use JEI's + on brass mixing. One copper and one zinc make two ingots."
        );
        pattern.addRecipe(Create.asResource("pressing/brass_ingot"));
        preview(scene, face, pattern.copy(), 1, "Add brass pressing with +. One press leaves one brass ingot unused.");
        pattern.setMultiplier(1, 2);
        preview(scene, face, pattern, 1, "Set pressing to 2. Both ingots cancel, leaving only two brass sheets.");

        scene.addKeyframe();
        scene.overlay().showControls(face, Pointing.DOWN, 70).withItem(AEItems.BLANK_PATTERN.stack());
        scene.text(85, "Insert a blank AE pattern and click Encode to copy the net recipe to a processing pattern.");
        scene.idle(95);
        pattern.save(stack);
        scene.overlay().showControls(face, Pointing.DOWN, 75).withItem(stack);
        scene.overlay().showOutlineWithText(util.select().position(hatch), 80)
            .text("Put the original Create Encapsulation Pattern in the Mechanical Pattern Hatch.");
        scene.world().modifyBlockEntity(
            hatch, MechanicalPatternHatchPartMachine.class, part -> part.getInventory().setStackInSlot(0, stack.copy())
        );
        scene.idle(90);
        return pattern;
    }

    private static void preview(SFTSceneBuilder scene, Vec3 anchor, CEPatternData pattern, int batches, String text) {
        scene.text(85, text);
        scene.mui(
            anchor, 85, (level, tick) -> new ModularPanel<>("brass_sheets")
                .background(AEMuiStyle.PANEL).padding(5)
                .child(CEPatternRecipePreview.create(pattern.compile(level), () -> batches, 2, 1))
                .coverChildren()
        );
        scene.idle(95);
    }

    private static void connectNetwork(
        SFTSceneBuilder scene, SceneBuildingUtil util, BlockPos input, BlockPos output, CEPatternData pattern
    ) {
        scene.addKeyframe();
        var provider = input.north();
        var receiver = output.north();
        var drive = receiver.above();
        var select = util.select();
        scene.focus(Vec3.atCenterOf(output).add(0, 0.6, -0.5), 2.6f);
        scene.world().setBlock(
            provider, AEBlocks.PATTERN_PROVIDER.block().defaultBlockState()
                .setValue(PatternProviderBlock.PUSH_DIRECTION, PushDirection.SOUTH)
        );
        scene.world().showSection(select.position(provider), Direction.SOUTH);
        scene.idle(20);
        var bubble = scene.overlay().showControls(Vec3.atCenterOf(provider), Pointing.DOWN, 80);
        scene.addInstruction(ponder -> bubble.withItem(pattern.compile(ponder.getWorld()).makeAEProcessingPattern()));
        scene.overlay().showOutlineWithText(select.position(provider), 85).colored(PonderPalette.INPUT)
            .text("Point the Pattern Provider into the input bus. Put the AE processing pattern here.");
        scene.idle(95);
        scene.world().setBlock(receiver, AEBlocks.INTERFACE.block().defaultBlockState());
        scene.world().showSection(select.position(receiver), Direction.SOUTH);
        scene.idle(20);
        scene.overlay().showOutlineWithText(select.position(receiver), 80).colored(PonderPalette.OUTPUT)
            .text("The output bus pushes finished sheets into the ME Interface directly in front of it.");
        scene.idle(90);

        scene.world().setBlock(drive, AEBlocks.DRIVE.block().defaultBlockState());
        var cpu = drive.west();
        scene.world().setBlock(cpu, AEBlocks.CRAFTING_STORAGE_1K.block().defaultBlockState());
        scene.world().setBlock(cpu.below(), AEBlocks.CREATIVE_ENERGY_CELL.block().defaultBlockState());
        scene.world().showSection(select.fromTo(cpu.below(), cpu).add(select.position(drive)), Direction.DOWN);
        scene.idle(20);
        scene.overlay().showControls(Vec3.atCenterOf(drive), Pointing.DOWN, 55).withItem(AEItems.ITEM_CELL_1K.stack());
        scene.text(80, "Connect both to the same powered ME network with item storage and a crafting CPU.");
        scene.idle(90);
    }

    private static void orderSheets(
        SFTSceneBuilder scene, BlockPos controller, BlockPos input, BlockPos output, CEPatternData pattern
    ) {
        scene.addKeyframe();
        var drive = output.north().above();
        var sheets = AllItems.BRASS_SHEET.asStack(4);
        scene.overlay().showControls(Vec3.atCenterOf(drive.west()), Pointing.DOWN, 60).withItem(sheets);
        scene.text(75, "Request four brass sheets. The provider needs to send two sets of ingredients.");
        scene.idle(85);
        var feed = new PonderPipeFlow(
            List.of(Vec3.atCenterOf(drive), Vec3.atCenterOf(input.north()), Vec3.atCenterOf(input)), 16
        );
        feed.send(scene, new ItemStack(Items.COPPER_INGOT, 2));
        scene.idle(18);
        feed.send(scene, AllItems.ZINC_INGOT.asStack(2));
        scene.idle(feed.ticks() + 10);
        scene.world().setMachineWorking(controller, true);
        preview(
            scene, Vec3.atCenterOf(controller), pattern, 2,
            "With both sets ready, the box processes them together. No intermediate storage is needed."
        );
        scene.world().setMachineWorking(controller, false);
        var result = new PonderPipeFlow(
            List.of(
                Vec3.atCenterOf(output), Vec3.atCenterOf(output.north()), Vec3.atCenterOf(drive)
            ), 16
        );
        result.send(scene, sheets);
        scene.idle(result.ticks());
        scene.effects().indicateSuccess(drive);
        scene.overlay().showControls(Vec3.atCenterOf(drive), Pointing.DOWN, 65).withItem(sheets);
        scene.text(75, "All four sheets return to the ME network and the crafting job completes.")
            .colored(PonderPalette.GREEN);
        scene.idle(85);
    }
}
