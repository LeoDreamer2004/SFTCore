package org.leodreamer.sftcore.integration.ponder.scene.gregtech.steam;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.common.data.SFTItems;
import org.leodreamer.sftcore.common.data.machine.SFTMultiMachines;
import org.leodreamer.sftcore.common.data.machine.SFTPartMachines;
import org.leodreamer.sftcore.common.data.machine.SFTSingleMachines;
import org.leodreamer.sftcore.common.data.recipe.SFTRecipeTypes;
import org.leodreamer.sftcore.integration.ponder.api.SFTSceneBuilder;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderScene;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderSceneScanned;
import org.leodreamer.sftcore.integration.ponder.api.annotation.WithPonderTags;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderGTRecipePanel;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderMultiblock;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.GTMaterials;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;

import com.glodblock.github.extendedae.common.EAESingletons;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.kinetics.belt.BeltBlock;
import com.simibubi.create.content.kinetics.belt.BeltBlockEntity;
import com.simibubi.create.content.kinetics.belt.BeltPart;
import com.simibubi.create.content.kinetics.belt.BeltSlope;
import com.simibubi.create.content.kinetics.deployer.DeployerBlock;
import com.simibubi.create.content.kinetics.deployer.DeployerBlockEntity;
import com.simibubi.create.content.kinetics.gearbox.GearboxBlockEntity;
import com.simibubi.create.content.logistics.funnel.BeltFunnelBlock;
import mekanism.generators.common.registries.GeneratorsBlocks;
import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuildingUtil;

import javax.annotation.ParametersAreNonnullByDefault;

import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup.FISHBIG_MAKER;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup.ORE_PRODUCTION;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderTag.GT_MACHINES;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@PonderSceneScanned
@WithPonderTags(GT_MACHINES)
public class GTMechanicalScenes {

    @PonderScene(groups = FISHBIG_MAKER, file = "ponder_gt_base")
    public static void fishbigMaker(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("fishbig_maker", "Assembling the FishBig Maker");
        var select = util.select();
        var front = Direction.NORTH;
        var maker = new PonderMultiblock(
            SFTMultiMachines.FISHBIG_MAKER.get(), util.grid().at(2, 1, 2), front,
            GeneratorsBlocks.FISSION_REACTOR_CASING.get()
        );
        var controller = maker.getController();
        var face = util.vector().blockSurface(controller, front);
        scene.scaleSceneView(0.45f);
        scene.setSceneOffsetY(-4);
        scene.showBasePlate(13, 10);
        maker.placeController(scene, util);
        scene.idle(20);
        scene.overlay().showControls(face, Pointing.DOWN, 40).rightClick().whileSneaking();
        scene.text(75, "Sneak and right-click the controller with an empty hand to preview the structure.")
            .pointAt(face).placeNearTarget();
        scene.idle(40);
        maker.preview(scene, util, 55);

        scene.addKeyframe();
        scene.overlay().showControls(face, Pointing.DOWN, 45).rightClick().whileSneaking()
            .withItem(SFTItems.ADVANCED_TERMINAL.asStack());
        scene.text(85, "Sneak and right-click with the Advanced Terminal to build using materials from your inventory.")
            .pointAt(face).placeNearTarget();
        scene.idle(45);
        maker.build(scene, util, 8);
        scene.idle(20);
        scene.rotateCameraY(25);
        scene.idle(25);

        scene.addKeyframe();
        var bus = util.grid().at(4, 4, 2);
        var hatch = util.grid().at(9, 3, 2);
        var outputPos = bus.below(2);
        var items = select.fromTo(bus, bus.west().below()).add(select.position(outputPos.west()));
        var output = select.position(outputPos);
        var fluids = select.fromTo(hatch, hatch.west()).add(select.position(hatch.below()));
        maker.focus(scene, items);
        maker.install(scene, items, GTMachines.ITEM_IMPORT_BUS[GTValues.ULV].getBlock());
        maker.install(scene, output, GTMachines.ITEM_EXPORT_BUS[GTValues.ULV].getBlock());
        scene.overlay().showOutline(PonderPalette.OUTPUT, output, output, 80);
        scene.overlay().showOutlineWithText(items, 80).colored(PonderPalette.INPUT)
            .text("Replace Fission Reactor Casings with five ULV input buses and one output bus.");
        scene.idle(90);
        maker.focus(scene, fluids);
        maker.install(scene, fluids, GTMachines.FLUID_IMPORT_HATCH[GTValues.ULV].getBlock());
        scene.overlay().showOutlineWithText(fluids, 70).colored(PonderPalette.INPUT)
            .text("Use a separate input hatch for each of the three fluids.");
        scene.idle(80);

        scene.addKeyframe();
        var input = hatch.west().below();
        var socket = util.vector().blockSurface(input, front);
        maker.focus(scene, select.position(input));
        maker.install(scene, select.position(input), SFTPartMachines.KINETIC_INPUT_BOX[GTValues.HV].getBlock());
        scene.overlay().showOutlineWithText(select.position(input), 75)
            .text("Face the HV Kinetic Input Box outwards. Only its exposed shaft accepts rotation.");
        scene.idle(35);
        maker.form(scene);
        scene.effects().indicateSuccess(input);
        scene.idle(50);
        scene.text(65, "The hatches now match the casing. The structure is complete.")
            .colored(PonderPalette.GREEN).pointAt(socket).placeNearTarget();
        scene.idle(75);

        var shafts = maker.connectShaft(scene, util, input);
        maker.drive(scene, input, shafts, 64);
        scene.text(85, "64 RPM meets the speed requirement, but one HV box draws only 65,536 SU at this speed.")
            .colored(PonderPalette.RED).pointAt(socket).placeNearTarget().attachKeyFrame();
        scene.idle(95);
        maker.drive(scene, input, shafts, 200);
        scene.text(85, "At 200 RPM the box draws 204,800 SU. Make sure your power source can keep up!")
            .colored(PonderPalette.GREEN).pointAt(socket).placeNearTarget();
        scene.idle(95);

        scene.addKeyframe();
        var panel = new PonderGTRecipePanel(SFTRecipeTypes.FISHBIG_MAKER_RECIPES, SFTCore.id("fishbig"));
        maker.focus(scene, select.fromTo(3, 2, 2, 9, 4, 2));
        var item = ItemRecipeCapability.CAP;
        var fluid = FluidRecipeCapability.CAP;
        maker.feed(scene, panel, item, 0, bus, Pointing.RIGHT, 20);
        maker.feed(scene, panel, item, 1, bus.west(), Pointing.LEFT, 20);
        maker.feed(scene, panel, fluid, 0, hatch, Pointing.RIGHT, 20);
        maker.feed(scene, panel, fluid, 1, hatch.west(), Pointing.LEFT, 20);
        scene.idle(30);

        maker.feed(scene, panel, item, 2, bus.below(), Pointing.RIGHT, 20);
        maker.feed(scene, panel, item, 3, bus.west().below(), Pointing.LEFT, 20);
        maker.feed(scene, panel, fluid, 2, hatch.below(), Pointing.RIGHT, 20);
        scene.idle(30);

        maker.feed(scene, panel, item, 4, outputPos.west(), Pointing.RIGHT, 20);
        scene.idle(30);
        scene.resetFocus();

        var cutaway = select.fromTo(2, controller.getY(), 2, 10, 10, controller.getZ() - 1);
        scene.world().hideSection(cutaway, Direction.UP);
        scene.idle(20);
        panel.show(scene, face.add(0, 0.5, 0), 35);
        scene.idle(panel.insertTicks());
        scene.world().setMachineWorking(controller, true);
        scene.idle(panel.workTicks());
        scene.world().setMachineWorking(controller, false);
        scene.idle(50);
        scene.world().showSection(cutaway, Direction.DOWN);
        scene.idle(25);

        scene.addKeyframe();
        maker.focus(scene, output);
        var chest = outputPos.relative(front);
        scene.overlay().showOutline(PonderPalette.OUTPUT, outputPos, output, 30);
        scene.world().setBlock(chest, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, front));
        scene.world().showSection(select.position(chest), Direction.DOWN);
        scene.idle(20);
        var fish = new ItemStack(EAESingletons.FISHBIG.asItem());
        scene.world().modifyBlockEntity(chest, ChestBlockEntity.class, box -> box.setItem(0, fish.copy()));
        scene.effects().indicateSuccess(chest);
        scene.overlay().showControls(util.vector().blockSurface(chest, Direction.UP), Pointing.DOWN, 50)
            .withItem(fish);
        scene.idle(60);
        scene.resetFocus();
        scene.idle(15);
        scene.markAsFinished();
    }

    @PonderScene(groups = ORE_PRODUCTION, file = "ponder_gt_base")
    public static void mechanicalMiner(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("mechanical_miner", "From Random Ores to a Steady Supply");
        var front = Direction.NORTH;
        var origin = util.grid().at(4, 1, 4);
        var miner = new PonderMultiblock(
            SFTMultiMachines.MECHANICAL_MINER.get(), origin, front, AllBlocks.BRASS_CASING.get()
        );
        var controller = miner.getController();
        var core = controller.south();
        var input = controller.below();
        var output = controller.west().above();
        var select = util.select();
        scene.setSceneOffsetY(-3.5f);
        scene.scaleSceneView(0.49f);
        scene.showBasePlate(11, 10);
        miner.placeController(scene, util);
        scene.focus(Vec3.atCenterOf(controller), 2.2f);
        scene.idle(15);
        scene.world().setBlock(core, EAESingletons.FISHBIG.defaultBlockState());
        scene.world().showSection(select.position(core), Direction.DOWN);
        scene.idle(15);
        scene.overlay().showControls(Vec3.atCenterOf(core), Pointing.DOWN, 55)
            .withItem(new ItemStack(EAESingletons.FISHBIG.asItem()));
        scene.text(65, "Place FishBig directly behind the controller of the 7×7×10 miner.");
        scene.idle(75);
        scene.resetFocus();
        miner.build(scene, util, 7, core);
        scene.idle(30);

        scene.addKeyframe();
        miner.focus(scene, select.fromTo(input, output));
        miner.install(scene, select.position(input), SFTPartMachines.KINETIC_INPUT_BOX[GTValues.HV].getBlock());
        miner.install(scene, select.position(output), GTMachines.ITEM_EXPORT_BUS[GTValues.ULV].getBlock());
        scene.overlay().showOutline(PonderPalette.OUTPUT, output, select.position(output), 75);
        scene.overlay().showOutlineWithText(select.position(input), 75).colored(PonderPalette.INPUT)
            .text("Replace two brass casings with a kinetic input box and a ULV output bus.");
        scene.idle(80);
        miner.form(scene);
        scene.effects().indicateSuccess(controller);
        scene.idle(15);
        var motor = input.north(3);
        var shafts = miner.connectShaft(scene, util, input).add(select.position(motor));
        scene.world().setBlock(
            motor, AllBlocks.CREATIVE_MOTOR.getDefaultState()
                .setValue(BlockStateProperties.FACING, Direction.SOUTH)
        );
        scene.world().showSection(select.position(motor), Direction.SOUTH);
        scene.idle(15);
        var socket = util.vector().blockSurface(input, front);
        miner.drive(scene, input, shafts, -64);
        scene.text(85, "At 64 RPM this HV box already draws 65,536 SU, but the miner needs at least 128 RPM.")
            .colored(PonderPalette.RED).pointAt(socket).placeNearTarget().attachKeyFrame();
        scene.idle(95);
        miner.drive(scene, input, shafts, -128);
        scene.world().setMachineWorking(controller, true);
        scene.text(85, "With both requirements met, the miner produces 10 of one random ore every second.")
            .colored(PonderPalette.GREEN);
        scene.idle(20);
        var ore = ChemicalHelper.getBlockOrThrow(TagPrefix.oreEndstone, GTMaterials.Diamond);
        var batch = new ItemStack(ore, 10);
        scene.overlay().showControls(util.vector().blockSurface(output, front), Pointing.DOWN, 65)
            .showing(SFTSceneBuilder.countedItem(batch));
        scene.idle(80);

        scene.addKeyframe();
        scene.world().setMachineWorking(controller, false);
        var start = output.north().below();
        var end = start.west(3).above(3);
        var extractor = start.above();
        var receiver = end.above();
        var hand = receiver.south();
        var sample = hand.south(2);
        var machine = sample.below();
        var chute = machine.below();
        var diamond = batch.copyWithCount(1);
        scene.focus(Vec3.atCenterOf(start.west().above()), 1.45f);
        scene.world().setBlock(machine, SFTSingleMachines.ORE_REPLICATOR.getBlock().defaultBlockState());
        scene.world().showSection(select.position(machine), Direction.DOWN);
        scene.text(65, "Pick one of the ores and place it on top of the Ore Replicator.")
            .pointAt(Vec3.atBottomCenterOf(sample)).placeNearTarget();
        scene.idle(20);
        placeBelt(scene, util, input, start, end);
        var funnel = AllBlocks.ANDESITE_BELT_FUNNEL.getDefaultState()
            .setValue(BeltFunnelBlock.HORIZONTAL_FACING, front);
        scene.world().setBlock(extractor, funnel.setValue(BeltFunnelBlock.SHAPE, BeltFunnelBlock.Shape.PUSHING));
        scene.world().setBlock(receiver, funnel.setValue(BeltFunnelBlock.SHAPE, BeltFunnelBlock.Shape.PULLING));
        scene.world().setBlock(
            hand, AllBlocks.DEPLOYER.getDefaultState()
                .setValue(DeployerBlock.FACING, Direction.SOUTH)
                .setValue(DeployerBlock.AXIS_ALONG_FIRST_COORDINATE, false)
        );
        scene.world().setKineticSpeed(select.position(hand), 64);
        scene.world().showSection(
            select.position(extractor).add(select.position(receiver)).add(select.position(hand)), Direction.DOWN
        );
        scene.idle(30);
        scene.world().flapFunnel(extractor, true);
        scene.world().createItemOnBelt(start, Direction.DOWN, diamond.copy());
        scene.idle(15);
        scene.world().removeItemsFromBelt(end);
        scene.world().flapFunnel(receiver, false);
        hold(scene, util, hand, diamond);
        scene.rotateCameraY(-30);
        scene.focus(Vec3.atCenterOf(machine), 1.7f);
        scene.world().moveDeployer(hand, 1, 12);
        scene.idle(12);
        hold(scene, util, hand, ItemStack.EMPTY);
        scene.world().setBlock(sample, ore.defaultBlockState());
        scene.world().showSection(select.position(sample), null);
        scene.effects().indicateSuccess(sample);
        scene.world().moveDeployer(hand, -1, 12);
        scene.idle(16);
        scene.addKeyframe();
        scene.overlay().showOutlineWithText(select.position(sample), 65).colored(PonderPalette.INPUT)
            .text("The replicator copies the ore above it without consuming the sample.");
        scene.idle(75);

        scene.addKeyframe();
        scene.world().setBlock(chute, AllBlocks.SMART_CHUTE.getDefaultState());
        scene.world().showSection(select.position(chute), Direction.UP);
        scene.focus(Vec3.atCenterOf(chute), 1.55f);
        scene.text(80, "A Smart Chute below pulls out copies. The replicator refills as you extract them.")
            .pointAt(Vec3.atCenterOf(chute)).placeNearTarget();
        var outlet = Vec3.atBottomCenterOf(chute).add(0, -0.25, 0);
        for (int i = 0; i < 7; i++) {
            scene.world().createItemEntity(outlet, new Vec3(0, -0.12, 0), new ItemStack(ore, 64));
            scene.idle(14);
        }
        scene.rotateCameraY(20);
        scene.resetFocus();
        scene.idle(25);
        scene.markAsFinished();
    }

    private static void placeBelt(
        SFTSceneBuilder scene, SceneBuildingUtil util, BlockPos input, BlockPos start, BlockPos end
    ) {
        var select = util.select();
        int length = end.getY() - start.getY() + 1;
        var belt = AllBlocks.BELT.getDefaultState()
            .setValue(BeltBlock.HORIZONTAL_FACING, Direction.WEST)
            .setValue(BeltBlock.SLOPE, BeltSlope.UPWARD);
        var drive = input.north(2);
        var pulley = start.north();
        var gearbox = end.south();
        scene.world().setBlock(
            drive, AllBlocks.COGWHEEL.getDefaultState().setValue(BlockStateProperties.AXIS, Direction.Axis.Z)
        );
        scene.world().setBlock(
            pulley, AllBlocks.LARGE_COGWHEEL.getDefaultState().setValue(BlockStateProperties.AXIS, Direction.Axis.Z)
        );
        scene.world().setBlock(
            gearbox, AllBlocks.GEARBOX.getDefaultState().setValue(BlockStateProperties.AXIS, Direction.Axis.X)
        );
        var transmission = select.position(pulley).add(select.position(gearbox));
        for (int i = 0; i < length; i++) {
            int index = i;
            var pos = start.west(i).above(i);
            var part = i == 0 ? BeltPart.START : i == length - 1 ? BeltPart.END : BeltPart.MIDDLE;
            scene.world().setBlock(pos, belt.setValue(BeltBlock.PART, part));
            // Create normally links the segments on the server, which Ponder does not have.
            scene.world().modifyBlockEntity(pos, BeltBlockEntity.class, segment -> {
                segment.markVirtual();
                segment.setController(start);
                segment.beltLength = length;
                segment.index = index;
            });
            transmission = transmission.add(select.position(pos));
        }
        scene.world().setKineticSpeed(select.position(drive), -128);
        scene.world().setKineticSpeed(transmission, 64);
        scene.world().modifyBlockEntity(gearbox, GearboxBlockEntity.class, box -> box.setSource(end));
        scene.world().showSection(transmission, Direction.DOWN);
        scene.idle(15);
    }

    private static void hold(SFTSceneBuilder scene, SceneBuildingUtil util, BlockPos hand, ItemStack stack) {
        scene.world().modifyBlockEntityNBT(
            util.select().position(hand), DeployerBlockEntity.class,
            tag -> tag.put("HeldItem", stack.saveOptional(scene.world().getHolderLookupProvider()))
        );
    }
}
