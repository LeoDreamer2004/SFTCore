package org.leodreamer.sftcore.integration.ae2.gui;

import com.gregtechceu.gtceu.integration.ae2.gui.AEGuiHelper;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;

import appeng.api.stacks.AEFluidKey;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import brachy.modularui.api.ITheme;
import brachy.modularui.api.drawable.IDrawable;
import brachy.modularui.api.widget.Interactable;
import brachy.modularui.integration.recipeviewer.entry.EntryList;
import brachy.modularui.integration.recipeviewer.handlers.GhostIngredientSlot;
import brachy.modularui.integration.recipeviewer.handlers.IngredientProvider;
import brachy.modularui.screen.RichTooltip;
import brachy.modularui.screen.viewport.ModularGuiContext;
import brachy.modularui.theme.WidgetThemeEntry;
import brachy.modularui.widget.Widget;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class AEIngredientSlot extends Widget<AEIngredientSlot>
    implements Interactable, GhostIngredientSlot<Object>, IngredientProvider<Object> {

    private final Supplier<@Nullable AEKey> sample;
    private final @Nullable Consumer<@Nullable GenericStack> onSelect;

    public AEIngredientSlot(Supplier<@Nullable AEKey> sample, @Nullable Consumer<@Nullable GenericStack> onSelect) {
        this.sample = sample;
        this.onSelect = onSelect;
        size(18).background(IDrawable.EMPTY).disableHoverBackground();
        tooltip().autoUpdate(true);
        tooltipBuilder(this::describe);
    }

    protected void describe(RichTooltip tooltip) {
        var stack = sample.get();
        if (stack != null) {
            tooltip.addLine(stack.getDisplayName());
        }
    }

    @Override
    public void onInit() {
        super.onInit();
        if (onSelect != null) {
            getContext().getRecipeViewerSettings().addGhostIngredientSlot(this);
        }
    }

    @Override
    public void dispose() {
        if (isValid() && onSelect != null) {
            getContext().getRecipeViewerSettings().removeGhostIngredientSlot(this);
        }
        super.dispose();
    }

    @Override
    protected WidgetThemeEntry<?> getWidgetThemeEntryInternal(ITheme theme) {
        return theme.getItemSlotThemeEntry();
    }

    protected void drawSlotBackground(ModularGuiContext context, WidgetThemeEntry<?> widgetTheme) {
        AEMuiStyle.SLOT.draw(context, 0, 0, 18, 18, widgetTheme.theme());
    }

    @Override
    public void draw(ModularGuiContext context, WidgetThemeEntry<?> widgetTheme) {
        drawSlotBackground(context, widgetTheme);
        var stack = sample.get();
        if (stack instanceof AEItemKey item) {
            context.getGraphics().renderItem(item.toStack(), 1, 1);
        } else if (stack instanceof AEFluidKey fluid) {
            AEGuiHelper.drawFluid(context.getGraphics(), fluid.toStack(1), 1, 1, 16, 16);
        } else if (stack != null) {
            context.getGraphics().renderItem(GenericStack.wrapInItemStack(new GenericStack(stack, 1)), 1, 1);
        }
    }

    @Override
    public void drawForeground(ModularGuiContext context) {
        if (isHovering()) {
            AEGuiHelper.drawSelectionOverlay(context.getGraphics(), 1, 1, 16, 16);
        }
        super.drawForeground(context);
    }

    @Override
    public Result onMousePressed(int button) {
        var player = Minecraft.getInstance().player;
        if (player == null || onSelect == null || (button != 0 && button != 1)) {
            return Result.IGNORE;
        }
        setGhostIngredient(button == 1 ? ItemStack.EMPTY : player.containerMenu.getCarried());
        return Result.SUCCESS;
    }

    @Override
    public boolean onMouseReleased(int button) {
        return button == 0 || button == 1;
    }

    @Override
    public void setGhostIngredient(Object ingredient) {
        if (onSelect == null) {
            return;
        }
        if (ingredient instanceof ItemStack item) {
            onSelect.accept(GenericStack.fromItemStack(item));
        } else if (ingredient instanceof FluidStack fluid) {
            onSelect.accept(GenericStack.fromFluidStack(fluid));
        }
    }

    @Override
    public @Nullable Object castGhostIngredientIfValid(Object ingredient) {
        if (onSelect == null || !isValid() || !areAncestorsEnabled()) {
            return null;
        }
        return switch (ingredient) {
            case ItemStack item when !item.isEmpty() -> item;
            case FluidStack fluid when !fluid.isEmpty() -> fluid;
            default -> null;
        };
    }

    @Override
    public Class<Object> ingredientClass() {
        return Object.class;
    }

    @Override
    public EntryList<Object> getIngredients() {
        return new Ingredients(switch (sample.get()) {
            case AEItemKey item -> item.toStack();
            case AEFluidKey fluid -> fluid.toStack(1);
            case null, default -> null;
        });
    }

    // MUI registers ghost slots in a list; removal must identify this widget, not compare its appearance.
    @Override
    public boolean equals(@Nullable Object object) {
        return this == object;
    }

    @Override
    public int hashCode() {
        return System.identityHashCode(this);
    }

    private record Ingredients(@Nullable Object ingredient) implements EntryList<Object> {

        @Override
        public List<Object> getStacks() {
            return ingredient == null ? List.of() : List.of(ingredient);
        }

        @Override
        public boolean isEmpty() {
            return ingredient == null;
        }

        @Override
        public Class<Object> getType() {
            return Object.class;
        }
    }
}
