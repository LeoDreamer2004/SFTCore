package org.leodreamer.sftcore.integration.ponder.scene.gregtech.luv;

import org.leodreamer.sftcore.integration.ponder.api.SFTSceneBuilder;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderScene;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderSceneScanned;
import org.leodreamer.sftcore.integration.ponder.api.annotation.WithPonderTags;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderGTRecipePanel;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderMultiblock;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.misc.LockableFluidTank;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.gregtechceu.gtceu.common.machine.multiblock.electric.FusionReactorMachine;
import com.gregtechceu.gtceu.common.machine.multiblock.part.FluidHatchPartMachine;
import com.gregtechceu.gtceu.common.mui.GTGuiTextures;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;

import brachy.modularui.drawable.GuiTextures;
import brachy.modularui.screen.ModularPanel;
import brachy.modularui.widgets.ButtonWidget;
import brachy.modularui.widgets.FluidDisplayWidget;
import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.foundation.instruction.RotateSceneInstruction;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup.FUSION_REACTORS;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderTag.GT_MACHINES;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@PonderSceneScanned
@WithPonderTags(GT_MACHINES)
public class FusionReactorScenes {

    private static final BlockPos CENTER = new BlockPos(8, 2, 8);
    private static final BlockPos COMPUTER = CENTER.north(7);
    private static final BlockPos WIRELESS = CENTER.north(5).east(4);
    private static final BlockPos OUTLET = COMPUTER.east();

    private final SFTSceneBuilder scene;
    private final SceneBuildingUtil util;
    private final List<BlockPos> energy = new ArrayList<>();
    private final List<BlockPos> outputs = new ArrayList<>();

    private FusionReactorScenes(SFTSceneBuilder scene, SceneBuildingUtil util) {
        this.scene = scene;
        this.util = util;
        for (var side : Direction.Plane.HORIZONTAL) {
            var coil = CENTER.relative(side, 4).relative(side.getClockWise(), 4);
            for (var face : Direction.Plane.HORIZONTAL) {
                energy.add(coil.relative(face));
            }
            for (int radius : new int[] { 5, 7 }) {
                var port = CENTER.relative(side, radius);
                outputs.add(port.relative(side.getClockWise()));
                outputs.add(port.relative(side.getCounterClockWise()));
            }
        }
    }

    @PonderScene(groups = FUSION_REACTORS, file = "ponder_fusion_reactor", order = 1)
    public static void fusion(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("luv_fusion_reactor", "Building and Running a Fusion Reactor");
        scene.configureBasePlate(0, 0, 17);
        scene.removeShadow();
        scene.scaleSceneView(.52f);
        scene.setSceneOffsetY(-1);
        scene.addInstruction(new RotateSceneInstruction(-50, 165, false));
        scene.showBasePlate();
        var demo = new FusionReactorScenes(scene, util);
        demo.build();
        demo.power();
        demo.lockOutputs();
        demo.produce();
        scene.markAsFinished();
    }

    private void build() {
        var select = util.select();
        scene.world().showSection(select.layer(1), Direction.DOWN);
        say("The LuV Mk I is expensive. Save Fusion Casings by filling every hatch position in the ring.");
        var middle = select.fromTo(1, 2, 1, 15, 2, 15);
        for (var pos : energy) {
            middle = middle.substract(select.position(pos));
        }
        for (var pos : outputs) {
            middle = middle.substract(select.position(pos));
        }
        scene.world().showSection(middle, Direction.DOWN);
        scene.idle(18);
        scene.overlay().showControls(util.vector().topOf(CENTER.south(7)), Pointing.DOWN, 95)
            .withItem(GTBlocks.FUSION_GLASS.asStack());
        say("Use four Superconducting Coils and replace 31 casings around the middle layer with Fusion Glass.");
        reveal(energy, PonderPalette.INPUT);
        say("Place four Energy Hatches around each coil. Mk I requires LuV or better, so use 16 LuV hatches.");
        reveal(outputs, PonderPalette.OUTPUT);
        say("Fill all 16 output positions with ordinary single-tank Fluid Output Hatches.");
        scene.world().showSection(select.layer(3), Direction.DOWN);
        scene.idle(18);
        PonderMultiblock.form(scene, COMPUTER);
        scene.overlay().showOutlineWithText(select.position(COMPUTER.south().above().east()), 105)
            .colored(PonderPalette.INPUT)
            .text("Fit eight Fluid Input Hatches on each of the top and bottom rings. Only 48 Fusion Casings remain.");
        scene.idle(115);
    }

    private void reveal(List<BlockPos> positions, PonderPalette color) {
        var select = util.select();
        var group = select.position(positions.getFirst());
        for (var pos : positions.subList(1, positions.size())) {
            group = group.add(select.position(pos));
        }
        scene.world().showSection(group, Direction.DOWN);
        scene.idle(15);
        for (var pos : positions) {
            scene.overlay().showOutline(color, pos, select.position(pos), 95);
        }
    }

    private void power() {
        scene.addKeyframe();
        scene.addInstruction(new RotateSceneInstruction(-28, 165, false));
        scene.focus(Vec3.atCenterOf(WIRELESS), 2.2f);
        scene.overlay().showOutlineWithText(util.select().position(WIRELESS), 105)
            .colored(PonderPalette.INPUT)
            .text("Each Mk I Energy Hatch adds 10 MEU of storage, even without a cable. All 16 give you 160 MEU.");
        scene.idle(115);
        scene.overlay().showControls(util.vector().topOf(WIRELESS), Pointing.DOWN, 75)
            .rightClick().withItem(GTItems.TOOL_DATA_STICK.asStack());
        say("Bind one wireless LuV hatch to your network. The other 15 can be ordinary, unpowered LuV hatches.");
        scene.effects().indicateSuccess(WIRELESS);
        say("Europium needs 150 MEU for a cold start, then 24,576 EU/t. One powered hatch can sustain it.");
    }

    private void lockOutputs() {
        scene.addKeyframe();
        var locked = COMPUTER.west();
        scene.focus(Vec3.atCenterOf(COMPUTER), 2.8f);
        scene.overlay().showOutlineWithText(util.select().position(locked), 100).colored(PonderPalette.OUTPUT)
            .text(
                "Before starting, set an empty output hatch's filter to a fluid the recipe never makes, such as water."
            );
        scene.idle(110);
        scene.overlay().showControls(util.vector().topOf(locked), Pointing.DOWN, 45)
            .rightClick().withItem(Items.WATER_BUCKET.getDefaultInstance());
        scene.idle(50);
        var water = new FluidStack(Fluids.WATER, 1000);
        scene.mui(
            util.vector().topOf(locked), 65, (level, tick) -> new ModularPanel<>("ponder_fusion_lock")
                .size(48, 28).background(GTGuiTextures.BACKGROUND)
                .child(
                    new FluidDisplayWidget().value(water).displayAmount(false).background(GTGuiTextures.FLUID_SLOT)
                        .size(18).pos(5, 5)
                )
                .child(
                    new ButtonWidget<>().background(GuiTextures.MC_BUTTON_PRESSED).overlay(GTGuiTextures.BUTTON_LOCK)
                        .size(18).pos(25, 5)
                )
        );
        scene.idle(70);
        scene.resetFocus();
        scene.addInstruction(new RotateSceneInstruction(-48, 165, false));
        for (var port : outputs) {
            if (!port.equals(OUTLET)) {
                scene.world().modifyBlockEntity(port, FluidHatchPartMachine.class, hatch -> {
                    if (hatch.tank instanceof LockableFluidTank tank) {
                        tank.setLocked(true, water);
                    }
                });
                scene.overlay().showOutline(PonderPalette.BLUE, port, util.select().position(port), 100);
            }
        }
        say("Lock 15 outputs to water. This sets a filter, not a request for an actual water supply.");
        scene.focus(Vec3.atCenterOf(OUTLET), 2.3f);
        scene.overlay().showOutlineWithText(util.select().position(OUTLET), 90).colored(PonderPalette.GREEN)
            .text("Leave the last hatch unlocked. Only this one needs a connection to storage.");
        scene.idle(100);
        scene.world().setBlock(OUTLET.north(), GTMachines.TUNGSTENSTEEL_DRUM.getBlock().defaultBlockState());
        scene.world().showSection(util.select().position(OUTLET.north()), Direction.DOWN);
        scene.idle(20);
    }

    private void produce() {
        scene.addKeyframe();
        var recipe = new PonderGTRecipePanel(
            GTRecipeTypes.FUSION_RECIPES, GTCEu.id("neodymium_and_hydrogen_to_europium_plasma")
        );
        var front = COMPUTER.south().above();
        showFluid(recipe, IO.IN, 0, front.east());
        showFluid(recipe, IO.IN, 1, front.west());
        scene.idle(65);
        scene.resetFocus();
        recipe.show(scene, util.vector().topOf(COMPUTER), 32);
        scene.idle(recipe.insertTicks());
        scene.world().setMachineWorking(COMPUTER, true);
        scene.world().modifyBlockEntity(COMPUTER, FusionReactorMachine.class, reactor -> {
            reactor.lastColor = 0xFFFFCE62;
            reactor.delta = 60;
        });
        scene.idle(recipe.workTicks() + 40);
        scene.effects().indicateSuccess(OUTLET);
        showFluid(recipe, IO.OUT, 0, OUTLET.north());
        say("Each batch yields just 16 mB of europium. Start passive production early and stockpile it.");
        say("Keep the feeds running. An idle reactor cools down and must spend energy heating up again.");
        scene.addKeyframe();
        say("Use the same layout for ZPM Mk II and UV Mk III. Upgrade the casings, coils and hatch tiers.");
    }

    private void showFluid(PonderGTRecipePanel recipe, IO io, int index, BlockPos pos) {
        var bubble = scene.overlay().showControls(util.vector().topOf(pos), Pointing.DOWN, 55);
        scene.addInstruction(
            ponder -> recipe.showContent(ponder.getWorld(), io, FluidRecipeCapability.CAP, index, bubble)
        );
    }

    private void say(String text) {
        scene.text(105, text);
        scene.idle(115);
    }
}
