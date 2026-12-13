package org.leodreamer.sftcore.integration.ponder.scene.gregtech.mv;

import org.leodreamer.sftcore.common.data.SFTBlocks;
import org.leodreamer.sftcore.common.data.machine.SFTMultiMachines;
import org.leodreamer.sftcore.common.machine.multiblock.CommonFactoryMachine;
import org.leodreamer.sftcore.integration.ponder.api.SFTSceneBuilder;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderScene;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderSceneScanned;
import org.leodreamer.sftcore.integration.ponder.api.annotation.WithPonderTags;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderGTRecipePanel;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderMultiblock;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderPowerLine;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.foundation.instruction.RotateSceneInstruction;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

import static com.gregtechceu.gtceu.api.GTValues.LV;
import static com.gregtechceu.gtceu.api.GTValues.MV;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.cableGtDouble;
import static com.gregtechceu.gtceu.common.data.GTMaterials.Tin;
import static org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderPowerLine.placeMachine;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup.COMMON_FACTORY;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderTag.GT_MACHINES;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@PonderSceneScanned
@WithPonderTags(GT_MACHINES)
public class CommonFactoryScenes {

    private final SFTSceneBuilder scene;
    private final SceneBuildingUtil util;
    private final PonderMultiblock factory;
    private final BlockPos controller;
    private final BlockPos coil;
    private final BlockPos input;
    private final BlockPos output;
    private final BlockPos energy;
    private final List<BlockPos> turbines = new ArrayList<>();
    private final List<PonderPowerLine> lines = new ArrayList<>();
    private final CommonFactoryPanel panel;

    private CommonFactoryScenes(SFTSceneBuilder scene, SceneBuildingUtil util) {
        this.scene = scene;
        this.util = util;
        factory = new PonderMultiblock(
            SFTMultiMachines.COMMON_FACTORY.get(), util.grid().at(4, 1, 3), Direction.NORTH,
            SFTBlocks.MULTI_FUNCTIONAL_CASING.get()
        );
        controller = factory.getController();
        coil = controller.south();
        input = controller.west();
        output = controller.east();
        energy = input.below();
        panel = new CommonFactoryPanel(controller);
    }

    @PonderScene(groups = COMMON_FACTORY, file = "ponder_gt_base", order = 1)
    public static void usage(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("common_factory", "Common Factory Efficiency and Parallel Processing");
        scene.scaleSceneView(0.68f);
        scene.setSceneOffsetY(-1);
        scene.showBasePlate(9, 5);
        var demo = new CommonFactoryScenes(scene, util);
        demo.introduce();
        demo.build();
        demo.selectMachine();
        demo.turnIron();
        demo.addEnergyHatch();
        demo.replaceCoil();
        scene.markAsFinished();
    }

    private void introduce() {
        var lathe = coil.below();
        var machine = util.select().position(lathe);
        placeMachine(scene, lathe, GTMachines.LATHE[LV].getBlock(), Direction.NORTH);
        scene.world().showSection(machine, Direction.DOWN);
        scene.idle(18);
        scene.focus(Vec3.atCenterOf(lathe), 1.7f);
        scene.text(105, "An LV lathe uses 16 EU/t to turn one iron ingot into a rod and two small piles of dust.");
        var recipe = rods(1, 80);
        recipe.show(scene, util.vector().topOf(lathe), 25);
        scene.idle(recipe.insertTicks());
        scene.world().setMachineWorking(lathe, true);
        scene.idle(recipe.workTicks());
        scene.world().setMachineWorking(lathe, false);
        scene.idle(35);
        scene.text(85, "Put that same lathe in a Common Factory to save energy and process several ingots at once.");
        scene.idle(95);
        scene.world().hideSection(machine, Direction.UP);
        scene.idle(20);
        scene.world().setBlock(lathe, Blocks.AIR.defaultBlockState());
    }

    private void build() {
        scene.addKeyframe();
        var select = util.select();
        var base = select.fromTo(input.below(), output.south(2).below());
        var middle = select.fromTo(input, output.south(2));
        var roof = select.fromTo(input.above(), output.south(2).above());
        scene.focus(Vec3.atCenterOf(coil), 1.5f);
        factory.placeBlocks(scene);
        scene.world().setBlock(coil, GTBlocks.COIL_CUPRONICKEL.getDefaultState());
        scene.world().showSection(base, Direction.DOWN);
        scene.idle(12);
        scene.world().showSection(select.position(coil), Direction.DOWN);
        scene.idle(18);
        scene.overlay().showOutlineWithText(select.position(coil), 85)
            .text("Build a 3 by 3 by 3 Common Factory around a single heating coil. Start with Cupronickel.");
        scene.idle(95);
        scene.world().showSection(middle.substract(select.position(coil)), Direction.DOWN);
        scene.idle(12);
        scene.world().showSection(roof, Direction.DOWN);
        scene.idle(18);
        scene.overlay().showOutlineWithText(select.position(controller), 85)
            .text("Center the controller on the front face. Keep at least 12 Multi-Functional Casings in the shell.");
        scene.idle(95);

        scene.addKeyframe();
        scene.rotateCameraY(25);
        factory.install(scene, select.position(input), GTMachines.ITEM_IMPORT_BUS[LV].getBlock());
        factory.install(scene, select.position(output), GTMachines.ITEM_EXPORT_BUS[LV].getBlock());
        scene.overlay().showOutline(PonderPalette.OUTPUT, output, select.position(output), 80);
        scene.overlay().showOutlineWithText(select.position(input), 80).colored(PonderPalette.INPUT)
            .text("Fit an input bus for ingredients and an output bus for products on either side of the controller.");
        scene.idle(90);
        factory.install(scene, select.position(input.above()), GTMachines.FLUID_IMPORT_HATCH[LV].getBlock());
        factory.install(scene, select.position(output.above()), GTMachines.FLUID_EXPORT_HATCH[LV].getBlock());
        scene.overlay().showOutlineWithText(select.position(input.above()).add(select.position(output.above())), 80)
            .text("Add an input hatch for fluid ingredients and an output hatch for fluid products.");
        scene.idle(90);
        factory.install(scene, select.position(controller.below()), GTMachines.MAINTENANCE_HATCH.getBlock());
        scene.rotateCameraY(-25);
        placeMachine(scene, energy, GTMachines.ENERGY_INPUT_HATCH[LV].getBlock(), Direction.WEST);
        scene.overlay().showOutlineWithText(select.fromTo(energy, controller.below()), 80)
            .text("Fit one maintenance hatch. Point an LV energy hatch outwards to connect the power cable.");
        scene.idle(35);
        factory.form(scene);
        scene.effects().indicateSuccess(controller);
        scene.idle(55);
        scene.resetFocus();
        connectHatch(energy);
        scene.idle(20);
    }

    private void selectMachine() {
        scene.addKeyframe();
        var face = util.vector().blockSurface(controller, Direction.NORTH);
        scene.focus(Vec3.atCenterOf(controller), 1.75f);
        scene.overlay().showControls(face, Pointing.DOWN, 45).rightClick();
        scene.text(65, "Right-click the controller. The bottom-right slot takes a single-block processing machine.");
        scene.idle(75);
        scene.mui(face, 270, panel);
        scene.idle(15);
        insert(GTMachines.LATHE[MV].asStack());
        scene.text(90, "An MV lathe will not run with a single LV energy hatch. The voltage tiers must match.")
            .colored(PonderPalette.RED);
        scene.idle(100);
        insert(GTMachines.LATHE[LV].asStack());
        scene.text(
            85, "An LV lathe matches. It stays in the controller while the buses handle the ingredients and products."
        )
            .colored(PonderPalette.GREEN);
        scene.idle(95);
        scene.text(80, "One lathe is enough. The coil sets the parallel limit, not the number of lathes in this slot.");
        scene.idle(90);
    }

    private void turnIron() {
        scene.addKeyframe();
        scene.resetFocus();
        scene.text(
            105,
            "Try the same single ingot. Before overclocking, the factory uses 90%% of the power for 80%% of the time."
        );
        process(1);
        scene.text(
            100,
            "Multiply the two factors: 0.9 × 0.8 = 0.72. That saves about 28%% of the energy per rod, even without parallel processing."
        )
            .colored(PonderPalette.GREEN);
        scene.idle(110);
    }

    private void insert(ItemStack machine) {
        scene.world().modifyBlockEntity(
            controller, CommonFactoryMachine.class,
            factory -> factory.getMachineInventory().setStackInSlot(0, machine.copy())
        );
    }

    private static PonderGTRecipePanel rods(int parallels, int ticks) {
        return new PonderGTRecipePanel(
            GTRecipeTypes.LATHE_RECIPES, GTCEu.id("lathe_iron_to_rod"), 20, ticks, parallels
        );
    }

    private void process(int parallels) {
        var recipe = rods(parallels, 64);
        recipe.show(scene, util.vector().topOf(controller), 30);
        scene.idle(recipe.insertTicks());
        scene.world().setMachineWorking(controller, true);
        setGenerating(true);
        transmit(recipe.workTicks());
        scene.world().setMachineWorking(controller, false);
        setGenerating(false);
        scene.overlay().showOutline(PonderPalette.OUTPUT, output, util.select().position(output), 30);
        scene.idle(40);
    }

    private void setGenerating(boolean working) {
        turbines.forEach(pos -> scene.world().setMachineWorking(pos, working));
    }

    private void transmit(int ticks) {
        PonderPowerLine
            .transmitTogether(scene, ticks, turbines.size() / lines.size(), lines.toArray(PonderPowerLine[]::new));
    }

    private void connectHatch(BlockPos hatch) {
        var turbine = hatch.west(3);
        var line = new PonderPowerLine(turbine, hatch);
        lines.add(line);
        addTurbine(turbine, Direction.EAST);
        scene.world().showSection(line.connect(scene, util, cableGtDouble, Tin), Direction.DOWN);
    }

    private void branch(BlockPos hatch, Direction side) {
        var junction = hatch.west(2);
        addTurbine(junction.relative(side), side.getOpposite());
        PonderPowerLine.branch(scene, junction, side);
    }

    private void addTurbine(BlockPos pos, Direction facing) {
        turbines.add(pos);
        placeMachine(scene, pos, GTMachines.STEAM_TURBINE[LV].getBlock(), facing);
        scene.world().showSection(util.select().position(pos), Direction.DOWN);
    }

    private void addEnergyHatch() {
        scene.addKeyframe();
        var second = energy.south();
        scene.rotateCameraY(-45);
        scene.focus(Vec3.atCenterOf(second.west()).add(0, 0.5, 0), 1.35f);
        factory.invalidate(scene);
        placeMachine(scene, second, GTMachines.ENERGY_INPUT_HATCH[LV].getBlock(), Direction.WEST);
        factory.form(scene);
        scene.overlay().showOutlineWithText(util.select().fromTo(energy, second), 95)
            .text("Each LV energy hatch accepts 2 A. Together they accept 4 A of LV, enough to unlock MV recipes.");
        scene.idle(105);
        connectHatch(second);
        branch(energy, Direction.NORTH);
        branch(second, Direction.SOUTH);
        scene.idle(20);
        scene.text(105, "Use four LV turbines, two per hatch. Each 2x Tin Cable carries up to 2 A.");
        setGenerating(true);
        transmit(115);
        scene.text(
            90, "After two cable blocks, each packet delivers 30 EU. All four turbines can supply 120 EU/t here."
        );
        transmit(100);
        setGenerating(false);
        scene.rotateCameraY(45);
        scene.focus(Vec3.atCenterOf(controller), 1.65f);
        scene.text(85, "The LV lathe is now one tier too low. Use an MV lathe, but keep the supply at LV.")
            .colored(PonderPalette.RED);
        scene.mui(util.vector().blockSurface(controller, Direction.NORTH), 135, panel);
        scene.idle(60);
        insert(GTMachines.LATHE[MV].asStack());
        scene.idle(85);
        scene.resetFocus();
        scene.text(
            105, "With enough iron, the Cupronickel coil lets one MV lathe process four ingots in the factory at once."
        );
        process(4);
    }

    private void replaceCoil() {
        scene.addKeyframe();
        var lid = util.select().position(coil.above());
        factory.invalidate(scene);
        scene.world().hideSection(lid, Direction.UP);
        scene.idle(18);
        scene.addInstruction(new RotateSceneInstruction(-45, 0, true));
        scene.focus(Vec3.atCenterOf(coil), 1.6f);
        scene.idle(15);
        scene.overlay().showOutlineWithText(util.select().position(coil), 85)
            .text("To increase throughput again, upgrade just the central coil. Keep the same lathe and power supply.");
        scene.idle(95);
        scene.world().setBlock(coil, GTBlocks.COIL_KANTHAL.getDefaultState());
        scene.effects().indicateSuccess(coil);
        scene.text(
            85, "Each coil tier adds 4. Kanthal raises the limit to 8 without changing the required machine tier."
        );
        scene.idle(95);
        scene.addInstruction(new RotateSceneInstruction(45, 0, true));
        scene.resetFocus();
        scene.world().showSection(lid, Direction.DOWN);
        scene.idle(20);
        factory.form(scene);
        scene.effects().indicateSuccess(controller);
        scene.text(
            95,
            "Check the idle controller for the new limit. Power, ingredients and output space determine actual throughput."
        );
        scene.mui(util.vector().blockSurface(controller, Direction.NORTH), 95, panel);
        scene.idle(110);
        scene.text(
            105,
            "Eight ingots now take as long as four did. The factory produces eight rods and sixteen small piles of dust."
        );
        process(8);
        scene.text(
            115,
            "A standalone MV lathe overclocks one ingot at a time. At eight parallels the factory makes about five times as many rods per second."
        )
            .colored(PonderPalette.GREEN);
        scene.idle(125);
    }
}
