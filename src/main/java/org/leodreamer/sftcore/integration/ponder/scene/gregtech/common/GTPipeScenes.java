package org.leodreamer.sftcore.integration.ponder.scene.gregtech.common;

import org.leodreamer.sftcore.integration.ponder.api.SFTSceneBuilder;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderScene;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderSceneScanned;
import org.leodreamer.sftcore.integration.ponder.api.annotation.WithPonderTags;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderPipeNetwork;

import com.gregtechceu.gtceu.api.block.MetaMachineBlock;
import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.item.tool.GTToolType;
import com.gregtechceu.gtceu.api.item.tool.ToolHelper;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.GTMaterials;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuildingUtil;

import javax.annotation.ParametersAreNonnullByDefault;

import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup.GT_PIPES;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderTag.GT_MACHINES;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@PonderSceneScanned
@WithPonderTags(GT_MACHINES)
public class GTPipeScenes {

    @PonderScene(groups = GT_PIPES, file = "ponder_gt_base")
    public static void pipes(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("gt_pipes", "Connecting Item and Fluid Pipes");
        scene.scaleSceneView(0.7f);
        scene.setSceneOffsetY(-1);
        scene.showBasePlate(9, 7);
        var center = util.grid().at(4, 1, 4);
        itemPipes(scene, util, center);
        clearStage(scene, util);
        fluidPipes(scene, util, center);
        clearStage(scene, util);
        bronzeFoundry(scene, util);
        scene.markAsFinished();
    }

    private static void itemPipes(SFTSceneBuilder scene, SceneBuildingUtil util, BlockPos joint) {
        var source = joint.east(3);
        var target = joint.west(3);
        var branch = joint.north(3);
        var copper = new ItemStack(Items.COPPER_INGOT);
        var brass = ChemicalHelper.getBlockOrThrow(TagPrefix.pipeNormalItem, GTMaterials.Brass);
        var pipes = new PonderPipeNetwork(brass);
        var main = pipes.route(source, target);

        scene.focus(Vec3.atCenterOf(joint), 1.45f);
        place(scene, util, source, hopper(Direction.WEST));
        place(scene, util, source.above(), chest());
        place(scene, util, target, chest());
        scene.idle(20);
        pipes.show(scene, util);
        scene.idle(20);
        scene.overlay().showOutline(PonderPalette.INPUT, source, util.select().position(source), 50);
        scene.text(85, "Item pipes cannot pull from a chest. Point a hopper into the pipe to push items in.")
            .colored(PonderPalette.INPUT);
        scene.idle(50);
        main.send(scene, copper);
        scene.idle(main.ticks() + 10);
        collect(scene, util, target, copper);
        scene.idle(45);
        scene.overlay().showControls(Vec3.atCenterOf(joint), Pointing.DOWN, 55).withItem(new ItemStack(brass));
        scene.text(
            80, "Material and size set the transfer rate. A normal brass item pipe carries one stack per second."
        );
        scene.idle(90);

        scene.addKeyframe();
        var top = Vec3.atCenterOf(joint).add(0, 0.26, 0);
        var west = top.add(-0.38, 0, 0);
        var wrench = ToolHelper.get(GTToolType.WRENCH, GTMaterials.Bronze);
        scene.focus(top, 3.2f);
        scene.showTopGrid(top, 210);
        scene.text(
            85,
            "The wrench grid selects a face. Aim at the center for the top, an edge for a side or a corner for the bottom."
        );
        scene.idle(95);
        scene.overlay().showControls(west, Pointing.UP, 40).rightClick().withItem(wrench);
        scene.text(60, "Right-click this edge to disconnect the pipe on that side.");
        scene.idle(30);
        pipes.setConnected(scene, joint, Direction.WEST, false);
        scene.overlay().showLine(PonderPalette.RED, west, west.add(-0.25, 0, 0), 35);
        scene.idle(40);
        scene.overlay().showControls(west, Pointing.UP, 30).rightClick().withItem(wrench);
        scene.text(45, "Right-click the same edge to reconnect it.");
        scene.idle(25);
        pipes.setConnected(scene, joint, Direction.WEST, true);
        scene.effects().indicateSuccess(joint);
        scene.idle(30);

        scene.addKeyframe();
        scene.overlay().showControls(top.add(0, 0, -0.38), Pointing.DOWN, 40).rightClick()
            .withItem(new ItemStack(brass));
        scene.text(75, "Hold another item pipe and right-click towards a free side to start a branch.");
        scene.idle(35);
        scene.focus(Vec3.atCenterOf(joint.north()), 1.45f);
        var diverted = pipes.route(source, joint, branch);
        pipes.show(scene, util);
        place(scene, util, branch, chest());
        scene.idle(50);

        var gate = joint.west();
        var inlet = Vec3.atCenterOf(gate).add(0.38, 0.26, 0);
        scene.focus(inlet, 2.6f);
        scene.overlay().showControls(inlet, Pointing.DOWN, 50).rightClick().whileSneaking().withItem(wrench);
        scene.text(
            90, "Sneak and right-click with the wrench to block input on just this face. The pipes stay connected."
        );
        scene.idle(40);
        pipes.blockInput(scene, gate, Direction.EAST, true);
        scene.overlay().showOutline(PonderPalette.RED, gate, util.select().position(gate), 50);
        scene.idle(60);
        scene.focus(Vec3.atCenterOf(joint.north()), 1.45f);
        scene.text(75, "The ingot now takes the other branch. Repeat the same action to allow input again.");
        scene.idle(40);
        diverted.send(scene, copper);
        scene.idle(diverted.ticks() + 10);
        collect(scene, util, branch, copper);
        scene.idle(45);
        scene.overlay().showControls(inlet, Pointing.DOWN, 30).rightClick().whileSneaking().withItem(wrench);
        scene.idle(25);
        pipes.blockInput(scene, gate, Direction.EAST, false);
        scene.effects().indicateSuccess(gate);
        scene.idle(20);
    }

    private static void fluidPipes(SFTSceneBuilder scene, SceneBuildingUtil util, BlockPos center) {
        scene.addKeyframe();
        var boiler = center.east(3);
        var machine = center.west(3);
        var inlet = machine.east();
        var bronze = ChemicalHelper.getBlockOrThrow(TagPrefix.pipeNormalFluid, GTMaterials.Bronze);
        var pipes = new PonderPipeNetwork(bronze);
        var steam = pipes.route(boiler, machine);
        scene.focus(Vec3.atCenterOf(center), 1.4f);
        place(scene, util, boiler, facingNorth(GTMachines.STEAM_SOLID_BOILER.left().getBlock()));
        place(scene, util, machine, facingNorth(GTMachines.STEAM_FURNACE.left().getBlock()));
        scene.idle(20);
        var wood = ChemicalHelper.get(TagPrefix.pipeNormalFluid, GTMaterials.Wood);
        scene.overlay().showControls(Vec3.atCenterOf(center), Pointing.DOWN, 65).withItem(wood);
        scene.text(75, "Fluids need their own pipes. Wooden pipes can carry water but cannot handle hot steam.");
        scene.idle(85);
        pipes.show(scene, util);
        pipes.setConnected(scene, inlet, Direction.WEST, false);
        scene.idle(20);
        var line = util.select().fromTo(inlet, boiler.west());
        scene.overlay().showOutline(PonderPalette.WHITE, line, line, 85);
        scene.text(85, "Check throughput, temperature limit and gas tightness. Bronze is suitable for steam.");
        scene.idle(95);
        scene.focus(Vec3.atCenterOf(inlet), 2.2f);
        scene.overlay().showControls(Vec3.atCenterOf(inlet).add(-0.38, 0.26, 0), Pointing.DOWN, 45)
            .rightClick().withItem(ToolHelper.get(GTToolType.WRENCH, GTMaterials.Bronze));
        scene.text(70, "The same wrench controls work on fluid pipes. Connect this end to the furnace.");
        scene.idle(35);
        pipes.setConnected(scene, inlet, Direction.WEST, true);
        scene.effects().indicateSuccess(inlet);
        scene.idle(45);
        scene.focus(Vec3.atCenterOf(center), 1.4f);
        scene.world().setMachineWorking(boiler, true);
        scene.overlay().showOutline(PonderPalette.OUTPUT, boiler, util.select().position(boiler), 50);
        scene.text(85, "The boiler pushes steam out automatically. For a passive tank, use a pump cover.");
        scene.idle(50);
        steam.send(scene, GTMaterials.Steam.getFluid(1));
        scene.idle(steam.ticks() + 10);
        scene.overlay().showControls(Vec3.atCenterOf(machine.above()), Pointing.DOWN, 35)
            .withItem(ChemicalHelper.get(TagPrefix.dust, GTMaterials.Copper));
        scene.world().setMachineWorking(machine, true);
        scene.idle(50);
        scene.world().setMachineWorking(machine, false);
        scene.overlay().showControls(Vec3.atCenterOf(machine.above()), Pointing.DOWN, 30)
            .withItem(new ItemStack(Items.COPPER_INGOT));
        scene.idle(45);
    }

    private static void clearStage(SFTSceneBuilder scene, SceneBuildingUtil util) {
        var stage = util.select().fromTo(0, 1, 0, 8, 2, 8);
        scene.world().hideSection(stage, Direction.UP);
        scene.resetFocus();
        scene.idle(10);
        scene.world().setBlocks(stage, Blocks.AIR.defaultBlockState());
    }

    private static BlockState chest() {
        return Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.NORTH);
    }

    private static BlockState hopper(Direction direction) {
        return Blocks.HOPPER.defaultBlockState().setValue(HopperBlock.FACING, direction);
    }

    private static BlockState facingNorth(MetaMachineBlock block) {
        return block.defaultBlockState().setValue(block.getRotationState().property, Direction.NORTH);
    }

    private static void place(SFTSceneBuilder scene, SceneBuildingUtil util, BlockPos pos, BlockState state) {
        scene.world().setBlock(pos, state);
        scene.world().showSection(util.select().position(pos), Direction.DOWN);
    }

    private static void collect(SFTSceneBuilder scene, SceneBuildingUtil util, BlockPos pos, ItemStack stack) {
        scene.world().modifyBlockEntity(pos, ChestBlockEntity.class, box -> box.setItem(0, stack.copy()));
        scene.effects().indicateSuccess(pos);
        scene.overlay().showControls(util.vector().blockSurface(pos, Direction.UP), Pointing.DOWN, 35)
            .showing(SFTSceneBuilder.countedItem(stack));
    }

    // A silent finale: two furnaces feed a common alloy smelter while one steam line supplies all three.
    private static void bronzeFoundry(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.addKeyframe();
        var boiler = util.grid().at(4, 1, 7);
        var manifold = boiler.above();
        var alloy = util.grid().at(4, 2, 4);
        var merge = alloy.above();
        var copperFurnace = merge.west(3).above();
        var tinFurnace = merge.east(3).above();
        var output = alloy.below().north(3);
        var steam = new PonderPipeNetwork(
            ChemicalHelper.getBlockOrThrow(TagPrefix.pipeNormalFluid, GTMaterials.Bronze)
        );
        var copperSteam = steam.route(
            boiler, manifold, manifold.west(4), copperFurnace.west().below(2),
            copperFurnace.west(), copperFurnace
        );
        var tinSteam = steam.route(
            boiler, manifold, manifold.east(4), tinFurnace.east().below(2),
            tinFurnace.east(), tinFurnace
        );
        var alloySteam = steam.route(boiler, manifold, manifold.west(), alloy.west(), alloy);
        var items = new PonderPipeNetwork(ChemicalHelper.getBlockOrThrow(TagPrefix.pipeNormalItem, GTMaterials.Brass));
        var copperLine = items.route(copperFurnace.below(), merge, alloy);
        var tinLine = items.route(tinFurnace.below(), merge, alloy);
        var bronzeLine = items.route(alloy.below(), output);

        scene.focus(Vec3.atCenterOf(merge), 1.12f);
        place(scene, util, output, chest());
        place(scene, util, alloy.below(), hopper(Direction.NORTH));
        place(scene, util, boiler, facingNorth(GTMachines.STEAM_SOLID_BOILER.right().getBlock()));
        scene.idle(15);
        place(scene, util, alloy, facingNorth(GTMachines.STEAM_ALLOY_SMELTER.left().getBlock()));
        furnaceTower(scene, util, copperFurnace, Direction.EAST);
        furnaceTower(scene, util, tinFurnace, Direction.WEST);
        scene.idle(20);
        items.show(scene, util);
        scene.idle(20);
        scene.rotateCameraY(160);
        scene.idle(35);
        steam.show(scene, util);
        scene.idle(20);
        scene.world().setMachineWorking(boiler, true);
        var vapor = GTMaterials.Steam.getFluid(1);
        copperSteam.send(scene, vapor);
        tinSteam.send(scene, vapor);
        scene.idle(15);
        alloySteam.send(scene, vapor);
        scene.idle(copperSteam.ticks() - 15);
        scene.rotateCameraY(-130);
        scene.idle(40);

        var copperDust = ChemicalHelper.get(TagPrefix.dust, GTMaterials.Copper, 3);
        var tinDust = ChemicalHelper.get(TagPrefix.dust, GTMaterials.Tin);
        var copperIn = Vec3.atCenterOf(copperFurnace.above());
        var tinIn = Vec3.atCenterOf(tinFurnace.above());
        scene.overlay().showControls(copperIn, Pointing.DOWN, 35).showing(SFTSceneBuilder.countedItem(copperDust));
        scene.overlay().showControls(tinIn, Pointing.DOWN, 35).withItem(tinDust);
        scene.idle(40);
        var copperDrop = scene.world().createItemEntity(copperIn.add(0, 1.3, 0), copperDust);
        var tinDrop = scene.world().createItemEntity(tinIn.add(0, 1.3, 0), tinDust);
        scene.idle(10);
        scene.world().killEntity(copperDrop);
        scene.world().killEntity(tinDrop);
        scene.world().setMachineWorking(copperFurnace, true);
        scene.world().setMachineWorking(tinFurnace, true);
        scene.idle(25);
        var copper = new ItemStack(Items.COPPER_INGOT);
        var tin = ChemicalHelper.get(TagPrefix.ingot, GTMaterials.Tin);
        scene.world().setMachineWorking(tinFurnace, false);
        tinLine.send(scene, tin);
        scene.idle(8);
        copperLine.send(scene, copper);
        scene.idle(25);
        copperLine.send(scene, copper);
        scene.idle(25);
        scene.world().setMachineWorking(copperFurnace, false);
        copperLine.send(scene, copper);
        scene.idle(copperLine.ticks() + 10);

        scene.focus(Vec3.atCenterOf(alloy), 1.85f);
        scene.world().setMachineWorking(alloy, true);
        alloySteam.send(scene, vapor);
        scene.idle(alloySteam.ticks() + 15);
        scene.world().setMachineWorking(alloy, false);
        scene.effects().emitParticles(
            Vec3.atCenterOf(alloy.south()),
            scene.effects().simpleParticleEmitter(ParticleTypes.CLOUD, new Vec3(0, 0.04, 0.08)),
            2, 4
        );
        var bronze = ChemicalHelper.get(TagPrefix.ingot, GTMaterials.Bronze, 4);
        bronzeLine.send(scene, bronze);
        scene.focus(Vec3.atCenterOf(output), 2);
        scene.idle(bronzeLine.ticks() + 10);
        collect(scene, util, output, bronze);
        scene.idle(45);
        scene.rotateCameraY(-30);
        scene.focus(Vec3.atCenterOf(merge), 1.12f);
        scene.idle(35);
    }

    private static void furnaceTower(
        SFTSceneBuilder scene, SceneBuildingUtil util, BlockPos furnace, Direction output
    ) {
        var base = util.select().fromTo(furnace.below(3), furnace.below(2));
        scene.world().setBlocks(base, Blocks.POLISHED_DEEPSLATE.defaultBlockState());
        scene.world().showSection(base, Direction.DOWN);
        place(scene, util, furnace.below(), hopper(output));
        place(scene, util, furnace, facingNorth(GTMachines.STEAM_FURNACE.left().getBlock()));
        place(scene, util, furnace.above(), hopper(Direction.DOWN));
    }
}
