package org.leodreamer.sftcore.integration.ponder.scene.gregtech.lv;

import org.leodreamer.sftcore.common.data.SFTItems;
import org.leodreamer.sftcore.common.item.OrderBehavior;
import org.leodreamer.sftcore.integration.ponder.api.SFTSceneBuilder;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderScene;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderSceneScanned;
import org.leodreamer.sftcore.integration.ponder.api.annotation.WithPonderTags;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderMultiblock;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderPipeFlow;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.phys.Vec3;

import appeng.api.crafting.PatternDetailsHelper;
import appeng.api.stacks.GenericStack;
import appeng.block.crafting.PatternProviderBlock;
import appeng.block.crafting.PushDirection;
import appeng.blockentity.crafting.PatternProviderBlockEntity;
import appeng.core.definitions.AEBlocks;
import appeng.core.definitions.AEItems;
import appeng.core.definitions.AEParts;
import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuildingUtil;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup.ORDER;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderTag.AE_AUTOMATION_EXAMPLES;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderTag.GT_MACHINES;
import static org.leodreamer.sftcore.integration.ponder.scene.gregtech.lv.OrderPanels.ROW_TICKS;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@PonderSceneScanned
@WithPonderTags({ GT_MACHINES, AE_AUTOMATION_EXAMPLES })
public class OrderScenes {

    @PonderScene(groups = ORDER, file = "ponder_gt_base")
    public static void order(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("gt_order", "Ordering Parts for a Multiblock");
        var kit = new BlastFurnaceKit();
        var parts = kit.materials();
        var order = SFTItems.ORDER.asStack();
        OrderBehavior.setTarget(order, parts.getFirst());
        var pattern = PatternDetailsHelper.encodeProcessingPattern(
            parts.stream().map(GenericStack::fromItemStack).toList(), List.of(GenericStack.fromItemStack(order))
        );

        var first = kit.at(util.grid().at(2, 1, 5));
        var controller = first.getController();
        var provider = util.grid().at(4, 1, 3);
        var chest = provider.west();
        var drive = provider.east();
        scene.scaleSceneView(0.55f);
        scene.setSceneOffsetY(-2);
        scene.showBasePlate(11, 6);
        scene.focus(Vec3.atCenterOf(controller.above().south()), 1.5f);
        scene
            .text(85, "A single Order can gather all the parts for a multiblock. Let's try an Electric Blast Furnace.");
        buildFurnace(scene, util, first, 8);
        scene.idle(65);

        scene.addKeyframe();
        var marker = Vec3.atCenterOf(controller.north(2));
        scene.overlay().showControls(marker, Pointing.DOWN, 55).rightClick().withItem(SFTItems.ORDER.asStack());
        scene.text(65, "Hold an Order and right-click in the air to configure it.");
        scene.idle(75);
        scene.text(90, "Set the controller in the ghost slot. It labels the Order. The pattern lists the parts.");
        scene.mui(marker, 90, (level, tick) -> OrderPanels.marker(order, tick));
        scene.idle(100);
        var preview = util.select().fromTo(controller.west(), controller.east().above(3).south(2));
        scene.world().hideSection(preview, Direction.UP);
        scene.idle(20);
        // The final build reuses these positions. Discard the preview's cached structure and parts.
        first.invalidate(scene);
        scene.world().setBlocks(preview, Blocks.AIR.defaultBlockState());

        network(scene, util, provider);
        encode(scene, util, drive, order, parts);
        install(scene, util, provider, pattern);
        request(scene, util, drive, order);
        deliver(scene, util, chest, parts);

        scene.addKeyframe();
        scene.text(
            95, "Take the parts from the chest and build both furnaces yourself. Keep the pattern for next time."
        );
        scene.world().modifyBlockEntity(chest, ChestBlockEntity.class, ChestBlockEntity::clearContent);
        scene.world().hideSection(util.select().fromTo(chest, drive.east().above()), Direction.UP);
        scene.resetFocus();
        var second = kit.at(util.grid().at(8, 1, 5));
        for (var furnace : List.of(first, second)) {
            buildFurnace(scene, util, furnace, 7);
            scene.idle(12);
        }
        scene.idle(45);
        scene.markAsFinished();
    }

    private static void buildFurnace(
        SFTSceneBuilder scene, SceneBuildingUtil util, PonderMultiblock furnace, int layerTicks
    ) {
        furnace.placeController(scene, util);
        furnace.build(scene, util, layerTicks);
        furnace.form(scene);
        scene.effects().indicateSuccess(furnace.getController());
    }

    private static void network(SFTSceneBuilder scene, SceneBuildingUtil util, BlockPos provider) {
        scene.addKeyframe();
        var drive = provider.east();
        scene.focus(Vec3.atCenterOf(drive).add(0, 0.6, 0), 2.1f);
        scene.world().setBlock(drive, AEBlocks.DRIVE.block().defaultBlockState());
        scene.world().setBlock(drive.above(), AEBlocks.CREATIVE_ENERGY_CELL.block().defaultBlockState());
        scene.world().setBlock(drive.east(), AEBlocks.CRAFTING_STORAGE_1K.block().defaultBlockState());
        scene.world().showSection(util.select().fromTo(drive, drive.east().above()), Direction.DOWN);
        scene.idle(20);
        scene.overlay().showControls(Vec3.atCenterOf(drive), Pointing.DOWN, 55).withItem(AEItems.ITEM_CELL_1K.stack());
        scene.text(85, "Use an ME network with a crafting CPU. Stock the parts or teach the network to craft them.");
        scene.idle(95);
    }

    private static void encode(
        SFTSceneBuilder scene, SceneBuildingUtil util, BlockPos drive, ItemStack order, List<ItemStack> parts
    ) {
        scene.addKeyframe();
        var anchor = util.vector().blockSurface(drive, Direction.NORTH);
        scene.overlay().showControls(anchor, Pointing.DOWN, 55).withItem(AEParts.PATTERN_ENCODING_TERMINAL.stack());
        scene.text(70, "Open the Pattern Encoding Terminal and select processing patterns.");
        scene.idle(80);
        scene.text(ROW_TICKS - 10, "Start with one controller, 10 heatproof casings and 16 coils on the input side.");
        scene.mui(anchor, ROW_TICKS * 3 + 100, (level, tick) -> OrderPanels.processing(parts, order, tick));
        scene.idle(ROW_TICKS);
        scene.text(
            ROW_TICKS - 10, "Add the item input and output buses and a fluid input hatch. Middle-click to edit counts."
        );
        scene.idle(ROW_TICKS);
        scene.text(
            ROW_TICKS - 10, "Two LV energy hatches, a maintenance hatch and a muffler hatch complete this build."
        );
        scene.idle(ROW_TICKS);
        scene.text(100, "On the right, set the marked Order as the only output. One Order stands for one complete kit.")
            .colored(PonderPalette.OUTPUT);
        scene.idle(110);
        scene.overlay().showControls(anchor, Pointing.DOWN, 50).withItem(AEItems.BLANK_PATTERN.stack());
        scene.text(60, "Insert a blank pattern and click Encode.");
        scene.idle(70);
    }

    private static void install(SFTSceneBuilder scene, SceneBuildingUtil util, BlockPos provider, ItemStack pattern) {
        scene.addKeyframe();
        var chest = provider.west();
        scene.world().setBlock(chest, Blocks.CHEST.defaultBlockState());
        scene.world().setBlock(
            provider, AEBlocks.PATTERN_PROVIDER.block().defaultBlockState()
                .setValue(PatternProviderBlock.PUSH_DIRECTION, PushDirection.WEST)
        );
        scene.world().showSection(util.select().fromTo(chest, provider), Direction.DOWN);
        scene.idle(20);
        scene.overlay().showOutline(PonderPalette.OUTPUT, chest, util.select().position(chest), 75);
        scene.text(75, "Point a Pattern Provider at an empty chest. Leave room for every kit.");
        scene.idle(85);
        scene.overlay().showControls(util.vector().topOf(provider), Pointing.DOWN, 55).withItem(pattern);
        scene.overlay().showOutline(PonderPalette.INPUT, provider, util.select().position(provider), 65);
        scene.text(65, "Place the encoded processing pattern in the provider.");
        scene.world().modifyBlockEntity(
            provider, PatternProviderBlockEntity.class,
            block -> block.getLogic().getPatternInv().setItemDirect(0, pattern.copy())
        );
        scene.idle(75);
    }

    private static void request(SFTSceneBuilder scene, SceneBuildingUtil util, BlockPos drive, ItemStack order) {
        scene.addKeyframe();
        var anchor = util.vector().blockSurface(drive, Direction.NORTH);
        scene.overlay().showControls(anchor, Pointing.DOWN, 55).withItem(AEParts.TERMINAL.stack());
        scene.text(75, "In the ME Terminal, search for the Order and click the entry with the small Order badge.");
        scene.idle(85);
        scene.text(80, "Request 2 Orders and start the job. Each runs the same pattern once.");
        scene.mui(anchor, 80, (level, tick) -> OrderPanels.request(order, tick));
        scene.idle(90);
    }

    private static void deliver(SFTSceneBuilder scene, SceneBuildingUtil util, BlockPos chest, List<ItemStack> parts) {
        scene.addKeyframe();
        var flow = new PonderPipeFlow(List.of(Vec3.atCenterOf(chest.east()), Vec3.atCenterOf(chest)), 10);
        int arrival = flow.ticks() + 5;
        int batchTicks = parts.size() * arrival + 30;
        scene.text(batchTicks - 10, "The provider sends the first set of nine different parts into the chest.");
        scene.mui(
            util.vector().topOf(chest), batchTicks * 2,
            (level, tick) -> level.getBlockEntity(chest) instanceof ChestBlockEntity box ? OrderPanels.delivery(box) :
                null
        );
        for (int batch = 1; batch <= 2; batch++) {
            if (batch == 2) {
                scene.text(
                    batchTicks - 10, "The second kit brings the total to 2 controllers, 20 casings and 32 coils."
                );
            }
            for (int i = 0; i < parts.size(); i++) {
                int slot = i;
                var stack = parts.get(i);
                flow.send(scene, stack);
                scene.idle(arrival);
                var total = stack.copyWithCount(stack.getCount() * batch);
                scene.world().modifyBlockEntity(chest, ChestBlockEntity.class, box -> box.setItem(slot, total.copy()));
            }
            scene.idle(30);
        }
        scene.idle(10);
        scene.effects().indicateSuccess(chest);
        scene
            .text(
                95, "Once both kits are dispatched, the CPU finishes the job. No Order needs to return to the network."
            )
            .colored(PonderPalette.GREEN);
        scene.idle(105);
    }
}
