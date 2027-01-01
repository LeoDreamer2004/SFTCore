package org.leodreamer.sftcore.client.renderer;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.common.data.SFTBlocks;
import org.leodreamer.sftcore.common.data.SFTItems;
import org.leodreamer.sftcore.common.machine.multiblock.magnetic.MagneticField;
import org.leodreamer.sftcore.common.machine.multiblock.magnetic.MagneticFields;
import org.leodreamer.sftcore.common.machine.multiblock.part.MagneticFieldDisplay;
import org.leodreamer.sftcore.common.machine.multiblock.part.MagneticFieldDisplay.Cell;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

import java.lang.ref.WeakReference;
import java.util.Locale;
import java.util.OptionalDouble;

import javax.annotation.ParametersAreNonnullByDefault;

import static net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;
import static org.leodreamer.sftcore.client.renderer.MagneticFieldAtlas.fill;
import static org.leodreamer.sftcore.common.machine.multiblock.part.MagneticFieldDisplay.CELLS;

/** A private cursor on the wall and a marker at the corresponding point in the hall. */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
@EventBusSubscriber(modid = SFTCore.MOD_ID, value = Dist.CLIENT)
public final class MagneticFieldSelection {

    @RegisterLanguage("%s T")
    private static final String FIELD_VALUE = "sftcore.magnetics.field_value";

    static final int READ_DISTANCE = 16;
    private static final int ACCENT = 0xffffde71;
    private static final int BACKGROUND = 0xff08162a;
    private static final RenderType FACES = RenderType.create(
        SFTCore.MOD_ID + ":magnetic_probe_faces", DefaultVertexFormat.POSITION_COLOR,
        VertexFormat.Mode.TRIANGLE_STRIP, 512,
        RenderType.CompositeState.builder()
            .setShaderState(RenderStateShard.POSITION_COLOR_SHADER)
            .setDepthTestState(RenderStateShard.NO_DEPTH_TEST)
            .setTransparencyState(RenderStateShard.TRANSLUCENT_TRANSPARENCY)
            .setWriteMaskState(RenderStateShard.COLOR_WRITE)
            .setCullState(RenderStateShard.NO_CULL)
            .createCompositeState(false)
    );
    private static final RenderType MARKER = RenderType.create(
        SFTCore.MOD_ID + ":magnetic_probe", DefaultVertexFormat.POSITION_COLOR_NORMAL, VertexFormat.Mode.LINES, 1536,
        RenderType.CompositeState.builder()
            .setShaderState(RenderStateShard.RENDERTYPE_LINES_SHADER)
            .setLineState(new RenderStateShard.LineStateShard(OptionalDouble.of(3)))
            .setDepthTestState(RenderStateShard.NO_DEPTH_TEST)
            .setTransparencyState(RenderStateShard.TRANSLUCENT_TRANSPARENCY)
            .setWriteMaskState(RenderStateShard.COLOR_WRITE)
            .setCullState(RenderStateShard.NO_CULL)
            .createCompositeState(false)
    );

    private static @Nullable MagneticFieldSelection selected;
    private static boolean held;
    private final WeakReference<Level> level;
    private final Cell cell;
    private final BlockPos target;
    private final AABB box;
    private final String coordinates;
    private final Matrix4f textPose = new Matrix4f();
    private int lastValue = -1;
    private Component reading = Component.empty();

    private MagneticFieldSelection(Level level, Cell cell, MagneticField field) {
        this.level = new WeakReference<>(level);
        this.cell = cell;
        this.target = cell.position(field.center());
        // The map samples the pole axis, but the marker occupies the first block above the floor.
        this.box = new AABB(target.below(MagneticField.HALF_HEIGHT));
        this.coordinates = "X " + target.getX() + "  Z " + target.getZ();
    }

    // The top rows are out of normal reach from the floor. Only extend our local pointer into empty space.
    private static @Nullable HitResult pointer(Minecraft mc) {
        var hit = mc.hitResult;
        if (
            hit != null && hit.getType() == HitResult.Type.MISS && mc.player != null &&
                mc.player.getMainHandItem().isEmpty() &&
                MagneticFields.at(mc.player.level(), mc.player.blockPosition()) != null
        ) {
            return mc.player.pick(READ_DISTANCE, mc.getTimer().getGameTimeDeltaPartialTick(false), false);
        }
        return hit;
    }

    @SubscribeEvent
    public static void click(InputEvent.InteractionKeyMappingTriggered event) {
        if (!event.isUseItem() || event.getHand() != InteractionHand.MAIN_HAND) {
            return;
        }
        var mc = Minecraft.getInstance();
        if (
            mc.level == null || mc.player == null || mc.screen != null || !mc.player.getMainHandItem().isEmpty() ||
                mc.player.getOffhandItem().is(SFTItems.GAUSSMETER.get()) ||
                !(pointer(mc) instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK
        ) {
            return;
        }
        var pos = hit.getBlockPos();
        var state = mc.level.getBlockState(pos);
        if (!state.is(SFTBlocks.FIELD_DISPLAY_BLOCK.get()) || hit.getDirection() != state.getValue(HORIZONTAL_FACING)) {
            return;
        }
        var cell = MagneticFieldDisplay.pick(mc.level, pos, hit.getDirection(), hit.getLocation());
        if (cell == null) {
            return;
        }
        var field = MagneticFields.at(mc.level, cell.hatch());
        if (field == null) {
            return;
        }
        // Cancel before MultiPlayerGameMode sends the use-on-block packet, including vanilla key repeats.
        event.setSwingHand(false);
        event.setCanceled(true);
        if (!held) {
            selected = selected != null && selected.cell.equals(cell) ?
                null : new MagneticFieldSelection(mc.level, cell, field);
            held = true;
        }
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        var mc = Minecraft.getInstance();
        if (!mc.options.keyUse.isDown()) {
            held = false;
        }
        if (selected != null && (mc.level == null || !selected.valid(mc.level))) {
            selected = null;
        }
    }

    private boolean valid(Level current) {
        if (!level.refersTo(current) || !current.isLoaded(cell.hatch())) {
            return false;
        }
        var hall = MagneticFields.controllerAt(current, cell.hatch());
        return hall != null && hall.getFrontFacing() == cell.facing().getOpposite() &&
            hall.controlPos().equals(cell.hatch()) && target.equals(cell.position(hall.field().center()));
    }

    @SubscribeEvent
    public static void highlight(RenderLevelStageEvent event) {
        if (selected == null || event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
            return;
        }
        var mc = Minecraft.getInstance();
        if (!selected.level.refersTo(mc.level) || mc.options.hideGui || mc.screen != null) {
            return;
        }
        selected.drawMarker(event.getPoseStack(), event.getCamera().getPosition());
    }

    private void drawMarker(PoseStack pose, Vec3 camera) {
        var bounds = box.move(-camera.x, -camera.y, -camera.z);
        var tessellator = Tesselator.getInstance();
        // Keep the floor marker visible even when machinery covers the selected cell.
        RenderSystem.disableDepthTest();
        try {
            var faces = tessellator.begin(FACES.mode(), FACES.format());
            LevelRenderer.addChainedFilledBoxVertices(
                pose, faces, bounds.minX, bounds.minY, bounds.minZ, bounds.maxX, bounds.maxY, bounds.maxZ,
                1, 0.78f, 0.25f, 0.17f
            );
            FACES.draw(faces.buildOrThrow());
            var lines = tessellator.begin(MARKER.mode(), MARKER.format());
            LevelRenderer.renderLineBox(pose, lines, bounds, 1, 0.87f, 0.44f, 0.95f);
            MARKER.draw(lines.buildOrThrow());
        } finally {
            RenderSystem.enableDepthTest();
        }
    }

    static void draw(
        BlockPos hatch, Direction front, MagneticField field, Matrix4f pose,
        MultiBufferSource buffers, VertexConsumer out
    ) {
        var mc = Minecraft.getInstance();
        if (
            !mc.options.hideGui && pointer(mc) instanceof BlockHitResult hit &&
                hit.getType() == HitResult.Type.BLOCK &&
                hit.getDirection() == front && hit.getBlockPos().get(front.getAxis()) == hatch.get(front.getAxis())
        ) {
            var hover = MagneticFieldDisplay.locate(hatch, front, hit.getLocation());
            if (hover != null && (selected == null || !hover.equals(selected.cell))) {
                cursor(out, pose, hover, 0xffffffff);
            }
        }
        if (
            selected != null && selected.level.refersTo(mc.level) &&
                selected.cell.hatch().equals(hatch) && selected.cell.facing() == front
        ) {
            cursor(out, pose, selected.cell, ACCENT);
            selected.readout(out, pose, buffers, field);
        }
    }

    private static void cursor(VertexConsumer out, Matrix4f pose, Cell cell, int color) {
        for (int pass = 0; pass < 2; pass++) {
            float t = pass == 0 ? 0.13f : 0.06f;
            float x = cell.column() - t / 2;
            float y = cell.row() - t / 2;
            float z = pass == 0 ? 0.002f : 0.004f;
            int ink = pass == 0 ? BACKGROUND : color;
            fill(out, pose, x, y, 1 + t, t, z, ink);
            fill(out, pose, x, y + 1, 1 + t, t, z, ink);
            fill(out, pose, x, y, t, 1 + t, z, ink);
            fill(out, pose, x + 1, y, t, 1 + t, z, ink);
        }
    }

    private void readout(VertexConsumer out, Matrix4f pose, MultiBufferSource buffers, MagneticField field) {
        int value = MagneticFieldAtlas.index(field.strength(target));
        if (value != lastValue) {
            lastValue = value;
            reading = Component.translatable(FIELD_VALUE, String.format(Locale.ROOT, "%.2f", value / 100.0));
        }
        // The readout stays inside the panel, even when the selected cell is on the bezel.
        var font = Minecraft.getInstance().font;
        int width = Math.max(font.width(reading), font.width(coordinates)) + 10;
        int x = Mth.clamp(cell.column() * 16 + 8 - width / 2, 2, CELLS * 16 - width - 2);
        int y = cell.row() < 2 ? (cell.row() + 1) * 16 + 4 : cell.row() * 16 - 29;
        textPose.set(pose).scale(1f / 16, 1f / 16, 1);
        fill(out, textPose, x, y, width, 25, 0.007f, BACKGROUND);
        textPose.translate(0, 0, 0.009f);
        font.drawInBatch(
            reading, x + 5, y + 4, ACCENT, false, textPose, buffers, Font.DisplayMode.NORMAL, 0,
            LightTexture.FULL_BRIGHT
        );
        font.drawInBatch(
            coordinates, x + 5, y + 14, 0xffc2eaff, false, textPose, buffers,
            Font.DisplayMode.NORMAL, 0, LightTexture.FULL_BRIGHT
        );
    }
}
