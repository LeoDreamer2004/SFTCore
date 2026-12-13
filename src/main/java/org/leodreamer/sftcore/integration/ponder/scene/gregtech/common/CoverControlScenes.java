package org.leodreamer.sftcore.integration.ponder.scene.gregtech.common;

import org.leodreamer.sftcore.integration.ponder.api.SFTSceneBuilder;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderScene;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderSceneScanned;
import org.leodreamer.sftcore.integration.ponder.api.annotation.WithPonderTags;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderCoverDemo;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderEnergyBuffer;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.item.tool.GTToolType;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMachines;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RedStoneWireBlock;
import net.minecraft.world.level.block.RedstoneLampBlock;

import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuildingUtil;

import javax.annotation.ParametersAreNonnullByDefault;

import static com.gregtechceu.gtceu.api.GTValues.LV;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup.*;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderTag.GT_COVERS;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@PonderSceneScanned
@WithPonderTags(GT_COVERS)
public final class CoverControlScenes {

    @PonderScene(groups = COVER_CONTROLLER, file = "ponder_gt_base")
    public static void controller(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("gt_cover_controller", "Switching a machine with redstone");
        var d = new PonderCoverDemo(scene, util, COVER_CONTROLLER.representative());
        d.machine(GTMachines.MACERATOR[LV]);
        scene.world().setMachineWorking(d.host, true);
        d.install("The machine controller listens to redstone on its own face. Choose the machine as the target.");
        d.caption("By default a signal pauses the machine. Remove the signal to let it work again.");
        d.place(d.adjacent, Blocks.REDSTONE_BLOCK.defaultBlockState());
        scene.world().setMachineWorking(d.host, false);
        scene.idle(50);
        scene.world().setBlock(d.adjacent, Blocks.AIR.defaultBlockState());
        scene.world().setMachineWorking(d.host, true);
        scene.idle(40);
        d.caption("Set a minimum signal, invert the condition or select another controllable cover on this machine.");
        d.tool(GTToolType.SCREWDRIVER);
        scene.idle(90);
        scene.markAsFinished();
    }

    @PonderScene(groups = COVER_SHUTTER, file = "ponder_gt_base")
    public static void shutter(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("gt_cover_shutter", "Opening and closing a port");
        var d = new PonderCoverDemo(scene, util, COVER_SHUTTER.representative());
        d.machine(GTMachines.STEEL_CRATE);
        d.install("A closed shutter blocks item and fluid access on this face. Other faces remain usable.");
        d.caption("Right-click with a soft mallet to open the shutter. Another click closes it.");
        d.tool(GTToolType.SOFT_MALLET);
        scene.idle(45);
        d.highlight(d.host, PonderPalette.INPUT);
        scene.idle(45);
        d.caption("For an automatic gate, install a machine controller on another face and select the shutter.");
        d.attach(
            d.host, GTItems.COVER_MACHINE_CONTROLLER.asStack(),
            IO.OUT, Direction.UP
        );
        d.sample(d.host, GTItems.COVER_MACHINE_CONTROLLER.asStack());
        scene.idle(90);
        scene.markAsFinished();
    }

    @PonderScene(groups = COVER_ENDER_SIGNAL, file = "ponder_gt_base")
    public static void enderSignal(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("gt_cover_ender_signal", "Sending redstone by channel");
        var d = new PonderCoverDemo(scene, util, COVER_ENDER_SIGNAL.representative());
        d.machine(GTMachines.STEEL_CRATE);
        d.install("An ender redstone link carries a redstone signal between two covers without a wire.");
        d.wide();
        d.machine(d.remote, GTMachines.STEEL_CRATE);
        CoverTransportScenes.link(d);
        d.place(d.adjacent, Blocks.REDSTONE_BLOCK.defaultBlockState());
        var lamp = d.remote.north();
        d.place(lamp, Blocks.REDSTONE_LAMP.defaultBlockState().setValue(RedstoneLampBlock.LIT, true));
        scene.effects().indicateRedstone(lamp);
        scene.idle(60);
        scene.world().setBlock(d.adjacent, Blocks.AIR.defaultBlockState());
        scene.world().setBlock(lamp, Blocks.REDSTONE_LAMP.defaultBlockState());
        scene.idle(35);
        scene.markAsFinished();
    }

    @PonderScene(groups = COVER_ACTIVITY, file = "ponder_gt_base")
    public static void activity(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("gt_cover_activity", "Detecting a running machine");
        var d = new PonderCoverDemo(scene, util, COVER_ACTIVITY.representative());
        d.machine(GTMachines.MACERATOR[LV]);
        d.install("The activity detector outputs strength 15 while a recipe runs and 0 when idle.");
        d.place(d.adjacent, Blocks.REDSTONE_LAMP.defaultBlockState());
        scene.idle(20);
        scene.world().setMachineWorking(d.host, true);
        d.lamp(true);
        scene.idle(50);
        scene.world().setMachineWorking(d.host, false);
        d.lamp(false);
        scene.idle(25);
        d.caption("Invert the detector with a screwdriver if the lamp should light up when production stops.");
        d.tool(GTToolType.SCREWDRIVER);
        scene.idle(45);
        d.lamp(true);
        scene.idle(45);
        scene.markAsFinished();
    }

    @PonderScene(groups = COVER_PROGRESS, file = "ponder_gt_base")
    public static void progress(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("gt_cover_progress", "Measuring recipe progress");
        var d = new PonderCoverDemo(scene, util, COVER_PROGRESS.representative());
        d.machine(GTMachines.MACERATOR[LV]);
        d.install("The advanced activity detector reports recipe progress. Its signal rises as the batch finishes.");
        d.caption("Watch the dust brighten during one cycle. The signal resets when there is no recipe.");
        d.place(d.adjacent, Blocks.REDSTONE_WIRE.defaultBlockState());
        scene.world().setMachineWorking(d.host, true);
        for (int i = 0; i <= 15; i++) {
            scene.world().setBlock(
                d.adjacent, Blocks.REDSTONE_WIRE.defaultBlockState()
                    .setValue(RedStoneWireBlock.POWER, i)
            );
            scene.idle(5);
        }
        scene.world().setMachineWorking(d.host, false);
        scene.world().setBlock(d.adjacent, Blocks.REDSTONE_WIRE.defaultBlockState());
        scene.idle(35);
        scene.markAsFinished();
    }

    @PonderScene(groups = COVER_INVENTORY, file = "ponder_gt_base")
    public static void inventory(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("gt_cover_inventory", "Reading an inventory");
        var d = new PonderCoverDemo(scene, util, COVER_INVENTORY.representative());
        d.machine(GTMachines.STEEL_CRATE);
        d.install(
            "The item detector measures the fraction of inventory space in use. A fuller crate gives a stronger signal."
        );
        level(d, new ItemStack(Items.COPPER_INGOT, 64));
        scene.markAsFinished();
    }

    @PonderScene(groups = COVER_TANK, file = "ponder_gt_base")
    public static void tank(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("gt_cover_tank", "Reading a tank");
        var d = new PonderCoverDemo(scene, util, COVER_TANK.representative());
        d.machine(GTMachines.STEEL_DRUM);
        d.install("The fluid detector measures how full the tank is. The signal falls as fluid is drained.");
        level(d, new ItemStack(Items.WATER_BUCKET));
        scene.markAsFinished();
    }

    @PonderScene(groups = COVER_ENERGY, file = "ponder_gt_base")
    public static void energy(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("gt_cover_energy", "Reading stored energy");
        var d = new PonderCoverDemo(scene, util, COVER_ENERGY.representative());
        d.machine(GTMachines.MACERATOR[LV]);
        d.install("The energy detector reads stored EU. It does not measure the power flowing through a cable.");
        scene.mui(d.face, 65, new PonderEnergyBuffer(0, 32));
        level(d, ItemStack.EMPTY);
        scene.markAsFinished();
    }

    private static void level(PonderCoverDemo d, ItemStack sample) {
        d.caption("A lamp only distinguishes zero from a positive signal. Use redstone dust to read the strength.");
        d.place(d.adjacent, Blocks.REDSTONE_LAMP.defaultBlockState());
        if (!sample.isEmpty()) {
            d.sample(d.host, sample);
        }
        d.scene.idle(35);
        d.lamp(true);
        d.scene.idle(55);
        d.caption("A screwdriver inverts the output. An empty buffer can then trigger a refill.");
        d.tool(GTToolType.SCREWDRIVER);
        d.scene.idle(45);
        d.lamp(false);
        d.scene.idle(45);
    }

    @PonderScene(groups = COVER_ITEM_LIMITS, file = "ponder_gt_base")
    public static void itemLimits(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("gt_cover_item_limits", "Setting item thresholds");
        var d = new PonderCoverDemo(scene, util, COVER_ITEM_LIMITS.representative());
        d.machine(GTMachines.STEEL_CRATE);
        d.install("Filter for copper and set the limits to 8 and 32. Other items will not affect the reading.");
        thresholds(d, new ItemStack(Items.COPPER_INGOT, 8), new ItemStack(Items.COPPER_INGOT, 32));
        scene.markAsFinished();
    }

    @PonderScene(groups = COVER_FLUID_LIMITS, file = "ponder_gt_base")
    public static void fluidLimits(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("gt_cover_fluid_limits", "Setting fluid thresholds");
        var d = new PonderCoverDemo(scene, util, COVER_FLUID_LIMITS.representative());
        d.machine(GTMachines.STEEL_DRUM);
        d.install("Choose water, then set the low and high marks to 1,000 and 4,000 mB.");
        thresholds(d, new ItemStack(Items.WATER_BUCKET), new ItemStack(Items.WATER_BUCKET, 4));
        scene.markAsFinished();
    }

    @PonderScene(groups = COVER_ENERGY_LIMITS, file = "ponder_gt_base")
    public static void energyLimits(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("gt_cover_energy_limits", "Switching at two charge levels");
        var d = new PonderCoverDemo(scene, util, COVER_ENERGY_LIMITS.representative());
        d.machine(GTMachines.MACERATOR[LV]);
        d.install("Set a low charge of 20%% and a high charge of 80%%. You can also enter limits in EU.");
        thresholds(d, ItemStack.EMPTY, ItemStack.EMPTY);
        scene.markAsFinished();
    }

    private static void thresholds(PonderCoverDemo d, ItemStack low, ItemStack high) {
        d.caption("With latching enabled, the low mark turns the signal on. It stays on as the buffer refills.");
        d.place(d.adjacent, Blocks.REDSTONE_LAMP.defaultBlockState());
        d.scene.idle(25);
        d.lamp(true);
        if (low.isEmpty()) {
            d.scene.mui(d.face, 45, new PonderEnergyBuffer(410, 16));
        } else {
            d.sample(d.host, low);
        }
        d.scene.idle(65);
        d.caption("The high mark switches it off. A small drop will not start another refill cycle.");
        if (high.isEmpty()) {
            d.scene.mui(d.face, 55, new PonderEnergyBuffer(1130, 16));
        } else {
            d.sample(d.host, high);
        }
        d.scene.idle(35);
        d.lamp(false);
        d.scene.idle(55);
    }

    @PonderScene(groups = COVER_MAINTENANCE, file = "ponder_gt_base")
    public static void maintenance(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("gt_cover_maintenance", "Signalling maintenance problems");
        var d = new PonderCoverDemo(scene, util, COVER_MAINTENANCE.representative());
        d.machine(GTMachines.MAINTENANCE_HATCH);
        d.install("When maintenance is enabled, fit this detector to the maintenance hatch of a multiblock.");
        d.caption("A fault lights the lamp. Fix the problems listed by the hatch and the signal clears.");
        d.place(d.adjacent, Blocks.REDSTONE_LAMP.defaultBlockState());
        d.lamp(true);
        scene.idle(35);
        d.sample(d.host, GTItems.DUCT_TAPE.asStack());
        scene.idle(45);
        d.lamp(false);
        scene.idle(25);
        scene.markAsFinished();
    }

    @PonderScene(groups = COVER_MONITOR, file = "ponder_gt_base")
    public static void monitor(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("gt_cover_monitor", "Displaying live machine data");
        var d = new PonderCoverDemo(scene, util, COVER_MONITOR.representative());
        d.machine(GTMachines.MACERATOR[LV]);
        d.install("A computer monitor shows formatted text on the machine. Use placeholders for live readings.");
        d.caption("Open the editor with a screwdriver and choose a refresh interval, for example to watch stored EU.");
        d.tool(GTToolType.SCREWDRIVER);
        scene.idle(45);
        scene.mui(d.face, 55, new PonderEnergyBuffer(1600, -16));
        scene.idle(65);
        d.caption(
            "Sneak and right-click with a data stick to copy the layout. Right-click another screen to paste it."
        );
        scene.overlay().showControls(d.face, Pointing.DOWN, 45).rightClick().whileSneaking()
            .withItem(GTItems.TOOL_DATA_STICK.asStack());
        scene.idle(90);
        scene.markAsFinished();
    }

    @PonderScene(groups = COVER_TRANSMITTER, file = "ponder_gt_base")
    public static void transmitter(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("gt_cover_transmitter", "Linking a remote display");
        var d = new PonderCoverDemo(scene, util, COVER_TRANSMITTER.representative());
        d.machine(GTMachines.MACERATOR[LV]);
        d.install("A wireless transmitter identifies this machine and face for a remote monitor.");
        d.caption("Right-click the transmitter with a data stick to record its dimension, position and face.");
        scene.overlay().showControls(d.face, Pointing.DOWN, 40).rightClick()
            .withItem(GTItems.TOOL_DATA_STICK.asStack());
        scene.idle(90);
        d.wide();
        d.machine(d.remote, GTMachines.MONITOR);
        d.caption("Put the stick in the monitor's data slot and select that slot as the source for the display.");
        d.flow(d.host, d.remote).send(d.scene, GTItems.TOOL_DATA_STICK.asStack());
        scene.idle(45);
        d.highlight(d.remote, PonderPalette.OUTPUT);
        scene.idle(45);
        scene.markAsFinished();
    }

    @PonderScene(groups = COVER_STORAGE, file = "ponder_gt_base")
    public static void storage(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("gt_cover_storage", "Keeping tools on a machine");
        var d = new PonderCoverDemo(scene, util, COVER_STORAGE.representative());
        d.machine(GTMachines.LATHE[LV]);
        d.install("Add an 18-slot storage compartment to a machine. Only one storage cover fits per machine.");
        d.caption("Use a screwdriver to open it. Keep tools and spare parts here without filling recipe slots.");
        d.tool(GTToolType.SCREWDRIVER);
        scene.idle(45);
        d.sample(d.host, GTItems.DUCT_TAPE.asStack());
        scene.idle(45);
        scene.markAsFinished();
    }

    @PonderScene(groups = COVER_FACADE, file = "ponder_gt_base")
    public static void facade(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("gt_cover_facade", "Disguising a machine face");
        var d = new PonderCoverDemo(scene, util, COVER_FACADE.representative());
        d.machine(GTMachines.MACERATOR[LV]);
        d.install("A facade gives just one face the appearance of a block. Here the machine matches a brick wall.");
        d.place(d.host.east(), Blocks.BRICKS.defaultBlockState());
        scene.idle(25);
        d.caption("The machine behind the facade still works. Use a crowbar to expose the original face.");
        scene.world().setMachineWorking(d.host, true);
        d.tool(GTToolType.CROWBAR);
        scene.idle(45);
        d.remove();
        scene.idle(45);
        scene.markAsFinished();
    }

    @PonderScene(groups = COVER_SOLAR, file = "ponder_gt_base")
    public static void solar(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("gt_cover_solar", "Generating EU from sunlight");
        var d = new PonderCoverDemo(scene, util, COVER_SOLAR.representative(), Direction.UP);
        d.machine(GTMachines.MACERATOR[LV]);
        d.install("Solar panels go on top of a machine that accepts energy. Match the panel voltage to the machine.");
        d.caption("Direct sunlight charges the machine. A roof over the panel stops generation.");
        scene.effects().indicateSuccess(d.host);
        scene.idle(45);
        d.place(d.host.above(2), Blocks.STONE.defaultBlockState());
        d.highlight(d.host.above(2), PonderPalette.RED);
        scene.idle(50);
        scene.world().setBlock(d.host.above(2), Blocks.AIR.defaultBlockState());
        scene.effects().indicateSuccess(d.host);
        scene.idle(35);
        scene.markAsFinished();
    }
}
