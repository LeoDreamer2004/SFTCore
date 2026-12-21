package org.leodreamer.sftcore.integration.ponder.scene.gregtech.mv;

import org.leodreamer.sftcore.common.data.machine.SFTPartMachines;
import org.leodreamer.sftcore.common.item.wildcard.WildcardPatternLogic;
import org.leodreamer.sftcore.common.item.wildcard.WildcardPatternPreview;
import org.leodreamer.sftcore.common.machine.multiblock.part.WildcardMEPatternBufferPartMachine;
import org.leodreamer.sftcore.integration.ponder.api.SFTSceneBuilder;
import org.leodreamer.sftcore.integration.ponder.api.ae2.PonderMECable;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderMultiblock;

import com.gregtechceu.gtceu.common.data.GCYMBlocks;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.machines.GCYMMachines;
import com.gregtechceu.gtceu.common.data.machines.GTAEMachines;
import com.gregtechceu.gtceu.common.item.behavior.IntCircuitBehaviour;
import com.gregtechceu.gtceu.common.mui.GTGuiTextures;
import com.gregtechceu.gtceu.integration.ae2.machine.MEBusPartMachine;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import appeng.blockentity.crafting.PatternProviderBlockEntity;
import appeng.blockentity.storage.DriveBlockEntity;
import appeng.core.definitions.AEBlocks;
import appeng.core.definitions.AEItems;
import brachy.modularui.screen.ModularPanel;
import brachy.modularui.utils.Alignment;
import brachy.modularui.value.ObjectValue;
import brachy.modularui.widgets.ItemDisplayWidget;
import brachy.modularui.widgets.TextWidget;
import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.element.ElementLink;
import net.createmod.ponder.api.element.EntityElement;
import net.createmod.ponder.api.scene.SceneBuildingUtil;

import javax.annotation.ParametersAreNonnullByDefault;

import static com.gregtechceu.gtceu.api.GTValues.LV;
import static org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderPowerLine.placeMachine;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
final class WildcardWiremillUpgrade {

    private final SFTSceneBuilder scene;
    private final SceneBuildingUtil util;
    private final PonderMultiblock factory;
    private final BlockPos controller;
    private final BlockPos buffer;
    private final BlockPos output;
    private final BlockPos drive;

    WildcardWiremillUpgrade(SFTSceneBuilder scene, SceneBuildingUtil util) {
        this.scene = scene;
        this.util = util;
        factory = new PonderMultiblock(
            GCYMMachines.LARGE_WIREMILL.get(), util.grid().at(1, 1, 3), Direction.NORTH,
            GCYMBlocks.CASING_STRESS_PROOF.get()
        );
        controller = factory.getController();
        buffer = controller.east().below();
        output = buffer.east(2);
        drive = buffer.west().north(2);
    }

    void show(BlockPos provider) {
        scene.addKeyframe();
        scene.overlay().showOutlineWithText(util.select().position(provider), 80)
            .text("Take the Wildcard Pattern out of the provider. Keep it for the Large Wire Factory.");
        scene.idle(30);
        var start = Vec3.atBottomCenterOf(provider.above());
        var held = Vec3.atCenterOf(buffer.north()).add(0, 0.85, -0.5);
        var pattern = scene.world().createEntity(level -> {
            var stack = level.getBlockEntity(provider) instanceof PatternProviderBlockEntity block ?
                block.getLogic().getPatternInv().extractItem(0, 1, false) : ItemStack.EMPTY;
            var item = new ItemEntity(level, start.x, start.y, start.z, stack, 0, 0, 0);
            item.setNoGravity(true);
            return item;
        });
        move(pattern, start, held);
        scene.idle(34);
        var oldSetup = util.select().fromTo(0, 1, 0, 6, 4, 6);
        scene.world().hideSection(oldSetup, Direction.UP);
        scene.resetFocus();
        scene.idle(8);
        scene.world().setBlocks(oldSetup, Blocks.AIR.defaultBlockState());

        build();
        scene.addKeyframe();
        scene.focus(Vec3.atCenterOf(buffer).add(0, 0.5, -0.4), 1.8f);
        var face = util.vector().blockSurface(buffer, Direction.NORTH);
        scene.overlay().showControls(face, Pointing.DOWN, 30).rightClick();
        scene.text(95, "Open the Wildcard ME Pattern Buffer and put the very same pattern in its single slot.");
        scene.idle(35);
        move(pattern, held, face);
        scene.world().modifyEntity(pattern, entity -> {
            if (
                entity instanceof ItemEntity item &&
                    item.level().getBlockEntity(buffer) instanceof WildcardMEPatternBufferPartMachine part
            ) {
                part.getTerminalPatternInventory().setItemDirect(0, item.getItem());
                item.discard();
            }
        });
        scene.idle(48);
        scene.text(80, "The slot is filled, but the buffer is still offline.");
        showBuffer(80);
        scene.idle(90);
        scene.overlay().showControls(face, Pointing.DOWN, 70).withItem(IntCircuitBehaviour.stack(1));
        scene.world().modifyBlockEntity(
            buffer, WildcardMEPatternBufferPartMachine.class,
            part -> part.getCircuitSlot().setCurrentCircuit(1)
        );
        scene.text(80, "Set circuit 1 in the buffer for single wires. It applies to every metal in the pattern.");
        scene.idle(90);
        scene.resetFocus();
        connect();
    }

    private void move(ElementLink<EntityElement> pattern, Vec3 from, Vec3 to) {
        for (int i = 1; i <= 18; i++) {
            var position = from.lerp(to, i / 18.0);
            scene.world().modifyEntity(pattern, item -> item.setPos(position));
            scene.idle(1);
        }
    }

    private void build() {
        var select = util.select();
        var energy = controller.west().below();
        factory.placeBlocks(scene);
        factory.install(scene, select.position(controller.below()), GTMachines.MAINTENANCE_HATCH.getBlock());
        factory.install(scene, select.position(buffer), SFTPartMachines.WILDCARD_ME_PATTERN_BUFFER_HATCH.getBlock());
        factory.install(scene, select.position(output), GTAEMachines.ITEM_EXPORT_BUS_ME.getBlock());
        placeMachine(scene, energy, GTMachines.ENERGY_INPUT_HATCH[LV].getBlock(), Direction.WEST);
        placeMachine(scene, energy.west(), GTMachines.STEAM_TURBINE[LV].getBlock(), Direction.EAST);
        for (int layer = 0; layer < 3; layer++) {
            var corner = energy.above(layer);
            scene.world().showSection(select.fromTo(corner, corner.east(4).south(2)), Direction.DOWN);
            scene.idle(9);
        }
        scene.world().showSection(select.position(energy.west()), Direction.DOWN);
        factory.form(scene);
        scene.idle(20);
        scene.overlay().showOutlineWithText(select.position(buffer), 95).colored(PonderPalette.INPUT)
            .text(
                "Use a Wildcard ME Pattern Buffer as the factory's input. A regular ME Pattern Buffer cannot expand tags."
            );
        scene.idle(105);
        scene.overlay().showOutlineWithText(select.position(output), 75).colored(PonderPalette.OUTPUT)
            .text("Add an ME Output Bus to send the finished wires back to storage.");
        scene.idle(85);
    }

    private void connect() {
        scene.addKeyframe();
        var select = util.select();
        scene.world().setBlock(drive, AEBlocks.DRIVE.block().defaultBlockState());
        scene.world().setBlock(drive.west(), AEBlocks.CREATIVE_ENERGY_CELL.block().defaultBlockState());
        scene.world().setBlock(drive.north(), AEBlocks.CRAFTING_STORAGE_1K.block().defaultBlockState());
        scene.world().modifyBlockEntity(drive, DriveBlockEntity.class, block -> {
            block.getInternalInventory().setItemDirect(0, AEItems.ITEM_CELL_1K.stack());
            block.getInternalInventory().setItemDirect(1, WildcardPatternPanels.cell());
        });
        scene.world().showSection(select.fromTo(drive.west(), drive.north()), Direction.DOWN);
        scene.idle(20);
        scene.text(
            95, "Connect the front of both parts to the same powered ME network with storage and a crafting CPU."
        );
        var junction = buffer.north();
        PonderMECable.place(scene, drive.south(), Direction.NORTH, Direction.EAST);
        PonderMECable.place(scene, junction, Direction.WEST, Direction.EAST, Direction.SOUTH);
        PonderMECable.place(scene, junction.east(), Direction.WEST, Direction.EAST);
        PonderMECable.place(scene, output.north(), Direction.WEST, Direction.SOUTH);
        for (int i = 0; i < 4; i++) {
            scene.world().showSection(select.position(drive.south().east(i)), Direction.DOWN);
            scene.idle(9);
        }
        scene.idle(18);
        // Ponder has no server grid. Mirror its client-side status once both faces are wired.
        for (var port : new BlockPos[] { buffer, output }) {
            scene.world().modifyBlockEntity(port, MEBusPartMachine.class, part -> part.setOnline(part.isFormed()));
        }
        scene.effects().indicateSuccess(buffer);
        scene.effects().indicateSuccess(output);
        scene.idle(51);
        scene.text(95, "Once online, the buffer offers the enabled wire patterns to the network from this one slot.")
            .colored(PonderPalette.GREEN);
        showBuffer(95);
        scene.idle(105);
    }

    private void showBuffer(int ticks) {
        scene.mui(util.vector().blockSurface(buffer, Direction.NORTH), ticks, (level, tick) -> {
            if (!(level.getBlockEntity(buffer) instanceof WildcardMEPatternBufferPartMachine part)) {
                return null;
            }
            var slot = new ObjectValue.Dynamic<>(
                ItemStack.class, () -> part.getPatternInventory().getStackInSlot(0), null
            );
            var panel = new ModularPanel<>("wildcard_buffer").size(146, 42).background(GTGuiTextures.BACKGROUND)
                .child(
                    new TextWidget<>(
                        Component.translatable(
                            part.isOnline() ?
                                "gui.gtceu.machine.me_part.network.online" : "gui.gtceu.machine.me_part.network.offline"
                        )
                    )
                        .size(136, 12).pos(5, 4).textAlign(Alignment.Center)
                )
                .child(
                    new ItemDisplayWidget().item(slot).background(GTGuiTextures.SLOT, GTGuiTextures.PATTERN_OVERLAY)
                        .pos(64, 19)
                );
            if (part.isOnline() && !slot.getValue().isEmpty()) {
                var logic = WildcardPatternLogic.on(slot.getValue());
                long count = logic.getMaterialPatterns(true).stream().filter(logic::isMaterialEnabled).count();
                panel.height(58).child(
                    new TextWidget<>(Component.translatable(WildcardPatternPreview.PATTERNS_AVAILABLE, count))
                        .size(136, 12).pos(5, 41).textAlign(Alignment.Center)
                );
            }
            return panel;
        });
    }
}
