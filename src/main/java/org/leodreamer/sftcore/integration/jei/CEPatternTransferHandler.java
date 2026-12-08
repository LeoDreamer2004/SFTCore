package org.leodreamer.sftcore.integration.jei;

import org.leodreamer.sftcore.common.data.SFTItems;
import org.leodreamer.sftcore.common.item.cepattern.CEPatternUIProvider;
import org.leodreamer.sftcore.common.item.cepattern.CERecipeStep;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.crafting.RecipeHolder;

import brachy.modularui.factory.PlayerInventoryGuiData;
import brachy.modularui.screen.ModularContainerMenu;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.transfer.IRecipeTransferError;
import mezz.jei.api.recipe.transfer.IRecipeTransferHandlerHelper;
import mezz.jei.api.recipe.transfer.IUniversalRecipeTransferHandler;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public class CEPatternTransferHandler implements IUniversalRecipeTransferHandler<ModularContainerMenu> {

    private final IRecipeTransferHandlerHelper helper;

    public CEPatternTransferHandler(IRecipeTransferHandlerHelper helper) {
        this.helper = helper;
    }

    @Override
    public Class<ModularContainerMenu> getContainerClass() {
        return ModularContainerMenu.class;
    }

    @Override
    public Optional<MenuType<ModularContainerMenu>> getMenuType() {
        return Optional.empty();
    }

    @Override
    public @Nullable IRecipeTransferError transferRecipe(
        ModularContainerMenu menu, Object recipe, IRecipeSlotsView slots,
        Player player, boolean maxTransfer, boolean doTransfer
    ) {
        if (
            !menu.isInitialized() || !(menu.getGuiData() instanceof PlayerInventoryGuiData<?> data) ||
                !data.getUsedItemStack().is(SFTItems.CREATE_ENCAPSULATION_PATTERN.asItem()) ||
                !CEPatternUIProvider.PANEL_NAME.equals(menu.getSyncManager().getMainPSM().getPanelName()) ||
                !(recipe instanceof RecipeHolder<?> holder) ||
                CERecipeStep.fromRecipe(holder, player.registryAccess()).isEmpty()
        ) {
            return helper.createInternalError();
        }
        if (doTransfer) {
            menu.getSyncManager().getMainPSM().callSyncedAction(
                CEPatternUIProvider.ADD_RECIPE_ACTION, buf -> buf.writeResourceLocation(holder.id())
            );
        }
        return null;
    }
}
