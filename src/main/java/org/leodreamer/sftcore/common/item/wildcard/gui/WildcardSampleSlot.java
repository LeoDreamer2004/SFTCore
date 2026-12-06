package org.leodreamer.sftcore.common.item.wildcard.gui;

import com.gregtechceu.gtceu.common.mui.GTGuiTextures;

import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;

import brachy.modularui.api.ITheme;
import brachy.modularui.api.value.ISyncOrValue;
import brachy.modularui.api.widget.Interactable;
import brachy.modularui.drawable.GuiDraw;
import brachy.modularui.integration.recipeviewer.entry.item.ItemStackList;
import brachy.modularui.integration.recipeviewer.handlers.GhostIngredientSlot;
import brachy.modularui.integration.recipeviewer.handlers.IngredientProvider;
import brachy.modularui.screen.viewport.ModularGuiContext;
import brachy.modularui.theme.SlotTheme;
import brachy.modularui.theme.WidgetThemeEntry;
import brachy.modularui.widget.Widget;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class WildcardSampleSlot extends Widget<WildcardSampleSlot>
    implements Interactable, GhostIngredientSlot<ItemStack>, IngredientProvider<ItemStack> {

    private WildcardSampleSyncValue value;

    public WildcardSampleSlot(WildcardSampleSyncValue value) {
        size(18).background(GTGuiTextures.SLOT);
        setSyncOrValue(value);
        tooltip().autoUpdate(true);
        tooltipBuilder(tooltip -> {
            var stack = this.value.getValue();
            if (!stack.isEmpty()) tooltip.addLine(stack.getHoverName());
        });
    }

    @Override
    public void onInit() {
        super.onInit();
        getContext().getRecipeViewerSettings().addGhostIngredientSlot(this);
    }

    @Override
    public void dispose() {
        if (isValid()) getContext().getRecipeViewerSettings().removeGhostIngredientSlot(this);
        super.dispose();
    }

    @Override
    public boolean isValidSyncOrValue(@NotNull ISyncOrValue syncOrValue) {
        return syncOrValue instanceof WildcardSampleSyncValue;
    }

    @Override
    protected void setSyncOrValue(@NotNull ISyncOrValue syncOrValue) {
        super.setSyncOrValue(syncOrValue);
        value = syncOrValue.castOrThrow(WildcardSampleSyncValue.class);
    }

    @Override
    public @NotNull WildcardSampleSyncValue getSyncHandler() {
        return value;
    }

    @Override
    protected WidgetThemeEntry<?> getWidgetThemeEntryInternal(ITheme theme) {
        return theme.getItemSlotThemeEntry();
    }

    @Override
    public void draw(ModularGuiContext context, WidgetThemeEntry<?> widgetTheme) {
        var stack = value.getValue();
        if (!stack.isEmpty()) {
            Lighting.setupFor3DItems();
            context.getGraphics().renderItem(stack, 1, 1);
        }
    }

    @Override
    public void drawOverlay(ModularGuiContext context, WidgetThemeEntry<?> widgetTheme) {
        super.drawOverlay(context, widgetTheme);
        if (isHovering()) {
            var theme = getWidgetThemeEntry(getTheme(), SlotTheme.class).theme();
            RenderSystem.colorMask(true, true, true, false);
            GuiDraw.drawRect(context.getGraphics(), 1, 1, 16, 16, theme.getSlotHoverColor());
            RenderSystem.colorMask(true, true, true, true);
        }
    }

    @Override
    public @NotNull Result onMousePressed(int button) {
        var player = Minecraft.getInstance().player;
        if (player == null || (button != 0 && button != 1)) return Result.IGNORE;
        setGhostIngredient(button == 1 ? ItemStack.EMPTY : player.containerMenu.getCarried());
        return Result.SUCCESS;
    }

    @Override
    public boolean onMouseReleased(int button) {
        return button == 0 || button == 1;
    }

    @Override
    public void setGhostIngredient(ItemStack ingredient) {
        value.setValue(ingredient, true, true);
    }

    @Override
    public @Nullable ItemStack castGhostIngredientIfValid(Object ingredient) {
        return isValid() && areAncestorsEnabled() && ingredient instanceof ItemStack stack ? stack : null;
    }

    @Override
    public Class<ItemStack> ingredientClass() {
        return ItemStack.class;
    }

    @Override
    public ItemStackList getIngredients() {
        return ItemStackList.of(value.getValue());
    }
}
