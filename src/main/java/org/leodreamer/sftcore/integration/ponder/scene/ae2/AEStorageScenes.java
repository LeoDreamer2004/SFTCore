package org.leodreamer.sftcore.integration.ponder.scene.ae2;

import org.leodreamer.sftcore.integration.ponder.api.SFTSceneBuilder;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderScene;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderSceneScanned;
import org.leodreamer.sftcore.integration.ponder.api.annotation.WithPonderTags;

import net.minecraft.core.Direction;

import appeng.core.definitions.AEItems;
import com.glodblock.github.extendedae.common.EAESingletons;
import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuildingUtil;

import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup.*;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderTag.AE_STORAGE;

@PonderSceneScanned
@WithPonderTags(AE_STORAGE)
public class AEStorageScenes {

    @PonderScene(
        groups = { IMPORT_BUS, EXPORT_BUS },
        file = "ponder_import_export_bus"
    )
    public static void portBuses(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("import_export_bus", "Importing and Exporting Items");
        var sel = util.select();
        var vec = util.vector();
        var pos = util.grid();

        scene.showBasePlate();
        scene.idle(20);
        scene.world().showSection(sel.position(4, 1, 3), Direction.DOWN);
        scene.world().showSection(sel.fromTo(4, 1, 4, 2, 1, 4), Direction.DOWN);
        scene.idle(20);
        scene.text(
            60, "Import and Export Buses move items directly between the network and adjacent inventories."
        );
        scene.idle(80);
        scene.world().showSection(sel.fromTo(2, 1, 2, 1, 1, 2), Direction.DOWN);
        scene.idle(10);
        scene.world().showSection(sel.fromTo(1, 1, 3, 1, 1, 4), Direction.DOWN);
        scene.rotateCameraY(-90);
        scene.idle(40);
        scene.overlay()
            .showOutlineWithText(sel.position(1, 1, 3), 60)
            .colored(PonderPalette.BLUE)
            .text("An Export Bus pushes items from the network into the target inventory.")
            .pointAt(vec.of(1.5, 1.5, 3.5))
            .attachKeyFrame();
        scene.idle(80);
        scene.text(
            80,
            "Unlike an Import Bus, an Export Bus needs a filter to know which items to send."
        );
        scene.idle(80);

        var crystal = AEItems.CERTUS_QUARTZ_CRYSTAL.stack();
        scene.overlay().showControls(vec.of(1.5, 1.5, 3.25), Pointing.DOWN, 40).withItem(crystal);
        scene.idle(40);
        scene.rotateCameraY(90);
        scene.idle(30);
        scene.world().showSection(sel.position(4, 2, 3), Direction.DOWN);
        scene.idle(10);
        scene.world().showSection(sel.position(1, 1, 1), Direction.NORTH);
        scene.idle(30);
        var item = scene.world().createItemEntity(vec.of(4.5, 5, 3.5), crystal);
        scene.idle(10);
        scene.world().killEntity(item);

        scene.idle(10);
        scene.world().flapFunnel(pos.at(1, 1, 1), true);
        item = scene.world().createItemEntity(vec.of(1.5, 1.25, 1.5), crystal);
        scene.idle(80);
        scene.world().killEntity(item);
        scene.world().hideSection(sel.position(1, 1, 1), Direction.UP);
        scene.world().hideSection(sel.position(4, 2, 3), Direction.UP);
        scene.world().hideSection(sel.fromTo(1, 1, 3, 1, 1, 4), Direction.UP);

        scene.idle(40);
        scene.world().showSection(sel.position(2, 1, 3), Direction.DOWN);
        scene.idle(40);
        scene.rotateCameraY(-90);
        scene.overlay()
            .showOutlineWithText(sel.position(2, 1, 3), 60)
            .colored(PonderPalette.GREEN)
            .text("An Import Bus pulls items from the target inventory into the network.")
            .pointAt(vec.of(2.5, 1.5, 3.5))
            .attachKeyFrame();
        scene.idle(80);
        scene.text(60, "Import Buses also support filters.");
        scene.idle(60);
        scene.overlay().showControls(vec.of(2.5, 1.5, 3.25), Pointing.DOWN, 40).withItem(crystal);
        scene.idle(40);
        scene.world().showSection(sel.position(4, 1, 2), Direction.NORTH);
        scene.idle(10);
        scene.world().showSection(sel.position(2, 2, 2), Direction.DOWN);
        scene.rotateCameraY(90);
        scene.idle(40);
        item = scene.world().createItemEntity(vec.of(2.5, 5, 2.5), crystal);
        scene.idle(10);
        scene.world().killEntity(item);
        scene.idle(10);
        scene.world().flapFunnel(pos.at(4, 1, 2), true);
        scene.world().createItemEntity(vec.of(4.5, 1.25, 2.5), crystal);
        scene.idle(20);
    }

    @PonderScene(groups = IO_PORT, file = "ponder_io_port")
    public static void ioPort(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("io_port", "Organizing Storage with IO Ports");
        var sel = util.select();
        var vec = util.vector();

        scene.world().showSection(sel.fromTo(0, 0, 0, 9, 0, 9), Direction.UP);
        scene.idle(20);
        scene.world().showSection(sel.fromTo(3, 1, 4, 5, 1, 4), Direction.DOWN);
        scene.idle(20);
        scene.overlay()
            .showOutlineWithText(sel.position(4, 1, 4), 80)
            .colored(PonderPalette.GREEN)
            .text(
                "An IO Port rapidly transfers contents between storage cells and the ME network in either direction."
            )
            .pointAt(vec.of(4.5, 2, 4.5));
        scene.idle(100);
        scene.world().showSection(sel.fromTo(0, 1, 0, 4, 1, 3), Direction.DOWN);
        scene.text(60, "Use it to transfer items from the network into storage cells.")
            .attachKeyFrame();
        scene.idle(60);

        scene.world().hideSection(sel.fromTo(0, 1, 0, 4, 1, 3), Direction.UP);
        scene.idle(20);
        scene.rotateCameraY(90);
        scene.idle(20);
        scene.world().showSection(sel.fromTo(4, 1, 5, 6, 1, 8), Direction.DOWN);
        scene.idle(20);
        scene.text(60, "You can also empty and reorganize cells from your ME Drives.")
            .attachKeyFrame();
        scene.idle(60);
    }

    @PonderScene(groups = IO_PORT, file = "ponder_io_port_output", order = 1)
    public static void ioPortOutput(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("io_port_output", "Bulk Output with IO Ports");
        var sel = util.select();
        var vec = util.vector();

        scene.showBasePlate();
        scene.idle(20);
        scene.world().showSection(sel.fromTo(1, 1, 4, 3, 1, 4), Direction.DOWN);
        scene.idle(20);
        scene.text(60, "IO Ports transfer items at very high speed.");
        scene.rotateCameraY(180);
        scene.idle(80);
        scene.world().showSection(sel.fromTo(2, 1, 3, 2, 1, 2), Direction.DOWN);
        scene.text(
            100,
            "Paired with an Infinity Cell, an IO Port rapidly feeds Matter Condensers for Matter Balls or Singularities."
        );
        scene.idle(20);

        scene
            .overlay()
            .showControls(vec.of(2.5, 2, 4.5), Pointing.DOWN, 40)
            .withItem(EAESingletons.INFINITY_COBBLESTONE_CELL.getDefaultInstance());
        scene.idle(60);
        scene
            .overlay()
            .showControls(vec.of(2.5, 2, 2.5), Pointing.DOWN, 40)
            .withItem(AEItems.SINGULARITY.stack());

        scene.idle(40);
    }

    @PonderScene(groups = STORAGE_BUS, file = "ponder_storage_bus")
    public static void storageBus(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("storage_bus", "Using the ME Storage Bus");
        var sel = util.select();
        var vec = util.vector();

        scene.showBasePlate();
        scene.idle(20);
        scene.world().showSection(sel.fromTo(1, 1, 1, 1, 1, 3), Direction.DOWN);
        scene.text(60, "A Storage Bus lets the ME network read and write an external inventory.");
        scene.idle(80);
        scene.world().showSection(sel.fromTo(2, 1, 2, 4, 1, 2), Direction.DOWN);
        scene.idle(10);
        scene.world().showSection(sel.fromTo(4, 1, 3, 4, 2, 3), Direction.DOWN);
        scene.addKeyframe();
        scene.idle(10);
        scene.rotateCameraY(-180);
        scene.idle(40);
        var crystal = AEItems.CERTUS_QUARTZ_CRYSTAL.stack();
        var item = scene.world().createItemEntity(vec.of(4.5, 5, 3.5), crystal);
        scene.idle(15);
        scene.world().killEntity(item);
        scene.idle(40);
        scene.overlay().showControls(vec.of(2, 1.5, 2.75), Pointing.RIGHT, 40).withItem(crystal);
    }

    @PonderScene(
        groups = { STORAGE_BUS, INTERFACE },
        file = "ponder_storage_bus_interface_interaction",
        order = 1
    )
    public static void subnetwork(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("storage_subnetwork", "Building a Storage Subnetwork");
        var sel = util.select();
        var vec = util.vector();

        scene.showBasePlate();
        scene.idle(20);
        scene.world().showSection(sel.fromTo(1, 1, 1, 1, 1, 3), Direction.DOWN);
        scene.idle(10);

        scene.world().showSection(sel.fromTo(5, 1, 1, 5, 1, 4), Direction.DOWN);
        scene.text(60, "To let one network access the storage of another:")
            .attachKeyFrame();
        scene.idle(60);
        scene.idle(30);
        scene.world().showSection(sel.fromTo(2, 1, 2, 3, 1, 2), Direction.DOWN);
        scene.idle(10);
        scene.world().showSection(sel.position(4, 1, 2), Direction.DOWN);
        scene.idle(20);
        scene.overlay()
            .showOutlineWithText(sel.fromTo(3, 1, 2, 4, 1, 2), 60)
            .colored(PonderPalette.BLUE)
            .text("Point a Storage Bus directly into an ME Interface.")
            .pointAt(vec.of(4, 1.5, 2.5))
            .attachKeyFrame()
            .placeNearTarget();
        scene.idle(80);
        scene.overlay()
            .showOutlineWithText(sel.position(3, 1, 2), 60)
            .colored(PonderPalette.GREEN)
            .text("The network on the Storage Bus side (the main network)...")
            .pointAt(vec.of(3.5, 1.5, 2.5))
            .placeNearTarget();
        scene.idle(80);
        scene.overlay()
            .showOutlineWithText(sel.position(4, 1, 2), 60)
            .colored(PonderPalette.RED)
            .text("...can access all storage on the ME Interface side (the subnetwork).")
            .pointAt(vec.of(4.5, 1.5, 2.5))
            .placeNearTarget();
        scene.idle(80);
        scene.text(40, "The reverse does not work.")
            .pointAt(vec.of(4.5, 1.5, 2.5))
            .placeNearTarget();
        scene.idle(60);
        scene.text(
            100,
            "Configure the Storage Bus to set read/write access and filters between the main network and subnetwork."
        )
            .pointAt(vec.of(3, 2.5, 2))
            .attachKeyFrame();
        scene.overlay().showControls(vec.of(3.5, 2.5, 2), Pointing.DOWN, 100).rightClick();
        scene.idle(120);
        scene.addKeyframe();
        scene.rotateCameraY(90);
        scene.idle(30);
        scene.world().showSection(sel.position(5, 2, 4), Direction.DOWN);
        scene.idle(20);
        var crystal = AEItems.CERTUS_QUARTZ_CRYSTAL.stack();
        var item = scene.world().createItemEntity(vec.of(5.5, 5, 4.5), crystal);
        scene.idle(15);
        scene.world().killEntity(item);
        scene.idle(20);
        scene.overlay().showControls(vec.of(1.5, 2, 1.5), Pointing.DOWN, 40).withItem(crystal);
        scene.idle(20);
    }
}
