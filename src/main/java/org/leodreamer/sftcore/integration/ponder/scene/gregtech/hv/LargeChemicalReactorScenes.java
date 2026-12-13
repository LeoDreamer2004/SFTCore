package org.leodreamer.sftcore.integration.ponder.scene.gregtech.hv;

import org.leodreamer.sftcore.integration.ponder.api.SFTSceneBuilder;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderScene;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderSceneScanned;
import org.leodreamer.sftcore.integration.ponder.api.annotation.WithPonderTags;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderGTRecipePanel;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderMultiblock;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderOverclockPanel;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderPowerLine;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.recipe.OverclockingLogic;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.gregtechceu.gtceu.common.data.machines.GTMultiMachines;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;

import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuildingUtil;

import javax.annotation.ParametersAreNonnullByDefault;

import static com.gregtechceu.gtceu.api.GTValues.EV;
import static com.gregtechceu.gtceu.api.GTValues.HV;
import static com.gregtechceu.gtceu.api.GTValues.MV;
import static org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderPowerLine.placeMachine;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup.LARGE_CHEMICAL_REACTOR;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderTag.GT_MACHINES;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@PonderSceneScanned
@WithPonderTags(GT_MACHINES)
public class LargeChemicalReactorScenes {

    private final SFTSceneBuilder scene;
    private final SceneBuildingUtil util;
    private final PonderMultiblock reactor;
    private final BlockPos controller;
    private final BlockPos input;
    private final BlockPos output;
    private final BlockPos energy;
    private final BlockPos buffer;
    private final PonderPowerLine line;

    private LargeChemicalReactorScenes(SFTSceneBuilder scene, SceneBuildingUtil util) {
        this.scene = scene;
        this.util = util;
        reactor = new PonderMultiblock(
            GTMultiMachines.LARGE_CHEMICAL_REACTOR.get(), new BlockPos(3, 1, 3), Direction.NORTH,
            GTBlocks.CASING_PTFE_INERT.get()
        );
        controller = reactor.getController();
        input = controller.west();
        output = controller.east();
        energy = input.below();
        buffer = energy.west(3);
        line = new PonderPowerLine(buffer, energy);
    }

    @PonderScene(groups = LARGE_CHEMICAL_REACTOR, file = "ponder_gt_base", order = 1)
    public static void perfectOverclock(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("hv_large_chemical_reactor", "Perfect Overclocking in the Large Chemical Reactor");
        scene.scaleSceneView(0.75f);
        scene.setSceneOffsetY(-1);
        scene.showBasePlate(9, 5);
        var demo = new LargeChemicalReactorScenes(scene, util);
        demo.build();
        demo.firstBatch();
        demo.upgrade(HV);
        scene.text(
            100, "At HV, power rises from 120 to 480 EU/t. The same reaction takes just one quarter of the time."
        );
        demo.runBatch(recipe(40));
        scene.text(
            95,
            "A standard overclock would only halve the time, doubling the energy per batch. This reactor pays no such penalty."
        );
        scene.idle(105);
        demo.upgrade(EV);
        scene.text(
            100,
            "At EV the reaction draws 1920 EU/t and runs sixteen times as fast as at MV. The output per batch is unchanged."
        );
        demo.runBatch(recipe(10));
        scene.idle(35);
        demo.compare();
        scene.markAsFinished();
    }

    private void build() {
        var select = util.select();
        var core = controller.south();
        scene.focus(Vec3.atCenterOf(core), 1.55f);
        reactor.placeBlocks(scene);
        scene.world().showSection(select.fromTo(input.below(), output.below().south(2)), Direction.DOWN);
        scene.idle(15);
        scene.world().showSection(select.position(core), Direction.DOWN);
        scene.idle(15);
        scene.overlay().showOutlineWithText(select.position(core), 85)
            .text("Build a 3 × 3 × 3 reactor around a PTFE Pipe Casing. Keep at least ten inert PTFE casings.");
        scene.idle(95);
        scene.overlay().showControls(util.vector().topOf(core), Pointing.DOWN, 65)
            .withItem(GTBlocks.COIL_CUPRONICKEL.asStack());
        scene.text(
            90,
            "Place exactly one heating coil against the central pipe. Cupronickel is enough for perfect overclocking."
        );
        scene.idle(75);
        scene.world()
            .showSection(select.fromTo(input, output.south(2)).substract(select.position(core)), Direction.DOWN);
        scene.idle(15);
        scene.world().showSection(select.fromTo(input.above(), output.above().south(2)), Direction.DOWN);
        scene.idle(20);

        scene.addKeyframe();
        scene.rotateCameraY(25);
        var inputs = select.fromTo(input, input.above());
        var outputs = select.fromTo(output, output.above());
        reactor.install(scene, inputs, GTMachines.FLUID_IMPORT_HATCH[MV].getBlock());
        reactor.install(scene, outputs, GTMachines.FLUID_EXPORT_HATCH[MV].getBlock());
        reactor.install(scene, select.position(output.below()), GTMachines.MAINTENANCE_HATCH.getBlock());
        scene.overlay().showOutline(PonderPalette.OUTPUT, output, outputs, 100);
        scene.overlay().showOutlineWithText(inputs, 100).colored(PonderPalette.INPUT)
            .text("Give each fluid its own hatch. Here two inputs on the left feed two outputs on the right.");
        scene.idle(110);
        scene.rotateCameraY(-25);
        setPowerTier(MV);
        scene.overlay().showOutlineWithText(select.position(energy), 90)
            .text("Start with one MV energy hatch. The other bottom corner holds the maintenance hatch.");
        scene.idle(100);
        scene.resetFocus();
        var cables = line.connect(scene, util, TagPrefix.cableGtSingle, GTMaterials.Aluminium);
        scene.world().showSection(cables.add(select.position(buffer)), Direction.DOWN);
        scene.idle(20);
        scene.overlay().showOutlineWithText(select.position(buffer), 85)
            .text("Use a charged MV battery buffer. The aluminium cable is already rated for the later EV upgrade.");
        scene.idle(95);
    }

    private static PonderGTRecipePanel recipe(int workTicks) {
        return new PonderGTRecipePanel(
            GTRecipeTypes.LARGE_CHEMICAL_RECIPES, GTCEu.id("ethylene_from_ethanol"), 20, workTicks
        );
    }

    private void firstBatch() {
        scene.addKeyframe();
        var base = recipe(160);
        scene.text(
            95, "Feed 1 B of sulfuric acid and 1 B of ethanol. Leave space for both ethylene and diluted sulfuric acid."
        );
        reactor.feed(scene, base, FluidRecipeCapability.CAP, 0, input, Pointing.LEFT, 65);
        reactor.feed(scene, base, FluidRecipeCapability.CAP, 1, input.above(), Pointing.RIGHT, 65);
        scene.idle(105);
        scene.text(
            115,
            "This MV recipe draws 120 EU/t. Watch the progress bar: we will repeat the same batch with higher-tier hatches."
        );
        runBatch(base);
    }

    private void setPowerTier(int tier) {
        placeMachine(scene, energy, GTMachines.ENERGY_INPUT_HATCH[tier].getBlock(), Direction.WEST);
        placeMachine(scene, buffer, GTMachines.BATTERY_BUFFER_4[tier].getBlock(), Direction.EAST);
        reactor.form(scene);
    }

    private void upgrade(int tier) {
        scene.addKeyframe();
        var pair = util.select().position(energy).add(util.select().position(buffer));
        reactor.invalidate(scene);
        scene.world().hideSection(pair, Direction.UP);
        scene.idle(18);
        setPowerTier(tier);
        scene.world().showSection(pair, Direction.DOWN);
        scene.idle(18);
        scene.overlay().showOutline(PonderPalette.GREEN, energy, pair, 65);
        scene.effects().indicateSuccess(energy);
    }

    private void runBatch(PonderGTRecipePanel panel) {
        panel.show(scene, util.vector().topOf(controller), 35);
        scene.idle(panel.insertTicks());
        scene.world().setMachineWorking(controller, true);
        line.transmit(scene, panel.workTicks());
        scene.world().setMachineWorking(controller, false);
        scene.overlay().showOutline(PonderPalette.OUTPUT, output, util.select().fromTo(output, output.above()), 35);
        scene.idle(45);
    }

    private void compare() {
        scene.addKeyframe();
        scene.text(
            100, "Perfect overclocking: four times the power for one quarter of the time. Compare the energy per batch."
        );
        scene.mui(
            util.vector().topOf(controller), 235,
            new PonderOverclockPanel(recipe(160), OverclockingLogic.PERFECT_OVERCLOCK_SUBTICK, EV)
        );
        scene.idle(110);
        scene.text(
            110,
            "All three tiers use the same recipe energy. Higher tiers finish sooner, but a busy line will run more batches per second."
        );
        scene.idle(135);
        scene.overlay().showOutlineWithText(util.select().position(energy), 115).colored(PonderPalette.GREEN)
            .text(
                "Use the highest tier your grid can sustain. Upgrade the power source and hatch together, and check the cable rating."
            );
        scene.idle(125);
    }
}
