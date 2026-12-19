package org.leodreamer.sftcore.client.renderer;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.common.command.DumpCommand;
import org.leodreamer.sftcore.common.data.SFTItems;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

@EventBusSubscriber(
    modid = SFTCore.MOD_ID,
    value = Dist.CLIENT
)
public final class SelectStickSelectionRenderer {

    private static final float FILL_R = 0.15F;
    private static final float FILL_G = 0.75F;
    private static final float FILL_B = 1.00F;
    private static final float FILL_A = 0.14F;

    private static final float LINE_R = 0.20F;
    private static final float LINE_G = 0.95F;
    private static final float LINE_B = 1.00F;
    private static final float LINE_A = 0.75F;

    private SelectStickSelectionRenderer() {}

    @SubscribeEvent
    public static void onRenderLevel(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
            return;
        }

        var mc = Minecraft.getInstance();
        var player = mc.player;
        if (player == null || mc.level == null) {
            return;
        }

        if (!isHoldingSelectStick(player)) {
            return;
        }

        var area = DumpCommand.SelectedData.getCompleteSelectedArea(player).orElse(null);
        if (area == null) {
            return;
        }

        // Inflate slightly to avoid z-fighting with the selected blocks.
        var box = AABB.encapsulatingFullBlocks(area.pos1, area.pos2).inflate(0.003D);
        renderSelectionBox(event.getPoseStack(), event.getCamera(), box);
    }

    private static boolean isHoldingSelectStick(LocalPlayer player) {
        return isSelectStick(player.getMainHandItem()) || isSelectStick(player.getOffhandItem());
    }

    private static boolean isSelectStick(ItemStack stack) {
        return !stack.isEmpty() && stack.getItem() == SFTItems.SELECT_STICK.get();
    }

    private static void renderSelectionBox(PoseStack poseStack, Camera camera, AABB box) {
        var cameraPos = camera.getPosition();

        poseStack.pushPose();
        poseStack.translate(-cameraPos.x, -cameraPos.y, -cameraPos.z);

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.depthMask(false);
        RenderSystem.setShader(GameRenderer::getPositionColorShader);

        drawFilledBox(poseStack, box);
        drawLineBox(poseStack, box);

        RenderSystem.depthMask(true);
        RenderSystem.enableCull();
        RenderSystem.disableBlend();

        poseStack.popPose();
    }

    private static void drawFilledBox(PoseStack poseStack, AABB box) {
        var builder = Tesselator.getInstance()
            .begin(VertexFormat.Mode.TRIANGLE_STRIP, DefaultVertexFormat.POSITION_COLOR);
        LevelRenderer.addChainedFilledBoxVertices(
            poseStack, builder, box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ,
            FILL_R, FILL_G, FILL_B, FILL_A
        );
        BufferUploader.drawWithShader(builder.buildOrThrow());
    }

    private static void drawLineBox(PoseStack poseStack, AABB box) {
        var builder = Tesselator.getInstance().begin(VertexFormat.Mode.DEBUG_LINES, DefaultVertexFormat.POSITION_COLOR);
        LevelRenderer.renderLineBox(poseStack, builder, box, LINE_R, LINE_G, LINE_B, LINE_A);
        BufferUploader.drawWithShader(builder.buildOrThrow());
    }
}
