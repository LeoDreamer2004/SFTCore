package org.leodreamer.sftcore.integration.ponder.scene.gregtech.lv;

import org.leodreamer.sftcore.common.data.machine.SFTPartMachines;
import org.leodreamer.sftcore.integration.ponder.api.SFTSceneBuilder;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderScene;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderSceneScanned;
import org.leodreamer.sftcore.integration.ponder.api.annotation.WithPonderTags;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderCoilGlow;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderGTRecipePanel;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderMultiblock;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderPipeFlow;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderPowerLine;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.gregtechceu.gtceu.common.data.machines.GTMultiMachines;
import com.gregtechceu.gtceu.common.item.behavior.IntCircuitBehaviour;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;

import com.google.common.collect.Iterables;
import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.createmod.ponder.foundation.instruction.RotateSceneInstruction;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

import static com.gregtechceu.gtceu.api.GTValues.HV;
import static com.gregtechceu.gtceu.api.GTValues.LV;
import static com.gregtechceu.gtceu.api.block.property.GTBlockStateProperties.ACTIVE;
import static org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderPowerLine.placeMachine;
import static org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderPowerLine.transmitTogether;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup.ELECTRIC_BLAST_FURNACE;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderTag.GT_MACHINES;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@PonderSceneScanned
@WithPonderTags(GT_MACHINES)
public class ElectricBlastFurnaceScenes {

    private static final BlockPos FRONT = new BlockPos(3, 1, 2);
    private static final BlockPos CENTER = FRONT.south();

    private static PonderMultiblock furnace(SFTSceneBuilder scene, BlockPos controller, int size) {
        scene.scaleSceneView(size == 7 ? 0.82f : 0.68f);
        scene.setSceneOffsetY(-1);
        scene.showBasePlate(size, 5);
        return new BlastFurnaceKit().at(controller);
    }

    private static Selection ring(SceneBuildingUtil util, BlockPos center) {
        return util.select().fromTo(center.north().west(), center.south().east())
            .substract(util.select().position(center));
    }

    @PonderScene(groups = ELECTRIC_BLAST_FURNACE, file = "ponder_gt_base", order = 1)
    public static void structure(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("ebf_structure", "Building the Electric Blast Furnace");
        var furnace = furnace(scene, FRONT, 7);
        var select = util.select();
        furnace.placeBlocks(scene);
        scene.world().showSection(select.position(FRONT), Direction.DOWN);
        scene.idle(15);
        scene.text(75, "The controller sits in the middle of the front edge of the 3 by 3 base.")
            .pointAt(Vec3.atCenterOf(FRONT));
        scene.idle(40);
        scene.world().showSection(
            select.fromTo(FRONT.west(), FRONT.east().south(2))
                .substract(select.position(FRONT)),
            Direction.DOWN
        );
        scene.idle(45);

        scene.addKeyframe();
        scene.rotateCameraY(25);
        scene.focus(Vec3.atCenterOf(FRONT), 1.65f);
        var input = select.position(FRONT.west());
        var output = select.position(FRONT.east());
        scene.overlay().showOutline(PonderPalette.OUTPUT, output, output, 85);
        scene.overlay().showOutlineWithText(input, 85).colored(PonderPalette.INPUT)
            .text("The input bus holds dust and the circuit setting. Finished ingots go to the output bus.");
        scene.idle(95);
        scene.rotateCameraY(-55);
        scene.focus(Vec3.atCenterOf(CENTER.west()), 1.6f);
        scene.overlay().showOutlineWithText(select.position(CENTER.west()), 70)
            .text("Use the maintenance hatch to repair faults. Leave its front accessible.");
        scene.idle(80);
        scene.rotateCameraY(130);
        scene.focus(Vec3.atCenterOf(CENTER.east()), 1.6f);
        scene.idle(15);
        scene.overlay().showOutlineWithText(select.position(CENTER.east()), 85)
            .text(
                "An input hatch supplies fluids such as nitrogen. Add an output hatch for recipes that produce fluids."
            );
        scene.idle(95);
        scene.overlay().showControls(Vec3.atCenterOf(CENTER.east()), Pointing.DOWN, 65)
            .withItem(SFTPartMachines.DUAL_IMPORT_HATCH[LV].asStack());
        scene.text(75, "Short on casing space? A dual input hatch accepts both items and fluids in a single block.");
        scene.idle(85);
        scene.rotateCameraY(90);
        scene.focus(Vec3.atCenterOf(CENTER.south()), 1.55f);
        var energy = select.position(CENTER.south().west()).add(select.position(CENTER.south().east()));
        scene.overlay().showOutlineWithText(energy, 75).colored(PonderPalette.INPUT)
            .text("These two energy hatches receive power. Connect cables to their exposed faces.");
        scene.idle(85);

        scene.addKeyframe();
        scene.resetFocus();
        scene.rotateCameraY(170);
        scene.idle(40);
        var lower = ring(util, CENTER.above());
        var upper = ring(util, CENTER.above(2));
        scene.world().showSection(lower, Direction.DOWN);
        scene.idle(15);
        scene.overlay().showOutlineWithText(lower, 80)
            .text("Build a ring of eight Cupronickel Coils. Leave the center empty.");
        scene.idle(90);
        scene.world().showSection(upper, Direction.DOWN);
        scene.idle(20);
        scene.overlay().showOutlineWithText(select.fromTo(CENTER.above(), CENTER.above(2)), 75)
            .text("Repeat the ring one layer higher. All sixteen coils must be the same type.");
        scene.idle(85);

        scene.addKeyframe();
        var roof = CENTER.above(3);
        scene.world().showSection(ring(util, roof), Direction.DOWN);
        scene.idle(20);
        scene.overlay().showOutlineWithText(ring(util, roof).add(select.fromTo(CENTER, CENTER.south())), 90)
            .text("Keep at least nine Heatproof Machine Casings across the base and roof. This layout uses ten.");
        scene.idle(100);
        scene.world().showSection(select.position(roof), Direction.DOWN);
        scene.idle(20);
        scene.overlay().showOutlineWithText(select.position(roof), 85)
            .text("The muffler goes in the center of the roof. Face it upwards and keep its exhaust clear.");
        furnace.form(scene);
        scene.effects().emitParticles(
            Vec3.atCenterOf(roof).add(0, 0.55, 0),
            scene.effects().simpleParticleEmitter(ParticleTypes.SMOKE, new Vec3(0, 0.06, 0)), 1, 30
        );
        scene.idle(95);
        scene.effects().indicateSuccess(FRONT);
        scene.text(75, "The hatches now match the casing. Next, supply enough power for aluminium.")
            .colored(PonderPalette.GREEN).pointAt(Vec3.atCenterOf(FRONT));
        scene.idle(85);
        scene.markAsFinished();
    }

    @PonderScene(groups = ELECTRIC_BLAST_FURNACE, file = "ponder_gt_base", order = 2)
    public static void firstAluminium(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("ebf_aluminium", "Powering the First Aluminium Smelt");
        var controller = new BlockPos(4, 1, 2);
        var furnace = furnace(scene, controller, 9);
        var select = util.select();
        var rear = controller.south(2);
        var left = rear.west();
        var right = rear.east();
        var bus = controller.west();
        var panel = new PonderGTRecipePanel(GTRecipeTypes.BLAST_RECIPES, GTCEu.id("blast_aluminium"));
        furnace.placeBlocks(scene);
        scene.world().setBlock(right, GTBlocks.CASING_INVAR_HEATPROOF.getDefaultState());
        furnace.form(scene);
        scene.world().showSection(select.fromTo(controller.west(), right.above(3)), Direction.DOWN);
        scene.idle(25);
        scene.focus(Vec3.atCenterOf(controller).add(0, 0.6, 0), 1.65f);
        furnace.feed(scene, panel, ItemRecipeCapability.CAP, 0, bus, Pointing.DOWN, 55);
        scene.text(75, "Aluminium dust needs 1,700 K and 120 EU/t. The Cupronickel Coils already reach 1,800 K.");
        scene.idle(85);
        scene.overlay().showControls(util.vector().blockSurface(bus, Direction.NORTH), Pointing.DOWN, 70)
            .withItem(IntCircuitBehaviour.stack(1));
        scene.text(85, "Set the input bus circuit to 1 for the gas-free recipe. Circuit 2 needs a bucket of nitrogen.");
        scene.idle(95);

        scene.addKeyframe();
        scene.rotateCameraY(180);
        scene.focus(Vec3.atCenterOf(rear).add(0, 0.5, 0), 1.65f);
        scene.idle(25);
        scene.overlay().showOutlineWithText(select.position(left), 85).colored(PonderPalette.RED)
            .text("One LV energy hatch accepts up to 2 A at 32 V. The furnace can only run LV recipes.");
        scene.idle(95);
        furnace.invalidate(scene);
        placeMachine(scene, right, GTMachines.ENERGY_INPUT_HATCH[LV].getBlock(), Direction.SOUTH);
        furnace.form(scene);
        scene.effects().indicateSuccess(right);
        var hatches = select.position(left).add(select.position(right));
        scene.overlay().showOutlineWithText(hatches, 95).colored(PonderPalette.GREEN)
            .text("Two hatches at the highest installed tier raise the recipe tier by one. Two LV hatches unlock MV.");
        scene.idle(105);
        scene.text(90, "Each takes 2 A. Together: 4 A at 32 V = 128 EU/t, the power of 1 A at MV.");
        scene.idle(100);
        scene.overlay().showOutlineWithText(hatches, 85).colored(PonderPalette.RED)
            .text("Only the furnace tier changed. Never feed 128 V directly into either LV hatch!");
        scene.idle(95);

        scene.addKeyframe();
        scene.focus(Vec3.atCenterOf(rear.south()).add(0, 0.6, 0), 1.14f);
        var west = supply(scene, util, left);
        var east = supply(scene, util, right);
        scene.idle(20);
        scene.text(85, "Each LV steam turbine supplies 1 A. Two turbines only produce 64 EU/t before losses.");
        transmitTogether(scene, 95, 1, west, east);
        var cables = select.fromTo(left.south(), left.south(2)).add(select.fromTo(right.south(), right.south(2)));
        scene.overlay().showOutlineWithText(cables, 85).colored(PonderPalette.RED)
            .text("Each packet crosses two 2x Tin Cables. Only 30 EU per packet arrives: 60 EU/t in total.");
        transmitTogether(scene, 95, 1, west, east);
        scene.rotateCameraY(-180);
        scene.focus(Vec3.atCenterOf(controller).add(0, 0.6, 0), 1.6f);
        scene.idle(20);
        scene.text(
            80, "The buffer can start the smelt, but it loses 60 EU every tick. The furnace stalls when it runs low."
        );
        runFurnace(scene, util, controller, 35);
        PonderPowerLine.stall(scene, controller);
        scene.idle(55);

        scene.addKeyframe();
        scene.rotateCameraY(180);
        scene.focus(Vec3.atCenterOf(rear.south()).add(0, 0.6, 0), 1.14f);
        scene.idle(20);
        addTurbine(scene, util, left, Direction.WEST);
        addTurbine(scene, util, right, Direction.EAST);
        scene.idle(20);
        scene.text(
            90, "Run four LV turbines at full output, two per hatch. Each 2x Tin Cable now carries its full 2 A."
        );
        transmitTogether(scene, 100, 2, west, east);
        scene.overlay().showOutlineWithText(hatches, 85).colored(PonderPalette.GREEN)
            .text("Four packets of 30 EU deliver exactly 120 EU/t. Another lossy segment would leave us short.");
        transmitTogether(scene, 95, 2, west, east);

        scene.addKeyframe();
        scene.rotateCameraY(-180);
        scene.focus(Vec3.atCenterOf(controller).add(0, 0.6, 0), 1.55f);
        scene.idle(25);
        smelt(scene, util, controller, panel, west, east);
        var output = controller.east();
        scene.overlay().showControls(util.vector().blockSurface(output, Direction.NORTH), Pointing.DOWN, 65)
            .withItem(ChemicalHelper.get(TagPrefix.ingot, GTMaterials.Aluminium));
        scene.effects().indicateSuccess(output);
        scene.text(75, "Collect the first aluminium ingot from the output bus. The circuit stays in the input bus.");
        scene.idle(85);
        scene.markAsFinished();
    }

    private static PonderPowerLine supply(SFTSceneBuilder scene, SceneBuildingUtil util, BlockPos hatch) {
        var turbine = hatch.south(3);
        placeMachine(scene, turbine, GTMachines.STEAM_TURBINE[LV].getBlock(), Direction.NORTH);
        var line = new PonderPowerLine(turbine, hatch);
        var cables = line.connect(scene, util, TagPrefix.cableGtDouble, GTMaterials.Tin);
        scene.world().showSection(cables.add(util.select().position(turbine)), Direction.DOWN);
        scene.world().setMachineWorking(turbine, true);
        return line;
    }

    private static void addTurbine(SFTSceneBuilder scene, SceneBuildingUtil util, BlockPos hatch, Direction side) {
        var junction = hatch.south(2);
        var turbine = junction.relative(side);
        placeMachine(scene, turbine, GTMachines.STEAM_TURBINE[LV].getBlock(), side.getOpposite());
        PonderPowerLine.branch(scene, junction, side);
        scene.world().showSection(util.select().position(turbine), Direction.DOWN);
        scene.world().setMachineWorking(turbine, true);
    }

    @PonderScene(groups = ELECTRIC_BLAST_FURNACE, file = "ponder_gt_base", order = 3)
    public static void coilTemperature(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("ebf_temperature", "Coil Temperature and Recipe Voltage");
        var furnace = furnace(scene, FRONT, 7);
        var select = util.select();
        var coils = coils(util, FRONT);
        var bus = FRONT.west();
        var face = util.vector().blockSurface(bus, Direction.NORTH);
        furnace.placeController(scene, util);
        furnace.build(scene, util, 8);
        furnace.form(scene);
        scene.idle(15);
        scene.overlay().showOutlineWithText(coils, 85)
            .text("These Cupronickel Coils reach 1,800 K. The two LV energy hatches allow MV recipes.");
        scene.idle(95);
        scene.overlay().showControls(face, Pointing.DOWN, 70)
            .withItem(ChemicalHelper.get(TagPrefix.dust, GTMaterials.Aluminium));
        scene.text(80, "Aluminium needs MV and 1,700 K. Both requirements are met.").colored(PonderPalette.GREEN);
        scene.idle(90);

        scene.addKeyframe();
        scene.overlay().showControls(face, Pointing.DOWN, 70)
            .withItem(ChemicalHelper.get(TagPrefix.dust, GTMaterials.BlackBronze));
        scene.text(
            90, "Black bronze also needs MV, but requires 2,000 K. More generators cannot make up the missing 200 K."
        )
            .colored(PonderPalette.RED);
        scene.idle(100);
        furnace.invalidate(scene);
        scene.world().setBlocks(ring(util, CENTER.above()), GTBlocks.COIL_KANTHAL.getDefaultState());
        scene.overlay().showOutlineWithText(ring(util, CENTER.above(2)), 80).colored(PonderPalette.RED)
            .text("Changing only one ring mixes two coil types. The structure cannot form.");
        scene.idle(90);
        scene.world().setBlocks(ring(util, CENTER.above(2)), GTBlocks.COIL_KANTHAL.getDefaultState());
        furnace.form(scene);
        scene.effects().indicateSuccess(FRONT);
        scene.overlay().showOutlineWithText(coils, 85).colored(PonderPalette.GREEN)
            .text("With both rings replaced, Kanthal Coils reach 2,700 K. The same MV supply now suffices.");
        scene.idle(95);

        scene.addKeyframe();
        scene.rotateCameraY(180);
        scene.focus(Vec3.atCenterOf(CENTER.south()).add(0, 0.65, 0), 1.5f);
        scene.idle(20);
        var west = CENTER.south().west();
        var east = CENTER.south().east();
        var hatches = select.position(west).add(select.position(east));
        scene.overlay().showOutlineWithText(hatches, 90)
            .text("MV adds no heat. Each furnace tier above MV adds 100 K to the coil temperature.");
        scene.idle(100);
        scene.text(85, "At HV these coils would reach 2,800 K. Hotter coils alone never raise the voltage tier.");
        scene.idle(95);
        scene.rotateCameraY(-180);
        scene.resetFocus();
        scene.idle(20);
        scene.text(85, "Check the recipe tier, coil temperature and sustained power separately.")
            .colored(PonderPalette.GREEN);
        scene.idle(95);
        scene.markAsFinished();
    }

    @PonderScene(groups = ELECTRIC_BLAST_FURNACE, file = "ponder_gt_base", order = 4)
    public static void sharedCoils(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("ebf_shared", "Sharing Coils Between Electric Blast Furnaces");
        scene.scaleSceneView(0.68f);
        scene.setSceneOffsetY(-1);
        scene.showBasePlate(9, 6);
        var center = util.grid().at(4, 1, 4);
        var select = util.select();
        var front = center.north(2);
        var rear = center.south(2);
        var base = select.fromTo(front.west(2), rear.east(2));
        var roof = select.fromTo(front.west(2).above(3), rear.east(2).above(3));
        var casing = GTBlocks.CASING_INVAR_HEATPROOF.getDefaultState();
        scene.world().setBlocks(base, casing);
        scene.world().setBlocks(roof, casing);
        installPair(scene, front, Direction.NORTH);
        installPair(scene, rear, Direction.SOUTH);

        var first = coils(util, front.west());
        var extra = coils(util, front.east()).substract(first);
        var pair = first.copy().add(extra);
        var lower = sharedLayer(util, center.above());
        var upper = sharedLayer(util, center.above(2));
        var all = lower.copy().add(upper);
        scene.world().setBlocks(all, GTBlocks.COIL_CUPRONICKEL.getDefaultState());

        scene.focus(Vec3.atCenterOf(center.north().above()), 1.3f);
        var firstBase = select.fromTo(front.west(2), center);
        scene.world().showSection(firstBase, Direction.DOWN);
        scene.idle(12);
        scene.world().showSection(first, Direction.DOWN);
        scene.idle(20);
        showCoilCount(
            scene, first, front.above(), "One furnace needs two rings of 8 coils. Leave the center of each ring empty."
        );

        scene.addKeyframe();
        scene.world().showSection(select.fromTo(front.east(), center.east(2)), Direction.DOWN);
        scene.idle(15);
        var wall = select.fromTo(front.above(), center.above(2));
        scene.overlay().showOutlineWithText(wall, 85).colored(PonderPalette.GREEN)
            .text("Place the second controller two blocks over. Both furnaces can use these 6 coils.");
        scene.idle(95);
        scene.world().showSection(extra, Direction.DOWN);
        scene.idle(18);
        scene.overlay().showOutline(PonderPalette.INPUT, extra, extra, 80);
        showCoilCount(
            scene, pair, front.east(2).above(), "Add just 5 coils per layer. The pair needs 26 coils instead of 32."
        );

        scene.addKeyframe();
        var frontRoof = select.fromTo(front.west(2).above(3), center.east(2).above(3));
        scene.world().showSection(frontRoof, Direction.DOWN);
        scene.idle(18);
        formPair(scene, front);
        scene.focus(Vec3.atCenterOf(front).add(0, 0.6, 0), 1.55f);
        scene.overlay().showOutlineWithText(select.position(front), 80).colored(PonderPalette.INPUT)
            .text(
                "An input bus between the controllers supplies both furnaces. Each still consumes its own ingredients."
            );
        scene.idle(90);
        var dust = ChemicalHelper.get(TagPrefix.dust, GTMaterials.Aluminium);
        scene.overlay().showControls(util.vector().blockSurface(front, Direction.NORTH), Pointing.DOWN, 55)
            .showing(SFTSceneBuilder.countedItem(dust.copyWithCount(2)));
        scene.text(90, "With circuit 1, supply two aluminium dust so each furnace can take one.");
        scene.idle(65);
        for (var controller : List.of(front.west(), front.east())) {
            new PonderPipeFlow(List.of(Vec3.atCenterOf(front), Vec3.atCenterOf(controller)), 16).send(scene, dust);
        }
        scene.idle(35);

        scene.addKeyframe();
        scene.resetFocus();
        scene.world().hideSection(frontRoof, Direction.UP);
        scene.idle(18);
        scene.world().hideSection(pair.copy().substract(lower), Direction.UP);
        // Look straight down so the four cavities and the common center are all visible.
        scene.addInstruction(new RotateSceneInstruction(-55, 35, true));
        scene.idle(40);
        scene.world().showSection(select.fromTo(center.south().west(2), rear.east(2)), Direction.DOWN);
        scene.idle(15);
        scene.overlay().showOutlineWithText(select.fromTo(center.west(2).above(), center.east(2).above()), 85)
            .colored(PonderPalette.GREEN)
            .text("Put another pair back to back with the first. Each layer reuses this row of 5 coils.");
        scene.idle(95);
        scene.world().showSection(lower.copy().substract(pair), Direction.DOWN);
        scene.idle(18);
        scene.overlay().showOutline(PonderPalette.GREEN, center, select.position(center.above()), 80);
        var counter = center.east(3).above();
        showCoilCount(
            scene, lower, counter, "Leave 4 holes in a 5 by 5 layer. All four furnaces share the center coil."
        );
        scene.addInstruction(new RotateSceneInstruction(55, 145, true));
        scene.idle(40);
        scene.world().showSection(upper, Direction.DOWN);
        scene.idle(18);
        showCoilCount(
            scene, all, rear.west(2).above(),
            "Two layers of 21 make 42 coils. That saves 22 compared with four separate furnaces."
        );

        scene.addKeyframe();
        scene.world().showSection(roof, Direction.DOWN);
        scene.idle(18);
        formPair(scene, rear);
        scene.text(90, "Use the same coil type throughout. Give each furnace its own maintenance hatch and muffler.");
        scene.rotateCameraY(180);
        scene.idle(105);
        scene.markAsFinished();
    }

    private static Selection sharedLayer(SceneBuildingUtil util, BlockPos center) {
        return ring(util, center.north().west()).add(ring(util, center.north().east()))
            .add(ring(util, center.south().west())).add(ring(util, center.south().east()));
    }

    private static void showCoilCount(SFTSceneBuilder scene, Selection coils, BlockPos anchor, String text) {
        var stack = GTBlocks.COIL_CUPRONICKEL.asStack(Iterables.size(coils));
        scene.overlay().showControls(Vec3.atCenterOf(anchor), Pointing.RIGHT, 75)
            .showing(SFTSceneBuilder.countedItem(stack));
        scene.text(85, text);
        scene.idle(95);
    }

    private static void installPair(SFTSceneBuilder scene, BlockPos bus, Direction front) {
        placeMachine(scene, bus, GTMachines.ITEM_IMPORT_BUS[LV].getBlock(), front);
        for (var side : List.of(Direction.WEST, Direction.EAST)) {
            var controller = bus.relative(side);
            var output = controller.relative(side);
            var center = controller.relative(front.getOpposite());
            placeMachine(scene, controller, GTMultiMachines.ELECTRIC_BLAST_FURNACE.getBlock(), front);
            placeMachine(scene, output, GTMachines.ITEM_EXPORT_BUS[LV].getBlock(), front);
            placeMachine(scene, center.relative(side), GTMachines.MAINTENANCE_HATCH.getBlock(), side);
            placeMachine(scene, center.above(3), GTMachines.MUFFLER_HATCH[LV].getBlock(), Direction.UP);
            placeMachine(scene, controller.above(3), GTMachines.ENERGY_INPUT_HATCH[LV].getBlock(), front);
            placeMachine(scene, output.above(3), GTMachines.ENERGY_INPUT_HATCH[LV].getBlock(), front);
        }
    }

    private static void formPair(SFTSceneBuilder scene, BlockPos bus) {
        for (var controller : List.of(bus.west(), bus.east())) {
            PonderMultiblock.form(scene, controller);
            scene.effects().indicateSuccess(controller);
        }
    }

    @PonderScene(groups = ELECTRIC_BLAST_FURNACE, file = "ponder_gt_base", order = 5)
    public static void voltageBonus(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("ebf_voltage_bonus", "Smelting Titanium with Cupronickel Coils");
        var furnace = furnace(scene, FRONT, 7);
        var rear = CENTER.south();
        var select = util.select();
        var coils = coils(util, FRONT);
        var titanium = new PonderGTRecipePanel(GTRecipeTypes.BLAST_RECIPES, GTCEu.id("blast_titanium"));
        prepareHV(scene, util, furnace);
        furnace.feed(scene, titanium, ItemRecipeCapability.CAP, 0, FRONT.west(), Pointing.DOWN, 70);
        scene.text(90, "Titanium dust requires HV and 1,941 K. Keep both rings of 1,800 K Cupronickel Coils in place.");
        scene.idle(100);

        scene.addKeyframe();
        scene.rotateCameraY(180);
        scene.focus(Vec3.atCenterOf(rear).add(0, 0.6, 0), 1.6f);
        scene.idle(20);
        scene.overlay().showOutlineWithText(select.position(rear.west()), 85).colored(PonderPalette.RED)
            .text("One HV hatch gives 100 K extra. At 1,900 K the voltage is sufficient, but we are 41 K short.");
        scene.idle(95);
        furnace.invalidate(scene);
        placeMachine(scene, rear.east(), GTMachines.ENERGY_INPUT_HATCH[HV].getBlock(), Direction.SOUTH);
        furnace.form(scene);
        scene.effects().indicateSuccess(rear.east());
        scene.overlay().showOutlineWithText(select.position(rear.west()).add(select.position(rear.east())), 85)
            .colored(PonderPalette.GREEN)
            .text("Two HV hatches raise the furnace to EV. The heat bonus is now 200 K instead of 100 K.");
        scene.idle(95);
        scene.rotateCameraY(-180);
        scene.resetFocus();
        scene.idle(25);
        scene.overlay().showOutlineWithText(coils, 90).colored(PonderPalette.GREEN)
            .text("1,800 K + 200 K = 2,000 K. That is enough for titanium and even black bronze without Kanthal.");
        scene.idle(100);
        scene.text(85, "Supply enough power for the selected overclock. The extra heat does not supply energy.");
        smelt(scene, util, FRONT, titanium);
        scene.effects().indicateSuccess(FRONT.east());
        scene.idle(20);
        scene.markAsFinished();
    }

    @PonderScene(groups = ELECTRIC_BLAST_FURNACE, file = "ponder_gt_base", order = 6)
    public static void coilEfficiency(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("ebf_efficiency", "Coil Upgrades and Perfect Overclocking");
        var furnace = furnace(scene, FRONT, 7);
        var coils = coils(util, FRONT);
        prepareHV(scene, util, furnace);
        scene.text(90, "Keep one HV hatch and the same 1,700 K aluminium recipe. Only the coil material will change.");
        scene.idle(100);
        scene.overlay().showOutlineWithText(coils, 85)
            .text("Cupronickel reaches 1,900 K. The extra 200 K is not enough for a discount.");
        scene.idle(95);
        var normal = new PonderGTRecipePanel(GTRecipeTypes.BLAST_RECIPES, GTCEu.id("blast_aluminium"), 20, 96);
        scene.text(105, "A normal MV to HV overclock takes 4 times the power and halves the processing time.");
        smelt(scene, util, FRONT, normal);

        scene.addKeyframe();
        furnace.invalidate(scene);
        scene.world().setBlocks(coils, GTBlocks.COIL_KANTHAL.getDefaultState());
        furnace.form(scene);
        scene.overlay().showOutlineWithText(coils, 90)
            .text("Kanthal reaches 2,800 K. Each full 900 K above this recipe's requirement multiplies EU/t by 0.95.");
        scene.idle(100);
        scene.text(
            105, "With 1,100 K to spare, consumption drops from 480 to 456 EU/t. The processing time is unchanged."
        );
        smelt(scene, util, FRONT, normal);

        scene.addKeyframe();
        furnace.invalidate(scene);
        scene.world().setBlocks(coils, GTBlocks.COIL_NICHROME.getDefaultState());
        furnace.form(scene);
        scene.overlay().showOutlineWithText(coils, 95).colored(PonderPalette.GREEN)
            .text(
                "Nichrome reaches 3,700 K. A 2,000 K surplus gives two stacking discounts and one perfect overclock."
            );
        scene.idle(105);
        var perfect = new PonderGTRecipePanel(GTRecipeTypes.BLAST_RECIPES, GTCEu.id("blast_aluminium"), 20, 48);
        scene.text(90, "Watch the progress bar: a perfect overclock quarters the original time instead of halving it.");
        smelt(scene, util, FRONT, perfect);
        scene.text(
            100,
            "Every 1,800 K of surplus converts one available overclock to a perfect one. Voltage still limits the count."
        );
        scene.idle(110);
        scene.markAsFinished();
    }

    private static void prepareHV(SFTSceneBuilder scene, SceneBuildingUtil util, PonderMultiblock furnace) {
        var rear = CENTER.south();
        furnace.placeBlocks(scene);
        placeMachine(scene, rear.west(), GTMachines.ENERGY_INPUT_HATCH[HV].getBlock(), Direction.SOUTH);
        scene.world().setBlock(rear.east(), GTBlocks.CASING_INVAR_HEATPROOF.getDefaultState());
        furnace.form(scene);
        scene.world().showSection(util.select().fromTo(FRONT.west(), rear.east().above(3)), Direction.DOWN);
        scene.idle(25);
    }

    private static Selection coils(SceneBuildingUtil util, BlockPos controller) {
        var center = controller.south();
        return ring(util, center.above()).add(ring(util, center.above(2)));
    }

    private static void runFurnace(
        SFTSceneBuilder scene, SceneBuildingUtil util, BlockPos controller, int ticks, PonderPowerLine... lines
    ) {
        var coils = coils(util, controller);
        scene.world().setMachineWorking(controller, true);
        scene.world().modifyBlocks(coils, state -> state.setValue(ACTIVE, true));
        scene.addInstruction(ponder -> ponder.addElement(new PonderCoilGlow(coils, ticks)));
        transmitTogether(scene, ticks, 2, lines);
        scene.world().modifyBlocks(coils, state -> state.setValue(ACTIVE, false));
        scene.world().setMachineWorking(controller, false);
    }

    private static void smelt(
        SFTSceneBuilder scene, SceneBuildingUtil util, BlockPos controller, PonderGTRecipePanel panel,
        PonderPowerLine... lines
    ) {
        panel.show(scene, Vec3.atBottomCenterOf(controller.above()), 30);
        scene.idle(panel.insertTicks());
        runFurnace(scene, util, controller, panel.workTicks(), lines);
        scene.idle(40);
    }
}
