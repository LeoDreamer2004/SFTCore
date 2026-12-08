package org.leodreamer.sftcore.integration.ae2.logic;

import org.leodreamer.sftcore.common.data.SFTItems;

import net.minecraft.core.component.DataComponentMap;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;

import appeng.api.crafting.PatternDetailsHelper;
import appeng.api.ids.AEComponents;
import appeng.api.inventories.InternalInventory;
import appeng.core.definitions.AEItems;
import appeng.core.localization.PlayerMessages;
import appeng.helpers.patternprovider.PatternProviderLogic;
import appeng.util.inv.PlayerInternalInventory;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;

/**
 * A proxy for {@link InternalInventory} which can be operated by Memory Card.
 * Uses AE2's exported pattern component so settings can be pasted into ordinary pattern providers.
 */
public record MemoryCardPatternInventoryProxy(InternalInventory inventory, Level level) {

    /**
     * From {@link appeng.helpers.patternprovider.PatternProviderLogic#exportSettings},
     * but without wildcard patterns.
     * <p>
     */
    public void exportSettings(DataComponentMap.Builder output) {
        if (inventory.isEmpty()) {
            return;
        }

        var items = new ArrayList<ItemStack>(inventory.size());
        for (int i = 0; i < inventory.size(); i++) {
            var stack = inventory.getStackInSlot(i);
            items.add(stack.is(SFTItems.WILDCARD_PATTERN.asItem()) ? ItemStack.EMPTY : stack.copy());
        }
        output.set(AEComponents.EXPORTED_PATTERNS, ItemContainerContents.fromItems(items));
    }

    /**
     * Totally same with {@link appeng.helpers.patternprovider.PatternProviderLogic#importSettings}.
     * Wildcard patterns don't support importing
     */
    public void importSettings(DataComponentMap input, @Nullable Player player) {
        var desiredPatterns = input.get(AEComponents.EXPORTED_PATTERNS);
        if (player != null && desiredPatterns != null && !player.level().isClientSide) {
            clearPatterns(player);

            // restore from blank patterns in the player inv
            var playerInv = player.getInventory();
            var blankPatternsAvailable = player.getAbilities().instabuild ? Integer.MAX_VALUE :
                playerInv.countItem(AEItems.BLANK_PATTERN.asItem());
            var blankPatternsUsed = 0;
            for (var desiredPattern : desiredPatterns.nonEmptyItems()) {
                var pattern = PatternDetailsHelper.decodePattern(desiredPattern, level);
                if (pattern == null) {
                    continue; // skip junk / broken recipes
                }

                // Keep track of how many blank patterns we need
                ++blankPatternsUsed;
                if (blankPatternsAvailable >= blankPatternsUsed) {
                    if (!inventory.addItems(pattern.getDefinition().toStack()).isEmpty()) {
                        // the inventory is full or for some other reasons
                        blankPatternsUsed--;
                    }
                }
            }

            if (blankPatternsUsed > 0 && !player.getAbilities().instabuild) {
                new PlayerInternalInventory(playerInv)
                    .removeItems(blankPatternsUsed, AEItems.BLANK_PATTERN.stack(), null);
            }
            if (blankPatternsUsed > blankPatternsAvailable) {
                player.sendSystemMessage(
                    PlayerMessages.MissingBlankPatterns.text(blankPatternsUsed - blankPatternsAvailable)
                );
            }
        }
    }

    /**
     * Totally same with "appeng.helpers.patternprovider.PatternProviderLogic.clearPatternInventory".
     * clear internal and give back the blank patterns
     */
    public void clearPatterns(Player player) {
        // just clear for creative mode players
        if (player.getAbilities().instabuild) {
            for (int i = 0; i < inventory.size(); i++) {
                inventory.setItemDirect(i, ItemStack.EMPTY);
            }
            return;
        }

        var playerInv = player.getInventory();

        // clear out any existing patterns and give them to the player
        var blankPatternCount = 0;
        for (int i = 0; i < inventory.size(); i++) {
            var pattern = inventory.getStackInSlot(i);
            if (
                pattern.is(AEItems.CRAFTING_PATTERN.asItem()) || pattern.is(AEItems.PROCESSING_PATTERN.asItem()) ||
                    pattern.is(AEItems.SMITHING_TABLE_PATTERN.asItem()) ||
                    pattern.is(AEItems.STONECUTTING_PATTERN.asItem()) || pattern.is(AEItems.BLANK_PATTERN.asItem())
            ) {
                blankPatternCount += pattern.getCount();
            } else {
                // wildcard patterns or something else
                playerInv.placeItemBackInInventory(pattern);
            }
            inventory.setItemDirect(i, ItemStack.EMPTY);
        }

        // place back the removed blank patterns all at once
        if (blankPatternCount > 0) {
            playerInv.placeItemBackInInventory(AEItems.BLANK_PATTERN.stack(blankPatternCount), false);
        }
    }
}
