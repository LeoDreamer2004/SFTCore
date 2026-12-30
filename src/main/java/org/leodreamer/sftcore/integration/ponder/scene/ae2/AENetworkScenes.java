package org.leodreamer.sftcore.integration.ponder.scene.ae2;

import org.leodreamer.sftcore.integration.ponder.api.SFTSceneBuilder;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderScene;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderSceneScanned;
import org.leodreamer.sftcore.integration.ponder.api.annotation.WithPonderTags;

import net.minecraft.core.Direction;

import appeng.block.networking.ControllerBlock;
import appeng.block.qnb.QuantumBaseBlock;
import appeng.core.definitions.AEBlocks;
import appeng.core.definitions.AEItems;
import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuildingUtil;

import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup.CONTROLLER;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup.QUANTUM_BRIDGE;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderTag.AE_NETWORK;

@PonderSceneScanned
@WithPonderTags(AE_NETWORK)
public class AENetworkScenes {

    @PonderScene(groups = CONTROLLER, file = "ponder_me_controller")
    public static void controller(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("me_controller_scene", "Placing an ME Controller");
        var sel = util.select();
        var vec = util.vector();
        var pos = util.grid();

        scene.configureBasePlate(0, 0, 9);
        scene.world().showSection(sel.fromTo(0, 0, 0, 9, 0, 9), Direction.UP);
        scene.world().setBlocks(sel.position(8, 1, 1), AEBlocks.CONTROLLER.block().defaultBlockState());
        scene.idle(20);
        scene.world().showSection(sel.fromTo(0, 1, 1, 1, 1, 1), Direction.DOWN);
        scene.idle(20);
        scene.text(40, "This is an ME Controller.");
        scene.idle(60);

        scene.overlay()
            .showOutlineWithText(sel.position(0, 1, 1), 60)
            .colored(PonderPalette.GREEN)
            .text("It requires power to operate.")
            .pointAt(vec.of(0.5, 1.5, 1.5))
            .attachKeyFrame();

        scene.idle(80);
        for (int index = 0; index < 6; index++) {
            scene.world().showSection(sel.position(index + 2, 1, 1), Direction.WEST);
            scene.world().showSection(sel.position(1, 2 + index, 1), Direction.DOWN);
            scene.world().showSection(sel.position(1, 1, 2 + index), Direction.NORTH);
            scene.idle(5);
        }
        scene.idle(10);
        scene.text(60, "An ME Controller can extend up to 7 blocks along each axis.").attachKeyFrame();
        scene.idle(60);
        scene.idle(30);
        scene.world().showSection(sel.position(8, 1, 1), Direction.DOWN);
        scene.idle(20);
        scene.world().modifyBlocks(
            sel.fromTo(8, 1, 1, 1, 1, 1),
            (state) -> state.setValue(
                ControllerBlock.CONTROLLER_STATE,
                ControllerBlock.ControllerBlockState.conflicted
            )
        );
        scene.world().modifyBlocks(
            sel.fromTo(1, 8, 1, 1, 1, 1),
            (state) -> state.setValue(
                ControllerBlock.CONTROLLER_STATE,
                ControllerBlock.ControllerBlockState.conflicted
            )
        );
        scene.world().modifyBlocks(
            sel.fromTo(1, 1, 8, 1, 1, 1),
            (state) -> state.setValue(
                ControllerBlock.CONTROLLER_STATE,
                ControllerBlock.ControllerBlockState.conflicted
            )
        );
        scene.world().modifyBlock(
            pos.at(7, 1, 1),
            (state) -> state.setValue(
                ControllerBlock.CONTROLLER_TYPE,
                ControllerBlock.ControllerRenderType.column_x
            )
        );
        scene.text(
            60, "Exceeding 7 blocks causes the controller to turn red and shut down."
        );
        scene.rotateCameraY(180);
        scene.idle(80);
        scene.world().showSection(sel.fromTo(3, 1, 3, 5, 1, 4), Direction.DOWN);
        scene.idle(20);
        scene.overlay()
            .showOutlineWithText(sel.fromTo(3, 1, 3, 5, 1, 4), 60)
            .colored(PonderPalette.RED)
            .text(
                "Each network can have only one controller multiblock. Do not link two separate controllers with cables."
            )
            .attachKeyFrame();
        scene.idle(80);
        scene.world().showSection(sel.fromTo(3, 1, 5, 8, 3, 7), Direction.DOWN);
        scene.idle(20);
        scene.text(60, "Controllers also cannot be placed in a cross shape.").attachKeyFrame();
        scene.idle(80);
    }

    @PonderScene(groups = QUANTUM_BRIDGE, file = "ponder_quantum_network_bridge")
    public static void quantumBridge(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("quantum_network_bridge", "Remote Networks with a Quantum Bridge");
        var sel = util.select();
        var vec = util.vector();
        var pos = util.grid();

        scene.world().showSection(sel.fromTo(0, 0, 0, 9, 0, 9), Direction.UP);
        scene.idle(20);
        scene.text(
            100,
            "A Quantum Bridge links networks over any distance, even across dimensions, carrying up to 32 channels."
        );
        scene.idle(120);
        scene.text(
            60,
            "Build one end with 8 ME Quantum Rings surrounding 1 ME Quantum Link Chamber."
        )
            .attachKeyFrame();
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                scene.world().modifyBlock(
                    pos.at(i, j + 1, 0), (state) -> state.setValue(QuantumBaseBlock.FORMED, false)
                );
                if (i != 1 || j != 1) {
                    scene.world().showSection(sel.position(i, j + 1, 0), Direction.DOWN);
                    scene.idle(5);
                }
            }
        }
        scene.idle(10);
        scene.world().showSection(sel.position(1, 2, 0), Direction.SOUTH);
        scene.idle(20);
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if (i == 1 || j == 1) {
                    scene.world().modifyBlock(
                        pos.at(i, j + 1, 0), (state) -> state.setValue(QuantumBaseBlock.FORMED, true)
                    );
                }
            }
        }
        scene.idle(30);
        scene.rotateCameraY(180);
        scene.idle(30);

        scene.world().showSection(sel.fromTo(0, 1, 1, 3, 1, 3), Direction.DOWN);
        scene.overlay().showOutline(PonderPalette.GREEN, new Object(), sel.position(1, 1, 0), 60);
        scene.overlay().showOutline(PonderPalette.GREEN, new Object(), sel.position(0, 2, 0), 60);
        scene.overlay().showOutline(PonderPalette.GREEN, new Object(), sel.position(1, 3, 0), 60);
        scene.overlay().showOutline(PonderPalette.GREEN, new Object(), sel.position(2, 2, 0), 60);
        scene.text(
            60,
            "Connect cables only to the four edge blocks adjacent to the Quantum Link Chamber."
        )
            .pointAt(vec.of(1.5, 2.5, 1))
            .attachKeyFrame();
        scene.idle(80);
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if (i != 1 && j != 1) {
                    scene.world().modifyBlock(
                        pos.at(i + 6, j + 1, 8),
                        (state) -> state.setValue(QuantumBaseBlock.FORMED, true)
                    );
                }
                scene.world().showSection(sel.position(i + 6, j + 1, 8), Direction.DOWN);
                scene.idle(5);
            }
        }
        scene.text(
            60,
            "Quantum Rings work in pairs. Build a matching structure at the remote destination."
        ).attachKeyFrame();
        scene.idle(80);
        scene.text(
            60,
            "Insert a matching Quantum Entangled Singularity into each Quantum Link Chamber to link them."
        );

        var singularity = AEItems.QUANTUM_ENTANGLED_SINGULARITY.stack();
        scene.overlay().showControls(vec.of(7.5, 2.5, 8.5), Pointing.LEFT, 40).withItem(singularity);
        scene.idle(40);
        scene.rotateCameraY(180);
        scene.idle(30);
        scene.overlay().showControls(vec.of(1.5, 2.5, 0), Pointing.LEFT, 40).withItem(singularity);
        scene.idle(60);
        scene.world().showSection(sel.fromTo(7, 1, 7, 4, 1, 5), Direction.DOWN);
        scene.idle(20);
        scene.world().showSection(sel.position(3, 2, 2), Direction.DOWN);
        scene.idle(20);
        scene.rotateCameraY(90);
        scene.idle(30);

        var crystal = AEItems.CERTUS_QUARTZ_CRYSTAL.stack();
        var item = scene.world().createItemEntity(vec.of(3.5, 5, 2.5), crystal);
        scene.idle(10);
        scene.world().killEntity(item);
        scene.idle(20);
        scene.overlay().showControls(vec.of(5.5, 1.5, 6), Pointing.DOWN, 40).withItem(crystal);
        scene.idle(60);
        scene.text(
            60, "A Quantum Bridge draws a flat 400 AE/t regardless of distance."
        );
        scene.idle(60);
        scene.text(
            60, "Within the same dimension, an ME Wireless Connector is usually cheaper."
        );
        scene.idle(60);
    }
}
