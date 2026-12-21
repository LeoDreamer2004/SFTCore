package org.leodreamer.sftcore.integration.ponder.api.gregtech;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.common.data.machine.SFTMultiMachines;
import org.leodreamer.sftcore.common.data.recipe.SFTRecipeTypes;
import org.leodreamer.sftcore.integration.ponder.api.SFTSceneBuilder;

import com.gregtechceu.gtceu.api.block.MetaMachineBlock;
import com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.machines.GCYMMachines;
import com.gregtechceu.gtceu.common.machine.multiblock.part.ParallelHatchPartMachine;
import com.gregtechceu.gtceu.common.mui.GTGuiTextures;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Blocks;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.screen.ModularPanel;
import brachy.modularui.widgets.layout.Flow;
import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;

import javax.annotation.ParametersAreNonnullByDefault;

import static com.gregtechceu.gtceu.api.GTValues.HV;
import static com.gregtechceu.gtceu.api.GTValues.IV;
import static com.gregtechceu.gtceu.api.GTValues.MV;
import static org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderPowerLine.placeMachine;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class PonderParallelDemo {

    private final SFTSceneBuilder scene;
    private final SceneBuildingUtil util;
    private final PonderMultiblock reactor;
    private final BlockPos controller;
    private final Selection body;
    public final BlockPos energy;
    public final BlockPos hatch;

    public PonderParallelDemo(SFTSceneBuilder scene, SceneBuildingUtil util) {
        this.scene = scene;
        this.util = util;
        scene.showBasePlate(9, 7);
        scene.setSceneOffsetY(-2.5f);
        scene.scaleSceneView(0.63f);
        reactor = new PonderMultiblock(
            SFTMultiMachines.CRYSTAL_REACTOR.get(), new BlockPos(1, 1, 1), Direction.NORTH,
            GTBlocks.CASING_STEEL_SOLID.get()
        );
        controller = reactor.getController();
        energy = controller.east().above(2);
        hatch = controller.east().above();
        var select = util.select();
        body = reactor.getBody(util);
        reactor.placeBlocks(scene);
        reactor.install(scene, select.position(controller.west()), GTMachines.ITEM_IMPORT_BUS[MV].getBlock());
        reactor.install(scene, select.position(controller.east()), GTMachines.ITEM_EXPORT_BUS[MV].getBlock());
        reactor
            .install(scene, select.position(controller.west().above()), GTMachines.FLUID_IMPORT_HATCH[MV].getBlock());
        reactor
            .install(scene, select.position(controller.west().above(2)), GTMachines.AUTO_MAINTENANCE_HATCH.getBlock());
        reactor.install(scene, select.position(energy), GTMachines.ENERGY_INPUT_HATCH[MV].getBlock());
        placeMachine(scene, controller.above(6).south(3), GTMachines.MUFFLER_HATCH[MV].getBlock(), Direction.UP);
        reactor.form(scene);
        scene.world().showSection(body, Direction.DOWN);
        scene.rotateCameraY(25);
        scene.idle(30);
    }

    private void replace(BlockPos pos, MetaMachineBlock part) {
        var section = util.select().position(pos);
        reactor.invalidate(scene);
        scene.world().hideSection(section, Direction.UP);
        scene.idle(18);
        reactor.install(scene, section, part);
        scene.world().showSection(section, Direction.DOWN);
        scene.idle(18);
        reactor.form(scene);
        scene.effects().indicateSuccess(pos);
    }

    public void upgradePower() {
        replace(energy, GTMachines.ENERGY_INPUT_HATCH[HV].getBlock());
    }

    public void installHatch() {
        replace(hatch, GCYMMachines.PARALLEL_HATCH[IV].getBlock());
    }

    public void configureHatch() {
        var face = util.vector().blockSurface(hatch, Direction.NORTH);
        scene.overlay().showControls(face, Pointing.DOWN, 25).rightClick();
        scene.idle(30);
        scene.mui(face, 90, (world, tick) -> {
            if (!(world.getBlockEntity(hatch) instanceof ParallelHatchPartMachine part)) {
                return null;
            }
            var row = Flow.row().coverChildren().padding(6).childPadding(4)
                .child(Text.str("/2").asWidget().size(24, 16).background(GTGuiTextures.BUTTON))
                .child(
                    Text.dynamic(() -> Component.literal(String.valueOf(part.getCurrentParallel())))
                        .asWidget().size(36, 16).background(GTGuiTextures.SLOT)
                )
                .child(Text.str("x2").asWidget().size(24, 16).background(GTGuiTextures.BUTTON));
            return new ModularPanel<>("parallel_hatch").background(GTGuiTextures.BACKGROUND).child(row).coverChildren();
        });
        for (int limit : new int[] { 8, 4 }) {
            scene.idle(25);
            scene.world()
                .modifyBlockEntity(hatch, ParallelHatchPartMachine.class, part -> part.setCurrentParallel(limit));
        }
        scene.idle(50);
    }

    public void charge(int parallels, int ticks) {
        var panel = new PonderGTRecipePanel(
            SFTRecipeTypes.CRYSTAL_REACTION_RECIPES, SFTCore.id("charged_certus_quartz_crystal"), 24, ticks, parallels
        );
        reactor.feed(scene, panel, ItemRecipeCapability.CAP, 0, controller.west(), Pointing.LEFT, 30);
        reactor.feed(scene, panel, FluidRecipeCapability.CAP, 0, controller.west().above(), Pointing.UP, 30);
        scene.idle(40);
        panel.show(scene, util.vector().blockSurface(controller, Direction.NORTH), 30);
        scene.idle(panel.insertTicks());
        scene.world().setMachineWorking(controller, true);
        scene.idle(ticks);
        scene.world().setMachineWorking(controller, false);
        scene.effects().indicateSuccess(controller.east());
        scene.idle(40);
    }

    public void clear() {
        reactor.invalidate(scene);
        scene.world().hideSection(body, Direction.UP);
        scene.idle(25);
        scene.world().setBlocks(body, Blocks.AIR.defaultBlockState());
    }
}
