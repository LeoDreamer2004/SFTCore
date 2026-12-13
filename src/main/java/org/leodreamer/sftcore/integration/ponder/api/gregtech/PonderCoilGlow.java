package org.leodreamer.sftcore.integration.ponder.api.gregtech;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.inventory.InventoryMenu;

import net.createmod.catnip.client.render.model.BakedModelBufferer;
import net.createmod.catnip.render.SuperByteBuffer;
import net.createmod.catnip.render.SuperByteBufferBuilder;
import net.createmod.catnip.render.SuperRenderTypeBuffer;
import net.createmod.ponder.api.level.PonderLevel;
import net.createmod.ponder.api.scene.Selection;
import net.createmod.ponder.foundation.PonderScene;
import net.createmod.ponder.foundation.element.AnimatedSceneElementBase;
import org.jetbrains.annotations.Nullable;

import javax.annotation.ParametersAreNonnullByDefault;

/** Ponder does not run GTM's world bloom pass. Add only the unshaded layer of active coils. */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class PonderCoilGlow extends AnimatedSceneElementBase {

    private final Selection coils;
    private int remaining;
    private @Nullable SuperByteBuffer glow;

    public PonderCoilGlow(Selection coils, int ticks) {
        this.coils = coils;
        remaining = ticks;
    }

    @Override
    public void tick(PonderScene scene) {
        if (isVisible() && --remaining == 0) {
            setVisible(false);
            glow = null;
        }
    }

    @Override
    protected void renderLast(PonderLevel world, MultiBufferSource buffer, GuiGraphics graphics, float fade, float pt) {
        if (glow == null) {
            var builder = new SuperByteBufferBuilder();
            builder.prepare();
            BakedModelBufferer.bufferBlocks(coils.iterator(), world, null, false, (layer, shaded, data) -> {
                if (!shaded) {
                    builder.add(data, false);
                }
            });
            glow = builder.build();
        }
        var type = RenderType.EYES.apply(InventoryMenu.BLOCK_ATLAS, RenderStateShard.LIGHTNING_TRANSPARENCY);
        var vertices = ((SuperRenderTypeBuffer) buffer).getLateBuffer(type);
        glow.disableDiffuse().color(255, 255, 255, 145).renderInto(graphics.pose(), vertices);
    }
}
