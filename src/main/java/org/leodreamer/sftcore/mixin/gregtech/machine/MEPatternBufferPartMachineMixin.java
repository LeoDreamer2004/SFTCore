package org.leodreamer.sftcore.mixin.gregtech.machine;

import org.leodreamer.sftcore.api.feature.IMEPatternBufferCache;
import org.leodreamer.sftcore.api.recipe.cache.RecipeSearchCache;
import org.leodreamer.sftcore.integration.ae2.feature.HackyContainerGroupProxy;
import org.leodreamer.sftcore.integration.ae2.feature.IMemoryCardInteraction;
import org.leodreamer.sftcore.integration.ae2.feature.IPromptProvider;
import org.leodreamer.sftcore.integration.ae2.item.MemoryCardUtils;
import org.leodreamer.sftcore.integration.ae2.logic.MemoryCardPatternInventoryProxy;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.capability.recipe.*;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableItemStackHandler;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeHandlerGroupDistinctness;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeHandlerList;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.sync_system.annotations.SaveField;
import com.gregtechceu.gtceu.api.sync_system.annotations.SyncToClient;
import com.gregtechceu.gtceu.integration.ae2.machine.MEBusPartMachine;
import com.gregtechceu.gtceu.integration.ae2.machine.MEPatternBufferPartMachine;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import appeng.api.implementations.blockentities.PatternContainerGroup;
import appeng.api.inventories.InternalInventory;
import appeng.core.definitions.AEBlocks;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(value = MEPatternBufferPartMachine.class, remap = false)
public abstract class MEPatternBufferPartMachineMixin extends MEBusPartMachine
    implements IPromptProvider, IMemoryCardInteraction, IMEPatternBufferCache {

    // custom name now acts as the prompt, instead of the name shown in the pattern group!
    @Shadow
    private String customName;

    @Shadow
    @Final
    protected MEPatternBufferPartMachine.InternalSlot[] internalInventory;

    @Shadow
    @Final
    private InternalInventory internalPatternInventory;

    @Shadow
    public abstract NotifiableItemStackHandler getShareInventory();

    @Shadow
    public abstract com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableFluidTank getShareTank();

    @Unique
    private final GTRecipe[] sftcore$cachedRecipes = new GTRecipe[27];

    @Unique
    @SaveField
    private final String[] sftcore$cachedRecipeIds = sftcore$emptyCachedRecipeIds(); // SaveField does not support null

    @Unique
    @SyncToClient
    // 32-bit 0-1 mask
    private int sftcore$cachedRecipeMask = 0;

    @Unique
    private final RecipeHandlerList[] sftcore$cacheSlotHandlers = new RecipeHandlerList[27];

    @Unique
    private long sftcore$recipeGeneration = -1;

    public MEPatternBufferPartMachineMixin(BlockEntityCreationInfo info, IO io) {
        super(info, io, new NotifiableItemStackHandler(0, IO.NONE));
    }

    /* --- Prompt Support --- */

    @Override
    @Unique
    public String sftcore$getPrompt() {
        return customName;
    }

    @Override
    @Unique
    public void sftcore$setPrompt(String prompt) {
        customName = prompt;
    }

    @Redirect(
        method = "getTerminalGroup",
        at = @At(
            value = "INVOKE",
            target = "Ljava/lang/String;isEmpty()Z"
        )
    )
    private boolean sftcore$passCustomName(String instance) {
        return true;
    }

    @Inject(
        method = "getTerminalGroup",
        at = @At("RETURN"),
        cancellable = true
    )
    private void sftcore$recordThePosition(CallbackInfoReturnable<PatternContainerGroup> cir) {
        if (!isFormed()) {
            return;
        }
        var pos = getControllers().first().getBlockPos();
        var group = cir.getReturnValue();
        group = HackyContainerGroupProxy.of(group).setBlockPos(pos)
            .recordPartFrom(Component.translatable(getDefinition().getDescriptionId()))
            .get();
        cir.setReturnValue(group);
    }

    /* --- memory card integration --- */

    @Override
    public String sftcore$memoryId() {
        // cheat the memory card, as if this is a pattern provider block to export self settings to pattern providers
        return AEBlocks.PATTERN_PROVIDER.block().getDescriptionId();
    }

    @Unique
    @Override
    public void sftcore$exportSettings(DataComponentMap.Builder output, @Nullable Player player) {
        new MemoryCardPatternInventoryProxy(internalPatternInventory, getLevel()).exportSettings(output);

        if (player == null) {

            return;

        }
        if (MemoryCardUtils.isCutting(player) != MemoryCardUtils.CuttingResult.NOT) {
            new MemoryCardPatternInventoryProxy(internalPatternInventory, getLevel()).clearPatterns(player);
            MemoryCardUtils.sendCutInfo(player);
        }
    }

    @Unique
    @Override
    public void sftcore$importSettings(DataComponentMap input, @Nullable Player player) {
        new MemoryCardPatternInventoryProxy(internalPatternInventory, getLevel()).importSettings(input, player);
    }

    /* --- cache optimization --- */

    @Inject(method = "onLoad", at = @At("TAIL"))
    private void sftcore$loadCachedRecipes(CallbackInfo ci) {
        sftcore$refreshCachedRecipes();
    }

    @Unique
    private void sftcore$refreshCachedRecipes() {
        if (isRemote()) {
            return;
        }

        sftcore$recipeGeneration = RecipeSearchCache.generation();
        sftcore$cachedRecipeMask = 0;

        for (int slot = 0; slot < sftcore$cachedRecipeIds.length; slot++) {
            var recipeId = sftcore$cachedRecipeIds[slot];
            if (recipeId == null || recipeId.isEmpty()) {
                sftcore$cachedRecipes[slot] = null;
                sftcore$cachedRecipeIds[slot] = "";
                continue;
            }

            var id = ResourceLocation.tryParse(recipeId);
            var recipe = id == null ? null : getLevel().getRecipeManager().byKey(id).orElse(null);
            if (recipe != null && recipe.value() instanceof GTRecipe gtRecipe) {
                sftcore$cachedRecipes[slot] = gtRecipe;
                sftcore$cachedRecipeMask |= 1 << slot;
            } else {
                sftcore$cachedRecipes[slot] = null;
                sftcore$cachedRecipeIds[slot] = "";
            }
        }

        sftcore$syncCachedRecipeMask();
    }

    @Inject(method = "onPatternChange", at = @At("HEAD"))
    private void sftcore$clearCacheOnPatternChange(int index, CallbackInfo ci) {
        // Worker slots share the entire pattern pool; their indices are not pattern-slot indices.
        sftcore$clearAllCachedRecipes();
    }

    @Override
    public int sftcore$getSlotCount() {
        return internalInventory.length;
    }

    @Override
    public boolean sftcore$hasInternalContent(int slot) {
        if (slot < 0 || slot >= internalInventory.length) {
            return false;
        }

        var internalSlot = internalInventory[slot];
        return !internalSlot.isItemEmpty() || !internalSlot.isFluidEmpty();
    }

    @Override
    public @Nullable GTRecipe sftcore$getCachedRecipe(int slot) {
        if (slot < 0 || slot >= sftcore$cachedRecipes.length) {
            return null;
        }

        if (sftcore$recipeGeneration != RecipeSearchCache.generation()) {
            sftcore$refreshCachedRecipes();
        }
        return sftcore$cachedRecipes[slot];
    }

    @Override
    public void sftcore$setCachedRecipe(int slot, GTRecipe recipe) {
        if (slot < 0 || slot >= sftcore$cachedRecipes.length) {
            return;
        }

        if (sftcore$cachedRecipes[slot] == recipe) {
            return;
        }
        sftcore$cachedRecipes[slot] = recipe;
        sftcore$cachedRecipeIds[slot] = recipe.getId().toString();

        int oldMask = sftcore$cachedRecipeMask;
        sftcore$cachedRecipeMask |= 1 << slot;

        if (oldMask != sftcore$cachedRecipeMask) {
            sftcore$syncCachedRecipeMask();
        }
        setChanged();
    }

    @Override
    public void sftcore$clearCachedRecipe(int slot) {
        if (slot < 0 || slot >= sftcore$cachedRecipes.length) {
            return;
        }

        sftcore$cachedRecipes[slot] = null;
        sftcore$cachedRecipeIds[slot] = "";

        int oldMask = sftcore$cachedRecipeMask;
        sftcore$cachedRecipeMask &= ~(1 << slot);

        if (oldMask != sftcore$cachedRecipeMask) {
            sftcore$syncCachedRecipeMask();
        }
        setChanged();
    }

    @Override
    public @Nullable RecipeHandlerList sftcore$getSlotHandler(int slot) {
        if (slot < 0 || slot >= sftcore$getSlotCount()) {
            return null;
        }

        var handler = sftcore$cacheSlotHandlers[slot];
        if (handler == null) {
            handler = new CacheSlotRecipeHandlerList(internalInventory[slot]);
            sftcore$cacheSlotHandlers[slot] = handler;
        }

        return handler;
    }

    @Unique
    private void sftcore$syncCachedRecipeMask() {
        getSyncDataHolder().markClientSyncFieldDirty("sftcore$cachedRecipeMask");
    }

    @Unique
    private void sftcore$clearAllCachedRecipes() {
        Arrays.fill(sftcore$cachedRecipes, null);
        Arrays.fill(sftcore$cachedRecipeIds, "");

        int oldMask = sftcore$cachedRecipeMask;
        sftcore$cachedRecipeMask = 0;
        if (oldMask != 0) {
            sftcore$syncCachedRecipeMask();
        }
        setChanged();
    }

    @Unique
    private static String[] sftcore$emptyCachedRecipeIds() {
        var ids = new String[27];
        Arrays.fill(ids, "");
        return ids;
    }

    @Unique
    private class CacheSlotRecipeHandlerList extends RecipeHandlerList {

        CacheSlotRecipeHandlerList(MEPatternBufferPartMachine.InternalSlot slot) {
            super(IO.IN);
            addHandlers(
                getCircuitSlot(),
                getShareInventory(),
                getShareTank(),
                new SlotItemRecipeHandler(slot),
                new SlotFluidRecipeHandler(slot)
            );
            setGroup(RecipeHandlerGroupDistinctness.BUS_DISTINCT);
        }

        @Override
        public boolean isDistinct() {
            return true;
        }

        @Override
        public void setDistinct(boolean ignored, boolean notify) {}
    }

    @Unique
    private record SlotItemRecipeHandler(
        MEPatternBufferPartMachine.InternalSlot slot
    ) implements IRecipeHandler<SizedIngredient> {

        @Override
        public List<SizedIngredient> handleRecipeInner(
            IO io, @Nullable GTRecipe recipe, List<SizedIngredient> left, boolean simulate
        ) {
            if (io != IO.IN || slot.isItemEmpty()) {
                return left;
            }
            return slot.handleItemInternal(left, simulate);
        }

        @Override
        public List<Object> getContents() {
            return new ArrayList<>(slot.getItems());
        }

        @Override
        public double getTotalContentAmount() {
            return slot.getItems().stream().mapToLong(ItemStack::getCount).sum();
        }

        @Override
        public RecipeCapability<SizedIngredient> getCapability() {
            return ItemRecipeCapability.CAP;
        }

        @Override
        public boolean isDistinct() {
            return true;
        }

        @Override
        public int getPriority() {
            return IFilteredHandler.HIGH;
        }
    }

    @Unique
    private record SlotFluidRecipeHandler(
        MEPatternBufferPartMachine.InternalSlot slot
    ) implements IRecipeHandler<SizedFluidIngredient> {

        @Override
        public List<SizedFluidIngredient> handleRecipeInner(
            IO io,
            @Nullable GTRecipe recipe,
            List<SizedFluidIngredient> left,
            boolean simulate
        ) {
            if (io != IO.IN || slot.isFluidEmpty()) {
                return left;
            }
            return slot.handleFluidInternal(left, simulate);
        }

        @Override
        public List<Object> getContents() {
            return new ArrayList<>(slot.getFluids());
        }

        @Override
        public double getTotalContentAmount() {
            return slot.getFluids().stream().mapToLong(FluidStack::getAmount).sum();
        }

        @Override
        public RecipeCapability<SizedFluidIngredient> getCapability() {
            return FluidRecipeCapability.CAP;
        }

        @Override
        public boolean isDistinct() {
            return true;
        }

        @Override
        public int getPriority() {
            return IFilteredHandler.HIGH;
        }
    }
}
