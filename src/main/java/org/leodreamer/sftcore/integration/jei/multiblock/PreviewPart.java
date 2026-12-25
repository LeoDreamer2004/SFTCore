package org.leodreamer.sftcore.integration.jei.multiblock;

import org.leodreamer.sftcore.integration.jei.SFTJeiPlugin;

import net.minecraft.ChatFormatting;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FastColor;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import com.mojang.math.Axis;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.neoforge.NeoForgeTypes;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import org.jetbrains.annotations.Nullable;

import javax.annotation.ParametersAreNonnullByDefault;

/** A display stack never carries the material count. JEI and the item tooltip see an ordinary ingredient. */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
final class PreviewPart {

    private final BlockState state;
    private final ItemStack item;
    private final FluidStack fluid;
    private @Nullable ITypedIngredient<?> ingredient;

    PreviewPart(BlockState state) {
        this.state = state;
        item = new ItemStack(state.getBlock());
        var liquid = state.getFluidState();
        fluid = item.isEmpty() && !liquid.isEmpty() ? new FluidStack(liquid.getType(), FluidType.BUCKET_VOLUME) :
            FluidStack.EMPTY;
    }

    Block block() {
        return state.getBlock();
    }

    Component name() {
        if (!item.isEmpty()) {
            return item.getHoverName();
        }
        return fluid.isEmpty() ? block().getName() : fluid.getHoverName();
    }

    @Nullable
    ITypedIngredient<?> ingredient() {
        var runtime = SFTJeiPlugin.getRuntime();
        if (runtime == null) {
            return null;
        }
        if (ingredient == null) {
            var ingredients = runtime.getIngredientManager();
            if (!item.isEmpty()) {
                ingredient = ingredients.createTypedIngredient(VanillaTypes.ITEM_STACK, item, false).orElse(null);
            } else if (!fluid.isEmpty()) {
                ingredient = ingredients.createTypedIngredient(NeoForgeTypes.FLUID_STACK, fluid, false).orElse(null);
            }
        }
        return ingredient;
    }

    void tooltip(ITooltipBuilder tooltip, @Nullable Component limit) {
        var mc = Minecraft.getInstance();
        var runtime = SFTJeiPlugin.getRuntime();
        var typed = ingredient();
        if (typed != null) {
            tooltip.setIngredient(typed);
        }
        if (!item.isEmpty()) {
            tooltip.addAll(Screen.getTooltipFromItem(mc, item));
        } else if (!fluid.isEmpty() && runtime != null) {
            var ingredients = runtime.getIngredientManager();
            var flag = mc.options.advancedItemTooltips ? TooltipFlag.ADVANCED : TooltipFlag.NORMAL;
            ingredients.getIngredientRenderer(NeoForgeTypes.FLUID_STACK)
                .getTooltip(tooltip, fluid, Item.TooltipContext.of(mc.level), mc.player, flag);
        } else {
            tooltip.add(name());
        }
        if (limit != null) {
            tooltip.add(limit.copy().withStyle(ChatFormatting.GOLD));
        }
    }

    void draw(GuiGraphics graphics, int x, int y) {
        var pose = graphics.pose();
        pose.pushPose();
        pose.translate(x, y, 0);
        if (!item.isEmpty()) {
            graphics.renderFakeItem(item, 0, 0);
        } else if (!fluid.isEmpty()) {
            var ext = IClientFluidTypeExtensions.of(fluid.getFluid());
            var sprite = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
                .apply(ext.getStillTexture(fluid));
            int tint = ext.getTintColor(fluid);
            graphics.blit(
                0, 0, 0, 16, 16, sprite, FastColor.ARGB32.red(tint) / 255f,
                FastColor.ARGB32.green(tint) / 255f, FastColor.ARGB32.blue(tint) / 255f, 1
            );
        } else {
            // Some in-world parts (e.g. encased pipes) have no corresponding registered item.
            pose.translate(8, 8, 100);
            pose.scale(10, -10, 10);
            pose.mulPose(Axis.XP.rotationDegrees(30));
            pose.mulPose(Axis.YP.rotationDegrees(45));
            pose.translate(-0.5, -0.5, -0.5);
            // NeoForge uses a null override to select the render type for each model layer.
            // noinspection DataFlowIssue
            Minecraft.getInstance().getBlockRenderer().renderSingleBlock(
                state, pose, graphics.bufferSource(), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY,
                ModelData.EMPTY, null
            );
            graphics.flush();
        }
        pose.popPose();
    }
}
