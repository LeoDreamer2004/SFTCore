package org.leodreamer.sftcore.mixin.gregtech.machine;

import org.leodreamer.sftcore.api.feature.IMEPatternBufferCache;
import org.leodreamer.sftcore.api.recipe.cache.PatternRecipeCache;
import org.leodreamer.sftcore.common.data.lang.MixinTooltips;
import org.leodreamer.sftcore.common.machine.simple.me.PatternBufferCatalysts;
import org.leodreamer.sftcore.common.machine.simple.me.PatternBufferSlotHandler;
import org.leodreamer.sftcore.integration.ae2.feature.IMemoryCardInteraction;
import org.leodreamer.sftcore.integration.ae2.feature.IPromptProvider;
import org.leodreamer.sftcore.integration.ae2.item.MemoryCardUtils;
import org.leodreamer.sftcore.integration.ae2.logic.GTMachineTarget;
import org.leodreamer.sftcore.integration.ae2.logic.MemoryCardPatternInventoryProxy;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.capability.recipe.*;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableItemStackHandler;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeHandlerList;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.sync_system.annotations.SaveField;
import com.gregtechceu.gtceu.integration.ae2.machine.MEBusPartMachine;
import com.gregtechceu.gtceu.integration.ae2.machine.MEPatternBufferPartMachine;

import net.minecraft.ChatFormatting;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import appeng.api.crafting.IPatternDetails;
import appeng.api.implementations.blockentities.PatternContainerGroup;
import appeng.api.inventories.InternalInventory;
import appeng.api.stacks.KeyCounter;
import appeng.core.definitions.AEBlocks;
import brachy.modularui.value.sync.IntSyncValue;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widgets.layout.Grid;
import brachy.modularui.widgets.slot.ItemSlot;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import org.apache.commons.lang3.ArrayUtils;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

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
    @Final
    private @Nullable IPatternDetails[] patternSlotDetails;

    @Shadow
    @Final
    private List<?> workers;

    @Shadow
    @Final
    protected static int MAX_PATTERN_COUNT;

    @Shadow
    public abstract NotifiableItemStackHandler getShareInventory();

    @Shadow
    public abstract com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableFluidTank getShareTank();

    @Unique
    @SaveField
    private final PatternRecipeCache sftcore$recipeCache = new PatternRecipeCache();

    // A newly submitted batch can be waiting for ingredients while the previous recipe is still cached.
    // GT's save system replaces the entire array via VarHandle when loading a world.
    @Unique
    @SaveField
    @SuppressWarnings("FieldMayBeFinal")
    private int[] sftcore$batchPatterns = new int[MAX_PATTERN_COUNT];

    @Unique
    private final RecipeHandlerList[] sftcore$cacheSlotHandlers = new RecipeHandlerList[MAX_PATTERN_COUNT];

    public MEPatternBufferPartMachineMixin(BlockEntityCreationInfo info, IO io) {
        super(info, io, new NotifiableItemStackHandler(0, IO.NONE));
    }

    @Override
    protected boolean shouldSubscribe() {
        return false;
    }

    @Override
    protected void updateInventorySubscription(Direction newFacing) {
        // ItemBusPartMachine calls this overload on rotation, bypassing the ME bus subscription check.
        updateInventorySubscription();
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

    /**
     * @author LeoDreamer
     * @reason Share terminal presentation with wildcard buffers and reserve the custom name for the prompt.
     */
    @Overwrite
    public PatternContainerGroup getTerminalGroup() {
        return GTMachineTarget.of(this).terminalGroup();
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
        var proxy = new MemoryCardPatternInventoryProxy(internalPatternInventory);
        proxy.exportSettings(output);
        if (player != null && MemoryCardUtils.isCutting(player) != MemoryCardUtils.CuttingResult.NOT) {
            proxy.clearPatterns(player);
            MemoryCardUtils.sendCutInfo(player);
        }
    }

    @Unique
    @Override
    public void sftcore$importSettings(DataComponentMap input, @Nullable Player player) {
        new MemoryCardPatternInventoryProxy(internalPatternInventory).importSettings(input, player, getLevel());
    }

    /* --- cache optimization --- */

    @WrapOperation(
        method = "pushPattern",
        at = @At(
            value = "INVOKE",
            target = "Lcom/gregtechceu/gtceu/integration/ae2/machine/MEPatternBufferPartMachine$InternalSlot;pushPattern(Lappeng/api/crafting/IPatternDetails;[Lappeng/api/stacks/KeyCounter;)V"
        )
    )
    private void sftcore$trackBatch(
        MEPatternBufferPartMachine.InternalSlot worker, IPatternDetails patternDetails,
        KeyCounter[] inputHolder, Operation<Void> original
    ) {
        int slot = ArrayUtils.indexOf(internalInventory, worker);
        int patterns = 0;
        for (int i = 0; i < patternSlotDetails.length; i++) {
            if (patternDetails.equals(patternSlotDetails[i])) {
                patterns |= 1 << i;
            }
        }
        sftcore$batchPatterns[slot] = patterns;
        original.call(worker, patternDetails, inputHolder);
    }

    @Unique
    private int sftcore$cachedPatterns() {
        if (isRemote()) {
            return 0;
        }
        int installed = 0;
        for (int i = 0; i < patternSlotDetails.length; i++) {
            if (patternSlotDetails[i] != null) {
                installed |= 1 << i;
            }
        }
        return sftcore$recipeCache.cachedPatterns(getLevel().getRecipeManager(), workers.size(), installed);
    }

    @ModifyArg(
        method = "buildMainUI",
        at = @At(
            value = "INVOKE",
            target = "Lbrachy/modularui/widgets/layout/Grid;gridOfSizeWidth(IILbrachy/modularui/widgets/layout/Grid$GridPosMapper;)Lbrachy/modularui/widgets/layout/Grid;"
        ),
        index = 2
    )
    private Grid.GridPosMapper<ItemSlot> sftcore$showCachedPatterns(
        Grid.GridPosMapper<ItemSlot> original, @Local(argsOnly = true) PanelSyncManager syncManager
    ) {
        var cached = new IntSyncValue(this::sftcore$cachedPatterns);
        syncManager.syncValue("sftcore_cached_patterns", cached);
        return (x, y, index) -> {
            var slot = original.apply(x, y, index);
            if (slot != null) {
                slot.itemTooltip().tooltipBuilder(tooltip -> {
                    if ((cached.getIntValue() & (1 << index)) != 0) {
                        tooltip.addLine(
                            Component.translatable(MixinTooltips.PATTERN_CACHED).withStyle(ChatFormatting.GREEN)
                        );
                    }
                });
            }
            return slot;
        };
    }

    @Inject(method = "onLoad", at = @At("TAIL"))
    private void sftcore$loadCachedRecipes(CallbackInfo ci) {
        if (!isRemote()) {
            sftcore$recipeCache.restore(getLevel().getRecipeManager(), internalInventory.length);
        }
    }

    @WrapMethod(method = "onPatternChange")
    private void sftcore$clearCacheOnPatternChange(int index, Operation<Void> original) {
        var oldPattern = patternSlotDetails[index];
        original.call(index);
        // ModularUI also reports occupied slots during initial sync.
        if (Objects.equals(oldPattern, patternSlotDetails[index])) {
            return;
        }
        // Worker slots share the entire pattern pool; their indices are not pattern-slot indices.
        sftcore$recipeCache.clear(internalInventory.length);
        setChanged();
    }

    @Override
    public int sftcore$getSlotCount() {
        return internalInventory.length;
    }

    @Override
    public boolean sftcore$isSlotEmpty(int slot) {
        if (slot < 0 || slot >= internalInventory.length) {
            return true;
        }

        var internalSlot = internalInventory[slot];
        return internalSlot.isItemEmpty() && internalSlot.isFluidEmpty();
    }

    @Override
    public @Nullable GTRecipe sftcore$getCachedRecipe(int slot) {
        return sftcore$recipeCache.get(slot, getLevel().getRecipeManager());
    }

    @Override
    public void sftcore$setCachedRecipe(int slot, GTRecipe recipe) {
        if (sftcore$recipeCache.put(slot, recipe, sftcore$batchPatterns[slot])) {
            setChanged();
        }
    }

    @Override
    public @Nullable RecipeHandlerList sftcore$getSlotHandler(int slot) {
        if (slot < 0 || slot >= sftcore$getSlotCount()) {
            return null;
        }

        var handler = sftcore$cacheSlotHandlers[slot];
        if (handler == null) {
            var worker = internalInventory[slot];
            handler = new PatternBufferSlotHandler(
                ((PatternBufferCatalysts.Slot) worker).sftcore$getCatalysts(),
                getCircuitSlot(), getShareInventory(), getShareTank(),
                new SlotItemRecipeHandler(worker), new SlotFluidRecipeHandler(worker)
            );
            sftcore$cacheSlotHandlers[slot] = handler;
        }

        return handler;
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
