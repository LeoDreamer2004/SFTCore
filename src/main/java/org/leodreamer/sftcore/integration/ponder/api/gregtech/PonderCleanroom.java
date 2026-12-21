package org.leodreamer.sftcore.integration.ponder.api.gregtech;

import org.leodreamer.sftcore.integration.ponder.api.SFTSceneBuilder;
import org.leodreamer.sftcore.integration.ponder.api.ae2.PonderMECable;

import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.data.machines.GTMultiMachines;
import com.gregtechceu.gtceu.common.machine.multiblock.electric.CleanroomMachine;
import com.gregtechceu.gtceu.common.machine.trait.CleanroomProviderTrait;
import com.gregtechceu.gtceu.common.mui.GTGuiTextures;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.Vec3;

import appeng.core.definitions.AEBlocks;
import brachy.modularui.drawable.Rectangle;
import brachy.modularui.drawable.progress.ProgressDrawable;
import brachy.modularui.screen.ModularPanel;
import brachy.modularui.utils.Alignment;
import brachy.modularui.widgets.ProgressWidget;
import brachy.modularui.widgets.TextWidget;
import brachy.modularui.widgets.layout.Flow;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;

import java.util.function.IntSupplier;

import javax.annotation.ParametersAreNonnullByDefault;

import static com.gregtechceu.gtceu.api.GTValues.HV;
import static com.gregtechceu.gtceu.api.GTValues.LV;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.cableGtSingle;
import static org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderPowerLine.placeMachine;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class PonderCleanroom {

    public static final BlockPos CONTROLLER = new BlockPos(4, 5, 4);
    public static final BlockPos DOOR = new BlockPos(4, 2, 2);
    public static final BlockPos ENERGY = DOOR.west();
    public static final BlockPos MAINTENANCE = DOOR.east();
    public static final BlockPos ENGRAVER = DOOR.south();
    public static final BlockPos POWER_PORT = ENGRAVER.west(2);
    public static final BlockPos ME_PORT = POWER_PORT.south();
    public static final BlockPos GENERATOR = POWER_PORT.west(2);

    private final SFTSceneBuilder scene;
    private final SceneBuildingUtil util;
    public final Selection floor;
    public final Selection walls;
    public final Selection rim;
    public final Selection filters;

    public PonderCleanroom(SFTSceneBuilder scene, SceneBuildingUtil util) {
        this.scene = scene;
        this.util = util;
        scene.setSceneOffsetY(-1);
        scene.scaleSceneView(0.79f);
        scene.showBasePlate(9, 6);
        var select = util.select();
        floor = select.fromTo(2, 1, 2, 6, 1, 6);
        walls = select.fromTo(2, 2, 2, 6, 4, 6).substract(select.fromTo(3, 2, 3, 5, 4, 5));
        var ceiling = select.fromTo(3, 5, 3, 5, 5, 5);
        rim = select.fromTo(2, 5, 2, 6, 5, 6).substract(ceiling);
        filters = ceiling.substract(select.position(CONTROLLER));

        var world = scene.world();
        world.setBlocks(floor, GTBlocks.PLASTCRETE.getDefaultState());
        world.setBlocks(walls, GTBlocks.CLEANROOM_GLASS.getDefaultState());
        world.setBlocks(rim, GTBlocks.PLASTCRETE.getDefaultState());
        world.setBlocks(filters, GTBlocks.FILTER_CASING.getDefaultState());
        world.setBlock(CONTROLLER, GTMultiMachines.CLEANROOM.getBlock().defaultBlockState());
        world.setBlock(DOOR, Blocks.IRON_DOOR.defaultBlockState());
        world.setBlock(
            DOOR.above(), Blocks.IRON_DOOR.defaultBlockState().setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER)
        );
        placeMachine(scene, ENERGY, GTMachines.ENERGY_INPUT_HATCH[LV].getBlock(), Direction.NORTH);
        placeMachine(scene, MAINTENANCE, GTMachines.MAINTENANCE_HATCH.getBlock(), Direction.NORTH);
    }

    public void show(Selection selection) {
        scene.world().showSection(selection, Direction.DOWN);
        scene.idle(18);
    }

    public void cutaway() {
        show(floor);
        show(walls);
        show(rim.copy().add(filters).add(util.select().position(CONTROLLER)));
        scene.world().hideSection(util.select().fromTo(2, 3, 2, 6, 5, 6), Direction.UP);
        scene.world().hideSection(util.select().fromTo(2, 2, 2, 6, 2, 2), Direction.NORTH);
        scene.idle(25);
        scene.focus(Vec3.atCenterOf(ENGRAVER.west()), 1.4f);
        placeMachine(scene, ENGRAVER, GTMachines.LASER_ENGRAVER[HV].getBlock(), Direction.NORTH);
        show(util.select().position(ENGRAVER));
    }

    public PonderPowerLine powerRoom() {
        var supply = ENERGY.north(2);
        placeMachine(scene, supply, GTMachines.STEAM_TURBINE[LV].getBlock(), Direction.SOUTH);
        var line = new PonderPowerLine(supply, ENERGY);
        show(line.connect(scene, util, cableGtSingle, GTMaterials.Tin).add(util.select().position(supply)));
        scene.world().setMachineWorking(supply, true);
        scene.world().setMachineWorking(CONTROLLER, true);
        return line;
    }

    public void purify() {
        // Time-lapse of an LV room with no maintenance faults: five points per cleaning cycle.
        scene.mui(Vec3.atBottomCenterOf(CONTROLLER.above()), 130, (level, tick) -> {
            IntSupplier amount = () -> Math.min(100, tick.getAsInt() / 5 * 5);
            var column = Flow.column().coverChildren().padding(5).childPadding(2);
            if (level.getBlockEntity(CONTROLLER) instanceof CleanroomMachine room && room.isFormed()) {
                room.getTraitOptional(CleanroomProviderTrait.class).ifPresent(provider -> {
                    for (var type : provider.getProvidedTypes()) {
                        column.child(
                            new TextWidget<>(Component.translatable(type.getTranslationKey()))
                                .size(106, 12).textAlign(Alignment.Center)
                        );
                    }
                });
            }
            column
                .child(
                    new TextWidget<>(
                        () -> Component.translatable("gui.gtceu.machine.cleanroom.clean_amount", amount.getAsInt())
                    )
                        .size(106, 12).textAlign(Alignment.Center)
                )
                .child(
                    new ProgressWidget().size(106, 8)
                        .texture(
                            new Rectangle().color(0xFF343941), new Rectangle().color(0xFF68D1BB),
                            ProgressDrawable.Direction.RIGHT
                        )
                        .clientValue(() -> amount.getAsInt() / 100.0)
                );
            return new ModularPanel<>("ponder_cleanroom").background(GTGuiTextures.BACKGROUND).child(column)
                .coverChildren();
        });
        scene.idle(CleanroomMachine.CLEAN_AMOUNT_THRESHOLD);
        scene.world().modifyBlockEntity(CONTROLLER, CleanroomMachine.class, room -> room.adjustCleanAmount(100));
        scene.effects().indicateSuccess(CONTROLLER);
        scene.idle(45);
    }

    public PonderPowerLine powerEngraver() {
        placeMachine(scene, GENERATOR, GTMachines.STEAM_TURBINE[HV].getBlock(), Direction.EAST);
        placeMachine(scene, POWER_PORT, GTMachines.HULL[HV].getBlock(), Direction.EAST);
        var line = new PonderPowerLine(GENERATOR, ENGRAVER);
        show(
            line.connect(scene, util, cableGtSingle, GTMaterials.Gold, 1, 1)
                .add(line.connect(scene, util, cableGtSingle, GTMaterials.Gold, 3, 3))
                .add(util.select().position(GENERATOR))
        );
        scene.world().setMachineWorking(GENERATOR, true);
        return line;
    }

    public void connectME() {
        var network = ME_PORT.west(2);
        var provider = ME_PORT.east(2);
        placeMachine(scene, ME_PORT, GTMachines.HULL[HV].getBlock(), Direction.EAST);
        scene.world().setBlock(network, AEBlocks.CONTROLLER.block().defaultBlockState());
        scene.world().setBlock(provider, AEBlocks.PATTERN_PROVIDER.block().defaultBlockState());
        for (var pos : new BlockPos[] { ME_PORT.west(), ME_PORT.east() }) {
            PonderMECable.place(scene, pos, Direction.WEST, Direction.EAST);
        }
        show(util.select().fromTo(network, provider).substract(util.select().position(ME_PORT)));
    }
}
