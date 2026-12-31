package org.leodreamer.sftcore.integration.ponder.api;

import org.leodreamer.sftcore.integration.ponder.api.gregtech.ShowMUIInstruction;

import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.Vec3;

import com.simibubi.create.foundation.ponder.CreateSceneBuilder;
import net.createmod.catnip.gui.element.ScreenElement;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.element.ElementLink;
import net.createmod.ponder.api.element.EntityElement;
import net.createmod.ponder.api.element.TextElementBuilder;
import net.createmod.ponder.api.element.WorldSectionElement;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.Selection;

import java.util.function.UnaryOperator;

public class SFTSceneBuilder extends CreateSceneBuilder {

    private final SFTWorldInstructions world;

    public SFTSceneBuilder(SceneBuilder baseSceneBuilder) {
        super(baseSceneBuilder);
        this.world = new SFTWorldInstructions();
    }

    public TextElementBuilder text(int duration, String text) {
        return overlay().showText(duration).text(text);
    }

    /** Tessellate a large structure once per rebuild and keep its meshes local to this lesson. */
    public void batchSectionLayers() {
        addInstruction(ponder -> ((PonderSectionBuffers.Level) ponder.getWorld()).sftcore$enableBatchedLayers());
    }

    public void showBasePlate(int size, int height) {
        configureBasePlate(0, 0, size);
        addInstruction(ponder -> ponder.getWorld().setBounds(new BoundingBox(0, 0, 0, size - 1, height, size - 1)));
        var floor = scene.getSceneBuildingUtil().select().fromTo(0, 0, 0, size - 1, 0, size - 1);
        world.setBlocks(floor, Blocks.SMOOTH_STONE.defaultBlockState());
        showBasePlate();
    }

    public void showTopGrid(Vec3 center, int ticks) {
        // Ponder keys lines by their start point. Start each outer edge at a different corner.
        for (double offset : new double[] { 0.5, 0.25 }) {
            var north = center.add(-offset, 0, -0.5);
            var east = center.add(0.5, 0, -offset);
            var south = center.add(offset, 0, 0.5);
            var west = center.add(-0.5, 0, offset);
            overlay().showLine(PonderPalette.WHITE, north, north.add(0, 0, 1), ticks);
            overlay().showLine(PonderPalette.WHITE, east, east.add(-1, 0, 0), ticks);
            overlay().showLine(PonderPalette.WHITE, south, south.add(0, 0, -1), ticks);
            overlay().showLine(PonderPalette.WHITE, west, west.add(1, 0, 0), ticks);
        }
    }

    public static ScreenElement countedItem(ItemStack stack) {
        return (graphics, x, y) -> {
            graphics.renderItem(stack, x, y);
            graphics.renderItemDecorations(Minecraft.getInstance().font, stack, x, y);
        };
    }

    public void mui(Vec3 anchor, int duration, ShowMUIInstruction.PanelFactory panel) {
        addInstruction(new ShowMUIInstruction(anchor, duration, panel));
    }

    public void focus(Vec3 target, float zoom) {
        double half = scene.getBasePlateSize() / 2.0;
        var center = new Vec3(
            half + scene.getBasePlateOffsetX(), 1 - scene.getYOffset(), half + scene.getBasePlateOffsetZ()
        );
        moveCamera(new PonderCamera.View(center.subtract(target.scale(zoom)), zoom));
    }

    public void resetFocus() {
        moveCamera(PonderCamera.View.DEFAULT);
    }

    private void moveCamera(PonderCamera.View view) {
        addInstruction(ponder -> ((PonderCamera) ponder.getTransform()).sftcore$moveTo(ponder, view));
        idle(PonderCamera.MOVE_TICKS);
    }

    @Override
    public SFTWorldInstructions world() {
        return world;
    }

    public class SFTWorldInstructions extends WorldInstructions {

        public void killEntity(ElementLink<EntityElement> entity) {
            modifyEntity(entity, Entity::kill);
        }

        public ElementLink<EntityElement> createItemEntity(Vec3 location, ItemStack stack) {
            return createItemEntity(location, new Vec3(0, 0, 0), stack);
        }

        public void setBlock(BlockPos pos, BlockState state) {
            setBlocks(scene.getSceneBuildingUtil().select().position(pos), state, false);
        }

        public void setBlocks(Selection selection, BlockState state) {
            super.setBlocks(selection, state, false);
        }

        public void setMachineWorking(BlockPos pos, boolean working) {
            setMachineStatus(pos, working ? RecipeLogic.Status.WORKING : RecipeLogic.Status.IDLE);
        }

        public void setMachineStatus(BlockPos pos, RecipeLogic.Status status) {
            setMachineProperty(pos, RecipeLogic.STATUS_PROPERTY, status);
        }

        public <T extends Comparable<T>> void setMachineProperty(BlockPos pos, Property<T> property, T value) {
            addInstruction(ponder -> {
                var machine = MetaMachine.getMachine(ponder.getWorld(), pos);
                if (machine == null || !machine.getRenderState().hasProperty(property)) {
                    return;
                }
                machine.setRenderState(machine.getRenderState().setValue(property, value));
                // Ponder caches the section mesh independently of GTM's render updates.
                ponder.forEach(WorldSectionElement.class, WorldSectionElement::queueRedraw);
            });
        }

        public void modifyBlock(BlockPos pos, UnaryOperator<BlockState> stateFunc) {
            super.modifyBlock(pos, stateFunc, false);
        }

        public void modifyBlocks(Selection sel, UnaryOperator<BlockState> stateFunc) {
            super.modifyBlocks(sel, stateFunc, false);
        }
    }
}
