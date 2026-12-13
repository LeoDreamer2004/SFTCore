package org.leodreamer.sftcore.integration.ponder.scene.gregtech.luv;

import org.leodreamer.sftcore.integration.ponder.api.SFTSceneBuilder;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderScene;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderSceneScanned;
import org.leodreamer.sftcore.integration.ponder.api.annotation.WithPonderTags;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderGTRecipePanel;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderMultiblock;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderPipeNetwork;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.gregtechceu.gtceu.common.data.machines.GTResearchMachines;
import com.gregtechceu.gtceu.common.machine.multiblock.electric.AssemblyLineMachine;
import com.gregtechceu.gtceu.common.machine.multiblock.part.DataAccessHatchMachine;
import com.gregtechceu.gtceu.common.mui.GTGuiTextures;
import com.gregtechceu.gtceu.common.pipelike.optical.OpticalPipeType;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.Vec3;

import brachy.modularui.screen.ModularPanel;
import brachy.modularui.widgets.ItemDisplayWidget;
import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.createmod.ponder.foundation.instruction.RotateSceneInstruction;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

import static org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderPowerLine.placeMachine;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup.ASSEMBLY_LINE;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup.DATA_BANK;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderTag.GT_MACHINES;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@PonderSceneScanned
@WithPonderTags(GT_MACHINES)
public class DataBankScenes {

    private static final BlockPos BANK = new BlockPos(12, 2, 11);
    private static final BlockPos STORAGE = BANK.above().south();
    private static final List<BlockPos> LINES = List.of(new BlockPos(17, 3, 11), new BlockPos(1, 3, 11));

    private final SFTSceneBuilder scene;
    private final SceneBuildingUtil util;
    private final PonderPipeNetwork cables = new PonderPipeNetwork(
        GTBlocks.OPTICAL_PIPES[OpticalPipeType.NORMAL.ordinal()].get()
    );

    private DataBankScenes(SFTSceneBuilder scene, SceneBuildingUtil util) {
        this.scene = scene;
        this.util = util;
    }

    @PonderScene(groups = { DATA_BANK, ASSEMBLY_LINE }, file = "ponder_data_bank", order = 5)
    public static void sharing(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("luv_data_bank", "Sharing Research with a Data Bank");
        scene.configureBasePlate(0, 0, 25);
        scene.removeShadow();
        scene.addInstruction(ponder -> ponder.getWorld().setBounds(new BoundingBox(0, 0, 0, 24, 5, 24)));
        scene.scaleSceneView(.4f);
        scene.setSceneOffsetY(-2);
        scene.addInstruction(new RotateSceneInstruction(-32, 155, false));
        var demo = new DataBankScenes(scene, util);
        demo.build();
        demo.storeResearch();
        demo.connectLines();
        demo.shareResearch();
        scene.markAsFinished();
    }

    private void build() {
        var select = util.select();
        scene.focus(Vec3.atCenterOf(BANK.south()), 2.5f);
        scene.world().showSection(select.fromTo(9, 0, 9, 15, 0, 15), Direction.UP);
        for (int y = 1; y <= 3; y++) {
            scene.world().showSection(select.fromTo(10, y, 11, 14, y, 13), Direction.DOWN);
            scene.idle(12);
        }
        PonderMultiblock.form(scene, BANK);
        mark(
            select.position(BANK), PonderPalette.GREEN,
            "A Data Bank lets several Assembly Lines use the same research without copying the Data Stick."
        );
        mark(
            select.fromTo(BANK.below(), BANK.below().east()), PonderPalette.INPUT,
            "Install power and maintenance hatches in the front panel. The bank needs continuous power to answer requests."
        );
        scene.world().setMachineWorking(BANK, true);
        scene.addInstruction(new RotateSceneInstruction(-56, 180, false));
        scene.focus(Vec3.atCenterOf(STORAGE), 2.6f);
        mark(
            select.fromTo(STORAGE.west(), STORAGE.east()), PonderPalette.WHITE,
            "Replace outer Computer Casings with data hatches. Keep both walls of Computer Heat Vents intact."
        );
    }

    private void storeResearch() {
        scene.addKeyframe();
        mark(
            util.select().position(STORAGE), PonderPalette.INPUT,
            "Put the written LuV motor stick in the central Data Access Hatch. The advanced hatch has 16 slots."
        );
        store(0, "electric_motor_luv");
        scene.idle(46);
        store(1, "electric_motor_uv");
        scene.idle(46);
        scene.mui(util.vector().topOf(STORAGE), 100, (level, tick) -> {
            if (!(level.getBlockEntity(STORAGE) instanceof DataAccessHatchMachine hatch)) {
                return null;
            }
            var panel = new ModularPanel<>("ponder_data_bank").size(88, 88).background(GTGuiTextures.BACKGROUND);
            for (int i = 0; i < hatch.importItems.getSlots(); i++) {
                panel.child(
                    new ItemDisplayWidget().item(hatch.importItems.getStackInSlot(i))
                        .background(GTGuiTextures.SLOT).pos(8 + 18 * (i % 4), 8 + 18 * (i / 4))
                );
            }
            return panel;
        });
        say("Leave the media here. Data Orbs go in the same hatch, and later Data Modules require a Data Bank.");
    }

    private void store(int slot, String id) {
        var bubble = scene.overlay().showControls(util.vector().topOf(STORAGE), Pointing.DOWN, 40).rightClick();
        var panel = new PonderGTRecipePanel(GTRecipeTypes.ASSEMBLY_LINE_RECIPES, GTCEu.id(id));
        scene.addInstruction(ponder -> {
            var level = ponder.getWorld();
            var recipe = panel.recipe(level);
            if (recipe != null && level.getBlockEntity(STORAGE) instanceof DataAccessHatchMachine hatch) {
                var medium = PonderGTRecipePanel.research(recipe);
                hatch.importItems.setStackInSlot(slot, medium);
                bubble.withItem(medium);
            }
        });
        scene.effects().indicateSuccess(STORAGE);
    }

    private void connectLines() {
        scene.addKeyframe();
        var select = util.select();
        var east = STORAGE.east();
        var west = STORAGE.west();
        mark(
            select.position(east).add(select.position(west)), PonderPalette.OUTPUT,
            "Fit one Optical Data Transmission Hatch per line, pointing up. At least one transmitter is required."
        );
        scene.addInstruction(new RotateSceneInstruction(-26, 180, false));
        scene.resetFocus();
        for (var head : LINES) {
            scene.world()
                .showSection(select.fromTo(head.west().north(2).atY(0), head.east(7).south(4).atY(0)), Direction.UP);
            scene.world().showSection(select.fromTo(head.below(2), head.east(6).above().south(2)), Direction.DOWN);
            scene.idle(15);
        }

        var first = LINES.getFirst().east();
        var second = LINES.getLast().east(5);
        scene.focus(Vec3.atCenterOf(first), 2.2f);
        mark(
            select.position(first), PonderPalette.RED,
            "Each Assembly Line has a single research port. Remove the local Data Access Hatch instead of adding a second port."
        );
        for (var receiver : List.of(first, second)) {
            scene.world().destroyBlock(receiver);
        }
        scene.idle(10);
        for (var receiver : List.of(first, second)) {
            placeMachine(scene, receiver, GTResearchMachines.DATA_HATCH_RECEIVER.getBlock(), Direction.UP);
        }
        LINES.forEach(head -> PonderMultiblock.form(scene, head));
        mark(
            select.position(first), PonderPalette.INPUT,
            "Put an Optical Data Reception Hatch in its place. Connect the cable to the front of each optical hatch."
        );

        scene.addKeyframe();
        scene.focus(new Vec3(12.5, 3.5, 12.5), 1.45f);
        connect(east, first);
        scene.idle(18);
        connect(west, second);
        scene.idle(18);
        say(
            "Optical Fiber Cables can bend but cannot branch. Run a separate cable from each transmitter to its receiver."
        );
    }

    private void connect(BlockPos source, BlockPos receiver) {
        cables.route(source, source.above(2), source.above(2).north(), receiver.above(2), receiver);
        cables.show(scene, util);
    }

    private void shareResearch() {
        scene.addKeyframe();
        scene.resetFocus();
        var select = util.select();
        scene.text(
            105, "Both lines can now read the same motor research. Each still needs its own materials and power."
        );
        cables.setActive(scene, true);
        scene.idle(20);
        LINES.forEach(head -> scene.world().setMachineWorking(head, true));
        for (int i = 1; i <= 6; i++) {
            int step = i;
            for (var head : LINES) {
                scene.world().modifyBlockEntity(head, AssemblyLineMachine.class, line -> line.rendererLineCount = step);
            }
            scene.idle(12);
        }
        cables.setActive(scene, false);
        for (var head : LINES) {
            scene.world().modifyBlockEntity(head, AssemblyLineMachine.class, line -> line.rendererLineCount = 0);
            scene.world().setMachineWorking(head, false);
            var output = head.east(6).below(2).south();
            scene.effects().indicateSuccess(output);
            scene.overlay().showControls(util.vector().topOf(output), Pointing.DOWN, 60)
                .withItem(GTItems.ELECTRIC_MOTOR_LuV.asStack());
        }
        scene.idle(70);
        scene.addKeyframe();
        scene.focus(Vec3.atCenterOf(BANK.south()), 2f);
        mark(
            select.fromTo(STORAGE.west(), STORAGE.east()), PonderPalette.GREEN,
            "One access hatch and two transmitters draw 5760 EU/t in total, even while the lines are idle."
        );
        scene.overlay().showControls(util.vector().topOf(STORAGE.south()), Pointing.DOWN, 95)
            .withItem(GTResearchMachines.DATA_HATCH_RECEIVER.asStack());
        say(
            "Only add a receiver to the bank to read another bank. This raises the cost of every data hatch from 1920 to 30720 EU/t."
        );
    }

    private void say(String text) {
        scene.text(100, text);
        scene.idle(110);
    }

    private void mark(Selection selection, PonderPalette color, String text) {
        scene.overlay().showOutlineWithText(selection, 100).colored(color).text(text);
        scene.idle(110);
    }
}
