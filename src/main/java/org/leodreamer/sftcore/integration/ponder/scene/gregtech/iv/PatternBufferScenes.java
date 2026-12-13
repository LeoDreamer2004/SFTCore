package org.leodreamer.sftcore.integration.ponder.scene.gregtech.iv;

import org.leodreamer.sftcore.common.data.SFTItems;
import org.leodreamer.sftcore.common.data.machine.SFTPartMachines;
import org.leodreamer.sftcore.integration.ponder.api.SFTSceneBuilder;
import org.leodreamer.sftcore.integration.ponder.api.ae2.PonderMECable;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderScene;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderSceneScanned;
import org.leodreamer.sftcore.integration.ponder.api.annotation.WithPonderTags;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderMultiblock;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderPipeFlow;

import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.common.data.GCYMBlocks;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.data.machines.GCYMMachines;
import com.gregtechceu.gtceu.common.data.machines.GTAEMachines;
import com.gregtechceu.gtceu.common.item.behavior.IntCircuitBehaviour;
import com.gregtechceu.gtceu.common.machine.multiblock.part.ItemBusPartMachine;
import com.gregtechceu.gtceu.integration.ae2.machine.MEBusPartMachine;
import com.gregtechceu.gtceu.integration.ae2.machine.MEHatchPartMachine;
import com.gregtechceu.gtceu.integration.ae2.machine.MEPatternBufferPartMachine;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import appeng.blockentity.storage.DriveBlockEntity;
import appeng.core.definitions.AEBlocks;
import appeng.core.definitions.AEItems;
import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuildingUtil;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

import static com.gregtechceu.gtceu.api.GTValues.IV;
import static com.gregtechceu.gtceu.api.GTValues.MV;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup.PATTERN_BUFFERS;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderTag.AE_AUTOMATION;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderTag.GT_MACHINES;
import static org.leodreamer.sftcore.integration.ponder.scene.gregtech.iv.MixerBatch.Alloy.*;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@PonderSceneScanned
@WithPonderTags({ GT_MACHINES, AE_AUTOMATION })
public final class PatternBufferScenes {

    private final SFTSceneBuilder scene;
    private final SceneBuildingUtil util;
    private final PonderMultiblock mixer;
    private final BlockPos controller;
    private final BlockPos input;
    private final BlockPos output;
    private final BlockPos drive;
    private final Vec3 face;

    private PatternBufferScenes(SFTSceneBuilder scene, SceneBuildingUtil util) {
        this.scene = scene;
        this.util = util;
        mixer = new PonderMultiblock(
            GCYMMachines.LARGE_MIXER.get(), util.grid().at(2, 1, 4),
            Direction.NORTH, GCYMBlocks.CASING_REACTION_SAFE.get()
        );
        controller = mixer.getController();
        input = controller.below().west();
        output = controller.below().east();
        drive = input.north(2).west();
        face = util.vector().blockSurface(input, Direction.NORTH);
    }

    @PonderScene(groups = PATTERN_BUFFERS, file = "ponder_gt_base", order = 4)
    public static void isolation(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("iv_pattern_buffer", "Keeping Recipes Separate with an ME Pattern Buffer");
        scene.showBasePlate(10, 7);
        scene.scaleSceneView(0.72f);
        var demo = new PatternBufferScenes(scene, util);
        demo.sharedBus();
        demo.connectBuffer();
        demo.catalysts();
        demo.separateOrders();
        demo.wildcard();
        scene.markAsFinished();
    }

    private void sharedBus() {
        var select = util.select();
        mixer.placeController(scene, util);
        mixer.build(scene, util, 6);
        mixer.install(scene, select.position(controller.below()), GTMachines.MAINTENANCE_HATCH.getBlock());
        mixer.install(
            scene, select.position(input.above(2)), SFTPartMachines.WIRELESS_ENERGY_INPUT_HATCH[IV].getBlock()
        );
        mixer.install(scene, select.position(input), GTMachines.ITEM_IMPORT_BUS[MV].getBlock());
        mixer.install(scene, select.position(input.above()), GTMachines.FLUID_IMPORT_HATCH[MV].getBlock());
        mixer.install(scene, select.position(output), GTMachines.ITEM_EXPORT_BUS[MV].getBlock());
        mixer.install(scene, select.position(output.above()), GTMachines.FLUID_EXPORT_HATCH[MV].getBlock());
        mixer.form(scene);
        scene.idle(16);
        scene.world()
            .modifyBlockEntity(input, ItemBusPartMachine.class, bus -> bus.getCircuitSlot().setCurrentCircuit(1));
        scene.mui(face, 110, (level, tick) -> PatternBufferPanels.orders(level, input));
        say("Order 4 bronze dust and 3 invar dust from one Large Mixing Vessel. Both recipes use circuit 1.");
        scene.focus(face.add(0, 0.6, 0), 1.65f);
        scene.addInstruction(ponder -> {
            var level = ponder.getWorld();
            var bronze = BRONZE.read(level);
            var invar = INVAR.read(level);
            if (bronze != null && invar != null && level.getBlockEntity(input) instanceof ItemBusPartMachine bus) {
                for (int i = 0; i < 2; i++) {
                    bus.getInventory().setStackInSlot(i, bronze.powders().get(i).copy());
                    bus.getInventory().setStackInSlot(i + 2, invar.powders().get(i).copy());
                }
            }
        });
        scene.overlay().showOutline(PonderPalette.RED, input, select.position(input), 105);
        say(
            "Both deliveries arrive before the mixer starts. A normal Input Bus holds copper, tin, iron and nickel together."
        );
        scene.mui(face, 115, (level, tick) -> PatternBufferPanels.mixed(level, input));
        scene.text(
            110,
            "Copper from the bronze order and nickel from the invar order also match cupronickel. Circuit 1 allows all three recipes."
        )
            .colored(PonderPalette.RED);
        scene.idle(125);
        scene.world().setMachineWorking(controller, true);
        scene.idle(24);
        scene.world().modifyBlockEntity(input, ItemBusPartMachine.class, bus -> {
            bus.getInventory().setStackInSlot(0, bus.getInventory().getStackInSlot(0).copyWithCount(2));
            bus.getInventory().setStackInSlot(3, ItemStack.EMPTY);
        });
        var unwanted = ChemicalHelper.get(TagPrefix.dust, GTMaterials.Cupronickel, 2);
        scene.world().modifyBlockEntity(
            output, ItemBusPartMachine.class,
            bus -> bus.getInventory().setStackInSlot(0, unwanted.copy())
        );
        scene.world().setMachineWorking(controller, false);
        scene.overlay().showControls(util.vector().topOf(output), Pointing.DOWN, 95).withItem(unwanted);
        say(
            "If that recipe runs first, you get 2 unwanted cupronickel dust. Neither order has enough ingredients left."
        );
        scene.resetFocus();
    }

    private void connectBuffer() {
        scene.addKeyframe();
        var select = util.select();
        mixer.invalidate(scene);
        for (var port : List.of(input, input.above(), output, output.above())) {
            scene.world().destroyBlock(port);
            scene.idle(5);
        }
        scene.world().setBlock(input.above(), GCYMBlocks.CASING_REACTION_SAFE.getDefaultState());
        mixer.install(scene, select.position(input), GTAEMachines.ME_PATTERN_BUFFER.getBlock());
        mixer.install(scene, select.position(output), GTAEMachines.ITEM_EXPORT_BUS_ME.getBlock());
        mixer.install(scene, select.position(output.above()), GTAEMachines.FLUID_EXPORT_HATCH_ME.getBlock());
        mixer.form(scene);
        scene.idle(12);
        scene.overlay().showOutlineWithText(select.position(input), 100).colored(PonderPalette.INPUT)
            .text(
                "Replace both inputs with one ME Pattern Buffer. It accepts items and fluids and provides the patterns itself."
            );
        scene.idle(110);
        scene.overlay().showOutlineWithText(select.fromTo(output, output.above()), 95).colored(PonderPalette.OUTPUT)
            .text("The buffer handles inputs. Use an ME Output Bus and an ME Output Hatch to return products.");
        scene.idle(105);
        scene.world().setBlock(drive, AEBlocks.DRIVE.block().defaultBlockState());
        scene.world().setBlock(drive.west(), AEBlocks.CREATIVE_ENERGY_CELL.block().defaultBlockState());
        scene.world().setBlock(drive.north(), AEBlocks.CRAFTING_STORAGE_1K.block().defaultBlockState());
        scene.world().modifyBlockEntity(drive, DriveBlockEntity.class, block -> {
            block.getInternalInventory().setItemDirect(0, AEItems.ITEM_CELL_1K.stack());
            block.getInternalInventory().setItemDirect(1, AEItems.FLUID_CELL_1K.stack());
        });
        scene.world().showSection(select.fromTo(drive.west(), drive.north()), Direction.DOWN);
        scene.idle(12);
        PonderMECable.place(scene, drive.south(), Direction.NORTH, Direction.EAST);
        PonderMECable.place(scene, input.north(), Direction.WEST, Direction.EAST, Direction.SOUTH);
        PonderMECable.place(scene, input.north().east(), Direction.WEST, Direction.EAST);
        PonderMECable.place(scene, output.north(), Direction.WEST, Direction.SOUTH, Direction.UP);
        PonderMECable.place(scene, output.north().above(), Direction.DOWN, Direction.SOUTH);
        scene.world().showSection(
            select.fromTo(drive.south(), output.north()).add(select.position(output.north().above())), Direction.DOWN
        );
        scene.idle(16);
        online();
        say("Connect the front of all three ports to the same powered ME network with storage and a crafting CPU.");
    }

    private void online() {
        for (var pos : List.of(input, output)) {
            scene.world().modifyBlockEntity(pos, MEBusPartMachine.class, part -> part.setOnline(part.isFormed()));
        }
        scene.world()
            .modifyBlockEntity(output.above(), MEHatchPartMachine.class, part -> part.setOnline(part.isFormed()));
    }

    private void catalysts() {
        scene.addKeyframe();
        scene.focus(face.add(0, 0.65, 0), 1.6f);
        scene.overlay().showControls(face, Pointing.DOWN, 32).rightClick();
        scene.idle(38);
        inventory(115);
        scene.text(
            110,
            "Insert both processing patterns in the buffer. Encode just the powders and their products, leaving out the reusable circuit."
        );
        scene.idle(20);
        insert(BRONZE, 0);
        scene.idle(28);
        insert(INVAR, 1);
        scene.idle(75);
        scene.mui(face, 105, (level, tick) -> PatternBufferPanels.shared(level, input, false));
        scene.text(
            100,
            "Open the shared item inventory on the left. One programmed circuit set to 1 can serve both recipes without being consumed."
        );
        scene.idle(28);
        scene.world().modifyBlockEntity(
            input, MEPatternBufferPartMachine.class,
            part -> part.getShareInventory().setStackInSlot(0, IntCircuitBehaviour.stack(1))
        );
        scene.idle(86);
        scene.mui(face, 105, (level, tick) -> PatternBufferPanels.shared(level, input, true));
        say(
            "The fluid button opens nine shared tanks for reusable fluids. All patterns see shared contents, so keep consumable ingredients out."
        );
        inventory(110);
        scene.text(
            105, "For these recipes you can also remove the physical circuit and set the buffer's circuit slot to 1."
        );
        scene.idle(25);
        scene.world().modifyBlockEntity(input, MEPatternBufferPartMachine.class, part -> {
            part.getShareInventory().setStackInSlot(0, ItemStack.EMPTY);
            part.getCircuitSlot().setCurrentCircuit(1);
        });
        scene.idle(95);
    }

    private void inventory(int ticks) {
        scene.mui(face, ticks, (level, tick) -> PatternBufferPanels.inventory(level, input));
    }

    private void insert(MixerBatch.Alloy alloy, int index) {
        scene.addInstruction(ponder -> {
            var level = ponder.getWorld();
            var batch = alloy.read(level);
            if (batch != null && level.getBlockEntity(input) instanceof MEPatternBufferPartMachine part) {
                part.getTerminalPatternInventory().setItemDirect(index, batch.encode());
            }
        });
    }

    private void separateOrders() {
        scene.addKeyframe();
        scene.mui(face, 115, (level, tick) -> PatternBufferPanels.orders(level, input));
        say(
            "Check each delivery on its own. Both requested alloys match. Neither row can supply both copper and nickel for cupronickel."
        );
        inventory(130);
        scene.text(
            125,
            "The 27 slots store patterns. A standalone buffer has one work slot. The same pattern can send more inputs, but a different one must wait until the slot is empty."
        );
        scene.idle(140);
        scene.resetFocus();
        scene.text(
            110, "The mixer draws items and fluids from one delivery at a time. Its outputs return to ME storage."
        );
        run(ChemicalHelper.get(TagPrefix.dust, GTMaterials.Bronze, 4));
        run(ChemicalHelper.get(TagPrefix.dust, GTMaterials.Invar, 3));
        scene.addKeyframe();
        scene.text(
            115,
            "Repeat the invar order. SFTCore tries the cached recipe for a populated slot before searching the recipe list again."
        );
        run(ChemicalHelper.get(TagPrefix.dust, GTMaterials.Invar, 3));
        scene.idle(57);
        say("A cache hit saves recipe searches. Processing time, power requirements and parallel limits still apply.");
        inventory(105);
        say(
            "If an order stalls, check the circuit and catalysts. Use the refund button to send leftover inputs back to the network before editing patterns."
        );
    }

    private void run(ItemStack product) {
        scene.effects().indicateSuccess(input);
        scene.world().setMachineWorking(controller, true);
        scene.idle(26);
        scene.world().setMachineWorking(controller, false);
        var flow = new PonderPipeFlow(
            List.of(
                Vec3.atCenterOf(output), Vec3.atCenterOf(output.north()),
                Vec3.atCenterOf(drive.south()), Vec3.atCenterOf(drive)
            ), 12
        );
        flow.send(scene, product);
        scene.idle(flow.ticks() + 8);
        scene.effects().indicateSuccess(drive);
    }

    private void wildcard() {
        scene.addKeyframe();
        var port = util.select().position(input);
        scene.world().modifyBlockEntity(input, MEPatternBufferPartMachine.class, part -> {
            var inventory = part.getTerminalPatternInventory();
            inventory.setItemDirect(0, ItemStack.EMPTY);
            inventory.setItemDirect(1, ItemStack.EMPTY);
        });
        mixer.invalidate(scene);
        scene.world().destroyBlock(input);
        scene.idle(12);
        mixer.install(scene, port, SFTPartMachines.WILDCARD_ME_PATTERN_BUFFER_HATCH.getBlock());
        mixer.form(scene);
        scene.idle(12);
        online();
        scene.overlay().showOutlineWithText(port, 110).colored(PonderPalette.GREEN)
            .text("The Wildcard ME Pattern Buffer has the same input isolation, shared catalysts and recipe cache.");
        scene.idle(120);
        scene.overlay().showControls(face, Pointing.DOWN, 40).withItem(SFTItems.WILDCARD_PATTERN.asStack());
        scene.idle(46);
        inventory(105);
        say(
            "Use one Wildcard Pattern here. Each generated recipe gets its own work slot. See the wiremill tutorial for an example."
        );
    }

    private void say(String text) {
        scene.text(100, text);
        scene.idle(110);
    }
}
