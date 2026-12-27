package org.leodreamer.sftcore.integration.jei;

import org.leodreamer.sftcore.common.data.SFTItems;
import org.leodreamer.sftcore.common.item.cepattern.CEPatternUIProvider;
import org.leodreamer.sftcore.common.item.cepattern.CERecipeStep;
import org.leodreamer.sftcore.common.item.wildcard.WildcardPatternData;
import org.leodreamer.sftcore.common.item.wildcard.WildcardPatternUIProvider;
import org.leodreamer.sftcore.integration.ae2.gui.MEInputConfigSync;

import com.gregtechceu.gtceu.api.recipe.GTRecipe;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.crafting.RecipeHolder;

import brachy.modularui.factory.PlayerInventoryGuiData;
import brachy.modularui.screen.ModularContainerMenu;
import brachy.modularui.widget.WidgetTree;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.transfer.IRecipeTransferError;
import mezz.jei.api.recipe.transfer.IRecipeTransferHandlerHelper;
import mezz.jei.api.recipe.transfer.IUniversalRecipeTransferHandler;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class ModularTransferHandler implements IUniversalRecipeTransferHandler<ModularContainerMenu> {

    private final IRecipeTransferHandlerHelper helper;

    public ModularTransferHandler(IRecipeTransferHandlerHelper helper) {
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
        if (!menu.isInitialized() || menu.isClientOnly()) {
            return helper.createInternalError();
        }
        var syncManager = menu.getSyncManager().getMainPSM();
        var input = MEInputConfigSync.find(syncManager);
        var value = recipe instanceof RecipeHolder<?> holder ? holder.value() : recipe;
        if (input != null) {
            return MEInputTransfer.transfer(input, value, slots, maxTransfer, doTransfer, helper);
        }
        if (!(menu.getGuiData() instanceof PlayerInventoryGuiData<?> data)) {
            return helper.createInternalError();
        }
        if (
            data.getUsedItemStack().is(SFTItems.CREATE_ENCAPSULATION_PATTERN.asItem()) &&
                CEPatternUIProvider.PANEL_NAME.equals(syncManager.getPanelName()) &&
                recipe instanceof RecipeHolder<?> holder &&
                CERecipeStep.fromRecipe(holder, player.registryAccess()).isPresent()
        ) {
            if (doTransfer) {
                syncManager.callSyncedAction(
                    CEPatternUIProvider.ADD_RECIPE_ACTION, buf -> buf.writeResourceLocation(holder.id())
                );
            }
            return null;
        }
        if (
            !data.getUsedItemStack().is(SFTItems.WILDCARD_PATTERN.asItem()) ||
                !WildcardPatternUIProvider.PANEL_NAME.equals(syncManager.getPanelName()) ||
                !menu.isScreenInitialized()
        ) {
            return helper.createInternalError();
        }
        var editor = WidgetTree.findFirstWithNameNullable(
            menu.getScreen().getMainPanel(), WildcardPatternUIProvider.EDITOR_NAME
        );
        if (editor == null || !editor.areAncestorsEnabled() || !(value instanceof GTRecipe gtRecipe)) {
            return helper.createInternalError();
        }
        var transferred = WildcardPatternData.fromRecipe(gtRecipe);
        if (transferred == null) {
            return helper.createInternalError();
        }
        if (doTransfer) {
            syncManager.callSyncedAction(
                WildcardPatternUIProvider.TRANSFER_ACTION,
                buffer -> WildcardPatternData.STREAM_CODEC.encode(buffer, transferred)
            );
        }
        return null;
    }
}
