package org.leodreamer.sftcore.integration.ponder.scene.gregtech.uhv;

import org.leodreamer.sftcore.integration.ponder.api.SFTSceneBuilder;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderScene;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderSceneScanned;
import org.leodreamer.sftcore.integration.ponder.api.annotation.WithPonderTags;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderMultiblock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;

import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.createmod.ponder.foundation.instruction.RotateSceneInstruction;

import java.util.List;

import static com.gregtechceu.gtceu.api.machine.property.GTMachineModelProperties.IS_ACTIVE;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT;
import static org.leodreamer.sftcore.common.data.SFTBlocks.CHEMICAL_DISPLAY;
import static org.leodreamer.sftcore.common.data.SFTBlocks.CHEMICAL_DOCKING_PORT;
import static org.leodreamer.sftcore.common.data.SFTMaterials.PHOTORESIST;
import static org.leodreamer.sftcore.common.data.machine.misc.SFTChemicalMachines.GROUP_SUBSTITUTION_MODULE;
import static org.leodreamer.sftcore.common.data.machine.misc.SFTChemicalMachines.POLYMERIZATION_MODULE;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup.CHEMICAL_DOCKING;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup.CHEMICAL_PLANT;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderTag.GT_MACHINES;

@PonderSceneScanned
@WithPonderTags(GT_MACHINES)
public final class ChemicalPlantScenes {

    private static final BlockPos SUBSTITUTION = new BlockPos(1, 3, 23);
    private static final BlockPos CORE = new BlockPos(22, 3, 30);
    private static final BlockPos JUNCTION = new BlockPos(33, 3, 21);
    private static final BlockPos POLYMERIZATION = new BlockPos(36, 3, 41);
    private static final BlockPos RESEARCH = new BlockPos(22, 3, 5);
    private static final BlockPos PORT = new BlockPos(13, 3, 23);
    private static final int CAPTION = 100;

    private final SFTSceneBuilder scene;
    private final SceneBuildingUtil util;
    private final Selection indicators;

    private ChemicalPlantScenes(SFTSceneBuilder scene, SceneBuildingUtil util) {
        this.scene = scene;
        this.util = util;
        indicators = util.select().fromTo(19, 9, 28, 25, 9, 28);
    }

    @PonderScene(groups = { CHEMICAL_PLANT, CHEMICAL_DOCKING }, file = "ponder_chemical_plant")
    public static void chemicalPlant(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("uhv_chemical_plant", "Connecting a Chemical Plant");
        scene.batchSectionLayers();
        scene.configureBasePlate(0, 0, 43);
        scene.scaleSceneView(.18f);
        scene.setSceneOffsetY(-4);
        scene.removeShadow();
        var demo = new ChemicalPlantScenes(scene, util);
        demo.prepare();
        demo.dock();
        demo.runModule();
        demo.extend();
        demo.integrate();
        scene.markAsFinished();
    }

    private void prepare() {
        // Form everything off screen. Each formation invalidates all visible section meshes.
        for (var controller : List.of(SUBSTITUTION, CORE, JUNCTION, POLYMERIZATION, RESEARCH)) {
            PonderMultiblock.form(scene, controller);
        }
        for (var controller : List.of(JUNCTION, POLYMERIZATION, RESEARCH)) {
            scene.world().setMachineProperty(controller, IS_ACTIVE, true);
        }
        // Restore the captured indicators when the research module appears.
        scene.world().modifyBlocks(indicators, state -> state.setValue(LIT, false));
    }

    private void dock() {
        view(7, 4, 23, 2.7f, -23, 63);
        show(util.select().fromTo(1, 1, 18, 13, 9, 28));
        mark(
            SUBSTITUTION, PonderPalette.RED,
            "Substitution, coupling, cleavage, cyclization and polymerization all require an enabled Chemical Control Core."
        );

        scene.addKeyframe();
        view(11, 4, 23, 3.45f, -18, -58);
        scene.overlay().showControls(util.vector().topOf(PORT.above()), Pointing.DOWN, CAPTION)
            .withItem(CHEMICAL_DOCKING_PORT.asStack());
        mark(
            face(PORT), PonderPalette.INPUT,
            "Find the docking port at the center of the 3×3 frame on the back of the module."
        );
        view(17, 4, 23, 1.65f, -23, 10);
        var core = scene.world().showIndependentSection(util.select().fromTo(14, 1, 16, 30, 11, 30), Direction.DOWN);
        scene.world().moveSection(core, new Vec3(5, 0, 0), 0);
        scene.idle(20);
        scene.text(CAPTION, "Join both ports face to face. Leave no gap or pipe between the two frames.");
        scene.overlay().showOutline(PonderPalette.INPUT, PORT, face(PORT), 35);
        scene.overlay().showOutline(PonderPalette.GREEN, CORE, face(PORT.east(6)), 35);
        scene.idle(35);
        scene.world().moveSection(core, new Vec3(-5, 0, 0), 20);
        scene.idle(20);
        power(true);
        scene.effects().indicateSuccess(PORT);
        scene.idle(55);
    }

    private void runModule() {
        scene.addKeyframe();
        view(3, 4, 23, 3.3f, -14, 74);
        mark(
            util.select().fromTo(1, 2, 21, 1, 2, 25), PonderPalette.GREEN,
            "Supply power and ingredients at the module's own hatches. Its normal recipes need no research module."
        );
        view(15, 4, 24, 1.55f, -25, 27);
        power(false);
        mark(
            CORE, PonderPalette.RED,
            "Disabling the core or breaking the link pauses processing. Restore the connection to resume the batch."
        );
        power(true);
        scene.effects().indicateSuccess(SUBSTITUTION);
        scene.idle(20);
    }

    private void extend() {
        scene.addKeyframe();
        view(34, 4, 23, 2.15f, -43, -116);
        show(util.select().fromTo(31, 1, 18, 41, 7, 28));
        var center = new BlockPos(36, 3, 23);
        for (var side : Direction.Plane.HORIZONTAL) {
            var port = center.relative(side, 5);
            scene.overlay().showOutline(PonderPalette.INPUT, port, util.select().position(port), CAPTION);
        }
        mark(
            JUNCTION, PonderPalette.INPUT,
            "A Chemical Junction Module has four docking faces. Chain junctions to reach more modules."
        );
        view(35, 4, 29, 1.75f, -34, -77);
        show(util.select().fromTo(31, 1, 29, 41, 9, 41));
        mark(
            util.select().fromTo(36, 3, 28, 36, 3, 29), PonderPalette.GREEN,
            "This polymerization module now shares the same core. Connecting a second core stops the entire network."
        );
    }

    private void integrate() {
        scene.addKeyframe();
        view(22, 4, 13, 1.65f, -28, -139);
        scene.world().restoreBlocks(indicators);
        show(util.select().fromTo(16, 1, 5, 28, 8, 15));
        mark(
            RESEARCH, PonderPalette.INPUT,
            "To run integrated recipes in the core, connect a Chemical Research Module and the process modules listed in JEI."
        );
        view(22, 5, 23, 1.1f, -50, -26);
        scene.overlay().showControls(new Vec3(7, 9, 23), Pointing.DOWN, CAPTION)
            .withItem(GROUP_SUBSTITUTION_MODULE.asStack());
        scene.overlay().showControls(new Vec3(36, 9, 35), Pointing.DOWN, CAPTION)
            .withItem(POLYMERIZATION_MODULE.asStack());
        scene.text(CAPTION, "For photoresist, the core needs both Group Substitution and Polymerization.");
        scene.idle(CAPTION + 10);
        view(22, 6, 29, 2.65f, -13, 13);
        mark(indicators, PonderPalette.GREEN, "The top row shows which process modules are connected.");
        var energy = util.select().position(20, 1, 30).add(util.select().position(24, 3, 30));
        mark(energy, PonderPalette.INPUT, "Two UHV Energy Hatches let this core run the UEV photoresist recipe.");
        scene.overlay().showControls(util.vector().topOf(CORE), Pointing.DOWN, CAPTION)
            .withItem(PHOTORESIST.value().getBucket().getDefaultInstance());
        mark(
            util.select().fromTo(22, 2, 30, 23, 2, 30), PonderPalette.OUTPUT,
            "Feed the ingredients into the core itself. One integrated batch produces 2,000 mB of Photoresist here."
        );
    }

    private Selection face(BlockPos port) {
        return util.select().fromTo(port.below().north(), port.above().south());
    }

    private void power(boolean enabled) {
        scene.world().setMachineProperty(CORE, IS_ACTIVE, enabled);
        scene.world().setMachineProperty(SUBSTITUTION, IS_ACTIVE, enabled);
        scene.world().modifyBlocks(
            util.select().fromTo(19, 4, 25, 25, 7, 29),
            state -> state.is(CHEMICAL_DISPLAY.get()) ? state.setValue(LIT, enabled) : state
        );
    }

    private void view(int x, int y, int z, float zoom, int pitch, int yaw) {
        scene.addInstruction(new RotateSceneInstruction(pitch, yaw, false));
        scene.focus(Vec3.atCenterOf(new BlockPos(x, y, z)), zoom);
    }

    private void show(Selection body) {
        scene.world().showIndependentSection(body, Direction.DOWN);
        scene.idle(18);
    }

    private void mark(BlockPos pos, PonderPalette color, String text) {
        mark(util.select().position(pos), color, text);
    }

    private void mark(Selection blocks, PonderPalette color, String text) {
        scene.overlay().showOutlineWithText(blocks, CAPTION).colored(color).text(text);
        scene.idle(CAPTION + 10);
    }
}
