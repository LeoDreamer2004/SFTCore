package org.leodreamer.sftcore.integration.ponder.scene.ae2;

import org.leodreamer.sftcore.integration.ponder.api.SFTSceneBuilder;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderScene;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderSceneScanned;
import org.leodreamer.sftcore.integration.ponder.api.annotation.WithPonderTags;

import net.minecraft.core.Direction;
import net.minecraft.world.item.Items;

import appeng.block.crafting.PatternProviderBlock;
import appeng.block.crafting.PushDirection;
import appeng.core.definitions.AEItems;
import appeng.core.definitions.AEParts;
import mekanism.common.registries.MekanismItems;
import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuildingUtil;

import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup.INFUSING_FACTORY;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderTag.AE_AUTOMATION_EXAMPLES;

@PonderSceneScanned
@WithPonderTags(AE_AUTOMATION_EXAMPLES)
public class AEAutomationExamplesScenes {

    @PonderScene(groups = INFUSING_FACTORY, file = "ponder_infusion_automation")
    public static void metallurgicInfuser(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("automation_metallurgic_infuser", "Automating the Metallurgic Infuser");
        var sel = util.select();
        var vec = util.vector();
        var pos = util.grid();

        scene.showBasePlate();

        scene.world().showSection(sel.fromTo(1, 1, 1, 1, 1, 3), Direction.DOWN);
        scene.world().showSection(sel.position(2, 1, 2), Direction.DOWN);

        scene.idle(20);

        scene.overlay()
            .showOutlineWithText(sel.position(2, 1, 2), 60)
            .colored(PonderPalette.GREEN)
            .text(
                "Automating a Metallurgic Infuser requires routing the base material and infusing agent into separate slots."
            )
            .pointAt(vec.of(2.5, 2, 2.5));
        scene.idle(80);
        scene.text(60, "Recall how a Pattern Provider distributes items through a subnetwork.");
        scene.rotateCameraY(180);
        scene.idle(80);
        scene.world().showSection(sel.position(1, 2, 2), Direction.DOWN);
        scene.text(
            80,
            "Place an ME Interface next to the Pattern Provider to start a local subnetwork."
        )
            .pointAt(vec.of(1.5, 2.5, 2.5))
            .attachKeyFrame()
            .placeNearTarget();
        scene.idle(80);

        scene.world().showSection(sel.position(2, 2, 2), Direction.WEST);
        scene.idle(40);
        scene.world().showSection(sel.fromTo(2, 1, 3, 2, 2, 3), Direction.NORTH);

        scene.idle(40);
        scene.text(60, "Power the subnetwork from the main network with Quartz Fiber.")
            .pointAt(vec.of(1.2, 0.5, 2.5))
            .placeNearTarget();
        scene.overlay()
            .showControls(vec.of(1.2, 0.5, 2.5), Pointing.RIGHT, 60)
            .withItem(AEParts.QUARTZ_FIBER.stack());

        scene.idle(100);

        scene.overlay().showOutline(PonderPalette.GREEN, new Object(), sel.position(2, 2, 2), 80);
        scene.overlay()
            .showOutlineWithText(sel.position(2, 1, 3), 80)
            .colored(PonderPalette.GREEN)
            .text(
                "Attach two Storage Buses to route items to the two input faces of the infuser."
            )
            .attachKeyFrame();
        scene.idle(100);

        scene.rotateCameraY(90);
        scene.text(
            80,
            "Point the Pattern Provider upward so it pushes only into the interface, not directly into the infuser."
        )
            .attachKeyFrame();
        scene.idle(100);

        scene.overlay()
            .showControls(vec.of(1.5, 1, 2), Pointing.RIGHT, 40)
            .withItem(AEItems.CERTUS_QUARTZ_WRENCH.stack())
            .rightClick();
        scene.world().modifyBlock(
            pos.at(1, 1, 2),
            (state) -> state.setValue(PatternProviderBlock.PUSH_DIRECTION, PushDirection.UP),
            false
        );
        scene.idle(60);
        scene.rotateCameraY(-90);

        scene.text(
            100,
            "Filter each Storage Bus so each ingredient goes to the right face."
        ).attachKeyFrame();
        scene.idle(40);
        scene.overlay()
            .showControls(vec.of(2.5, 2, 2.5), Pointing.DOWN, 80)
            .withItem(Items.IRON_INGOT.getDefaultInstance());
        scene.overlay()
            .showControls(vec.of(2, 1, 2.5), Pointing.RIGHT, 80)
            .withItem(MekanismItems.ENRICHED_REDSTONE.asStack());
        scene.idle(100);

        scene.text(40, "Open the Metallurgic Infuser's side configuration.")
            .pointAt(vec.of(2.5, 1.5, 2.5))
            .placeNearTarget();
        scene.idle(40);
        scene.overlay()
            .showOutlineWithText(sel.position(2, 2, 2), 60)
            .colored(PonderPalette.GREEN)
            .text("Set the top face to Input (red).")
            .pointAt(vec.of(2.5, 2, 2.5))
            .placeNearTarget();
        scene.idle(60);
        scene.overlay()
            .showOutlineWithText(sel.position(2, 1, 3), 60)
            .colored(PonderPalette.GREEN)
            .text("Set the side face to Extra (yellow).")
            .pointAt(vec.of(2, 1, 2.5))
            .placeNearTarget();
        scene.idle(80);

        scene.rotateCameraY(90);

        scene.overlay()
            .showOutlineWithText(sel.position(1, 1, 2), 80)
            .colored(PonderPalette.BLUE)
            .text("Set the face touching the Pattern Provider to Output (blue) and enable Auto-Eject.")
            .pointAt(vec.of(1.5, 1.5, 2.5))
            .placeNearTarget();

        scene.idle(100);

        scene.text(80, "Encode the pattern: 8 Iron Ingots + 1 Enriched Redstone -> 8 Infused Alloys.")
            .pointAt(vec.of(2, 1, 2.5))
            .attachKeyFrame();
        scene.overlay()
            .showControls(vec.of(2, 1.5, 2), Pointing.DOWN, 80)
            .withItem(AEItems.BLANK_PATTERN.stack());
        scene.idle(100);

        scene.text(
            80,
            "Automation is ready! Update the Storage Bus filters as needed when adding other recipes."
        );
        scene.idle(80);
    }
}
