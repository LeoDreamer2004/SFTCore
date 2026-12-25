package org.leodreamer.sftcore.integration.jei;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;

import appeng.api.stacks.AEKey;
import com.mojang.blaze3d.vertex.VertexConsumer;
import mezz.jei.gui.overlay.ingredients.IngredientListSlot;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;

public final class JeiCraftingMarks {

    private final List<Mark> marks = new ArrayList<>();
    private boolean dirty = true;

    public void invalidate() {
        dirty = true;
    }

    private void rebuild(List<IngredientListSlot> slots) {
        marks.clear();
        for (var slot : slots) {
            var element = slot.getElement();
            if (element == null || slot.isBlocked()) {
                continue;
            }
            var key = JeiIngredients.key(element.getTypedIngredient().getIngredient());
            if (key != null) {
                var area = slot.getRenderArea();
                marks.add(new Mark(key, area.x() + 10, area.y()));
            }
        }
        dirty = false;
    }

    public void draw(GuiGraphics graphics, List<IngredientListSlot> slots) {
        if (JeiMeCache.isInactive()) {
            return;
        }
        if (dirty) {
            rebuild(slots);
        }
        var pose = graphics.pose().last().pose();
        var type = RenderType.gui();
        VertexConsumer vertices = null;
        for (var mark : marks) {
            var entry = JeiMeCache.lookup(mark.key, false);
            if (entry != null && entry.craftable()) {
                if (vertices == null) {
                    vertices = graphics.bufferSource().getBuffer(type);
                }
                plus(vertices, pose, mark.x + 1, mark.y + 1, 0xFF10361C);
                plus(vertices, pose, mark.x, mark.y, 0xFF55FF55);
            }
        }
        if (vertices != null) {
            graphics.bufferSource().endBatch(type);
        }
    }

    private static void plus(VertexConsumer vertices, Matrix4f pose, int x, int y, int color) {
        bar(vertices, pose, x + 2, y, 1, 5, color);
        bar(vertices, pose, x, y + 2, 5, 1, color);
    }

    private static void bar(VertexConsumer vertices, Matrix4f pose, int x, int y, int w, int h, int color) {
        vertices.addVertex(pose, x, y, 250).setColor(color);
        vertices.addVertex(pose, x, y + h, 250).setColor(color);
        vertices.addVertex(pose, x + w, y + h, 250).setColor(color);
        vertices.addVertex(pose, x + w, y, 250).setColor(color);
    }

    private record Mark(AEKey key, int x, int y) {}
}
