package org.leodreamer.sftcore.integration.ponder.scene.gregtech.tool;

import org.leodreamer.sftcore.integration.ponder.api.SFTSceneBuilder;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderScene;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderSceneScanned;
import org.leodreamer.sftcore.integration.ponder.api.annotation.WithPonderTags;
import org.leodreamer.sftcore.integration.ponder.misc.SFTPonderTag;

import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.item.tool.GTToolType;
import com.gregtechceu.gtceu.common.data.GTMaterials;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.phys.Vec3;

import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuildingUtil;

import javax.annotation.ParametersAreNonnullByDefault;

import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup.*;
import static org.leodreamer.sftcore.integration.ponder.scene.gregtech.tool.ToolDemo.tool;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@PonderSceneScanned
@WithPonderTags(SFTPonderTag.GT_TOOLS)
public final class FieldToolScenes {

    @PonderScene(groups = TOOL_PICKAXE, file = "ponder_gt_base")
    public static void pickaxe(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("tool_pickaxe", "Lighting a mine without switching tools");
        var d = new ToolDemo(scene, util);
        var pick = tool(GTToolType.PICKAXE);
        d.place(d.center, Blocks.STONE.defaultBlockState());
        d.zoom();
        scene.text(45, "Keep torches in your inventory and leave your off hand empty.");
        d.sample(d.center, new ItemStack(Items.TORCH, 16));
        scene.idle(51);
        scene.addKeyframe();
        scene.text(49, "Right-click the stone with the pickaxe. One torch is placed on the selected face.");
        d.use(d.top, pick).rightClick();
        scene.idle(23);
        d.place(d.center.above(), Blocks.TORCH.defaultBlockState());
        d.finish();
    }

    @PonderScene(groups = TOOL_MINING_HAMMER, file = "ponder_gt_base")
    public static void miningHammer(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("tool_mining_hammer", "Mining a tunnel or a single block");
        area(
            new ToolDemo(scene, util), GTToolType.MINING_HAMMER, Blocks.STONE,
            "Aim at the middle of a stone wall. A mining hammer can clear a 3 by 3 opening."
        );
    }

    @PonderScene(groups = TOOL_SPADE, file = "ponder_gt_base")
    public static void spade(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("tool_spade", "Digging out a bank of dirt");
        area(
            new ToolDemo(scene, util), GTToolType.SPADE, Blocks.DIRT,
            "Aim at the center of a dirt bank. A spade can clear a 3 by 3 area of soft blocks."
        );
    }

    @PonderScene(groups = TOOL_DRILL, file = "ponder_gt_base")
    public static void drill(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("tool_drill", "Adjusting the drilling area");
        area(
            new ToolDemo(scene, util), GTToolType.DRILL_LV, Blocks.STONE,
            "Charge the drill first. The LV drill can clear a 3 by 3 face. Higher tiers can drill deeper."
        );
    }

    private static void area(ToolDemo d, GTToolType type, Block block, String caption) {
        var scene = d.scene;
        var stack = tool(type);
        var middle = d.center.above();
        var wall = d.util.select().fromTo(d.center.west(2), d.center.east(2).above(3));
        var cut = d.util.select().fromTo(d.center.west(), d.center.east().above(2));
        var target = d.util.vector().blockSurface(middle, Direction.NORTH);
        scene.world().setBlocks(wall, block.defaultBlockState());
        scene.world().showSection(wall, Direction.DOWN);
        scene.focus(Vec3.atCenterOf(middle), 1.25f);
        scene.text(54, caption);
        scene.overlay().showOutline(PonderPalette.GREEN, middle, cut, 36);
        d.use(target, stack).leftClick();
        scene.idle(34);
        scene.world().destroyBlock(middle);
        scene.world().setBlocks(cut, Blocks.AIR.defaultBlockState());
        var drops = block == Blocks.STONE ? Items.COBBLESTONE : block.asItem();
        var pile = scene.world().createItemEntity(target, new ItemStack(drops, 9));
        scene.idle(26);
        scene.world().killEntity(pile);
        scene.addKeyframe();
        scene.world().setBlocks(cut, block.defaultBlockState());
        scene.text(47, "Sneak while mining to break only the block under the crosshair.");
        scene.overlay().showOutline(PonderPalette.INPUT, middle, d.util.select().position(middle), 26);
        d.use(target, stack).leftClick().whileSneaking();
        scene.idle(23);
        scene.world().destroyBlock(middle);
        scene.world().createItemEntity(Vec3.atCenterOf(middle), new ItemStack(drops));
        scene.idle(31);
        scene.addKeyframe();
        scene.text(52, "Sneak and right-click in the air to adjust the working area within the tool's limits.");
        d.use(d.top.add(0, 2, 0), stack).rightClick().whileSneaking();
        scene.idle(23);
        scene.overlay().showOutline(
            PonderPalette.GREEN, middle,
            d.util.select().fromTo(middle.east(), middle.west()), 32
        );
        d.finish();
    }

    @PonderScene(groups = TOOL_SHOVEL, file = "ponder_gt_base")
    public static void shovel(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("tool_shovel", "Making a dirt path");
        var d = new ToolDemo(scene, util);
        var strip = util.select().fromTo(d.center.east(), d.center.west());
        scene.world().setBlocks(strip, Blocks.GRASS_BLOCK.defaultBlockState());
        scene.world().showSection(strip, Direction.DOWN);
        scene.focus(d.top, 1.65f);
        scene.text(52, "Right-click exposed grass with a shovel to flatten it into a path.");
        var shovel = tool(GTToolType.SHOVEL);
        for (int offset = 1; offset >= -1; offset--) {
            d.use(d.top.add(offset, 0, 0), shovel).rightClick();
            scene.idle(16);
            scene.world().setBlock(d.center.east(offset), Blocks.DIRT_PATH.defaultBlockState());
            scene.idle(10);
        }
        scene.markAsFinished();
    }

    @PonderScene(groups = TOOL_HOE, file = "ponder_gt_base")
    public static void hoe(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("tool_hoe", "Preparing farmland");
        var d = new ToolDemo(scene, util);
        d.place(d.center, Blocks.DIRT.defaultBlockState());
        d.zoom();
        scene.text(45, "Leave space above the dirt and right-click its top with a hoe.");
        d.use(d.top, tool(GTToolType.HOE)).rightClick();
        scene.idle(21);
        scene.world().setBlock(d.center, Blocks.FARMLAND.defaultBlockState());
        scene.idle(30);
        scene.addKeyframe();
        scene.text(40, "Plant seeds on the tilled soil.");
        d.use(d.top, new ItemStack(Items.WHEAT_SEEDS)).rightClick();
        scene.idle(20);
        d.place(d.center.above(), Blocks.WHEAT.defaultBlockState());
        d.finish();
    }

    @PonderScene(groups = TOOL_SCYTHE, file = "ponder_gt_base")
    public static void scythe(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("tool_scythe", "Harvesting and replanting crops");
        var d = new ToolDemo(scene, util);
        var field = util.select().fromTo(d.center.north().east(), d.center.south().west());
        var crops = util.select().fromTo(d.center.north().east().above(), d.center.south().west().above());
        var wheat = (CropBlock) Blocks.WHEAT;
        scene.world().setBlocks(field, Blocks.FARMLAND.defaultBlockState());
        scene.world().setBlocks(crops, wheat.getStateForAge(wheat.getMaxAge()));
        scene.world().showSection(field.add(crops), Direction.DOWN);
        scene.focus(d.top, 1.45f);
        scene.text(50, "Right-click ripe wheat with a scythe to harvest nearby mature crops.");
        d.use(d.top.add(0, 0.6, 0), tool(GTToolType.SCYTHE)).rightClick();
        scene.idle(23);
        scene.world().setBlocks(crops, wheat.getStateForAge(0));
        var harvest = scene.world().createItemEntity(d.top.add(0, 0.45, 0), new ItemStack(Items.WHEAT, 9));
        scene.idle(34);
        scene.addKeyframe();
        scene.text(45, "The seedlings are already back in the soil, ready for the next harvest.");
        scene.world().killEntity(harvest);
        for (int age = 1; age <= wheat.getMaxAge(); age++) {
            scene.idle(7);
            scene.world().setBlocks(crops, wheat.getStateForAge(age));
        }
        scene.markAsFinished();
    }

    @PonderScene(groups = TOOL_AXE, file = "ponder_gt_base")
    public static void axe(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("tool_axe", "Stripping logs and felling trees");
        var d = new ToolDemo(scene, util);
        var axe = tool(GTToolType.AXE);
        d.place(d.center, Blocks.OAK_LOG.defaultBlockState());
        d.zoom();
        scene.text(45, "Right-click a log with an axe to strip its bark without breaking it.");
        d.use(d.top, axe).rightClick();
        scene.idle(20);
        scene.world().setBlock(d.center, Blocks.STRIPPED_OAK_LOG.defaultBlockState());
        scene.idle(31);
        fellTree(d, axe);
    }

    @PonderScene(groups = TOOL_CHAINSAW, file = "ponder_gt_base")
    public static void chainsaw(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("tool_chainsaw", "Felling trees with a chainsaw");
        var d = new ToolDemo(scene, util);
        var saw = tool(GTToolType.CHAINSAW_LV);
        d.place(d.center, Blocks.ICE.defaultBlockState());
        d.zoom();
        scene.text(45, "A charged chainsaw can also harvest ice intact.");
        d.use(d.top, saw).leftClick();
        scene.idle(20);
        scene.world().destroyBlock(d.center);
        var ice = scene.world().createItemEntity(Vec3.atCenterOf(d.center), new ItemStack(Items.ICE));
        scene.idle(31);
        scene.world().killEntity(ice);
        fellTree(d, saw);
    }

    private static void fellTree(ToolDemo d, ItemStack stack) {
        var scene = d.scene;
        scene.addKeyframe();
        scene.resetFocus();
        var trunk = d.util.select().fromTo(d.center, d.center.above(3));
        var crown = d.center.above(4);
        scene.world().setBlocks(trunk, Blocks.OAK_LOG.defaultBlockState());
        d.show(d.center.above(), d.center.above(3));
        var leaves = d.util.select().fromTo(crown.north().west(), crown.south().east());
        scene.world().setBlocks(leaves, Blocks.OAK_LEAVES.defaultBlockState());
        scene.world().showSection(leaves, Direction.DOWN);
        scene.text(54, "With tree felling enabled, break the bottom log to fell the connected trunk.");
        scene.idle(10);
        d.use(Vec3.atCenterOf(d.center), stack).leftClick();
        scene.idle(20);
        for (int y = 0; y < 4; y++) {
            scene.world().destroyBlock(d.center.above(y));
            scene.idle(5);
        }
        scene.world().hideSection(leaves, Direction.UP);
        var logs = scene.world().createItemEntity(Vec3.atCenterOf(d.center), new ItemStack(Items.OAK_LOG, 4));
        scene.idle(20);
        scene.world().killEntity(logs);
        scene.addKeyframe();
        scene.world().setBlocks(trunk, Blocks.OAK_LOG.defaultBlockState());
        var log = d.center.above();
        scene.text(52, "Sneak while chopping to remove just the log you are looking at.");
        d.use(Vec3.atCenterOf(log), stack).leftClick().whileSneaking();
        scene.idle(23);
        scene.world().destroyBlock(log);
        scene.world().createItemEntity(Vec3.atCenterOf(log), new ItemStack(Items.OAK_LOG));
        d.finish();
    }

    @PonderScene(groups = TOOL_SWORD, file = "ponder_gt_base")
    public static void cobwebs(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("tool_cobweb", "Clearing cobwebs");
        var d = new ToolDemo(scene, util);
        d.place(d.center, Blocks.COBWEB.defaultBlockState());
        d.zoom();
        scene.text(54, "Cobwebs slow you down. Clearing one with a GregTech sword drops string.");
        d.use(d.top, tool(GTToolType.SWORD)).leftClick();
        scene.idle(23);
        scene.world().destroyBlock(d.center);
        scene.world().createItemEntity(Vec3.atCenterOf(d.center), new ItemStack(Items.STRING));
        d.finish();
    }

    @PonderScene(groups = TOOL_BUTCHERY_KNIFE, file = "ponder_gt_base")
    public static void looting(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("tool_looting", "Recognizing built-in enchantments");
        var d = new ToolDemo(scene, util);
        d.place(d.center, Blocks.ENCHANTING_TABLE.defaultBlockState());
        d.zoom();
        scene.text(52, "Check the tooltip of a freshly crafted butchery knife. It already has Looting III.");
        d.sample(d.center, tool(GTToolType.BUTCHERY_KNIFE));
        scene.idle(55);
        scene.markAsFinished();
    }

    @PonderScene(groups = TOOL_SAW, file = "ponder_gt_base")
    public static void saw(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("tool_saw", "Harvesting ice intact");
        var d = new ToolDemo(scene, util);
        d.place(d.center, Blocks.ICE.defaultBlockState());
        d.zoom();
        scene.text(55, "Break ice with a hand saw to collect the block without Silk Touch.");
        d.use(d.top, tool(GTToolType.SAW)).leftClick();
        scene.idle(23);
        scene.world().destroyBlock(d.center);
        scene.world().createItemEntity(Vec3.atCenterOf(d.center), new ItemStack(Items.ICE));
        d.finish();
    }

    @PonderScene(groups = { TOOL_FILE, TOOL_MORTAR, TOOL_KNIFE, TOOL_BUZZSAW }, file = "ponder_gt_base")
    public static void repair(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("tool_repair", "Restoring tool durability");
        var d = new ToolDemo(scene, util);
        d.place(d.center, Blocks.ANVIL.defaultBlockState());
        d.zoom();
        var file = tool(GTToolType.FILE);
        var worn = file.copy();
        worn.setDamageValue(worn.getMaxDamage() / 2);
        scene.text(58, "Repair a worn tool on an anvil with matching material. This steel file takes steel ingots.");
        d.sample(d.center, worn);
        scene.idle(30);
        d.sample(d.center, ChemicalHelper.get(TagPrefix.ingot, GTMaterials.Steel));
        scene.idle(32);
        scene.effects().indicateSuccess(d.center);
        d.sample(d.center, file);
        scene.idle(30);
        scene.addKeyframe();
        scene.text(55, "Electric tools also need matching material. Charging alone does not restore durability.");
        d.sample(d.center, tool(GTToolType.BUZZSAW_LV));
        scene.idle(58);
        scene.markAsFinished();
    }
}
