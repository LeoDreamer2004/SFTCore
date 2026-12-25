package org.leodreamer.sftcore.integration.jei;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.integration.ae2.sync.JeiNetwork;
import org.leodreamer.sftcore.integration.ae2.sync.SFTPacketHandler;

import net.minecraft.ChatFormatting;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import appeng.api.stacks.AmountFormat;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.common.Internal;
import mezz.jei.gui.input.IClickableIngredientInternal;
import mezz.jei.gui.recipes.RecipesGui;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;
import org.lwjgl.glfw.GLFW;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
@EventBusSubscriber(modid = SFTCore.MOD_ID, value = Dist.CLIENT)
public final class JeiMeActions {

    @RegisterLanguage("ME stock: %s")
    private static final String STOCK = "sftcore.jei.me.stock";
    @RegisterLanguage("Middle-click to craft")
    private static final String ORDER = "sftcore.jei.me.order";

    private JeiMeActions() {}

    public static void appendTooltip(ITooltipBuilder tooltip, Object ingredient) {
        if (JeiMeCache.isInactive()) {
            return;
        }
        var key = JeiIngredients.key(ingredient);
        if (key == null) {
            return;
        }
        var entry = JeiMeCache.lookup(key, true);
        if (entry == null || entry.amount() < 0) {
            return;
        }
        var line = Component.translatable(STOCK, key.formatAmount(entry.amount(), AmountFormat.FULL))
            .withStyle(ChatFormatting.DARK_AQUA);
        if (entry.craftable()) {
            line.append("  ").append(Component.translatable(ORDER).withStyle(ChatFormatting.GREEN));
        }
        tooltip.add(line);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void mousePressed(ScreenEvent.MouseButtonPressed.Pre event) {
        if (
            event.getButton() != GLFW.GLFW_MOUSE_BUTTON_MIDDLE || JeiMeCache.isInactive() ||
                Internal.getClientToggleState().isEditModeEnabled()
        ) {
            return;
        }
        var player = Minecraft.getInstance().player;
        var runtime = SFTJeiPlugin.getRuntime();
        if (runtime == null || player == null || !player.containerMenu.getCarried().isEmpty()) {
            return;
        }
        var gui = runtime.getGuiRuntime();
        var hovered = gui.getIngredientListOverlay().getIngredientUnderMouse()
            .or(gui.getBookmarkOverlay()::getIngredientUnderMouse);
        if (hovered.isEmpty() && event.getScreen() instanceof RecipesGui recipes) {
            // A multiblock preview supplies a hover target but reserves middle-drag for its camera.
            hovered = recipes.getIngredientUnderMouse(event.getMouseX(), event.getMouseY())
                .filter(IClickableIngredientInternal::canClickToFocus)
                .findFirst()
                .map(IClickableIngredientInternal::getTypedIngredient);
        }
        if (hovered.isEmpty()) {
            return;
        }
        var key = JeiIngredients.key(hovered.get().getIngredient());
        if (key == null) {
            return;
        }
        var entry = JeiMeCache.lookup(key, true);
        if (entry != null && entry.craftable()) {
            SFTPacketHandler.sendToServer(new JeiNetwork.Order(player.containerMenu.containerId, key));
            event.setCanceled(true);
        }
    }
}
