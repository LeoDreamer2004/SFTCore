package org.leodreamer.sftcore.client.renderer;

import org.leodreamer.sftcore.common.machine.multiblock.chemical.ChemicalControlCoreMachine;

import com.gregtechceu.gtceu.client.renderer.machine.DynamicRender;
import com.gregtechceu.gtceu.client.renderer.machine.DynamicRenderType;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import org.joml.Matrix4f;

import java.util.function.Function;
import java.util.stream.IntStream;

import javax.annotation.ParametersAreNonnullByDefault;

import static com.gregtechceu.gtceu.api.machine.property.GTMachineModelProperties.IS_ACTIVE;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT;
import static org.leodreamer.sftcore.common.block.ChemicalPanelBlock.Display.*;
import static org.leodreamer.sftcore.common.data.SFTBlocks.CHEMICAL_DISPLAY;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class ChemicalMonitorRenderer extends DynamicRender<ChemicalControlCoreMachine, ChemicalMonitorRenderer> {

    public static final DynamicRenderType<ChemicalControlCoreMachine, ChemicalMonitorRenderer> TYPE = new DynamicRenderType<>(
        MapCodec.unit(ChemicalMonitorRenderer::new)
    );

    // The core's status strip is recessed two blocks from the controller.
    private static final int HEIGHT = 6;
    private static final int DEPTH = -2;
    private static final int HALF = STRIP_WIDTH / 2;

    @Override
    public DynamicRenderType<ChemicalControlCoreMachine, ChemicalMonitorRenderer> getType() {
        return TYPE;
    }

    private static BlockPos center(ChemicalControlCoreMachine machine) {
        return machine.getBlockPos().above(HEIGHT).relative(machine.getFrontFacing(), DEPTH);
    }

    @Override
    public AABB getRenderBoundingBox(ChemicalControlCoreMachine machine) {
        var center = center(machine);
        var right = machine.getFrontFacing().getCounterClockWise();
        return AABB.encapsulatingFullBlocks(center.relative(right, -HALF), center.relative(right, HALF));
    }

    @Override
    public boolean shouldRender(ChemicalControlCoreMachine machine, Vec3 cameraPos) {
        if (!machine.isFormed() || !machine.getRenderState().getValue(IS_ACTIVE)) {
            return false;
        }
        var front = machine.getFrontFacing();
        var eye = cameraPos.subtract(center(machine).getCenter());
        return eye.x * front.getStepX() + eye.z * front.getStepZ() > 0.5 &&
            eye.lengthSqr() < getViewDistance() * getViewDistance();
    }

    @Override
    public void render(
        ChemicalControlCoreMachine machine, float partialTick, PoseStack poses, MultiBufferSource buffers,
        int packedLight, int packedOverlay
    ) {
        var level = machine.getLevel();
        if (level == null) {
            return;
        }
        var front = machine.getFrontFacing();
        var right = front.getCounterClockWise();
        var cursor = center(machine).mutable().move(right, -HALF);
        var transform = poses.last().pose().mul(MachineMonitor.controllerTransform(front), new Matrix4f());
        var screen = new Screen(buffers, transform);
        int shift = machine.recipeLogic.isWorking() ? (int) (level.getGameTime() / 2 % Screen.TRACE_WIDTH) : 0;
        for (int i = 0; i < STRIP_WIDTH; i++, cursor.move(right)) {
            if (!level.isLoaded(cursor)) {
                continue;
            }
            var state = level.getBlockState(cursor);
            if (
                state.is(CHEMICAL_DISPLAY.get()) && state.getValue(HORIZONTAL_FACING) == front &&
                    state.getValue(PANEL) == STRIP_START + i && state.getValue(LIT)
            ) {
                screen.draw(i, shift);
            }
        }
    }

    /** Keep each module's light independent, even as the trace scrolls across the middle three tiles. */
    private static final class Screen extends MachineMonitor {

        private static final int TRACE_START = HALF - 1;
        private static final int TRACE_WIDTH = 3 * 16;
        private static final RenderType LAYER = RenderType.text(InventoryMenu.BLOCK_ATLAS);
        private static final ResourceLocation[] TILES = IntStream.range(0, STRIP_WIDTH)
            .mapToObj(
                i -> CHEMICAL_DISPLAY.getId().withPrefix("block/casings/")
                    .withSuffix(textureSuffix(STRIP_START + i, true))
            )
            .toArray(ResourceLocation[]::new);

        private final Function<ResourceLocation, TextureAtlasSprite> atlas = Minecraft.getInstance()
            .getTextureAtlas(InventoryMenu.BLOCK_ATLAS);

        private Screen(MultiBufferSource buffers, Matrix4f transform) {
            super(buffers.getBuffer(LAYER), transform, -STRIP_WIDTH / 2f, HEIGHT + 0.5f, DEPTH);
        }

        private void draw(int column, int shift) {
            int x = column * 16;
            if (column < TRACE_START || column > HALF + 1 || shift == 0) {
                strip(x, column, 0, 16);
                return;
            }
            int source = ((column - TRACE_START) * 16 + shift) % TRACE_WIDTH;
            int split = 16 - source % 16;
            strip(x, TRACE_START + source / 16, source % 16, split);
            if (split < 16) {
                strip(x + split, TRACE_START + (source + split) % TRACE_WIDTH / 16, 0, 16 - split);
            }
        }

        private void strip(int x, int tile, int u, int width) {
            var sprite = atlas.apply(TILES[tile]);
            // The bezel remains lit by the world.
            quad(
                x, 2, width, 12, sprite.getU(u / 16f), sprite.getV(2 / 16f),
                sprite.getU((u + width) / 16f), sprite.getV(14 / 16f), 0xffffff, 0
            );
        }
    }
}
