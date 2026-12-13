package org.leodreamer.sftcore.integration.ponder.scene.gregtech.zpm;

import org.leodreamer.sftcore.common.data.machine.SFTPartMachines;
import org.leodreamer.sftcore.integration.ponder.api.SFTSceneBuilder;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderScene;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderSceneScanned;
import org.leodreamer.sftcore.integration.ponder.api.annotation.WithPonderTags;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderGTRecipePanel;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderMultiblock;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderPipeNetwork;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.api.machine.property.GTMachineModelProperties;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.gregtechceu.gtceu.common.data.machines.GTResearchMachines;
import com.gregtechceu.gtceu.common.machine.multiblock.electric.research.HPCAMachine;
import com.gregtechceu.gtceu.common.machine.multiblock.part.ObjectHolderMachine;
import com.gregtechceu.gtceu.common.pipelike.optical.OpticalPipeType;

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

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

import static org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderPowerLine.placeMachine;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup.HPCA;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup.RESEARCH_STATION;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderTag.GT_MACHINES;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@PonderSceneScanned
@WithPonderTags(GT_MACHINES)
public class ResearchScenes {

    private static final BlockPos ARRAY = new BlockPos(13, 1, 9);
    static final BlockPos GRID = ARRAY.west(2).above(2);
    private static final BlockPos SOURCE = ARRAY.west(4).above(3);
    private static final BlockPos POWER = ARRAY.above();
    private static final BlockPos COOLANT = ARRAY.above(3);
    private static final BlockPos STATION = new BlockPos(4, 4, 7);
    static final BlockPos HOLDER = STATION.north(3);
    private static final BlockPos RECEIVER = STATION.south(2).east();
    private static final List<BlockPos> CORNERS = List.of(
        GRID.above().west(), GRID.above().east(), GRID.below().west(), GRID.below().east()
    );

    private final SFTSceneBuilder scene;
    private final SceneBuildingUtil util;

    private ResearchScenes(SFTSceneBuilder scene, SceneBuildingUtil util) {
        this.scene = scene;
        this.util = util;
    }

    @PonderScene(groups = HPCA, file = "ponder_research", order = 1)
    public static void array(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("zpm_hpca", "HPCA Computation and Cooling");
        scene.configureBasePlate(7, 5, 9);
        scene.removeShadow();
        scene.scaleSceneView(.82f);
        scene.setSceneOffsetY(-2);
        scene.addInstruction(new RotateSceneInstruction(-21, 148, false));
        scene.world().showSection(util.select().fromTo(8, 0, 6, 14, 0, 12), Direction.UP);
        var demo = new ResearchScenes(scene, util);
        demo.passive();
        demo.active();
        scene.markAsFinished();
    }

    private void passive() {
        var select = util.select();
        var grid = select.fromTo(GRID.above().west(), GRID.below().east());
        scene.world().showSection(select.fromTo(9, 1, 9, 13, 5, 10).substract(grid), Direction.DOWN);
        scene.idle(18);
        mark(
            ARRAY, PonderPalette.GREEN,
            "The HPCA supplies computation, measured in CWU/t. The Research Station uses it as it arrives."
        );
        mark(
            POWER, PonderPalette.INPUT,
            "Install power and maintenance. The fluid hatch is optional until you use active cooling."
        );
        scene.addInstruction(new RotateSceneInstruction(-10, 180, false));
        scene.focus(Vec3.atCenterOf(GRID), 1.35f);
        scene.world().showSection(select.fromTo(GRID, GRID.above()), Direction.DOWN);
        say("Each basic computation component delivers 4 CWU/t and needs 2 cooling at full load. Two give 8 CWU/t.");
        var sinks = select.position(CORNERS.getFirst());
        for (var corner : CORNERS.subList(1, CORNERS.size())) {
            sinks = sinks.add(select.position(corner));
        }
        scene.world().showSection(sinks, Direction.DOWN);
        highlightCorners();
        say("A passive heat sink provides 1 cooling for free. Four sinks balance both processors without coolant.");
        scene.world().showSection(
            select.position(GRID.below()).add(select.position(GRID.east()))
                .add(select.position(GRID.west())),
            Direction.DOWN
        );
        scene.idle(16);
        PonderMultiblock.form(scene, ARRAY);
        mark(
            GRID.below(), PonderPalette.GREEN,
            "Fill the three remaining slots with Empty HPCA Components. Leaving air here prevents formation."
        );
        scene.resetFocus();
        stats("This array uses 3840 EU/t at idle and 61440 EU/t at full load. A single 2A LuV hatch can supply it.");
    }

    private void active() {
        scene.addKeyframe();
        scene.world().modifyBlockEntity(ARRAY, HPCAMachine.class, MultiblockControllerMachine::invalidateStructure);
        var processor = GTResearchMachines.HPCA_COMPUTATION_COMPONENT.getBlock();
        for (var pos : List.of(GRID.east(), GRID.west())) {
            placeMachine(scene, pos, processor, Direction.NORTH);
        }
        stats(
            "Two more processors double output, but cooling demand rises to 8. Four passive heat sinks only supply 4."
        );
        scene.world().setMachineProperty(GRID, GTMachineModelProperties.IS_HPCA_PART_DAMAGED, true);
        mark(
            GRID, PonderPalette.RED,
            "At 100 degrees Celsius, processors risk damage and stop providing computation. Replace damaged parts."
        );
        scene.world().setMachineProperty(GRID, GTMachineModelProperties.IS_HPCA_PART_DAMAGED, false);
        for (var corner : CORNERS) {
            placeMachine(scene, corner, GTResearchMachines.HPCA_ACTIVE_COOLER_COMPONENT.getBlock(), Direction.NORTH);
        }
        highlightCorners();
        say(
            "Replace all four heat sinks with active coolers. Each supplies 2 cooling but needs power and PCB Coolant."
        );
        placeMachine(
            scene, POWER, SFTPartMachines.WIRELESS_ENERGY_INPUT_HATCH[GTValues.ZPM].getBlock(), Direction.NORTH
        );
        mark(
            POWER, PonderPalette.INPUT,
            "Upgrade the supply too. At 153600 EU/t, this setup exceeds 2A LuV. Use a powered 2A ZPM hatch."
        );
        PonderMultiblock.form(scene, ARRAY);
        scene.overlay().showControls(util.vector().topOf(COOLANT), Pointing.DOWN, 85)
            .withItem(GTMaterials.PCBCoolant.getFluid().getBucket().getDefaultInstance());
        mark(
            COOLANT, PonderPalette.INPUT,
            "Keep the fluid hatch supplied. All four coolers together can drain 32 mB/t. An empty tank means no active cooling."
        );
        stats("At 16 CWU/t, check the controller: cooling demand and capacity should both read 8.");
        scene.addKeyframe();
        scene.overlay().showControls(util.vector().topOf(GRID), Pointing.DOWN, 95)
            .withItem(GTResearchMachines.HPCA_ADVANCED_COMPUTATION_COMPONENT.asStack());
        say("An advanced processor supplies 16 CWU/t on its own. Budget 4 cooling and 122880 EU/t for each one.");
        mark(
            GRID.below(), PonderPalette.GREEN,
            "Keep a spare slot for a bridge if you plan to combine several arrays through a Network Switch."
        );
    }

    private void highlightCorners() {
        for (var pos : CORNERS) {
            scene.overlay().showOutline(PonderPalette.BLUE, pos, util.select().position(pos), 95);
        }
    }

    private void stats(String caption) {
        scene.text(110, caption);
        scene.mui(util.vector().topOf(ARRAY), 110, (level, tick) -> ResearchPanels.array(level));
        scene.idle(120);
    }

    @PonderScene(groups = { RESEARCH_STATION, HPCA }, file = "ponder_research", order = 2)
    public static void research(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("zpm_research_station", "Research Station and Computation Links");
        scene.configureBasePlate(0, 0, 16);
        scene.scaleSceneView(.47f);
        scene.setSceneOffsetY(-3);
        scene.removeShadow();
        scene.addInstruction(new RotateSceneInstruction(-18, 120, false));
        scene.showBasePlate();
        var demo = new ResearchScenes(scene, util);
        demo.station();
        var fiber = demo.connect();
        demo.study(fiber);
        demo.result();
        scene.markAsFinished();
    }

    private void station() {
        var select = util.select();
        scene.focus(Vec3.atCenterOf(STATION.north()), 1.6f);
        for (int y = 1; y <= 7; y++) {
            var layer = select.fromTo(3, y, 3, 5, y, 9);
            if (y == HOLDER.getY()) {
                layer = layer.substract(select.position(HOLDER));
            }
            scene.world().showSection(layer, Direction.DOWN);
            scene.idle(9);
        }
        mark(
            STATION, PonderPalette.GREEN,
            "When an Assembly Line recipe calls for a Data Orb or Data Module, use a Research Station instead of a Scanner."
        );
        var holder = GTResearchMachines.OBJECT_HOLDER.getBlock();
        // Ponder keeps a same-block entity's previous facing, which GTM reads during formation.
        scene.world().setBlock(HOLDER, Blocks.AIR.defaultBlockState());
        placeMachine(scene, HOLDER, holder, Direction.NORTH);
        scene.world().showSection(select.position(HOLDER), Direction.DOWN);
        scene.idle(18);
        mark(
            HOLDER, PonderPalette.RED,
            "The Object Holder belongs in the opposite column. Facing it the same way as the controller prevents formation."
        );
        scene.world().destroyBlock(HOLDER);
        scene.idle(8);
        placeMachine(scene, HOLDER, holder, Direction.SOUTH);
        PonderMultiblock.form(scene, STATION);
        scene.overlay().showOutlineWithText(select.fromTo(HOLDER.south(), STATION.north()), 105)
            .colored(PonderPalette.GREEN).text(
                "Turn the holder to face the controller. Keep both blocks between their front faces clear."
            );
        scene.idle(115);
        scene.addInstruction(new RotateSceneInstruction(-20, 32, false));
        scene.focus(Vec3.atCenterOf(STATION.south(2)), 1.5f);
        mark(
            RECEIVER, PonderPalette.INPUT,
            "The back accepts one Computation Data Reception Hatch. Install power and maintenance here too."
        );
    }

    private PonderPipeNetwork connect() {
        scene.addKeyframe();
        scene.resetFocus();
        scene.world().showSection(util.select().fromTo(9, 1, 9, 13, 5, 10), Direction.DOWN);
        scene.idle(18);
        PonderMultiblock.form(scene, ARRAY);
        mark(
            SOURCE, PonderPalette.OUTPUT,
            "Use the HPCA's Computation Data Transmission Hatch. Both machines need their own power supply."
        );
        var fiber = new PonderPipeNetwork(GTBlocks.OPTICAL_PIPES[OpticalPipeType.NORMAL.ordinal()].get());
        fiber.route(SOURCE, RECEIVER);
        fiber.show(scene, util);
        scene.idle(20);
        fiber.setActive(scene, true);
        scene.overlay().showOutlineWithText(util.select().fromTo(SOURCE, RECEIVER), 105)
            .colored(PonderPalette.GREEN)
            .text("Connect the two hatch faces with a dedicated Optical Fiber Cable. Do not branch the cable.");
        scene.idle(115);
        scene.overlay().showControls(util.vector().topOf(SOURCE), Pointing.DOWN, 95)
            .withItem(GTResearchMachines.DATA_HATCH_TRANSMITTER.asStack());
        say(
            "Optical Data Hatches use the same cable but carry finished research from a Data Bank to an Assembly Line, not CWU/t."
        );
        say("To combine several HPCAs, fit a bridge in each and route their outputs through a Network Switch.");
        fiber.setActive(scene, false);
        return fiber;
    }

    private void study(PonderPipeNetwork fiber) {
        scene.addInstruction(new RotateSceneInstruction(-15, 116, false));
        scene.focus(Vec3.atCenterOf(STATION.north()), 1.65f);
        scene.addKeyframe();
        var sample = GTMachines.ENERGY_INPUT_HATCH[GTValues.LuV].asStack();
        var orb = GTItems.TOOL_DATA_ORB.asStack();
        mark(
            HOLDER, PonderPalette.INPUT,
            "To unlock the ZPM Energy Hatch, JEI calls for a LuV Energy Hatch, an empty Data Orb and at least 8 CWU/t."
        );
        scene.overlay().showControls(util.vector().topOf(HOLDER), Pointing.DOWN, 42).rightClick().withItem(orb);
        scene.world().modifyBlockEntity(HOLDER, ObjectHolderMachine.class, part -> part.setDataItem(orb.copy()));
        scene.idle(50);
        scene.overlay().showControls(util.vector().topOf(HOLDER), Pointing.DOWN, 42).rightClick().withItem(sample);
        scene.world().modifyBlockEntity(HOLDER, ObjectHolderMachine.class, part -> part.setHeldItem(sample.copy()));
        scene.idle(50);
        scene.text(105, "Put the blank orb on the left and the sample on the right. The sample will be consumed.");
        scene.mui(util.vector().topOf(HOLDER), 105, (level, tick) -> ResearchPanels.holder(level));
        scene.idle(115);
        scene.resetFocus();
        scene.addInstruction(new RotateSceneInstruction(-25, 146, false));
        fiber.setActive(scene, true);
        scene.world().modifyBlockEntity(HOLDER, ObjectHolderMachine.class, part -> part.setLocked(true));
        scene.world().setMachineWorking(STATION, true);
        scene.world().setMachineWorking(HOLDER, true);
        say("The holder locks during research. Below the CWU/t requirement, progress stalls even with enough power.");
        scene.text(110, "CWU is the total work. With 16 CWU/t instead of 8, this research takes about half as long.");
        scene.mui(util.vector().topOf(SOURCE), 110, ResearchPanels::comparison);
        scene.idle(120);
        fiber.setActive(scene, false);
    }

    private void result() {
        var hatch = new PonderGTRecipePanel(GTRecipeTypes.ASSEMBLY_LINE_RECIPES, GTCEu.id("energy_hatch_zpm"));
        scene.addInstruction(ponder -> {
            var level = ponder.getWorld();
            var recipe = hatch.recipe(level);
            if (recipe != null && level.getBlockEntity(HOLDER) instanceof ObjectHolderMachine part) {
                part.setHeldItem(ItemStack.EMPTY);
                part.setDataItem(PonderGTRecipePanel.research(recipe));
                part.setLocked(false);
            }
        });
        scene.world().setMachineWorking(STATION, false);
        scene.world().setMachineWorking(HOLDER, false);
        scene.effects().indicateSuccess(HOLDER);
        scene.text(
            110,
            "Take the written orb back out of the holder. Place it in the Assembly Line's Data Access Hatch or a Data Bank."
        );
        scene.mui(util.vector().topOf(HOLDER), 110, (level, tick) -> ResearchPanels.holder(level));
        scene.idle(120);
        scene.overlay().showControls(util.vector().topOf(STATION), Pointing.DOWN, 90)
            .withItem(GTMachines.ENERGY_INPUT_HATCH[GTValues.ZPM].asStack());
        say(
            "The research unlocks the recipe. The Assembly Line still needs the materials to build the ZPM Energy Hatch."
        );
        scene.overlay().showControls(util.vector().topOf(HOLDER), Pointing.DOWN, 95)
            .withItem(GTItems.TOOL_DATA_MODULE.asStack());
        say(
            "Above 32 CWU/t, most research uses a Data Module instead. Check JEI and store the written module in a Data Bank."
        );
    }

    private void mark(BlockPos pos, PonderPalette color, String text) {
        scene.overlay().showOutlineWithText(util.select().position(pos), 105).colored(color).text(text);
        scene.idle(115);
    }

    private void say(String text) {
        scene.text(105, text);
        scene.idle(115);
    }
}
