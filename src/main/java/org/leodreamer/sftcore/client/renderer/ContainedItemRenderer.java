package org.leodreamer.sftcore.client.renderer;

import org.leodreamer.sftcore.common.data.SFTItems;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

import com.mojang.blaze3d.vertex.PoseStack;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class ContainedItemRenderer extends BlockEntityWithoutLevelRenderer {

    public static final ContainedItemRenderer INSTANCE = new ContainedItemRenderer();

    private ContainedItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void renderByItem(
        ItemStack stack, ItemDisplayContext displayContext, PoseStack poseStack, MultiBufferSource buffer,
        int packedLight, int packedOverlay
    ) {
        var minecraft = Minecraft.getInstance();
        var renderer = minecraft.getItemRenderer();
        var item = stack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyOne();
        boolean hasItem = !item.isEmpty() && !item.is(stack.getItem());
        boolean order = stack.is(SFTItems.ORDER.get());
        if (hasItem) {
            poseStack.pushPose();
            try {
                poseStack.translate(0.5F, 0.5F, 0.5F);
                // The container's transform is already applied outside GUI rendering.
                var itemContext = displayContext == ItemDisplayContext.GUI ? displayContext : ItemDisplayContext.NONE;
                renderer
                    .renderStatic(item, itemContext, packedLight, packedOverlay, poseStack, buffer, minecraft.level, 0);
            } finally {
                poseStack.popPose();
            }
        }
        if (hasItem && !order && displayContext != ItemDisplayContext.GUI) {
            return;
        }

        poseStack.pushPose();
        try {
            if (hasItem) {
                float depth = displayContext == ItemDisplayContext.GUI ? 1 : 0.01F;
                if (order) {
                    // Model coordinates use a bottom-left origin; this is the lower-right 8x8 GUI corner.
                    poseStack.translate(0.5F, 0, depth);
                    poseStack.scale(0.5F, 0.5F, 0.5F);
                } else {
                    poseStack.translate(0, 0, depth);
                }
            }
            var model = renderer.getModel(stack, minecraft.level, minecraft.player, 0);
            // Render the wrapper's baked quads directly, without invoking this custom renderer again.
            for (var pass : model.getRenderPasses(stack, true)) {
                for (var type : pass.getRenderTypes(stack, true)) {
                    var vertices = ItemRenderer.getFoilBufferDirect(buffer, type, true, stack.hasFoil());
                    renderer.renderModelLists(pass, stack, packedLight, packedOverlay, poseStack, vertices);
                }
            }
        } finally {
            poseStack.popPose();
        }
    }
}
