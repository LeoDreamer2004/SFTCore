package org.leodreamer.sftcore.integration.ponder.scene.gregtech.tool;

import org.leodreamer.sftcore.common.data.SFTItems;
import org.leodreamer.sftcore.common.data.SFTTools;
import org.leodreamer.sftcore.integration.ponder.api.SFTSceneBuilder;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderScene;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderSceneScanned;
import org.leodreamer.sftcore.integration.ponder.api.annotation.WithPonderTags;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderMultiblock;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderPowerLine;
import org.leodreamer.sftcore.integration.ponder.misc.SFTPonderTag;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.machines.GTMultiMachines;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.Direction;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.phys.Vec3;

import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuildingUtil;

import javax.annotation.ParametersAreNonnullByDefault;

import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup.*;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@PonderSceneScanned
@WithPonderTags(SFTPonderTag.GT_TOOLS)
public final class UtilityToolScenes {

    @PonderScene(groups = TOOL_TERMINAL, file = "ponder_gt_base")
    public static void terminal(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("tool_terminal", "Building a coke oven with the terminal");
        buildOven(
            scene, util, GTItems.TERMINAL.asStack(),
            "Right-click the controller with the terminal to load its structure.",
            "Right-click in the air to review the design. Gather the required blocks before building."
        );
    }

    @PonderScene(groups = TOOL_ADVANCED_TERMINAL, file = "ponder_gt_base")
    public static void advancedTerminal(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("tool_advanced_terminal", "Previewing and building with the advanced terminal");
        buildOven(
            scene, util, SFTItems.ADVANCED_TERMINAL.asStack(),
            "Right-click in the air to choose building options. Leave dismantling disabled.",
            "Right-click the controller to preview the structure. Check the space around it."
        );
    }

    private static void buildOven(
        SFTSceneBuilder scene, SceneBuildingUtil util, ItemStack terminal,
        String first, String second
    ) {
        var d = new ToolDemo(scene, util);
        var oven = new PonderMultiblock(
            GTMultiMachines.COKE_OVEN.get(), util.grid().at(2, 1, 2),
            Direction.NORTH, GTBlocks.CASING_COKE_BRICKS.get()
        );
        var face = util.vector().blockSurface(oven.getController(), Direction.NORTH);
        var air = face.add(0, 1.5, 0);
        boolean advanced = terminal.is(SFTItems.ADVANCED_TERMINAL.get());
        oven.placeController(scene, util);
        scene.idle(10);
        scene.text(49, first);
        d.use(advanced ? air : face, terminal).rightClick();
        scene.idle(55);
        scene.addKeyframe();
        scene.text(56, second);
        d.use(advanced ? face : air, terminal).rightClick();
        scene.idle(23);
        oven.preview(scene, util, 26);
        scene.addKeyframe();
        scene.text(52, "Sneak and right-click the matching controller to build from your inventory.");
        d.use(face, terminal).rightClick().whileSneaking();
        scene.idle(20);
        oven.build(scene, util, 8);
        oven.form(scene);
        scene.effects().indicateSuccess(oven.getController());
        d.finish();
    }

    @PonderScene(groups = TOOL_VAJRA, file = "ponder_gt_base")
    public static void vajra(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("tool_vajra", "One tool for excavation and machine setup");
        var d = new ToolDemo(scene, util);
        var vajra = SFTTools.getVajra();
        d.place(d.center.east(), Blocks.STONE.defaultBlockState());
        d.place(d.center, Blocks.DIRT.defaultBlockState());
        d.place(d.center.west(), Blocks.OAK_LOG.defaultBlockState());
        scene.focus(d.top, 1.5f);
        scene.text(63, "The Vajra clears stone, soil and logs without switching between a pickaxe, shovel and axe.");
        for (int x = 1; x >= -1; x--) {
            d.use(d.top.add(x, 0, 0), vajra).leftClick();
            scene.idle(16);
            scene.world().destroyBlock(d.center.east(x));
            scene.idle(8);
        }
        scene.addKeyframe();
        PonderPowerLine.placeMachine(scene, d.center, GTMachines.MACERATOR[GTValues.LV].getBlock(), Direction.NORTH);
        d.zoom();
        scene.text(52, "It also works as a wrench. Right-click the top of a macerator to move its output there.");
        d.use(d.top, vajra).rightClick();
        scene.idle(23);
        d.output(d.center, Direction.UP, false);
        d.finish();
    }

    @PonderScene(groups = TOOL_MEMORY_CARD, file = "ponder_gt_base")
    public static void memory(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("tool_memory", "Copying a machine configuration");
        var d = new ToolDemo(scene, util);
        var source = d.center.east();
        var target = d.center.west();
        var card = GTItems.MACHINE_MEMORY_CARD.asStack();
        d.machine(source);
        d.machine(target);
        d.output(source, Direction.UP, true);
        scene.focus(d.top, 1.6f);
        scene.text(52, "The first macerator exports upwards. Sneak and right-click it to copy its settings.");
        d.use(d.top.add(1, 0, 0), card).rightClick().whileSneaking();
        scene.idle(27);
        scene.effects().indicateSuccess(source);
        scene.idle(31);
        scene.addKeyframe();
        scene.text(56, "Right-click the other macerator to paste. Keep any required covers in your inventory.");
        d.use(d.top.add(-1, 0, 0), card).rightClick();
        scene.idle(26);
        d.output(target, Direction.UP, true);
        scene.effects().indicateSuccess(target);
        d.finish();
    }

    @PonderScene(groups = TOOL_SCANNER, file = "ponder_gt_base")
    public static void scanner(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("tool_scanner", "Reading machine diagnostics");
        var d = new ToolDemo(scene, util);
        var scanner = GTItems.PORTABLE_SCANNER.asStack();
        d.machine(d.center);
        d.zoom();
        scene.world().setMachineWorking(d.center, true);
        scene.text(52, "Right-click the machine with a charged scanner. Read the report in chat.");
        d.use(d.top, scanner).rightClick();
        scene.idle(26);
        scene.effects().indicateSuccess(d.center);
        scene.idle(32);
        scene.addKeyframe();
        scene.text(52, "Sneak and right-click in the air to cycle display modes. Select electrical information.");
        d.use(d.top.add(0, 0.8, 0), scanner).rightClick().whileSneaking();
        scene.idle(58);
        scene.text(49, "Scan again to check stored energy and power flow.");
        d.use(d.top, scanner).rightClick();
        scene.idle(23);
        scene.overlay().showOutline(PonderPalette.GREEN, d.center, util.select().position(d.center), 30);
        d.finish();
    }

    @PonderScene(groups = TOOL_PROSPECTOR, file = "ponder_gt_base")
    public static void prospector(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("tool_prospector", "Looking for an ore vein");
        var d = new ToolDemo(scene, util);
        var bed = util.select().fromTo(1, 1, 1, 5, 1, 5);
        var vein = util.select().fromTo(1, 1, 2, 2, 1, 3);
        var soil = util.select().fromTo(1, 2, 1, 5, 2, 5);
        scene.world().setBlocks(bed, Blocks.STONE.defaultBlockState());
        scene.world().setBlocks(vein, Blocks.COPPER_ORE.defaultBlockState());
        scene.world().setBlocks(soil, Blocks.GRASS_BLOCK.defaultBlockState());
        scene.world().showSection(bed.add(soil), Direction.DOWN);
        scene.idle(14);
        scene.text(52, "Right-click in the air with a charged prospector to open the map of nearby deposits.");
        d.use(d.top.add(0, 1.25, 0), GTItems.PROSPECTOR_LV.asStack()).rightClick();
        scene.idle(58);
        scene.addKeyframe();
        scene.world().hideSection(soil, Direction.UP);
        scene.idle(14);
        scene.text(54, "Use the map to narrow down your search. The vein may be well below the surface.");
        scene.overlay().showOutline(PonderPalette.GREEN, d.center, vein, 52);
        scene.idle(60);
        scene.text(52, "On the HV and LuV models, sneak and right-click in the air to switch to fluid deposits.");
        d.use(d.top, GTItems.PROSPECTOR_HV.asStack()).rightClick().whileSneaking();
        scene.idle(58);
        scene.markAsFinished();
    }

    @PonderScene(groups = TOOL_MAGNET, file = "ponder_gt_base")
    public static void magnet(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("tool_magnet", "Controlling item pickup");
        var d = new ToolDemo(scene, util);
        var magnet = GTItems.ITEM_MAGNET_LV.asStack();
        var drop = new ItemStack(Items.RAW_COPPER);
        var start = Vec3.atBottomCenterOf(d.center.east(2)).add(0, 0.25, 0);
        var end = start.add(-4, 0, 0);
        var item = scene.world().createItemEntity(start, drop);
        scene.text(52, "A charged magnet in your inventory attracts nearby drops. Hold sneak to pause pickup.");
        d.use(end, magnet).whileSneaking();
        scene.idle(29);
        d.use(end, magnet);
        scene.world().modifyEntity(item, entity -> entity.setDeltaMovement(-0.32, 0.32, 0));
        scene.idle(14);
        scene.world().killEntity(item);
        scene.idle(18);
        scene.addKeyframe();
        scene.text(49, "Sneak and right-click to toggle the magnet. Right-click normally to configure its filter.");
        d.use(end, magnet).rightClick().whileSneaking();
        scene.idle(29);
        d.use(end, magnet).rightClick();
        d.finish();
    }

    @PonderScene(groups = TOOL_PAINT, file = "ponder_gt_base")
    public static void paint(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("tool_paint", "Applying and removing spray paint");
        var d = new ToolDemo(scene, util);
        var glass = util.select().fromTo(d.center.west(), d.center.east());
        var spray = GTItems.SPRAY_CAN_DYES[DyeColor.BLUE.ordinal()].asStack();
        scene.world().setBlocks(glass, Blocks.GLASS.defaultBlockState());
        scene.world().showSection(glass, Direction.DOWN);
        scene.focus(d.top, 1.6f);
        scene.text(45, "Right-click a compatible block with a spray can to recolor it.");
        d.use(d.top, spray).rightClick();
        scene.idle(22);
        scene.world().setBlock(d.center, Blocks.BLUE_STAINED_GLASS.defaultBlockState());
        scene.idle(31);
        scene.addKeyframe();
        scene.text(45, "Use solvent on the stained glass to restore clear glass.");
        d.use(d.top, GTItems.SPRAY_SOLVENT.asStack()).rightClick();
        scene.idle(21);
        scene.world().setBlock(d.center, Blocks.GLASS.defaultBlockState());
        d.finish();
    }

    @PonderScene(groups = TOOL_LIGHTER, file = "ponder_gt_base")
    public static void campfire(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("tool_campfire", "Relighting a campfire");
        var d = new ToolDemo(scene, util);
        var fire = Blocks.CAMPFIRE.defaultBlockState();
        d.place(d.center, fire.setValue(CampfireBlock.LIT, false));
        d.zoom();
        var lighter = GTItems.TOOL_LIGHTER_INVAR.asStack();
        scene.text(49, "With a fueled lighter, sneak and right-click in the air to open the lid.");
        d.use(d.top.add(0, 0.6, 0), lighter).rightClick().whileSneaking();
        scene.idle(55);
        scene.addKeyframe();
        scene.text(52, "Right-click the campfire to relight it. Matches work without the extra step.");
        d.use(d.top.add(0, -0.4, 0), lighter).rightClick();
        scene.idle(23);
        scene.world().setBlock(d.center, fire.setValue(CampfireBlock.LIT, true));
        d.finish();
    }
}
