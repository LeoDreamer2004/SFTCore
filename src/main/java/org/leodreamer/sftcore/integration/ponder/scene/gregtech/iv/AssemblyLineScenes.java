package org.leodreamer.sftcore.integration.ponder.scene.gregtech.iv;

import org.leodreamer.sftcore.integration.ponder.api.SFTSceneBuilder;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderScene;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderSceneScanned;
import org.leodreamer.sftcore.integration.ponder.api.annotation.WithPonderTags;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderMultiblock;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderPipeFlow;

import com.gregtechceu.gtceu.api.block.property.GTBlockStateProperties;
import com.gregtechceu.gtceu.api.item.tool.GTToolType;
import com.gregtechceu.gtceu.api.item.tool.ToolHelper;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.machine.multiblock.electric.AssemblyLineMachine;
import com.gregtechceu.gtceu.common.machine.multiblock.part.ItemBusPartMachine;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import appeng.api.util.AEColor;
import appeng.blockentity.crafting.PatternProviderBlockEntity;
import appeng.blockentity.storage.DriveBlockEntity;
import appeng.core.definitions.AEItems;
import appeng.core.definitions.AEParts;
import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.level.PonderLevel;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.createmod.ponder.foundation.instruction.RotateSceneInstruction;

import java.util.List;
import java.util.function.BiConsumer;

import javax.annotation.ParametersAreNonnullByDefault;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderPowerLine.placeMachine;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup.ASSEMBLY_LINE;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderTag.AE_AUTOMATION;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderTag.GT_MACHINES;
import static org.leodreamer.sftcore.integration.ponder.scene.gregtech.iv.AssemblyLineLabels.Mode.*;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@PonderSceneScanned
@WithPonderTags(GT_MACHINES)
public final class AssemblyLineScenes {

    private static final String FILE = "ponder_assembly_line";
    private static final BlockPos HEAD = new BlockPos(7, 1, 9);
    static final BlockPos DATA = HEAD.above();
    static final BlockPos FLUID = HEAD.east(2);
    static final BlockPos ITEM = FLUID.south();
    private static final BlockPos OUTPUT = ITEM.above(16);
    private static final BlockPos PROVIDER = OUTPUT.east();
    private static final BlockPos INTERFACE = PROVIDER.north();
    private static final BlockPos HUB = FLUID.above(7).east();
    private static final BlockPos DENSE = HUB.above();
    private static final BlockPos DRIVE = PROVIDER.south(2);
    private static final Vec3 INPUTS = new Vec3(9.7, 4, 10);
    private static final Vec3 OUTLET = new Vec3(10.5, 16.3, 10.5);

    private final SFTSceneBuilder scene;
    private final SceneBuildingUtil util;

    private AssemblyLineScenes(SFTSceneBuilder scene, SceneBuildingUtil util) {
        this.scene = scene;
        this.util = util;
        scene.configureBasePlate(0, 0, 19);
        scene.removeShadow();
        scene.scaleSceneView(0.31f);
        scene.addInstruction(new RotateSceneInstruction(-17, 145, false));
    }

    @PonderScene(groups = ASSEMBLY_LINE, file = FILE, order = 1)
    public static void construction(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("iv_assembly_line", "Building a Full-Length Assembly Line");
        var demo = new AssemblyLineScenes(scene, util);
        demo.horizontal();
        demo.standUp();
        scene.markAsFinished();
    }

    @PonderScene(groups = ASSEMBLY_LINE, file = FILE, order = 2)
    public static void order(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("iv_assembly_order", "Research and Ordered Inputs for a LuV Motor");
        var demo = new AssemblyLineScenes(scene, util);
        demo.research();
        demo.loadMotor();
        scene.markAsFinished();
    }

    @WithPonderTags(AE_AUTOMATION)
    @PonderScene(groups = ASSEMBLY_LINE, file = FILE, order = 3)
    public static void subnet(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("iv_assembly_network", "A Dedicated ME Subnet for the Assembly Line");
        var demo = new AssemblyLineScenes(scene, util);
        demo.tower();
        demo.connect();
        scene.markAsFinished();
    }

    @WithPonderTags(AE_AUTOMATION)
    @PonderScene(groups = ASSEMBLY_LINE, file = FILE, order = 4)
    public static void priorities(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("iv_assembly_priority", "Storage Bus Priorities and Crafting Locks");
        var demo = new AssemblyLineScenes(scene, util);
        demo.tower();
        demo.priorities();
        demo.preventMixing();
        demo.dispatch();
        scene.markAsFinished();
    }

    private void horizontal() {
        var select = util.select();
        var head = new BlockPos(1, 3, 2);
        var end = new BlockPos(5, 1, 3);
        var floor = select.fromTo(0, 0, 1, 18, 0, 5);
        scene.focus(new Vec3(3.5, 2, 3.5), 2.4f);
        reveal(floor);
        placeMachine(scene, end, GTMachines.ITEM_EXPORT_BUS[LV].getBlock(), Direction.DOWN);
        for (int x = 1; x <= 5; x++) {
            scene.world().showSection(select.fromTo(x, 1, 2, x, 4, 4), Direction.DOWN);
            scene.idle(7);
        }
        PonderMultiblock.form(scene, head);
        mark(
            select.fromTo(1, 1, 2, 5, 4, 4), PonderPalette.WHITE,
            "The Assembly Line takes you from IV to LuV. The shortest line is 5 blocks long, 3 wide and 4 high."
        );
        scene.addInstruction(new RotateSceneInstruction(-58, 145, false));
        scene.world().hideSection(select.fromTo(1, 2, 2, 5, 4, 4), Direction.UP);
        scene.idle(18);
        mark(
            select.fromTo(1, 1, 3, 4, 1, 3), PonderPalette.INPUT,
            "Start at the controller. Each slice has one single-slot ULV Input Bus in the middle of the bottom row."
        );
        mark(
            select.position(end), PonderPalette.OUTPUT,
            "The last slice has the Output Bus instead. This line has room for just four item inputs."
        );

        scene.addKeyframe();
        scene.world().modifyBlockEntity(
            head, MultiblockControllerMachine.class, MultiblockControllerMachine::invalidateStructure
        );
        scene.world().destroyBlock(end);
        scene.idle(12);
        placeMachine(scene, end, GTMachines.ITEM_IMPORT_BUS[ULV].getBlock(), Direction.DOWN);
        scene.addInstruction(new RotateSceneInstruction(-25, 145, false));
        reveal(select.fromTo(1, 2, 2, 5, 4, 4));
        scene.focus(new Vec3(9.5, 2.5, 3.5), 1.48f);
        scene.text(
            100,
            "Replace the old output with another ULV Input Bus. Repeat the middle slice and move the output to the new end."
        );
        for (int x = 6; x <= 17; x++) {
            scene.world().showSection(select.fromTo(x, 1, 2, x, 4, 4), Direction.DOWN);
            scene.idle(6);
        }
        PonderMultiblock.form(scene, head);
        scene.idle(38);
        mark(
            select.fromTo(1, 1, 3, 16, 1, 3), PonderPalette.GREEN,
            "Build all 17 slices now. Sixteen item inputs and four fluid inputs cover every recipe size, including later upgrades."
        );
        mark(
            select.fromTo(1, 1, 2, 4, 1, 2), PonderPalette.BLUE,
            "Use four single-tank Input Hatches on one side, one per slice. Keep them in a row so their order is clear."
        );
        say(
            "The horizontal line takes up 17 by 3 blocks. Its item ports face the floor, leaving little room for automation."
        );

        scene.addKeyframe();
        scene.world().modifyBlockEntity(
            head, MultiblockControllerMachine.class, MultiblockControllerMachine::invalidateStructure
        );
        scene.world().destroyBlock(head);
        scene.idle(8);
        for (int x = 1; x <= 17; x++) {
            scene.world().replaceBlocks(select.fromTo(x, 1, 2, x, 4, 4), Blocks.AIR.defaultBlockState(), true);
            scene.idle(2);
        }
        scene.world().hideSection(floor, Direction.DOWN);
        scene.idle(16);
    }

    private void standUp() {
        platform();
        scene.focus(Vec3.atCenterOf(HEAD), 2.45f);
        var controller = util.select().position(HEAD);
        orient(Direction.UP);
        reveal(controller);
        scene.overlay().showControls(util.vector().blockSurface(HEAD, Direction.NORTH), Pointing.DOWN, 75)
            .rightClick().withItem(ToolHelper.get(GTToolType.WRENCH, GTMaterials.Steel));
        scene.text(
            110,
            "Place the controller at ground level facing north. Right-click the center of its front with a wrench to turn its top toward the west."
        );
        scene.idle(40);
        orient(Direction.WEST);
        scene.effects().indicateSuccess(HEAD);
        scene.idle(80);
        overview();
        scene.text(
            100,
            "Build upwards from the controller. The first input is at ground level. Move the output up as you add slices."
        );
        for (int y = 1; y <= 17; y++) {
            scene.world().showSection(util.select().fromTo(6, y, 9, 9, y, 11).substract(controller), Direction.DOWN);
            scene.idle(4);
        }
        PonderMultiblock.form(scene, HEAD);
        scene.idle(42);
        labels(PORTS, true, false);
        say(
            "This upright line takes just 4 by 3 blocks. The controller stays within reach and all 16 item ports are exposed on the side."
        );
        scene.addKeyframe();
        scene.focus(INPUTS, 2.25f);
        labels(PORTS, false, true);
        say(
            "Stack four fluid hatches beside the lowest item buses. Face both rows east so all the wiring fits on one side."
        );
        mark(
            util.select().position(DATA), PonderPalette.GREEN,
            "Replace the grate just above the controller with a Data Access Hatch for the research stick."
        );
        var power = HEAD.west().south();
        scene.addInstruction(new RotateSceneInstruction(-20, 130, false));
        scene.focus(Vec3.atCenterOf(power), 2.25f);
        scene.overlay().showControls(util.vector().topOf(power), Pointing.DOWN, 70).rightClick()
            .withItem(GTItems.TOOL_DATA_STICK.asStack());
        say("Use one or two energy hatches along the original roof. Here a bound wireless IV hatch powers the line.");
        overview();
    }

    private void orient(Direction upwards) {
        scene.world().modifyBlock(HEAD, state -> state.setValue(GTBlockStateProperties.UPWARDS_FACING, upwards));
    }

    private void research() {
        platform();
        var scanner = new BlockPos(11, 1, 9);
        var power = scanner.east();
        scene.focus(Vec3.atCenterOf(scanner), 2.8f);
        placeMachine(scene, scanner, GTMachines.SCANNER[EV].getBlock(), Direction.NORTH);
        placeMachine(scene, power, GTMachines.BATTERY_BUFFER_4[EV].getBlock(), Direction.WEST);
        var bench = util.select().fromTo(scanner, power);
        reveal(bench);
        scene.mui(util.vector().topOf(scanner), 100, AssemblyLineRecipe::panel);
        say("Look up the LuV Electric Motor in JEI. The stick below the output tells you which research you need.");
        scene.overlay().showControls(util.vector().topOf(scanner).add(-0.6, 0, 0), Pointing.LEFT, 85)
            .withItem(GTItems.ELECTRIC_MOTOR_IV.asStack());
        scene.overlay().showControls(util.vector().topOf(scanner).add(0.6, 0, 0), Pointing.RIGHT, 85)
            .withItem(GTItems.TOOL_DATA_STICK.asStack());
        say("Put an IV Electric Motor and a blank Data Stick in a powered EV Scanner. Scanning consumes the motor.");
        scene.world().setMachineWorking(scanner, true);
        scene.idle(45);
        scene.world().setMachineWorking(scanner, false);
        var written = scene.overlay().showControls(util.vector().topOf(scanner), Pointing.DOWN, 65);
        withRecipe((recipe, level) -> written.withItem(recipe.research()));
        scene.effects().indicateSuccess(scanner);
        scene.idle(75);
        scene.world().hideSection(bench, Direction.UP);
        scene.idle(16);
        scene.world().setBlocks(bench, Blocks.AIR.defaultBlockState());
        scene.addKeyframe();
        buildTower();
        scene.focus(INPUTS, 2.25f);
        var stick = scene.overlay().showControls(util.vector().blockSurface(DATA, Direction.NORTH), Pointing.DOWN, 75)
            .rightClick();
        withRecipe((recipe, level) -> {
            stick.withItem(recipe.research());
            recipe.installResearch(level);
        });
        say(
            "Put the written stick in the Data Access Hatch. Leave it there for every batch. It stays out of the processing pattern."
        );
    }

    private void loadMotor() {
        scene.addKeyframe();
        withRecipe((recipe, level) -> recipe.load(level, true));
        labels(SWAPPED, true, false);
        scene.text(
            100,
            "This pack checks input order. All six items are present, but the first two rods are in the wrong buses. The line cannot start."
        )
            .colored(PonderPalette.RED);
        scene.idle(110);
        withRecipe((recipe, level) -> recipe.load(level, false));
        scene.effects().indicateSuccess(ITEM);
        labels(LOADED, true, false);
        say(
            "Read JEI left to right, row by row. Feed each item to its own ULV bus, counting upwards from the controller."
        );
        labels(LOADED, true, false);
        say(
            "Start with one long magnetic samarium rod, then two long HSS-S rods. The rings, rounds, fine wire and cable follow."
        );
        labels(LOADED, false, true);
        say(
            "Fluids have their own sequence. Feed 144 mB of soldering alloy into hatch 1 and 250 mB of lubricant into hatch 2."
        );
        labels(LOADED, true, true);
        say("Use the first six buses and the first two hatches, without gaps. All remaining inputs can stay empty.");
        overview();
        runMotor();
        focusOutlet();
        scene.overlay().showControls(util.vector().blockSurface(OUTPUT, Direction.EAST), Pointing.DOWN, 85)
            .withItem(GTItems.ELECTRIC_MOTOR_LuV.asStack());
        say(
            "Collect the LuV motor from the top. Changing recipes may require a different research stick, even with the same inputs."
        );
    }

    private void withRecipe(BiConsumer<AssemblyLineRecipe, PonderLevel> action) {
        scene.addInstruction(ponder -> {
            var level = ponder.getWorld();
            var recipe = AssemblyLineRecipe.read(level);
            if (recipe != null) {
                action.accept(recipe, level);
            }
        });
    }

    private void runMotor() {
        withRecipe(AssemblyLineRecipe::consume);
        scene.world().setMachineWorking(HEAD, true);
        for (int i = 1; i <= 6; i++) {
            int step = i;
            scene.world().modifyBlockEntity(HEAD, AssemblyLineMachine.class, line -> line.rendererLineCount = step);
            scene.overlay()
                .showOutline(PonderPalette.GREEN, ITEM.above(i - 1), util.select().position(ITEM.above(i - 1)), 12);
            scene.idle(12);
        }
        scene.world().modifyBlockEntity(HEAD, AssemblyLineMachine.class, line -> line.rendererLineCount = 0);
        scene.world().setMachineWorking(HEAD, false);
        scene.world().modifyBlockEntity(
            OUTPUT, ItemBusPartMachine.class,
            bus -> bus.getInventory().setStackInSlot(0, GTItems.ELECTRIC_MOTOR_LuV.asStack())
        );
        scene.effects().indicateSuccess(OUTPUT);
        scene.idle(12);
    }

    private void connect() {
        var select = util.select();
        focusOutlet();
        reveal(select.position(PROVIDER));
        mark(
            select.fromTo(OUTPUT, PROVIDER), PonderPalette.OUTPUT,
            "Place the main network's Pattern Provider against the outlet of the Output Bus. Finished motors return directly to it."
        );
        mainNetwork();
        reveal(select.fromTo(DRIVE.east(), DRIVE.south()).add(select.position(PROVIDER.south())));
        mark(
            select.fromTo(PROVIDER, DRIVE.south()), PonderPalette.RED,
            "The red cable leads to the main network with its terminal, crafting CPU, power and storage for items and fluids."
        );
        reveal(select.position(INTERFACE));
        mark(
            select.fromTo(PROVIDER, INTERFACE), PonderPalette.INPUT,
            "Place the subnet's ME Interface north of the provider. Leave its configuration slots empty and point the provider only at the interface."
        );
        scene.addKeyframe();
        overview();
        scene.focus(Vec3.atCenterOf(HUB), 2.05f);
        reveal(select.position(HUB));
        mark(
            select.position(HUB), PonderPalette.GREEN,
            "The 16 item buses, 4 fluid buses and interface need 21 channels. Place the subnet's ME Controller beside input 8."
        );
        reveal(select.position(DENSE));
        scene.overlay().showControls(util.vector().blockSurface(DENSE, Direction.EAST), Pointing.DOWN, 90)
            .withItem(AEParts.SMART_DENSE_CABLE.stack(AEColor.TRANSPARENT));
        say(
            "Place one Fluix Dense Smart Cable on top of the controller. It carries 8 channels for the upper item buses and 1 for the interface."
        );
        overview();
        var link = select.fromTo(DENSE.above(), INTERFACE.below());
        reveal(link);
        mark(
            link, PonderPalette.INPUT,
            "Run orange cable straight up from the dense cable to the ME Interface."
        );
        scene.addKeyframe();
        var lower = select.fromTo(ITEM.east(), HUB.south());
        var upper = select.fromTo(DENSE.south(), PROVIDER.below(2));
        reveal(lower);
        mark(
            lower, PonderPalette.BLUE,
            "Run cyan cable from the south face down to inputs 1 through 8. Fit one ME Storage Bus against each input."
        );
        reveal(upper);
        scene.focus(Vec3.atCenterOf(HUB), 1.95f);
        mark(
            select.fromTo(DENSE, DENSE.south()), PonderPalette.BLUE,
            "Branch south from the dense cable with blue cable for inputs 9 through 16. It stays separate from both orange and cyan."
        );
        focusOutlet();
        var bridge = PROVIDER.below();
        reveal(select.position(bridge));
        scene.overlay().showControls(util.vector().topOf(bridge), Pointing.UP, 80)
            .withItem(AEParts.QUARTZ_FIBER.stack());
        say(
            "Fit Quartz Fiber on top of the last blue cable, under the provider. This powers the subnet without joining the networks."
        );
        scene.addKeyframe();
        overview();
        scene.focus(INPUTS, 1.8f);
        var liquid = select.fromTo(HUB.below(), FLUID.east());
        reveal(liquid);
        mark(
            liquid, PonderPalette.INPUT,
            "Run purple cable straight down from the controller. Fit one ME Storage Bus on the east face of each fluid hatch."
        );
        overview();
        scene.effects().indicateSuccess(HUB);
        mark(
            select.position(DENSE), PonderPalette.GREEN,
            "Cyan and blue use 8 channels each, purple uses 4 and orange uses 1. Only the block shared by blue and orange needs dense cable."
        );
        say(
            "Keep drives and other storage off this subnet. Its interface should have only the intended machine ports as destinations."
        );
    }

    private void priorities() {
        mainNetwork();
        reveal(util.select().fromTo(FLUID.east(), DRIVE.south().east()));
        scene.focus(INPUTS, 2.3f);
        scene.overlay().showControls(util.vector().blockSurface(ITEM.east(), Direction.EAST), Pointing.DOWN, 75)
            .rightClick().withItem(AEParts.STORAGE_BUS.stack());
        say(
            "Open the ME Storage Buses. Set them to insert only and leave their filters empty so the same line can make different parts."
        );
        labels(PRIORITY, true, false);
        say(
            "These numbers are storage priorities. AE inserts into the highest available priority first. Start at 16 on the bottom item bus and work upwards through 15, 14 and so on."
        );
        overview();
        labels(PRIORITY, true, false);
        say(
            "Keep counting down across the color change. The top input has priority 1. Never restart the count on the second branch."
        );
        scene.focus(INPUTS, 2.15f);
        labels(PRIORITY, false, true);
        say(
            "Set the fluid buses separately to 4, 3, 2 and 1 from the controller up. Only the fluid hatches accept the liquids."
        );
        scene.addKeyframe();
        scene.effects().indicateSuccess(DATA);
        withRecipe(AssemblyLineRecipe::installResearch);
        scene.mui(Vec3.atCenterOf(DATA), 100, AssemblyLineRecipe::panel);
        say(
            "Leave the motor research in the Data Access Hatch. Encode just the six item inputs and two fluids in their JEI order."
        );
        focusOutlet();
        var pattern = scene.overlay().showControls(util.vector().topOf(PROVIDER), Pointing.DOWN, 85).rightClick();
        withRecipe((recipe, level) -> {
            if (level.getBlockEntity(PROVIDER) instanceof PatternProviderBlockEntity provider) {
                var stack = recipe.encode();
                pattern.withItem(stack);
                provider.getLogic().getPatternInv().setItemDirect(0, stack);
            }
        });
        say(
            "Install the pattern in the main network's provider. All recipes for this line must go through this same provider."
        );
    }

    private void preventMixing() {
        scene.addKeyframe();
        var anchor = Vec3.atCenterOf(PROVIDER);
        scene.mui(anchor, 110, (level, tick) -> AssemblyLineLabels.blockingMode());
        scene.text(
            110,
            "Blocking Mode checks the inventory reported by the interface. Insert-only buses hide their contents with the default filters."
        )
            .colored(PonderPalette.RED);
        scene.idle(120);

        // Follow just the first ingredient of a second order while the six motor inputs are still present.
        scene.addInstruction(new RotateSceneInstruction(-17, 215, false));
        scene.focus(INPUTS, 2.05f);
        withRecipe((recipe, level) -> recipe.load(level, false));
        labels(LOADED, true, false);
        say(
            "Without a crafting lock, a second recipe can arrive while the motor ingredients still occupy buses 1 through 6."
        );
        var seventh = ITEM.above(6);
        scene.world().modifyBlockEntity(
            seventh, ItemBusPartMachine.class,
            bus -> bus.getInventory().setStackInSlot(0, GTItems.ELECTRIC_MOTOR_LuV.asStack())
        );
        labels(LOADED, true, false);
        scene.overlay().showOutline(PonderPalette.RED, seventh, util.select().position(seventh), 100);
        scene.text(
            100, "A LuV pump needs a motor in bus 1. The first free bus is 7, so the pump's motor lands there instead."
        )
            .colored(PonderPalette.RED);
        scene.idle(110);
        withRecipe(AssemblyLineRecipe::consume);
        labels(LOADED, true, false);
        scene.overlay().showOutline(PonderPalette.GREEN, ITEM, util.select().position(ITEM), 100);
        say(
            "Once the first batch starts, bus 1 is empty. The motor stays in bus 7 and the pump cannot start. Clear the misplaced inputs."
        );
        scene.world().modifyBlockEntity(
            seventh, ItemBusPartMachine.class, bus -> bus.getInventory().setStackInSlot(0, ItemStack.EMPTY)
        );
        scene.addKeyframe();
        focusOutlet();
        scene.mui(anchor, 130, (level, tick) -> AssemblyLineLabels.resultLock());
        scene.text(
            130,
            "Before ordering, set Lock Crafting to 'Until primary crafting result is returned' on the Pattern Provider."
        )
            .colored(PonderPalette.GREEN);
        scene.idle(140);
        mark(
            util.select().fromTo(OUTPUT, PROVIDER), PonderPalette.OUTPUT,
            "Return the full primary output through this provider. Sending it to a different import bus would leave the provider locked."
        );
    }

    private void dispatch() {
        scene.addKeyframe();
        scene.overlay().showControls(util.vector().blockSurface(PROVIDER.south(), Direction.EAST), Pointing.DOWN, 65)
            .withItem(GTItems.ELECTRIC_MOTOR_LuV.asStack());
        say(
            "Request one LuV motor from the main ME Terminal. Follow the ingredients from the provider through the interface."
        );
        overview();
        trace(PROVIDER, INTERFACE);
        trace(INTERFACE, DENSE);
        trace(DENSE, HUB);
        trace(HUB, HUB.south());
        trace(HUB.south(), ITEM.east());
        scene.focus(INPUTS, 2.2f);
        scene
            .text(130, "Each new item goes into the next free ULV bus. The two fluids follow their own priority list.");
        scene.addInstruction(new AssemblyLineLabels(130, LOADED, true, true));
        for (int i = 0; i < 6; i++) {
            int slot = i;
            withRecipe((recipe, level) -> recipe.insertItem(level, slot, slot));
            scene.effects().indicateSuccess(ITEM.above(i));
            scene.idle(12);
        }
        trace(HUB, FLUID.east());
        for (int i = 0; i < 2; i++) {
            int slot = i;
            withRecipe((recipe, level) -> recipe.insertFluid(level, slot));
            scene.effects().indicateSuccess(FLUID.above(i));
            scene.idle(12);
        }
        scene.idle(22);
        labels(LOADED, true, true);
        say(
            "Compare the contents with JEI. If the line stalls, check the order and amounts in both lists, then check the research stick and power."
        );
        overview();
        runMotor();
        focusOutlet();
        var motor = GTItems.ELECTRIC_MOTOR_LuV.asStack();
        var flow = new PonderPipeFlow(List.of(Vec3.atCenterOf(OUTPUT), Vec3.atCenterOf(PROVIDER)), 30);
        scene.world().modifyBlockEntity(
            OUTPUT, ItemBusPartMachine.class, bus -> bus.getInventory().setStackInSlot(0, ItemStack.EMPTY)
        );
        flow.send(scene, motor);
        scene.idle(flow.ticks());
        scene.effects().indicateSuccess(PROVIDER);
        var home = new PonderPipeFlow(List.of(Vec3.atCenterOf(PROVIDER), Vec3.atCenterOf(DRIVE)), 30);
        home.send(scene, motor);
        scene.idle(home.ticks());
        scene.overlay().showControls(util.vector().topOf(DRIVE), Pointing.DOWN, 90).withItem(motor);
        say(
            "The Output Bus pushes the motor straight back into the provider. The main network receives it and the next batch can start."
        );
    }

    private void trace(BlockPos from, BlockPos to) {
        scene.overlay().showLine(PonderPalette.GREEN, Vec3.atCenterOf(from), Vec3.atCenterOf(to), 55);
        scene.idle(8);
    }

    private void platform() {
        reveal(util.select().fromTo(4, 0, 6, 13, 0, 14));
    }

    private void tower() {
        platform();
        buildTower();
    }

    private void buildTower() {
        overview();
        reveal(util.select().fromTo(6, 1, 9, 9, 17, 11));
        PonderMultiblock.form(scene, HEAD);
        scene.idle(12);
    }

    private void mainNetwork() {
        scene.world().modifyBlockEntity(DRIVE, DriveBlockEntity.class, drive -> {
            drive.getInternalInventory().setItemDirect(0, AEItems.ITEM_CELL_1K.stack());
            drive.getInternalInventory().setItemDirect(1, AEItems.FLUID_CELL_1K.stack());
        });
    }

    private void focusOutlet() {
        scene.addInstruction(new RotateSceneInstruction(-35, 298, false));
        scene.focus(OUTLET, 2.45f);
    }

    private void overview() {
        scene.addInstruction(new RotateSceneInstruction(-17, 215, false));
        scene.focus(new Vec3(8.5, 9.5, 10), 1);
    }

    private void labels(AssemblyLineLabels.Mode mode, boolean items, boolean fluids) {
        scene.addInstruction(new AssemblyLineLabels(100, mode, items, fluids));
    }

    private void reveal(Selection selection) {
        scene.world().showSection(selection, Direction.DOWN);
        scene.idle(16);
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
