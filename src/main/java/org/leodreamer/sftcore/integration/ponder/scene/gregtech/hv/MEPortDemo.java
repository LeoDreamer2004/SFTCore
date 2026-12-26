package org.leodreamer.sftcore.integration.ponder.scene.gregtech.hv;

import org.leodreamer.sftcore.common.data.machine.SFTMultiMachines;
import org.leodreamer.sftcore.integration.ponder.api.SFTSceneBuilder;
import org.leodreamer.sftcore.integration.ponder.api.ae2.PonderMECable;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderMultiblock;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderPowerLine;

import com.gregtechceu.gtceu.api.block.MetaMachineBlock;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.data.machines.GTMultiMachines;
import com.gregtechceu.gtceu.integration.ae2.machine.feature.IGridConnectedMachine;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import appeng.blockentity.storage.DriveBlockEntity;
import appeng.core.definitions.AEBlocks;
import appeng.core.definitions.AEItems;
import me.ramidzkh.mekae2.AMItems;
import mekanism.common.registries.MekanismBlocks;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuildingUtil;

import javax.annotation.ParametersAreNonnullByDefault;

import static com.gregtechceu.gtceu.api.GTValues.HV;
import static org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderPowerLine.placeMachine;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
final class MEPortDemo {

    final BlockPos controller;
    final BlockPos left;
    final BlockPos right;
    final BlockPos drive;
    final PonderMultiblock machine;
    private final SFTSceneBuilder scene;
    private final SceneBuildingUtil util;
    private final PonderPowerLine line;
    private final boolean chemical;

    MEPortDemo(SFTSceneBuilder scene, SceneBuildingUtil util, boolean chemical) {
        this.scene = scene;
        this.util = util;
        this.chemical = chemical;
        scene.scaleSceneView(chemical ? 0.57f : 0.76f);
        scene.setSceneOffsetY(-1);
        scene.showBasePlate(chemical ? 13 : 9, 6);
        var origin = new BlockPos(3, 1, 3);
        machine = chemical ? new PonderMultiblock(
            SFTMultiMachines.COMMON_MEKANISM_PROCESS_FACTORY.get(), origin, Direction.NORTH,
            MekanismBlocks.SPS_CASING.get()
        ) : new PonderMultiblock(
            GTMultiMachines.LARGE_CHEMICAL_REACTOR.get(), origin, Direction.NORTH, GTBlocks.CASING_PTFE_INERT.get()
        );
        controller = machine.getController();
        left = controller.west();
        right = controller.east();
        drive = left.north(2).west();
        var energy = left.below();
        var source = energy.west(3);
        line = new PonderPowerLine(source, energy);
        machine.placeController(scene, util);
        machine.build(scene, util, 6);
        placeMachine(scene, energy, GTMachines.ENERGY_INPUT_HATCH[HV].getBlock(), Direction.WEST);
        placeMachine(scene, source, GTMachines.BATTERY_BUFFER_4[HV].getBlock(), Direction.EAST);
        placeMachine(scene, controller.below(), GTMachines.MAINTENANCE_HATCH.getBlock(), Direction.NORTH);
        if (chemical) {
            placeMachine(scene, controller.above(), GTMachines.ITEM_IMPORT_BUS[HV].getBlock(), Direction.NORTH);
        }
        var cables = line.connect(scene, util, TagPrefix.cableGtSingle, GTMaterials.Gold);
        scene.world().showSection(cables.add(util.select().position(source)), Direction.DOWN);
    }

    void build(MetaMachineBlock first, MetaMachineBlock second) {
        placeMachine(scene, left, first, Direction.NORTH);
        placeMachine(scene, right, second, Direction.NORTH);
        machine.form(scene);
        scene.idle(15);
        scene.focus(Vec3.atCenterOf(controller), chemical ? 1.95f : 1.55f);
    }

    void highlight(BlockPos port, String text, PonderPalette color) {
        scene.overlay().showOutlineWithText(util.select().position(port), 90).colored(color).text(text);
        scene.idle(100);
    }

    void connect() {
        var select = util.select();
        scene.focus(Vec3.atCenterOf(controller.north()), chemical ? 1.6f : 1.22f);
        scene.world().setBlock(drive, AEBlocks.DRIVE.block().defaultBlockState());
        scene.world().setBlock(drive.west(), AEBlocks.CREATIVE_ENERGY_CELL.block().defaultBlockState());
        scene.world().modifyBlockEntity(drive, DriveBlockEntity.class, block -> {
            var inventory = block.getInternalInventory();
            if (chemical) {
                inventory.setItemDirect(0, AMItems.CHEMICAL_CELL_1K.toStack());
            } else {
                inventory.setItemDirect(0, AEItems.ITEM_CELL_1K.stack());
                inventory.setItemDirect(1, AEItems.FLUID_CELL_1K.stack());
            }
        });
        scene.world().showSection(select.fromTo(drive.west(), drive), Direction.DOWN);
        scene.idle(12);
        PonderMECable.place(scene, left.north(2), Direction.WEST, Direction.SOUTH, Direction.EAST);
        PonderMECable.place(scene, controller.north(2), Direction.WEST, Direction.EAST);
        PonderMECable.place(scene, right.north(2), Direction.WEST, Direction.SOUTH);
        scene.world().showSection(select.fromTo(left.north(2), right.north(2)), Direction.DOWN);
        scene.idle(10);
        for (var port : new BlockPos[] { left, right }) {
            PonderMECable.place(scene, port.north(), Direction.NORTH, Direction.SOUTH);
            scene.world().showSection(select.position(port.north()), Direction.DOWN);
            online(port);
            scene.idle(10);
        }
    }

    void combinePorts(MetaMachineBlock buffer) {
        scene.addKeyframe();
        machine.invalidate(scene);
        scene.world().setBlock(right, GTBlocks.CASING_PTFE_INERT.get().defaultBlockState());
        scene.world().setBlocks(util.select().fromTo(right.north(), right.north(2)), Blocks.AIR.defaultBlockState());
        scene.world().setBlock(controller.north(2), Blocks.AIR.defaultBlockState());
        scene.world().setBlock(left.north(2), Blocks.AIR.defaultBlockState());
        PonderMECable.place(scene, left.north(2), Direction.WEST, Direction.SOUTH);
        placeMachine(scene, left, buffer, Direction.NORTH);
        machine.form(scene);
        online(left);
    }

    void online(BlockPos port) {
        scene.addInstruction(ponder -> {
            if (MetaMachine.getMachine(ponder.getWorld(), port) instanceof IGridConnectedMachine part) {
                part.setOnline(true);
            }
        });
        scene.effects().indicateSuccess(port);
    }

    void work(int ticks) {
        scene.world().setMachineWorking(controller, true);
        line.transmit(scene, ticks);
        scene.world().setMachineWorking(controller, false);
    }
}
