package org.leodreamer.sftcore.integration.ponder.scene.gregtech.uv;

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
import com.gregtechceu.gtceu.common.machine.multiblock.electric.research.HPCAMachine;
import com.gregtechceu.gtceu.common.machine.multiblock.part.ObjectHolderMachine;
import com.gregtechceu.gtceu.common.mui.GTGuiTextures;
import com.gregtechceu.gtceu.common.pipelike.optical.OpticalPipeType;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import brachy.modularui.screen.ModularPanel;
import brachy.modularui.widgets.TextWidget;
import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.foundation.instruction.RotateSceneInstruction;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

import static org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderPowerLine.placeMachine;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup.HPCA;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup.NETWORK_SWITCH;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup.RESEARCH_STATION;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderTag.GT_MACHINES;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@PonderSceneScanned
@WithPonderTags(GT_MACHINES)
public class NetworkSwitchScenes {

    private static final BlockPos SWITCH = new BlockPos(10, 2, 11);
    private static final BlockPos OUTPUT = SWITCH.above();
    private static final BlockPos STATION = new BlockPos(10, 4, 6);
    private static final BlockPos RECEIVER = STATION.south(2);
    private static final BlockPos HOLDER = STATION.north(3);
    private static final List<BlockPos> ARRAYS = List.of(
        new BlockPos(6, 1, 17), new BlockPos(12, 1, 17), new BlockPos(18, 1, 17)
    );
    private static final List<BlockPos> INPUTS = List.of(OUTPUT.south().west(), OUTPUT.south(2), OUTPUT.south().east());

    private final SFTSceneBuilder scene;
    private final SceneBuildingUtil util;
    private final PonderPipeNetwork cables = new PonderPipeNetwork(
        GTBlocks.OPTICAL_PIPES[OpticalPipeType.NORMAL.ordinal()].get()
    );

    private NetworkSwitchScenes(SFTSceneBuilder scene, SceneBuildingUtil util) {
        this.scene = scene;
        this.util = util;
    }

    @PonderScene(groups = { NETWORK_SWITCH, HPCA, RESEARCH_STATION }, file = "ponder_network_switch", order = 3)
    public static void networkSwitch(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("uv_network_switch", "Pooling HPCA Computation with a Network Switch");
        scene.configureBasePlate(0, 0, 21);
        scene.scaleSceneView(.4f);
        scene.setSceneOffsetY(-2);
        scene.removeShadow();
        scene.addInstruction(new RotateSceneInstruction(-23, 158, false));
        var demo = new NetworkSwitchScenes(scene, util);
        demo.arrays();
        demo.buildSwitch();
        demo.connect();
        demo.bridge();
        demo.research();
        scene.markAsFinished();
    }

    private void arrays() {
        var first = ARRAYS.getFirst();
        var center = first.west(2).above(2);
        scene.focus(Vec3.atCenterOf(center), 2.8f);
        show(0, 0, 10, 20, 0, 19);
        showArray(first);
        scene.overlay().showControls(util.vector().topOf(center), Pointing.DOWN, 95)
            .withItem(GTBlocks.OPTICAL_PIPES[OpticalPipeType.NORMAL.ordinal()].asStack());
        say("Unlock the Network Switch by researching an Optical Fiber Cable with a blank Data Orb and 32 CWU/t.");
        mark(
            center, PonderPalette.GREEN,
            "Two advanced computation components supply 32 CWU/t. Four active coolers cover all 8 cooling needed."
        );
        installBridge(first);
        mark(
            bridgeSlot(first), PonderPalette.INPUT,
            "To share this array through a switch, replace one empty component with a bridge. One bridge per array is enough."
        );
        mark(
            first.above(), PonderPalette.INPUT,
            "With the bridge, full load requires 284160 EU/t and up to 32 mB/t of PCB Coolant. Here we use a 4A ZPM hatch."
        );
        scene.focus(Vec3.atCenterOf(center.east(6)), 1.15f);
        showArray(ARRAYS.get(1));
        installBridge(ARRAYS.get(1));
        showArray(ARRAYS.getLast());
        say(
            "A Wetware Mainframe needs 96 CWU/t of research. Three such arrays are enough, but the station has only one input."
        );
    }

    private void showArray(BlockPos controller) {
        show(controller.getX() - 4, 1, 17, controller.getX(), 5, 18);
        PonderMultiblock.form(scene, controller);
    }

    private static BlockPos bridgeSlot(BlockPos controller) {
        return controller.west(2).above();
    }

    private void installBridge(BlockPos controller) {
        scene.world().modifyBlockEntity(controller, HPCAMachine.class, machine -> machine.invalidateStructure());
        placeMachine(
            scene, bridgeSlot(controller), GTResearchMachines.HPCA_BRIDGE_COMPONENT.getBlock(), Direction.NORTH
        );
        PonderMultiblock.form(scene, controller);
        scene.effects().indicateSuccess(bridgeSlot(controller));
    }

    private void buildSwitch() {
        scene.addKeyframe();
        scene.addInstruction(new RotateSceneInstruction(-33, 150, false));
        scene.focus(Vec3.atCenterOf(SWITCH.south()), 3f);
        for (int y = 1; y <= 3; y++) {
            show(9, y, 11, 11, y, 13);
            if (y == 2) {
                mark(
                    SWITCH.south(), PonderPalette.GREEN,
                    "Build a 3 by 3 by 3 switch. The center uses an Advanced Computer Casing. Keep at least seven regular Computer Casings."
                );
            }
        }
        PonderMultiblock.form(scene, SWITCH);
        scene.addInstruction(new RotateSceneInstruction(-58, 160, false));
        for (var input : INPUTS) {
            highlight(input, PonderPalette.INPUT);
        }
        say("Fit one Computation Data Reception Hatch per incoming array. Here the switch has three inputs.");
        mark(
            OUTPUT, PonderPalette.OUTPUT,
            "Add a Computation Data Transmission Hatch for the station. A switch needs at least one input and one output."
        );
        mark(
            SWITCH.below().west(), PonderPalette.INPUT,
            "Power the switch separately and install maintenance. Each computation hatch draws 7680 EU/t, even at idle. Four draw 30720 EU/t."
        );
    }

    private void connect() {
        scene.addKeyframe();
        scene.addInstruction(new RotateSceneInstruction(-66, 180, false));
        scene.focus(Vec3.atCenterOf(SWITCH.south(3)), 1.12f);
        for (int i = 0; i < ARRAYS.size(); i++) {
            var source = ARRAYS.get(i).west(4).above(3);
            var input = INPUTS.get(i);
            var bend = source.atY(input.getY()).north(i == 1 ? 2 : 5);
            if (i == 1) {
                cables.route(source, bend.above(), bend, input.south(2), input);
            } else {
                cables.route(source, bend.above(), bend, input);
            }
            cables.show(scene, util);
            highlight(source, PonderPalette.OUTPUT);
            highlight(input, PonderPalette.INPUT);
            scene.idle(22);
        }
        say("Run a separate cable from each HPCA transmitter to its own receiver. Never join these fibers at a tee.");
        scene.world().showSection(util.select().fromTo(7, 0, 1, 13, 0, 9), Direction.UP);
        show(9, 1, 2, 11, 7, 8);
        PonderMultiblock.form(scene, STATION);
        scene.resetFocus();
        cables.route(OUTPUT, OUTPUT.north(), OUTPUT.north().above(), RECEIVER);
        cables.show(scene, util);
        scene.idle(20);
        mark(
            RECEIVER, PonderPalette.GREEN,
            "Connect the switch transmitter to the station receiver. The switch pools computation; extra outputs do not duplicate it."
        );
    }

    private void bridge() {
        scene.addKeyframe();
        var missing = ARRAYS.getLast();
        scene.world().setMachineWorking(SWITCH, true);
        cables.setActive(scene, true);
        highlight(bridgeSlot(missing), PonderPalette.RED);
        capacity(
            "All three cables are connected, but the switch can only use 64 CWU/t. Check the array marked in red."
        );
        scene.addInstruction(new RotateSceneInstruction(-15, 175, false));
        scene.focus(Vec3.atCenterOf(bridgeSlot(missing).above()), 3f);
        mark(
            bridgeSlot(missing), PonderPalette.RED,
            "This array works directly with a station, but the switch ignores it because it has no bridge."
        );
        installBridge(missing);
        mark(
            bridgeSlot(missing), PonderPalette.GREEN,
            "Replace the empty component, not a cooler. A bridge passes computation through but supplies none of its own."
        );
        scene.addInstruction(new RotateSceneInstruction(-55, 162, false));
        scene.resetFocus();
        capacity(
            "All three arrays now contribute 32 CWU/t each. Keep them powered and cooled for the entire research job."
        );
    }

    private void capacity(String caption) {
        scene.text(110, caption);
        scene.mui(util.vector().topOf(OUTPUT), 110, (level, tick) -> {
            var panel = new ModularPanel<>("ponder_network_switch").size(164, 35).background(GTGuiTextures.BACKGROUND);
            int total = 0;
            for (int i = 0; i < ARRAYS.size(); i++) {
                if (!(level.getBlockEntity(ARRAYS.reversed().get(i)) instanceof HPCAMachine array)) {
                    return null;
                }
                var grid = new HPCAMachine.HPCAGridHandler(array);
                grid.onStructureForm(array.getComponents());
                int rate = grid.hasHPCABridge() ? grid.getMaxCWUt() : 0;
                panel.child(
                    new TextWidget<>(String.valueOf(rate)).pos(8 + i * 32, 12)
                        .color(rate == 0 ? 0xFFAA0000 : 0xFF006633)
                );
                panel.child(new TextWidget<>(i == 2 ? "=" : "+").pos(28 + i * 32, 12));
                total += rate;
            }
            return panel.child(new TextWidget<>(total + " CWU/t").pos(104, 12));
        });
        scene.idle(120);
    }

    private void research() {
        scene.addKeyframe();
        scene.addInstruction(new RotateSceneInstruction(-18, 120, false));
        scene.focus(Vec3.atCenterOf(STATION.north()), 1.85f);
        var module = GTItems.TOOL_DATA_MODULE.asStack();
        var sample = GTItems.WETWARE_SUPER_COMPUTER_UV.asStack();
        scene.overlay().showControls(util.vector().topOf(HOLDER), Pointing.DOWN, 45).rightClick().withItem(module);
        scene.idle(50);
        scene.overlay().showControls(util.vector().topOf(HOLDER), Pointing.DOWN, 70).rightClick().withItem(sample);
        scene.world().modifyBlockEntity(HOLDER, ObjectHolderMachine.class, holder -> {
            holder.setDataItem(module.copy());
            holder.setHeldItem(sample.copy());
            holder.setLocked(true);
        });
        scene.world().setMachineWorking(STATION, true);
        scene.world().setMachineWorking(HOLDER, true);
        say("Load a blank Data Module and a Wetware Supercomputer. This research also needs UV power at the station.");
        var recipe = new PonderGTRecipePanel(GTRecipeTypes.ASSEMBLY_LINE_RECIPES, GTCEu.id("wetware_mainframe_uhv"));
        var bubble = scene.overlay().showControls(util.vector().topOf(HOLDER), Pointing.DOWN, 95);
        scene.addInstruction(ponder -> {
            var level = ponder.getWorld();
            var target = recipe.recipe(level);
            if (target != null && level.getBlockEntity(HOLDER) instanceof ObjectHolderMachine holder) {
                var written = PonderGTRecipePanel.research(target);
                holder.setHeldItem(ItemStack.EMPTY);
                holder.setDataItem(written);
                holder.setLocked(false);
                bubble.withItem(written);
            }
        });
        scene.world().setMachineWorking(STATION, false);
        scene.world().setMachineWorking(HOLDER, false);
        cables.setActive(scene, false);
        scene.effects().indicateSuccess(HOLDER);
        say(
            "Put the written module in a Data Bank. The Network Switch carries computation, not the finished research."
        );
    }

    private void show(int x, int y, int z, int endX, int endY, int endZ) {
        scene.world().showSection(util.select().fromTo(x, y, z, endX, endY, endZ), Direction.DOWN);
        scene.idle(16);
    }

    private void highlight(BlockPos pos, PonderPalette color) {
        scene.overlay().showOutline(color, pos, util.select().position(pos), 110);
    }

    private void mark(BlockPos pos, PonderPalette color, String text) {
        scene.overlay().showOutlineWithText(util.select().position(pos), 110).colored(color).text(text);
        scene.idle(120);
    }

    private void say(String text) {
        scene.text(110, text);
        scene.idle(120);
    }
}
