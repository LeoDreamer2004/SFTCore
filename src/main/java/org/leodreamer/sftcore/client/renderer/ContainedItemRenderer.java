package org.leodreamer.sftcore.client.renderer;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

import com.mojang.blaze3d.vertex.PoseStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

import javax.annotation.ParametersAreNonnullByDefault;

/**
 * Renders a contained item with the wrapper's model as an optional overlay.
 * Subclasses supply the contents via {@link #getContainedItem(ItemStack)} and use
 * {@link #prepareOverlay(ItemDisplayContext, PoseStack)} to position or hide the overlay.
 * If the contents are empty or have the same item type as the wrapper, only the wrapper is drawn.
 */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public abstract class ContainedItemRenderer extends BlockEntityWithoutLevelRenderer implements IClientItemExtensions {

    protected ContainedItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    @Override
    public final BlockEntityWithoutLevelRenderer getCustomRenderer() {
        return this;
    }

    protected abstract ItemStack getContainedItem(ItemStack stack);

    /** Position the wrapper over the contained item, or return false to show only the contents. */
    protected abstract boolean prepareOverlay(ItemDisplayContext context, PoseStack poseStack);

    @Override
    public final void renderByItem(
        ItemStack stack, ItemDisplayContext displayContext, PoseStack poseStack, MultiBufferSource buffer,
        int packedLight, int packedOverlay
    ) {
        var item = getContainedItem(stack);
        boolean hasItem = !item.isEmpty() && !item.is(stack.getItem());
        if (hasItem) {
            renderContents(item, displayContext, poseStack, buffer, packedLight, packedOverlay);
        }

        poseStack.pushPose();
        try {
            if (!hasItem || prepareOverlay(displayContext, poseStack)) {
                renderWrapper(stack, poseStack, buffer, packedLight, packedOverlay);
            }
        } finally {
            poseStack.popPose();
        }
    }

    private static void renderContents(
        ItemStack item, ItemDisplayContext context, PoseStack poseStack, MultiBufferSource buffer,
        int packedLight, int packedOverlay
    ) {
        var minecraft = Minecraft.getInstance();
        poseStack.pushPose();
        try {
            poseStack.translate(0.5F, 0.5F, 0.5F);
            // The container's transform is already applied outside GUI rendering.
            var itemContext = context == ItemDisplayContext.GUI ? context : ItemDisplayContext.NONE;
            minecraft.getItemRenderer()
                .renderStatic(item, itemContext, packedLight, packedOverlay, poseStack, buffer, minecraft.level, 0);
        } finally {
            poseStack.popPose();
        }
    }

    private static void renderWrapper(
        ItemStack stack, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay
    ) {
        var minecraft = Minecraft.getInstance();
        var renderer = minecraft.getItemRenderer();
        var model = renderer.getModel(stack, minecraft.level, minecraft.player, 0);
        // Render the wrapper's baked quads directly to avoid invoking this renderer again.
        for (var pass : model.getRenderPasses(stack, true)) {
            for (var type : pass.getRenderTypes(stack, true)) {
                var vertices = ItemRenderer.getFoilBufferDirect(buffer, type, true, stack.hasFoil());
                renderer.renderModelLists(pass, stack, packedLight, packedOverlay, poseStack, vertices);
            }
        }
    }
}
