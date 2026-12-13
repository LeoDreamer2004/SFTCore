package org.leodreamer.sftcore.integration.ponder.api.gregtech;

import org.leodreamer.sftcore.mixin.gregtech.client.BloomRendererInvoker;

import com.gregtechceu.gtceu.client.bloom.BloomShaderManager;
import com.gregtechceu.gtceu.client.renderer.GTRenderTypes;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.Minecraft;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.createmod.ponder.api.element.PonderElement;
import net.createmod.ponder.foundation.PonderScene;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class PonderBloom {

    private PonderBloom() {}

    public interface Section extends PonderElement {

        void sftcore$renderBloom(PoseStack pose, VertexConsumer vertices, float pt);
    }

    public static void render(PonderScene scene, PoseStack pose, float pt) {
        if (!BloomShaderManager.isBloomActive()) {
            return;
        }

        var type = GTRenderTypes.bloom();
        var vertices = Tesselator.getInstance().begin(type.mode(), type.format());
        scene.forEachVisible(Section.class, section -> section.sftcore$renderBloom(pose, vertices, pt));
        var mesh = vertices.build();
        if (mesh == null) {
            return;
        }

        var minecraft = Minecraft.getInstance();
        var main = minecraft.getMainRenderTarget();
        var target = BloomShaderManager.BLOOM_TARGET;
        try {
            // The world and both scenes of a page transition share GTM's bloom target.
            target.clear(Minecraft.ON_OSX);
            target.copyDepthFrom(main);
            type.draw(mesh);
            BloomRendererInvoker.sftcore$setupBloomShaderUniforms();
            BloomRendererInvoker.sftcore$processPostEffect(pt, minecraft.getProfiler());
        } finally {
            main.bindWrite(true);
            RenderSystem.enableDepthTest();
            RenderSystem.enableBlend();
        }
    }
}
