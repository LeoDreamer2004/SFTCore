package org.leodreamer.sftcore.integration.ponder.scene.gregtech.uiv;

import org.leodreamer.sftcore.common.block.SpacePanelBlock.FlightDisplay;
import org.leodreamer.sftcore.integration.ponder.api.SFTSceneBuilder;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.Vec3;

import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.element.ElementLink;
import net.createmod.ponder.api.element.WorldSectionElement;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.createmod.ponder.foundation.instruction.RotateSceneInstruction;

import java.util.List;

abstract class SpaceLesson {

    static final BlockPos BASE = new BlockPos(32, 10, 32);
    static final int CAPTION = 86;
    final SFTSceneBuilder scene;
    final SceneBuildingUtil util;

    SpaceLesson(SFTSceneBuilder scene, SceneBuildingUtil util) {
        this.scene = scene;
        this.util = util;
        scene.batchSectionLayers();
        scene.configureBasePlate(0, 0, 65);
        scene.scaleSceneView(.25f);
        scene.setSceneOffsetY(-9);
        scene.removeShadow();
        scene.addInstruction(ponder -> ponder.getWorld().setBounds(new BoundingBox(0, 0, 0, 64, 63, 64)));
    }

    void view(BlockPos target, float span, int pitch, int yaw) {
        scene.addInstruction(new RotateSceneInstruction(pitch, yaw, false));
        scene.focus(target.getCenter(), 18f / span);
    }

    Selection box(BlockPos a, BlockPos b) {
        return util.select().fromTo(a, b);
    }

    ElementLink<WorldSectionElement> show(SpaceAssembly assembly) {
        assembly.place(scene);
        var section = scene.world().showIndependentSection(assembly.body(util), Direction.DOWN);
        scene.idle(18);
        return section;
    }

    void say(String text) {
        scene.text(CAPTION, text);
        scene.idle(CAPTION + 10);
    }

    void mark(BlockPos pos, PonderPalette color, String text) {
        mark(util.select().position(pos), color, text);
    }

    void mark(Selection group, PonderPalette color, String text) {
        scene.overlay().showOutlineWithText(group, CAPTION).colored(color).text(text);
        scene.idle(CAPTION + 10);
    }

    void use(BlockPos pos) {
        scene.overlay().showControls(util.vector().topOf(pos), Pointing.DOWN, 42).rightClick();
    }

    void showReturnDisplay(SpaceAssembly core, String text) {
        var back = core.find(state -> state.getOptionalValue(FlightDisplay.BACK).orElse(false));
        view(back, 6, -20, 192);
        scene.idle(18);
        use(back);
        mark(back, PonderPalette.GREEN, text);
    }

    ElementLink<WorldSectionElement> dock(
        SpaceAssembly parent, SpaceAssembly child, Direction side, int half, String text
    ) {
        var socket = parent.socket(side);
        var shift = Vec3.atLowerCornerOf(side.getNormal()).scale(6);
        child.place(scene);
        var section = scene.world().showIndependentSection(child.body(util), Direction.DOWN);
        scene.world().moveSection(section, shift, 0);
        scene.idle(20);
        scene.text(CAPTION, text);
        var other = socket.relative(side, 7);
        var border = new BlockPos(side.getStepX() == 0 ? half : 0, 2, side.getStepZ() == 0 ? half : 0);
        for (var center : List.of(socket, other)) {
            var frame = box(center.subtract(border), center.offset(border).above(half - 2));
            scene.overlay().showOutline(PonderPalette.INPUT, center, frame, 39);
        }
        scene.idle(40);
        scene.world().moveSection(section, shift.scale(-1), 20);
        scene.idle(20);
        scene.effects().indicateSuccess(socket.above(half));
        scene.idle(36);
        return section;
    }
}
