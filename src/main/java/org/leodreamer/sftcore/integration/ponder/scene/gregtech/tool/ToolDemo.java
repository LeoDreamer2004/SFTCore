package org.leodreamer.sftcore.integration.ponder.scene.gregtech.tool;

import org.leodreamer.sftcore.integration.ponder.api.SFTSceneBuilder;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderPowerLine;

import com.gregtechceu.gtceu.api.item.IGTTool;
import com.gregtechceu.gtceu.api.item.tool.GTToolType;
import com.gregtechceu.gtceu.api.item.tool.ToolHelper;
import com.gregtechceu.gtceu.api.machine.SimpleTieredMachine;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.machine.trait.AutoOutputTrait;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.element.InputElementBuilder;
import net.createmod.ponder.api.element.WorldSectionElement;
import net.createmod.ponder.api.scene.SceneBuildingUtil;

import javax.annotation.ParametersAreNonnullByDefault;

import static com.gregtechceu.gtceu.api.GTValues.LV;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
final class ToolDemo {

    final SFTSceneBuilder scene;
    final SceneBuildingUtil util;
    final BlockPos center;
    final Vec3 top;

    ToolDemo(SFTSceneBuilder scene, SceneBuildingUtil util) {
        this.scene = scene;
        this.util = util;
        center = util.grid().at(3, 1, 3);
        top = Vec3.atBottomCenterOf(center.above());
        scene.scaleSceneView(0.8f);
        scene.showBasePlate(7, 6);
    }

    static ItemStack tool(GTToolType type) {
        var material = type == GTToolType.SOFT_MALLET || type == GTToolType.PLUNGER ? GTMaterials.Rubber :
            GTMaterials.Steel;
        var stack = ToolHelper.get(type, material);
        return stack.getItem() instanceof IGTTool tool && tool.isElectric() ? tool.get(Integer.MAX_VALUE) : stack;
    }

    void place(BlockPos pos, BlockState state) {
        scene.world().setBlock(pos, state);
        show(pos, pos);
    }

    void show(BlockPos from, BlockPos to) {
        scene.world().showSection(util.select().fromTo(from, to), Direction.DOWN);
    }

    void machine(BlockPos at) {
        PonderPowerLine.placeMachine(scene, at, GTMachines.MACERATOR[LV].getBlock(), Direction.NORTH);
        show(at, at);
    }

    void output(BlockPos at, Direction side, boolean enabled) {
        scene.world().modifyBlockEntity(at, SimpleTieredMachine.class, machine -> {
            var output = machine.getTrait(AutoOutputTrait.class);
            if (output != null) {
                output.setItemOutputDirection(side);
                output.setAllowAutoOutputItems(enabled);
            }
        });
        scene.addInstruction(ponder -> ponder.forEach(WorldSectionElement.class, WorldSectionElement::queueRedraw));
        var face = util.vector().blockSurface(at, side);
        var bounds = AABB.ofSize(face, 0.8, 0.8, 0.8).deflate(
            Math.abs(side.getStepX()) * 0.39, Math.abs(side.getStepY()) * 0.39, Math.abs(side.getStepZ()) * 0.39
        );
        scene.overlay().chaseBoundingBoxOutline(PonderPalette.OUTPUT, at, bounds, 34);
    }

    void zoom() {
        scene.focus(top.add(0, -0.25, 0), 2.25f);
    }

    InputElementBuilder use(Vec3 point, ItemStack stack) {
        return scene.overlay().showControls(point, Pointing.UP, 24).withItem(stack);
    }

    void sample(BlockPos pos, ItemStack stack) {
        scene.overlay().showControls(Vec3.atBottomCenterOf(pos.above()), Pointing.DOWN, 28)
            .showing(SFTSceneBuilder.countedItem(stack));
    }

    void finish() {
        scene.idle(34);
        scene.markAsFinished();
    }
}
