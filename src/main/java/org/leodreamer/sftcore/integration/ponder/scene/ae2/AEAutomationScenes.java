package org.leodreamer.sftcore.integration.ponder.scene.ae2;

import org.leodreamer.sftcore.integration.ponder.api.SFTSceneBuilder;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderScene;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderSceneScanned;
import org.leodreamer.sftcore.integration.ponder.api.annotation.WithPonderTags;

import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import appeng.block.crafting.PatternProviderBlock;
import appeng.block.crafting.PushDirection;
import appeng.core.definitions.AEBlocks;
import appeng.core.definitions.AEItems;
import appeng.core.definitions.BlockDefinition;
import com.simibubi.create.AllItems;
import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuildingUtil;

import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup.*;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderTag.AE_AUTOMATION;

@PonderSceneScanned
@WithPonderTags(AE_AUTOMATION)
public class AEAutomationScenes {

    @PonderScene(groups = CPU, file = "ponder_crafting_processing_unit")
    public static void craftingCPU(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("crafting_cpu", "Constructing a Crafting CPU");
        scene.scaleSceneView(0.6f);
        scene.setSceneOffsetY(0.5f);
        var sel = util.select();
        var vec = util.vector();

        scene.world().showSection(sel.layer(0), Direction.DOWN);
        scene.idle(20);
        scene.text(40, "A Crafting CPU must follow a few structural rules.");
        scene.idle(60);
        scene.world().showSection(sel.position(1, 1, 1), Direction.DOWN);
        scene.idle(10);
        scene.world().showSection(sel.fromTo(3, 1, 1, 4, 1, 1), Direction.DOWN);
        scene.idle(10);
        scene.world().showSection(sel.fromTo(6, 1, 1, 7, 2, 1), Direction.DOWN);
        scene.idle(10);
        scene.text(40, "The CPU must be a solid cuboid.");
        scene.idle(60);
        scene.rotateCameraY(90);
        scene.idle(20);
        scene.world().showSection(sel.fromTo(1, 1, 3, 2, 2, 4), Direction.DOWN);
        scene.idle(10);
        scene.world().showSection(sel.fromTo(4, 1, 3, 5, 1, 4), Direction.DOWN);
        scene.idle(10);
        scene.world().showSection(sel.fromTo(7, 1, 3, 8, 2, 4), Direction.DOWN);
        scene.idle(20);
        scene.text(40, "A non-cuboid structure will not form.");
        scene.idle(60);
        scene.world().showSection(sel.fromTo(1, 1, 6, 2, 2, 7), Direction.DOWN);
        scene.idle(20);
        scene.overlay()
            .showOutlineWithText(sel.fromTo(1, 1, 6, 2, 2, 7), 40)
            .colored(PonderPalette.RED)
            .text(
                "Include at least one Crafting Storage. Total capacity is the sum of all storages."
            )
            .pointAt(vec.of(2, 3, 7));
        scene.idle(100);
        scene.world().showSection(sel.fromTo(4, 1, 6, 5, 2, 7), Direction.DOWN);
        scene.idle(20);
        scene.overlay()
            .showOutlineWithText(sel.fromTo(4, 1, 6, 5, 2, 7), 40)
            .colored(PonderPalette.GREEN)
            .text(
                "Fill the remaining spaces with Crafting Units, Monitors, Storages, or Co-Processing Units."
            )
            .pointAt(vec.of(5, 3, 7));
        scene.idle(80);
    }

    @PonderScene(groups = INTERFACE, file = "ponder_ae_interface")
    public static void interfaceBasic(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("interface", "Using the ME Interface");
        var sel = util.select();
        var vec = util.vector();
        var pos = util.grid();

        scene.showBasePlate();
        scene.idle(20);
        scene.world().showSection(sel.fromTo(1, 1, 1, 1, 1, 3), Direction.DOWN);
        scene.world().showSection(sel.fromTo(1, 1, 2, 3, 1, 2), Direction.DOWN);
        scene.idle(20);
        scene.overlay()
            .showOutlineWithText(sel.position(3, 1, 2), 60)
            .colored(PonderPalette.GREEN)
            .text("The ME Interface connects the network to external pipes, machines, and inventories.")
            .pointAt(vec.of(3.5, 2, 2.5))
            .placeNearTarget();

        scene.idle(60);
        scene.world().showSection(sel.position(3, 2, 2), Direction.DOWN);
        scene.addKeyframe();
        scene.idle(20);

        var item = AEItems.CERTUS_QUARTZ_CRYSTAL.stack();
        var entity = scene.world().createItemEntity(vec.of(3.5, 5, 2.5), item);

        scene.idle(15);
        scene.world().killEntity(entity);
        scene.idle(10);
        scene.text(60, "Items piped or pushed into an ME Interface enter the network directly.")
            .pointAt(vec.of(3.5, 2, 2.5))
            .placeNearTarget();
        scene.idle(70);
        scene.world().hideSection(sel.position(3, 2, 2), Direction.UP);
        scene.idle(20);
        scene.overlay()
            .showOutlineWithText(sel.position(3, 1, 2), 40)
            .colored(PonderPalette.GREEN)
            .text("Set items in the top configuration slots.")
            .pointAt(vec.of(3.5, 2, 2.5))
            .placeNearTarget();
        scene.idle(40);

        scene.overlay().showControls(vec.of(3.5, 2, 2.5), Pointing.DOWN, 40).withItem(item);
        scene.idle(40);
        scene.world().showSection(sel.position(3, 1, 1), Direction.SOUTH);
        scene.idle(20);
        scene
            .text(60, "The interface keeps its lower slots stocked to the configured amounts.")
            .pointAt(vec.of(3.5, 2, 2.5))
            .placeNearTarget();
        scene.world().flapFunnel(pos.at(3, 1, 1), true);
        scene.world().createItemEntity(vec.of(3.5, 1.25, 1.5), item);
        scene.idle(60);
    }

    @PonderScene(groups = ANNIHILATION_PLANE, file = "ponder_annihilation_plane")
    public static void annihilationPlane(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("annihilation_plane", "Using the Annihilation Plane");
        var sel = util.select();
        var vec = util.vector();
        var pos = util.grid();

        scene.showBasePlate();
        scene.idle(20);
        scene.world().showSection(sel.fromTo(2, 1, 1, 3, 1, 2), Direction.DOWN);
        scene.world().showSection(sel.position(2, 2, 2), Direction.DOWN);
        scene.idle(20);
        scene.text(
            60,
            "As long as the network has storage space, an Annihilation Plane breaks blocks and collects drops in front of it."
        );
        scene.idle(60);
        scene.world().setBlocks(
            sel.position(2, 2, 1), AEBlocks.QUARTZ_CLUSTER.block().defaultBlockState(), false
        );
        scene.world().showSection(sel.position(2, 2, 1), Direction.UP);
        scene.idle(20);
        scene.world().showSection(sel.fromTo(1, 1, 2, 0, 1, 2), Direction.DOWN);
        scene.idle(20);
        scene.world().destroyBlock(pos.at(2, 2, 1));
        scene.idle(20);

        var item = AEItems.CERTUS_QUARTZ_CRYSTAL.stack();
        scene.overlay().showControls(vec.of(0.5, 2, 2.5), Pointing.DOWN, 40).withItem(item);
        scene.idle(60);
        var link = scene.world().createItemEntity(vec.of(2.5, 5, 2.5), item);
        scene.idle(10);
        scene.world().killEntity(link);
        scene.idle(20);
        scene.overlay().showControls(vec.of(0.5, 2, 2.5), Pointing.DOWN, 40).withItem(item);
        scene.idle(60);
    }

    @PonderScene(groups = ANNIHILATION_PLANE, file = "ponder_annihilation_plane_filter", order = 1)
    public static void annihilationPlaneFilter(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title(
            "annihilation_plane_filter", "Filtering the Annihilation Plane"
        );
        var sel = util.select();
        var vec = util.vector();
        var pos = util.grid();

        scene.showBasePlate();
        scene.world().showSection(sel.fromTo(0, 1, 0, 3, 1, 2), Direction.DOWN);
        scene.world().showSection(sel.position(2, 2, 2), Direction.DOWN);
        scene.idle(40);
        scene.world().setBlocks(
            sel.position(2, 2, 1), AEBlocks.SMALL_QUARTZ_BUD.block().defaultBlockState(), false
        );
        scene.world().showSection(sel.position(2, 2, 1), Direction.UP);
        scene.idle(20);
        scene.world().destroyBlock(pos.at(2, 2, 1));
        scene.idle(40);
        scene.overlay()
            .showOutlineWithText(sel.position(2, 2, 1), 60)
            .colored(PonderPalette.RED)
            .text("By default, an Annihilation Plane breaks and collects everything in front of it.")
            .pointAt(vec.of(2.5, 2.5, 1.5))
            .attachKeyFrame();
        scene.idle(80);
        scene.text(60, "To filter it, restrict what its network is allowed to store.");
        scene.idle(80);
        scene.world().hideSection(sel.fromTo(1, 1, 2, 0, 1, 2), Direction.UP);
        scene.idle(20);
        scene.world().showSection(sel.fromTo(4, 1, 2, 5, 1, 2), Direction.DOWN);
        scene.idle(20);
        var point = vec.of(4.75, 1.5, 2.5);
        scene.text(60, "Set the desired items in the Storage Bus filter.")
            .pointAt(point)
            .placeNearTarget()
            .attachKeyFrame();
        scene.overlay().showOutline(PonderPalette.GREEN, new Object(), sel.position(4, 1, 2), 60);
        scene.idle(60);
        scene
            .text(50, "Keep the plane on an isolated subnetwork with no ME Drives.")
            .pointAt(point);
        scene.idle(60);
        var crystal = AEItems.CERTUS_QUARTZ_CRYSTAL.stack();
        scene.overlay().showControls(point, Pointing.DOWN, 40).withItem(crystal);
        scene.idle(40);
        var quartz_list = new BlockDefinition<?>[] {
            AEBlocks.SMALL_QUARTZ_BUD,
            AEBlocks.MEDIUM_QUARTZ_BUD,
            AEBlocks.LARGE_QUARTZ_BUD,
            AEBlocks.QUARTZ_CLUSTER
        };
        for (var block : quartz_list) {
            scene.world().setBlocks(sel.position(2, 2, 1), block.block().defaultBlockState(), false);
            scene.idle(20);
        }
        scene.world().destroyBlock(pos.at(2, 2, 1));
        scene.overlay().showControls(vec.of(5.5, 2, 2.5), Pointing.DOWN, 40).withItem(crystal);
        scene.idle(60);
        scene.text(
            60,
            "Note that blocks with no drops are always broken regardless of storage filters."
        );
        scene.idle(80);
        scene.text(60, "You can enchant an Annihilation Plane with Silk Touch or Fortune.");
        scene.idle(60);
    }

    @PonderScene(groups = FORMATION_PLANE, file = "ponder_formation_plane")
    public static void formationPlane(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("formation_plane", "Using the Formation Plane");
        var sel = util.select();
        var vec = util.vector();

        var drop = vec.of(3.5, 5, 1.5);
        var loc = vec.of(2.5, 1.5, 1.75);

        scene.showBasePlate();
        scene.idle(20);
        scene.world().showSection(sel.fromTo(0, 1, 0, 6, 1, 6), Direction.DOWN);
        scene.idle(20);
        scene.text(
            60, "A Formation Plane outputs items entering the network as placed blocks or dropped items."
        );
        scene.idle(80);
        scene.world().showSection(sel.position(3, 2, 1), Direction.DOWN);
        scene.text(60, "In Block Mode:").attachKeyFrame();
        scene.idle(80);

        var qb = AEBlocks.QUARTZ_BLOCK;

        var item = scene.world().createItemEntity(drop, qb.stack());
        scene.idle(15);
        scene.world().killEntity(item);
        scene.world().setBlocks(sel.position(2, 1, 1), qb.block().defaultBlockState(), false);
        scene.idle(20);
        scene.overlay()
            .showOutlineWithText(sel.position(2, 1, 1), 60)
            .colored(PonderPalette.GREEN)
            .text("The Formation Plane places blocks directly in front of it.")
            .pointAt(vec.of(2.5, 1.5, 1.5))
            .placeNearTarget();

        scene.idle(80);
        scene.world().hideSection(sel.position(2, 1, 1), Direction.UP);
        scene.text(60, "In Drop Item Mode:").attachKeyFrame();
        scene.idle(80);

        item = scene.world().createItemEntity(drop, qb.stack());
        scene.idle(15);
        scene.world().killEntity(item);
        scene.world().createItemEntity(loc, qb.stack());

        scene.overlay()
            .showOutlineWithText(sel.position(2, 1, 1), 60)
            .colored(PonderPalette.GREEN)
            .text("The Formation Plane drops items as entities in front of it.")
            .pointAt(vec.of(2.5, 1.5, 1.5));
        scene.idle(80);
        scene.text(
            60,
            "Set its filter to output only specific items."
        )
            .attachKeyFrame();
        scene.idle(80);

        var qc = AEItems.CERTUS_QUARTZ_CRYSTAL;

        scene.overlay().showControls(loc, Pointing.RIGHT, 40).withItem(qc.stack());
        scene.idle(20);
        item = scene.world().createItemEntity(drop, qb.stack());
        scene.idle(15);
        scene.world().killEntity(item);

        scene.idle(40);

        item = scene.world().createItemEntity(drop, qc.stack());
        scene.idle(15);
        scene.world().killEntity(item);
        scene.world().createItemEntity(loc, qc.stack());
    }

    @PonderScene(groups = MOLECULAR_ASSEMBLER, file = "ponder_molecular_assembler")
    public static void molecularAssembler(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("molecular_assembler", "Using the Molecular Assembler");
        var sel = util.select();
        var vec = util.vector();

        scene.showBasePlate();
        scene.idle(20);

        scene.world().showSection(sel.fromTo(0, 1, 0, 3, 1, 0), Direction.DOWN);
        scene.world().showSection(sel.fromTo(2, 1, 1, 2, 2, 2), Direction.DOWN);
        scene.world().showSection(sel.fromTo(1, 1, 1, 1, 1, 1), Direction.DOWN);
        scene.text(60, "To use a Molecular Assembler:");
        scene.idle(80);
        scene.world().showSection(sel.fromTo(1, 1, 2, 1, 1, 2), Direction.DOWN);
        scene.text(60, "Place it adjacent to a Pattern Provider.")
            .pointAt(vec.of(1.5, 2, 2.5))
            .attachKeyFrame();
        scene.idle(80);
        scene.text(
            60,
            "It automates crafting, stonecutting, and smithing recipes and returns outputs to the Pattern Provider."
        );
        scene.idle(80);
        scene.text(60, "Both Pattern Providers and Molecular Assemblers pass network connections.");
        scene.idle(80);
        scene.world().showSection(sel.fromTo(0, 1, 1, 1, 2, 2), Direction.DOWN);
        scene.text(60, "Stack them in a checkerboard for compact, high-speed crafting.");
        scene.idle(80);
        scene.text(
            60,
            "Later, you can upgrade to an Assembler Matrix for far higher throughput."
        );
        scene.idle(80);
    }

    @PonderScene(
        groups = { PATTERN, PATTERN_PROVIDER },
        file = "ponder_pattern_provider"
    )
    public static void craftingPrinciple(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("crafting_principle", "How Pattern Providers Work");
        var sel = util.select();
        var vec = util.vector();
        var pos = util.grid();

        scene.world().showSection(sel.fromTo(0, 0, 0, 7, 0, 7), Direction.UP);
        scene.showBasePlate();
        scene.idle(10);
        scene.world().showSection(sel.fromTo(4, 1, 0, 4, 1, 2), Direction.UP);
        scene.idle(10);
        scene.world().showSection(sel.fromTo(1, 1, 3, 4, 1, 3), Direction.UP);
        scene.idle(20);
        scene.world().showSection(sel.position(2, 2, 3), Direction.UP);
        scene.idle(10);
        scene.world().showSection(sel.fromTo(4, 2, 1, 4, 3, 3), Direction.UP);
        scene.idle(20);
        scene.text(40, "This is a Pattern Provider.").pointAt(vec.of(2.5, 2.5, 3.5)).attachKeyFrame();
        scene.idle(60);
        scene.overlay()
            .showControls(vec.of(2.5, 3, 3.5), Pointing.DOWN, 20)
            .rightClick()
            .withItem(AEItems.CERTUS_QUARTZ_WRENCH.stack());
        scene.idle(20);
        scene.world()
            .modifyBlock(
                pos.at(2, 2, 3),
                (state) -> state.setValue(PatternProviderBlock.PUSH_DIRECTION, PushDirection.DOWN),
                false
            );
        scene.idle(20);
        scene.text(40, "Right-click with a Wrench to restrict its output direction.")
            .pointAt(vec.of(2.5, 3, 3.5))
            .attachKeyFrame();
        scene.idle(60);
        scene.text(40, "When the network starts a crafting job:").attachKeyFrame();
        scene.idle(20);
        scene.world()
            .createItemOnBelt(pos.at(2, 1, 3), Direction.DOWN, new ItemStack(Items.IRON_INGOT));
        scene.idle(30);

        var process = pos.at(4, 1, 3);
        scene.world().removeItemsFromBelt(process);
        scene.world().createItemOnBelt(process, Direction.DOWN, AllItems.IRON_SHEET.asStack());
        scene.idle(20);
        scene.world().removeItemsFromBelt(process);
        scene
            .world()
            .createItemEntity(vec.of(5, 2, 3.5), vec.of(0.2, 0.25, 0), AllItems.IRON_SHEET.asStack());
        scene.idle(20);
        scene.text(40, "The Pattern Provider pushes ingredients into adjacent inventories.")
            .pointAt(vec.of(2.5, 1.5, 3.5));
        scene.overlay().showOutline(PonderPalette.GREEN, new Object(), sel.position(2, 1, 3), 40);
        scene.idle(80);
        scene.addKeyframe();
        scene.text(40, "To finish the job, the crafted output must return to the network.")
            .pointAt(vec.of(2.5, 2.5, 3.5));
        scene.idle(60);
        scene.rotateCameraY(-180);
        scene.world().showSection(sel.fromTo(5, 1, 3, 5, 1, 6), Direction.DOWN);
        scene.world().showSection(sel.fromTo(6, 1, 4, 0, 1, 7), Direction.DOWN);
        scene.world().showSection(sel.position(2, 2, 4), Direction.DOWN);
        scene.idle(20);
        scene.text(
            120,
            "Route products back to this provider, or return them through any ME Interface or Import Bus."
        );
        scene.idle(120);
    }

    @PonderScene(
        groups = { PATTERN_PROVIDER, CPU, MOLECULAR_ASSEMBLER },
        file = "ponder_ae_crafting_system",
        order = 1
    )
    public static void craftingSystem(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("ae_crafting_system", "AE2 Autocrafting Overview");
        var sel = util.select();
        var vec = util.vector();

        scene.showBasePlate();
        scene.idle(20);
        scene.world().showSection(sel.fromTo(2, 1, 1, 2, 1, 3), Direction.DOWN);
        scene.idle(20);
        scene.text(40, "To set up autocrafting:");
        scene.idle(60);
        scene.world().showSection(sel.fromTo(0, 1, 1, 1, 1, 3), Direction.DOWN);
        scene.idle(20);
        scene.text(40, "You need a Crafting CPU multiblock.").pointAt(vec.of(0.5, 2, 2.5));
        scene.overlay()
            .showOutline(PonderPalette.GREEN, new Object(), sel.fromTo(0, 1, 1, 0, 1, 3), 40);
        scene.idle(60);
        scene.world().showSection(sel.fromTo(4, 1, 2, 3, 1, 0), Direction.DOWN);
        scene.idle(20);
        scene.text(40, "You also need a Pattern Provider and a target machine or assembler.")
            .pointAt(vec.of(4.5, 2, 1));
        scene.overlay()
            .showOutline(PonderPalette.GREEN, new Object(), sel.fromTo(4, 1, 0, 4, 1, 1), 40);
        scene.idle(80);
        scene.text(
            80,
            "Encode patterns in a Pattern Encoding Terminal, place them in the provider, and order crafts from any terminal."
        )
            .pointAt(vec.of(4, 2.5, 1))
            .attachKeyFrame();
        scene.overlay()
            .showControls(vec.of(4, 2.5, 1), Pointing.DOWN, 40)
            .rightClick()
            .withItem(AEItems.BLANK_PATTERN.stack());
        scene.idle(100);
    }

    @PonderScene(
        groups = { PATTERN, PATTERN_PROVIDER },
        file = "ponder_ae_crafting_parallel",
        order = 2
    )
    public static void craftingParallel(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("crafting_parallel", "Parallel Autocrafting");
        scene.scaleSceneView(0.6f);
        scene.setSceneOffsetY(0.5f);
        var sel = util.select();
        var vec = util.vector();
        var pos = util.grid();
        var memoryCard = AEItems.MEMORY_CARD.stack();

        scene.world().showSection(sel.fromTo(1, 0, 0, 8, 0, 8), Direction.UP);
        scene.idle(20);
        scene.world().showSection(sel.fromTo(1, 1, 0, 1, 1, 3), Direction.DOWN);
        scene.idle(10);
        for (int index = 0; index < 4; index++) {
            scene.world().showSection(sel.position(0, index, 4), Direction.DOWN);
            scene.idle(5);
        }

        scene.world().showSection(sel.fromTo(1, 1, 4, 1, 1, 5), Direction.DOWN);
        scene.idle(10);
        scene.world().showSection(sel.position(1, 3, 4), Direction.DOWN);
        scene.idle(40);
        scene.text(
            60,
            "Placing the same pattern in multiple Pattern Providers splits jobs across several machines in parallel."
        )
            .attachKeyFrame();
        scene.idle(80);
        scene.text(
            60,
            "Use a Memory Card to copy a Pattern Provider's settings and patterns to other providers."
        );
        scene.idle(80);
        scene.text(60, "Sneak and right-click the source Pattern Provider with a Memory Card.");
        scene.idle(20);
        scene.overlay()
            .showControls(vec.of(1.5, 2, 3.5), Pointing.DOWN, 40)
            .whileSneaking()
            .withItem(memoryCard);
        scene.idle(60);
        scene.text(60, "The Memory Card saves both its settings and encoded patterns.");
        scene.idle(60);
        scene.world().showSection(sel.fromTo(2, 1, 3, 2, 1, 5), Direction.DOWN);
        scene.idle(20);
        scene.world().showSection(sel.position(2, 3, 4), Direction.DOWN);
        scene.text(60, "Right-click another Pattern Provider to paste them.")
            .attachKeyFrame();
        scene.idle(40);
        scene.overlay().showControls(vec.of(2.5, 2, 3.5), Pointing.DOWN, 40).withItem(memoryCard);
        scene.idle(20);
        scene.world()
            .modifyBlock(
                pos.at(2, 1, 3),
                (state) -> state.setValue(PatternProviderBlock.PUSH_DIRECTION, PushDirection.SOUTH),
                false
            );
        scene.idle(40);
        scene.text(
            40,
            "Blank Patterns from your inventory are consumed to duplicate the saved patterns."
        )
            .attachKeyFrame();
        scene.idle(60);
        scene.text(80, "Repeat across more machines to scale up parallel crafting.");
        scene.idle(20);
        for (int index = 1; index <= 5; index++) {
            scene.world().showSection(sel.fromTo(2 + index, 1, 3, 2 + index, 1, 5), Direction.DOWN);
            scene.world().showSection(sel.position(2 + index, 3, 4), Direction.DOWN);
            scene.idle(5);
        }
        scene.idle(10);

        scene.world().showSection(sel.fromTo(2, 1, 0, 7, 1, 1), Direction.DOWN);
        scene.idle(10);
        scene.world().showSection(sel.position(0, 1, 5), Direction.DOWN);
        scene.world().showSection(sel.fromTo(0, 1, 6, 8, 1, 6), Direction.DOWN);
        scene.world().showSection(sel.fromTo(8, 1, 3, 8, 1, 6), Direction.DOWN);
        scene.world().showSection(sel.fromTo(6, 2, 6, 8, 2, 8), Direction.DOWN);

        scene.idle(30);
        scene.overlay()
            .showOutlineWithText(sel.position(1, 1, 2), 100)
            .colored(PonderPalette.BLUE)
            .text("The seven Pattern Providers and the ME Interface use all 8 channels on this cable.")
            .pointAt(vec.centerOf(1, 1, 2))
            .attachKeyFrame()
            .placeNearTarget();
        scene.idle(110);
        scene.overlay()
            .showOutlineWithText(sel.position(2, 1, 1), 100)
            .colored(PonderPalette.GREEN)
            .text("Connect the Crafting CPU to another face of the ME Controller. The whole CPU needs just 1 channel.")
            .pointAt(vec.centerOf(2, 1, 1))
            .placeNearTarget();
        scene.idle(110);
        scene.rotateCameraY(90);
        scene.idle(40);
        scene.rotateCameraY(90);
        scene.idle(40);
    }

    @PonderScene(
        groups = { PATTERN_PROVIDER, INTERFACE },
        file = "ponder_pattern_provider_interaction",
        order = 3
    )
    public static void providerSubnetwork(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("pattern_provider_interaction", "Distributing Through a Subnetwork");
        var sel = util.select();
        var vec = util.vector();

        scene.showBasePlate();
        scene.idle(20);
        scene.world().showSection(sel.fromTo(1, 1, 0, 4, 1, 1), Direction.DOWN);
        scene.idle(20);
        scene.rotateCameraY(90);
        scene.idle(20);
        scene.overlay()
            .showOutlineWithText(sel.fromTo(1, 1, 1, 2, 1, 1), 40)
            .colored(PonderPalette.GREEN)
            .text(
                "An ME Interface acts as an inventory. Place a Pattern Provider directly against it."
            )
            .pointAt(vec.of(2, 1.5, 1.5));
        scene.idle(60);

        var crystal = AEItems.CERTUS_QUARTZ_CRYSTAL.stack();
        scene.overlay().showControls(vec.of(1.5, 1.5, 1.5), Pointing.DOWN, 40).withItem(crystal);
        scene.idle(40);
        scene.world().createItemEntity(vec.of(4.5, 1.5, 1.5), crystal);
        scene.idle(20);
        scene.text(
            60,
            "The Pattern Provider pushes ingredients straight into the interface's subnetwork for distribution."
        );
        scene.idle(80);
        scene.text(
            80,
            "This technique is essential for multi-input machines. See the Metallurgic Infuser scene for an example."
        );
        scene.idle(80);
    }
}
