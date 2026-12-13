package org.leodreamer.sftcore.integration.ponder.scene.gregtech.hv;

import org.leodreamer.sftcore.api.gui.monitor.Status;
import org.leodreamer.sftcore.common.data.SFTItems;
import org.leodreamer.sftcore.common.data.machine.SFTPartMachines;
import org.leodreamer.sftcore.common.data.machine.SFTSingleMachines;
import org.leodreamer.sftcore.integration.ponder.api.SFTSceneBuilder;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderScene;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderSceneScanned;
import org.leodreamer.sftcore.integration.ponder.api.annotation.WithPonderTags;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderCoverDemo;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderEnergyBuffer;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderGTRecipePanel;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderMultiblock;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.gregtechceu.gtceu.common.data.machines.GTMultiMachines;
import com.gregtechceu.gtceu.common.machine.electric.BatteryBufferMachine;
import com.gregtechceu.gtceu.common.machine.multiblock.electric.PowerSubstationMachine;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.phys.Vec3;

import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuildingUtil;

import javax.annotation.ParametersAreNonnullByDefault;

import static com.gregtechceu.gtceu.api.GTValues.HV;
import static com.gregtechceu.gtceu.api.GTValues.MV;
import static com.gregtechceu.gtceu.api.GTValues.V;
import static org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderPowerLine.placeMachine;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup.*;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderTag.GT_MACHINES;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@PonderSceneScanned
@WithPonderTags(GT_MACHINES)
public final class WirelessEnergyScenes {

    private static final BlockPos INTERFACE = new BlockPos(2, 1, 3);
    private static final BlockPos TURBINE = INTERFACE.west();
    private static final BlockPos BUFFER = new BlockPos(3, 1, 5);
    private static final BlockPos MONITOR = new BlockPos(3, 1, 1);

    private final SFTSceneBuilder scene;
    private final SceneBuildingUtil util;

    private WirelessEnergyScenes(SFTSceneBuilder scene, SceneBuildingUtil util, int size) {
        this.scene = scene;
        this.util = util;
        scene.scaleSceneView(size == 7 ? 0.85f : 0.72f);
        scene.setSceneOffsetY(-0.5f);
        scene.showBasePlate(size, 5);
    }

    @PonderScene(groups = { WIRELESS_POWER, COVER_RECEIVER, COVER_RECEIVER_4A }, file = "ponder_gt_base", order = 1)
    public static void connect(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("hv_wireless_grid", "Getting Power into the Wireless Grid");
        var demo = new WirelessEnergyScenes(scene, util, 7);
        demo.interfaceAndOwner();
        demo.bindBuffer();
        scene.markAsFinished();
    }

    @PonderScene(groups = WIRELESS_POWER, file = "ponder_gt_base", order = 2)
    public static void consume(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("hv_wireless_load", "Powering a Reactor and Reading the Monitor");
        var demo = new WirelessEnergyScenes(scene, util, 9);
        demo.powerReactor();
        scene.markAsFinished();
    }

    @PonderScene(groups = { WIRELESS_POWER, POWER_SUBSTATION }, file = "ponder_gt_base", order = 3)
    public static void substation(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("hv_wireless_substation", "Binding a Power Substation and Exporting EU");
        var demo = new WirelessEnergyScenes(scene, util, 9);
        demo.exportEnergy();
        scene.markAsFinished();
    }

    private void interfaceAndOwner() {
        scene.focus(Vec3.atCenterOf(INTERFACE), 1.65f);
        placeInterface();
        reveal(INTERFACE);
        explain(
            INTERFACE, PonderPalette.INPUT,
            "A Wireless Energy Interface feeds your grid. Its marked front accepts EU or FE from a local source."
        );
        click(INTERFACE, GTItems.TOOL_DATA_STICK);
        say(
            "Right-click the interface with a Data Stick to bind it to your grid. Members of an FTB team share one grid."
        );
        scene.overlay().showControls(util.vector().topOf(INTERFACE), Pointing.DOWN, 60)
            .leftClick().withItem(GTItems.TOOL_DATA_STICK.asStack());
        scene.overlay().showOutline(PonderPalette.RED, INTERFACE, util.select().position(INTERFACE), 60);
        say(
            "Left-click with the Data Stick to unbind it. Use the same two clicks on wireless energy and dynamo hatches."
        );
        click(INTERFACE, GTItems.TOOL_DATA_STICK);
        scene.idle(45);
        scene.effects().indicateSuccess(INTERFACE);
        scene.idle(20);
        turbine(MV);
        reveal(TURBINE);
        scene.world().setMachineWorking(TURBINE, true);
        explain(
            TURBINE, PonderPalette.OUTPUT,
            "Point the MV turbine's output directly into the interface. A remote machine will draw from the same grid."
        );
        scene.resetFocus();
    }

    private void bindBuffer() {
        scene.addKeyframe();
        placeMonitor();
        reveal(MONITOR);
        scene.overlay().showControls(util.vector().topOf(MONITOR), Pointing.DOWN, 45).rightClick();
        say("Open the Wireless Energy Monitor. Check both the stored EU and the limit on each transfer.");
        placeBuffer(0);
        monitor(
            0, 0, 0, Status.ALL,
            "With transfer limits enabled, a new grid starts at zero EU/t. The running turbine cannot fill it yet."
        );

        reveal(BUFFER);
        scene.focus(Vec3.atCenterOf(BUFFER), 1.55f);
        fillBuffer(1);
        scene.mui(
            util.vector().topOf(BUFFER), 100,
            new PonderEnergyBuffer(0, 0).withBatteries(GTItems.BATTERY_MV_LITHIUM, 1)
        );
        say("Put one MV battery in a battery buffer. Its voltage tier counts even when the battery is empty.");
        click(BUFFER, SFTItems.WIRELESS_ENERGY_BINDING_TOOL);
        say("Right-click the buffer with the Wireless Energy Binding Tool. It sets the grid's transfer limit.");
        scene.effects().indicateSuccess(BUFFER);
        scene.resetFocus();
        long stored = monitor(
            0, V[MV], 0, Status.ALL,
            "One MV battery allows 128 EU per transfer. The turbine now adds 128 EU every tick."
        );

        scene.addKeyframe();
        fillBuffer(4);
        scene.mui(
            util.vector().topOf(BUFFER), 100,
            new PonderEnergyBuffer(0, 0).withBatteries(GTItems.BATTERY_MV_LITHIUM, 4)
        );
        say(
            "Fill all four slots. The limit is the sum of the battery voltages. The grid checks the binding every 10 seconds."
        );
        click(BUFFER, SFTItems.WIRELESS_ENERGY_BINDING_TOOL);
        say("Bind again to refresh immediately. Keep the buffer in place with the batteries inside.");
        monitor(
            stored, V[MV], 0, Status.ALL,
            "The limit is now 512 EU/t per transfer. The same turbine still generates only 128 EU/t."
        );
        var macerator = INTERFACE.east(3);
        placeMachine(scene, macerator, GTMachines.MACERATOR[MV].getBlock(), Direction.NORTH);
        reveal(macerator);
        var receiver = SFTItems.WIRELESS_ENERGY_RECEIVE_COVERS[MV];
        click(macerator, receiver);
        scene.text(
            100,
            "Use a wireless receiver cover on a single machine. Multiblocks can draw from this grid through a wireless hatch."
        );
        scene.idle(35);
        PonderCoverDemo.attach(scene, macerator, receiver.asStack(), IO.IN, Direction.UP);
        scene.effects().indicateSuccess(macerator);
        scene.world().setMachineWorking(macerator, true);
        scene.idle(75);
    }

    private void powerReactor() {
        var select = util.select();
        turbine(MV);
        placeInterface();
        placeBuffer(4);
        placeMonitor();
        scene.world().showSection(
            select.fromTo(TURBINE, INTERFACE).add(select.position(BUFFER))
                .add(select.position(MONITOR)),
            Direction.DOWN
        );
        scene.idle(20);
        scene.world().setMachineWorking(TURBINE, true);
        say(
            "Start with some stored EU. The MV turbine supplies 128 EU/t and four MV batteries allow 512 EU per transfer."
        );

        var reactor = new PonderMultiblock(
            GTMultiMachines.LARGE_CHEMICAL_REACTOR.get(),
            util.grid().at(5, 1, 3), Direction.NORTH, GTBlocks.CASING_PTFE_INERT.get()
        );
        var controller = reactor.getController();
        var hatch = controller.west().below();
        reactor.placeController(scene, util);
        reactor.build(scene, util, 10);
        reactor.install(
            scene, select.fromTo(controller.west(), controller.west().above()),
            GTMachines.FLUID_IMPORT_HATCH[MV].getBlock()
        );
        reactor.install(
            scene, select.fromTo(controller.east(), controller.east().above()),
            GTMachines.FLUID_EXPORT_HATCH[MV].getBlock()
        );
        reactor.install(scene, select.position(controller.east().below()), GTMachines.MAINTENANCE_HATCH.getBlock());
        scene.focus(Vec3.atCenterOf(controller), 1.65f);
        scene.addKeyframe();
        reactor.install(scene, select.position(hatch), SFTPartMachines.WIRELESS_ENERGY_INPUT_HATCH[HV].getBlock());
        reactor.form(scene);
        scene.idle(16);
        explain(
            hatch, PonderPalette.INPUT,
            "Install a Wireless Energy Hatch in an energy input position. This HV hatch supplies the reactor without a cable."
        );
        click(hatch, GTItems.TOOL_DATA_STICK);
        say(
            "Right-click the hatch with a Data Stick as a member of the same team. The interface and hatch now share stored EU."
        );
        scene.effects().indicateSuccess(hatch);
        explain(
            hatch, PonderPalette.BLUE,
            "A 2 A HV hatch can take 1024 EU/t, but this grid allows only 512 EU per transfer. Both limits apply."
        );

        var recipe = new PonderGTRecipePanel(
            GTRecipeTypes.LARGE_CHEMICAL_RECIPES, GTCEu.id("ethylene_from_ethanol"), 20, 40
        );
        scene.text(
            95,
            "The HV reactor draws 480 EU/t while making ethylene. Watch the grid while the reactor runs continuously."
        );
        recipe.show(scene, util.vector().topOf(controller), 35);
        scene.idle(recipe.insertTicks());
        scene.world().setMachineWorking(controller, true);
        scene.idle(recipe.workTicks() + 40);
        scene.resetFocus();

        scene.addKeyframe();
        scene.overlay().showControls(util.vector().topOf(MONITOR.west()), Pointing.DOWN, 65)
            .rightClick().withItem(SFTItems.WIRELESS_ENERGY_TERMINAL.asStack());
        say(
            "The Wireless Energy Terminal opens the same readings on the go. The third button cycles through All, In and Out."
        );
        long stored = monitor(
            160000, V[MV], 480, Status.IN,
            "Select In to see the turbine's 128 EU/t entering the grid. The total can still fall while power is coming in."
        );
        stored = monitor(
            stored, V[MV], 480, Status.OUT,
            "Select Out to see the reactor drawing 480 EU/t once its hatch buffer is full. The list below identifies each load."
        );
        stored = monitor(
            stored, V[MV], 480, Status.ALL,
            "All shows the balance. The grid loses 352 EU/t. More batteries raise the limit but cannot cover this deficit."
        );

        scene.addKeyframe();
        scene.world().hideSection(select.position(TURBINE), Direction.UP);
        scene.idle(15);
        turbine(HV);
        reveal(TURBINE);
        scene.world().setMachineWorking(TURBINE, true);
        explain(
            TURBINE, PonderPalette.GREEN,
            "Replace the MV turbine with a fueled HV turbine. Leave the batteries, interface and reactor unchanged."
        );
        monitor(
            stored, V[HV], 480, Status.ALL,
            "Now 512 EU/t comes in and 480 EU/t goes out. The grid gains 32 EU/t while the same reactor keeps working."
        );
        scene.effects().indicateSuccess(controller);
        scene.idle(25);
    }

    private void exportEnergy() {
        var station = new PonderMultiblock(
            GTMultiMachines.POWER_SUBSTATION.get(),
            util.grid().at(2, 1, 2), Direction.NORTH, GTBlocks.CASING_PALLADIUM_SUBSTATION.get()
        );
        var select = util.select();
        var controller = station.getController();
        var input = controller.west();
        var dynamo = controller.east();
        var cells = select.fromTo(controller.above(2).south().west(), controller.above(2).south(3).east());
        station.placeController(scene, util);
        station.placeBlocks(scene);
        station.install(scene, select.position(input), GTMachines.ENERGY_INPUT_HATCH[HV].getBlock());
        station.install(scene, select.position(controller.above()), GTMachines.MAINTENANCE_HATCH.getBlock());
        var corner = controller.west(2);
        scene.world().showSection(
            select.fromTo(corner, corner.east(4).south(4).above())
                .substract(select.position(controller)),
            Direction.DOWN
        );
        scene.idle(20);
        scene.world().setBlocks(cells, GTBlocks.BATTERY_LAPOTRONIC_EV.getDefaultState());
        scene.world().showSection(cells, Direction.DOWN);
        scene.idle(20);
        scene.overlay().showOutlineWithText(cells, 100).colored(PonderPalette.BLUE)
            .text(
                "For a higher limit, build a Power Substation with real battery blocks. Empty casings add no capacity."
            );
        scene.idle(110);
        scene.world().showSection(
            select.fromTo(corner.above(2), corner.east(4).south(4).above(3))
                .substract(cells),
            Direction.DOWN
        );
        scene.idle(20);

        scene.addKeyframe();
        station.install(scene, select.position(dynamo), SFTPartMachines.WIRELESS_ENERGY_OUTPUT_HATCH[HV].getBlock());
        station.form(scene);
        scene.idle(15);
        explain(
            dynamo, PonderPalette.OUTPUT,
            "A Wireless Dynamo Hatch sends EU from a multiblock into the grid. Install it in a compatible energy output position."
        );
        click(dynamo, GTItems.TOOL_DATA_STICK);
        say(
            "Bind the dynamo hatch with a Data Stick. It can send power directly, without a separate Wireless Energy Interface."
        );
        scene.effects().indicateSuccess(dynamo);
        scene.addKeyframe();
        click(controller, SFTItems.WIRELESS_ENERGY_TERMINAL);
        say(
            "Right-click the formed controller with the binding tool or the Wireless Energy Terminal. This replaces the previous buffer binding."
        );
        var monitor = controller.east(3);
        placeMachine(scene, monitor, SFTSingleMachines.WIRELESS_ENERGY_MONITOR.getBlock(), Direction.NORTH);
        reveal(monitor);
        scene.mui(util.vector().topOf(monitor), 100, new WirelessEnergyPanel(controller, 0, 0, 0, Status.ALL));
        say(
            "The new limit is the station's capacity divided by 160. Binding sets a limit without moving any stored energy."
        );

        var generator = input.north();
        placeMachine(scene, generator, GTMachines.STEAM_TURBINE[HV].getBlock(), Direction.SOUTH);
        reveal(generator);
        scene.world().setMachineWorking(generator, true);
        explain(
            input, PonderPalette.INPUT,
            "Feed the station through a wired energy hatch. Its wireless dynamo now exports the available EU to your grid."
        );
        scene.effects().indicateSuccess(dynamo);
        scene.effects().indicateSuccess(monitor);
        scene.idle(25);
        scene.mui(util.vector().topOf(monitor), 100, (level, tick) -> {
            if (!(level.getBlockEntity(controller) instanceof PowerSubstationMachine machine)) {
                return null;
            }
            long surplus = Math.max(0, V[HV] - machine.getPassiveDrain());
            return new WirelessEnergyPanel(controller, 0, surplus, 0, Status.IN).build(level, tick);
        });
        say("The station consumes a little power itself. Only the remaining EU reaches the grid through the dynamo.");
        scene.overlay().showOutline(PonderPalette.RED, controller, select.position(controller), 95);
        say(
            "If transfers stop, check the binding shown on the monitor. An invalid station or an empty battery buffer gives a zero limit at the next check."
        );
    }

    private void placeInterface() {
        placeMachine(scene, INTERFACE, SFTPartMachines.WIRELESS_ENERGY_INTERFACE.getBlock(), Direction.WEST);
    }

    private void turbine(int tier) {
        placeMachine(scene, TURBINE, GTMachines.STEAM_TURBINE[tier].getBlock(), Direction.EAST);
    }

    private void placeMonitor() {
        placeMachine(scene, MONITOR, SFTSingleMachines.WIRELESS_ENERGY_MONITOR.getBlock(), Direction.NORTH);
    }

    private void placeBuffer(int batteries) {
        placeMachine(scene, BUFFER, GTMachines.BATTERY_BUFFER_4[MV].getBlock(), Direction.NORTH);
        fillBuffer(batteries);
    }

    private void fillBuffer(int batteries) {
        scene.world().modifyBlockEntity(BUFFER, BatteryBufferMachine.class, buffer -> {
            for (int i = 0; i < batteries; i++) {
                buffer.getBatteryInventory().setStackInSlot(i, GTItems.BATTERY_MV_LITHIUM.asStack());
            }
        });
    }

    private long monitor(long stored, long input, long output, Status filter, String caption) {
        var panel = new WirelessEnergyPanel(BUFFER, stored, input, output, filter);
        scene.overlay().showOutline(PonderPalette.BLUE, MONITOR, util.select().position(MONITOR), 100);
        scene.mui(util.vector().topOf(MONITOR), 100, panel);
        say(caption);
        return panel.storedAfter(100);
    }

    private void click(BlockPos pos, ItemLike item) {
        scene.overlay().showControls(util.vector().topOf(pos), Pointing.DOWN, 60)
            .rightClick().withItem(item.asItem().getDefaultInstance());
        scene.overlay().showOutline(PonderPalette.GREEN, pos, util.select().position(pos), 60);
    }

    private void reveal(BlockPos pos) {
        scene.world().showSection(util.select().position(pos), Direction.DOWN);
        scene.idle(18);
    }

    private void say(String caption) {
        scene.text(100, caption);
        scene.idle(110);
    }

    private void explain(BlockPos pos, PonderPalette color, String caption) {
        scene.overlay().showOutlineWithText(util.select().position(pos), 100).colored(color).text(caption);
        scene.idle(110);
    }
}
