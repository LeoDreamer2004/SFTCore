package org.leodreamer.sftcore.integration.ponder.scene.gregtech.hv;

import org.leodreamer.sftcore.integration.ponder.api.SFTSceneBuilder;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderScene;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderSceneScanned;
import org.leodreamer.sftcore.integration.ponder.api.annotation.WithPonderTags;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderGTRecipePanel;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderMultiblock;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderPowerLine;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.gregtechceu.gtceu.common.data.machines.GTMultiMachines;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;

import javax.annotation.ParametersAreNonnullByDefault;

import static com.gregtechceu.gtceu.api.GTValues.HV;
import static org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderPowerLine.placeMachine;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup.DISTILLATION_TOWER;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderTag.GT_MACHINES;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@PonderSceneScanned
@WithPonderTags(GT_MACHINES)
public class DistillationTowerScenes {

    private final SFTSceneBuilder scene;
    private final SceneBuildingUtil util;
    private final PonderMultiblock tower = new PonderMultiblock(
        GTMultiMachines.DISTILLATION_TOWER.get(), new BlockPos(3, 1, 3), Direction.NORTH,
        GTBlocks.CASING_STAINLESS_CLEAN.get()
    );
    private final BlockPos controller = tower.getController();
    private final BlockPos input = controller.east();
    private final BlockPos energy = controller.west();
    private final BlockPos buffer = energy.west(3);
    private final PonderPowerLine line = new PonderPowerLine(buffer, energy);
    private final PonderGTRecipePanel oil = new PonderGTRecipePanel(
        GTRecipeTypes.DISTILLATION_RECIPES, GTCEu.id("distill_oil"), 20, 48
    );

    private DistillationTowerScenes(SFTSceneBuilder scene, SceneBuildingUtil util) {
        this.scene = scene;
        this.util = util;
    }

    @PonderScene(groups = DISTILLATION_TOWER, file = "ponder_gt_base", order = 1)
    public static void layers(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("hv_distillation_tower", "Distillation Tower Height and Fluid Outputs");
        scene.scaleSceneView(0.73f);
        scene.setSceneOffsetY(-2);
        scene.showBasePlate(9, 6);
        var demo = new DistillationTowerScenes(scene, util);
        demo.build();
        demo.extend();
        demo.distill();
        demo.troubleshoot();
        scene.markAsFinished();
    }

    private Selection layer(int offset) {
        var front = controller.above(offset);
        return util.select().fromTo(front.west(), front.east().south(2));
    }

    private void build() {
        var select = util.select();
        scene.focus(Vec3.atCenterOf(controller.south()), 1.7f);
        tower.placeBlocks(scene);
        scene.world().showSection(layer(0), Direction.DOWN);
        scene.idle(15);
        scene.overlay().showOutlineWithText(select.position(controller), 80)
            .text("Build a solid 3 by 3 base of clean stainless steel. Center the controller on the front edge.");
        scene.idle(90);
        placeMachine(scene, input, GTMachines.FLUID_IMPORT_HATCH[HV].getBlock(), Direction.NORTH);
        placeMachine(scene, energy, GTMachines.ENERGY_INPUT_HATCH[HV].getBlock(), Direction.WEST);
        placeMachine(scene, energy.south(), GTMachines.MAINTENANCE_HATCH.getBlock(), Direction.WEST);
        scene.overlay().showOutlineWithText(select.position(input), 95).colored(PonderPalette.INPUT)
            .text("Fit exactly one fluid input hatch in the base. Power and maintenance go here too.");
        scene.idle(105);

        scene.addKeyframe();
        scene.focus(Vec3.atCenterOf(controller.above()), 1.5f);
        scene.world().showSection(layer(1), Direction.DOWN);
        scene.idle(18);
        scene.overlay().showOutlineWithText(select.position(controller.south().above()), 85)
            .text("Leave the center of every intermediate layer empty. Only the base and roof are solid.");
        scene.idle(95);
        scene.world().showSection(layer(2), Direction.DOWN);
        scene.idle(15);
        var ports = select.fromTo(controller.above(), controller.above(2));
        tower.install(scene, ports, GTMachines.FLUID_EXPORT_HATCH[HV].getBlock());
        tower.form(scene);
        scene.overlay().showOutlineWithText(ports, 105).colored(PonderPalette.OUTPUT)
            .text(
                "This is the shortest tower: three layers. Fluid outputs start above the controller and include the roof."
            );
        scene.idle(115);
    }

    private void extend() {
        scene.addKeyframe();
        var select = util.select();
        tower.invalidate(scene);
        var extra = controller.above().east();
        placeMachine(scene, extra, GTMachines.FLUID_EXPORT_HATCH[HV].getBlock(), Direction.NORTH);
        scene.overlay().showOutlineWithText(select.fromTo(controller.above(), extra), 100)
            .colored(PonderPalette.RED)
            .text("Two outputs on the same layer prevent formation. Each layer can collect just one fluid.");
        scene.idle(110);
        var casing = GTBlocks.CASING_STAINLESS_CLEAN.get().defaultBlockState();
        scene.world().setBlock(extra, casing);
        scene.world().setBlock(controller.south().above(2), Blocks.AIR.defaultBlockState());
        scene.focus(Vec3.atCenterOf(controller.above(2)), 1.16f);
        scene
            .text(110, "Oil yields four fluids. To keep all four, build five layers: one base and four output levels.");
        for (int offset = 3; offset <= 4; offset++) {
            var floor = layer(offset);
            if (offset == 3) {
                floor = floor.substract(select.position(controller.south().above(offset)));
            }
            scene.world().setBlocks(floor, casing);
            placeMachine(
                scene, controller.above(offset), GTMachines.FLUID_EXPORT_HATCH[HV].getBlock(), Direction.NORTH
            );
            scene.world().showSection(floor, Direction.DOWN);
            scene.idle(28);
        }
        tower.form(scene);
        scene.idle(64);
        var outputs = select.fromTo(controller.above(), controller.above(4));
        scene.overlay().showOutlineWithText(outputs, 110).colored(PonderPalette.OUTPUT)
            .text(
                "The limit is 13 layers for 12 fluids. Hatches may be on different sides. Only their height matters."
            );
        scene.idle(120);
    }

    private void distill() {
        scene.addKeyframe();
        scene.resetFocus();
        placeMachine(scene, buffer, GTMachines.BATTERY_BUFFER_4[HV].getBlock(), Direction.EAST);
        var cables = line.connect(scene, util, TagPrefix.cableGtSingle, GTMaterials.Gold);
        scene.world().showSection(cables.add(util.select().position(buffer)), Direction.DOWN);
        scene.idle(20);
        tower.feed(scene, oil, FluidRecipeCapability.CAP, 0, input, Pointing.RIGHT, 65);
        scene.text(
            105,
            "Feed oil into the base. In JEI, read the fluid outputs from left to right, starting with the bottom row."
        );
        scene.idle(70);
        scene.world().setMachineWorking(controller, true);
        line.transmit(scene, oil.workTicks());
        scene.world().setMachineWorking(controller, false);
        scene.focus(Vec3.atCenterOf(controller.above(2)).add(0, 0.5, 0), 1.35f);
        fraction(1, "Layer 2 collects the first fluid: sulfuric heavy fuel.");
        fraction(2, "Layer 3 collects the second: sulfuric light fuel.");
        fraction(3, "Layer 4 collects the third: sulfuric naphtha.");
        fraction(4, "Move up one row in JEI. The fourth fluid, sulfuric gas, leaves through the roof on layer 5.");
    }

    private void fraction(int offset, String text) {
        int ticks = offset == 4 ? 95 : 60;
        scene.text(ticks, text);
        tower.showPort(
            scene, oil, IO.OUT, FluidRecipeCapability.CAP, offset - 1, controller.above(offset), Pointing.RIGHT, ticks
        );
        scene.idle(ticks + 12);
    }

    private void troubleshoot() {
        scene.addKeyframe();
        var missing = controller.above(2);
        tower.invalidate(scene);
        scene.world().setBlock(missing, GTBlocks.CASING_STAINLESS_CLEAN.get().defaultBlockState());
        tower.form(scene);
        scene.overlay().showOutlineWithText(util.select().position(missing), 110).colored(PonderPalette.RED)
            .text("Remove the hatch on layer 3 and the tower still forms, but the light fuel is lost.");
        scene.idle(120);
        tower.showPort(scene, oil, IO.OUT, FluidRecipeCapability.CAP, 2, missing.above(), Pointing.RIGHT, 85);
        scene.text(90, "Layer 4 still receives naphtha. Missing levels never shift the other outputs down.");
        scene.idle(100);
        tower.invalidate(scene);
        placeMachine(scene, missing, GTMachines.FLUID_EXPORT_HATCH[HV].getBlock(), Direction.NORTH);
        tower.form(scene);
        scene.overlay().showOutlineWithText(util.select().position(missing), 110).colored(PonderPalette.RED)
            .text("With voiding off, a full or incompatible hatch can stop the entire tower. Empty that hatch first.");
        scene.idle(120);
        scene.effects().indicateSuccess(missing);
        tower.showPort(scene, oil, IO.OUT, FluidRecipeCapability.CAP, 1, missing, Pointing.RIGHT, 65);
        scene.resetFocus();
        scene.idle(65);
    }
}
