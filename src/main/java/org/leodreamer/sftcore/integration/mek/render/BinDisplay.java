package org.leodreamer.sftcore.integration.mek.render;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.ItemTransform;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.SimpleBakedModel;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import com.mojang.blaze3d.vertex.PoseStack;
import it.unimi.dsi.fastutil.ints.Int2ObjectLinkedOpenHashMap;
import mekanism.common.tier.BinTier;
import mekanism.common.tile.TileEntityBin;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.function.Function;

import javax.annotation.ParametersAreNonnullByDefault;

/** Owned by the bin renderer, so model and text caches expire on resource reload. */
@ParametersAreNonnullByDefault
public final class BinDisplay {

    private static final int MAX_LABELS = 256;
    private final Int2ObjectLinkedOpenHashMap<Component> labels = new Int2ObjectLinkedOpenHashMap<>();
    private final IdentityHashMap<BakedModel, List<BakedQuad>> icons = new IdentityHashMap<>();

    public static boolean isBehind(TileEntityBin bin) {
        var mc = Minecraft.getInstance();
        if (bin.getLevel() != mc.level || !mc.gameRenderer.getMainCamera().isInitialized()) {
            return false;
        }
        var camera = mc.gameRenderer.getMainCamera().getPosition();
        var pos = bin.getBlockPos();
        return switch (bin.getDirection()) {
            case NORTH -> camera.z > pos.getZ();
            case SOUTH -> camera.z < pos.getZ() + 1;
            case EAST -> camera.x < pos.getX() + 1;
            case WEST -> camera.x > pos.getX();
            default -> false;
        };
    }

    public Component label(TileEntityBin bin, Function<TileEntityBin, Component> format) {
        if (bin.getTier() == BinTier.CREATIVE) {
            return format.apply(bin);
        }
        var slot = bin.getBinSlot();
        int key = slot.isLocked() ? ~slot.getCount() : slot.getCount();
        var cached = labels.getAndMoveToFirst(key);
        if (cached != null) {
            return cached;
        }
        var text = format.apply(bin);
        labels.putAndMoveToFirst(key, text);
        if (labels.size() > MAX_LABELS) {
            labels.removeLast();
        }
        return text;
    }

    public boolean drawIcon(
        ItemRenderer renderer, ItemStack stack, int light, int overlay, PoseStack pose, MultiBufferSource buffers
    ) {
        if (stack.isEmpty() || stack.hasFoil() || stack.is(Items.TRIDENT) || stack.is(Items.SPYGLASS)) {
            return false;
        }
        var model = renderer.getItemModelShaper().getItemModel(stack);
        if (
            model.getClass() != SimpleBakedModel.class || model.isGui3d() || model.getOverrides() != ItemOverrides.EMPTY
        ) {
            return false;
        }
        var faces = icons.computeIfAbsent(model, BinDisplay::frontFaces);
        if (faces.isEmpty()) {
            return false;
        }
        // RenderBin flattens the sprite to 0.0001 blocks. Keep the original tint, UV, light and render layers.
        pose.pushPose();
        pose.translate(-0.5F, -0.5F, -0.5F);
        for (var type : model.getRenderTypes(stack, true)) {
            renderer.renderQuadList(pose, buffers.getBuffer(type), faces, stack, light, overlay);
        }
        pose.popPose();
        return true;
    }

    @SuppressWarnings("deprecation")
    private static List<BakedQuad> frontFaces(BakedModel model) {
        if (model.getTransforms().getTransform(ItemDisplayContext.GUI) != ItemTransform.NO_TRANSFORM) {
            return List.of();
        }
        var random = RandomSource.create(42);
        for (var direction : Direction.values()) {
            if (!model.getQuads(null, direction, random).isEmpty()) {
                return List.of();
            }
        }
        // Only flatten standard generated sprites. Preserve custom depth and angled geometry.
        var quads = model.getQuads(null, null, random);
        for (var quad : quads) {
            var vertices = quad.getVertices();
            for (int i = 2; i < vertices.length; i += vertices.length / 4) {
                float z = Float.intBitsToFloat(vertices[i]);
                if (z != 7.5F / 16 && z != 8.5F / 16) {
                    return List.of();
                }
            }
        }
        return quads.stream().filter(quad -> quad.getDirection() == Direction.SOUTH).toList();
    }
}
