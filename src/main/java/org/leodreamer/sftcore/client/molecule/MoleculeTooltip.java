package org.leodreamer.sftcore.client.molecule;

import org.leodreamer.sftcore.client.molecule.MoleculeDiagram.Stroke;
import org.leodreamer.sftcore.common.config.SFTClientConfig;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.inventory.tooltip.TooltipComponent;

import com.mojang.blaze3d.vertex.VertexConsumer;
import org.joml.Matrix4f;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

import static org.leodreamer.sftcore.client.molecule.MoleculeDiagram.SKELETON;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
record MoleculeTooltip(MoleculeDiagram diagram, float scale) implements TooltipComponent, ClientTooltipComponent {

    private static final int TRANSPARENT = SKELETON & 0x00FFFFFF;

    static MoleculeTooltip fit(MoleculeDiagram diagram, int screenWidth, int screenHeight) {
        // Leave room on either side of the pointer, even at the largest GUI scale.
        float horizontal = Math.max(1, screenWidth / 2f - 20) / diagram.width();
        float vertical = Math.max(1, screenHeight / 3f) / diagram.height();
        return new MoleculeTooltip(diagram, Math.min(1, Math.min(horizontal, vertical)));
    }

    @Override
    public int getWidth(Font font) {
        return (int) Math.ceil(diagram.width() * scale);
    }

    @Override
    public int getHeight() {
        return (int) Math.ceil(diagram.height() * scale);
    }

    @Override
    public void renderText(Font font, int x, int y, Matrix4f matrix, MultiBufferSource.BufferSource buffers) {
        var pose = new Matrix4f(matrix).translate(x, y, 0).scale(scale, scale, 1)
            .translate(-diagram.left(), -diagram.top(), 0);
        var vertices = buffers.getBuffer(RenderType.gui());
        draw(pose, vertices, diagram.bonds());
        draw(
            pose, vertices, SFTClientConfig.AROMATIC_CIRCLES.getAsBoolean() ? diagram.circles() : diagram.alternating()
        );

        if (diagram.labels().isEmpty()) {
            return;
        }
        var glyph = new Matrix4f();
        for (var label : diagram.labels()) {
            glyph.set(pose).translate(label.x(), label.y(), 0).scale(label.scale(), label.scale(), 1);
            font.drawInBatch(
                label.text(), -font.width(label.text()) / 2f, -4, label.color(), false,
                glyph, buffers, Font.DisplayMode.NORMAL, 0, LightTexture.FULL_BRIGHT
            );
        }
    }

    private static void draw(Matrix4f pose, VertexConsumer vertices, List<Stroke> strokes) {
        for (var line : strokes) {
            // A thin alpha fringe smooths diagonal bonds without changing global render state.
            band(pose, vertices, line, 0.95f, 0.4f, TRANSPARENT, SKELETON);
            band(pose, vertices, line, 0.4f, -0.4f, SKELETON, SKELETON);
            band(pose, vertices, line, -0.4f, -0.95f, SKELETON, TRANSPARENT);
        }
    }

    private static void band(
        Matrix4f pose, VertexConsumer vertices, Stroke line, float outer, float inner, int outerColor, int innerColor
    ) {
        float ax = line.normalX() * outer;
        float ay = line.normalY() * outer;
        float bx = line.normalX() * inner;
        float by = line.normalY() * inner;
        vertices.addVertex(pose, line.x1() + ax, line.y1() + ay, 0).setColor(outerColor);
        vertices.addVertex(pose, line.x2() + ax, line.y2() + ay, 0).setColor(outerColor);
        vertices.addVertex(pose, line.x2() + bx, line.y2() + by, 0).setColor(innerColor);
        vertices.addVertex(pose, line.x1() + bx, line.y1() + by, 0).setColor(innerColor);
    }
}
