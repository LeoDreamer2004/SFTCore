package org.leodreamer.sftcore.common.machine.multiblock.part;

import org.leodreamer.sftcore.api.feature.IMEPatternBufferCache;
import org.leodreamer.sftcore.api.recipe.cache.PatternRecipeCache;
import org.leodreamer.sftcore.common.item.wildcard.WildcardPatternDecoder;
import org.leodreamer.sftcore.common.item.wildcard.WildcardPatternLogic;
import org.leodreamer.sftcore.common.machine.trait.PatternBufferInventory;
import org.leodreamer.sftcore.common.machine.trait.PatternBufferInventory.PatternSlot;
import org.leodreamer.sftcore.integration.ae2.logic.GTMachineTarget;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.capability.recipe.*;
import com.gregtechceu.gtceu.api.machine.TickableSubscription;
import com.gregtechceu.gtceu.api.machine.feature.IDataStickInteractable;
import com.gregtechceu.gtceu.api.machine.mui.MachineUIPanelBuilder;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableFluidTank;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableItemStackHandler;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableRecipeHandlerTrait;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeHandlerGroupDistinctness;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeHandlerList;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.sync_system.annotations.SaveField;
import com.gregtechceu.gtceu.api.sync_system.annotations.SyncToClient;
import com.gregtechceu.gtceu.api.transfer.item.CustomItemStackHandler;
import com.gregtechceu.gtceu.common.data.item.GTDataComponents;
import com.gregtechceu.gtceu.common.mui.GTGuiTextures;
import com.gregtechceu.gtceu.common.mui.GTMuiMachineUtil;
import com.gregtechceu.gtceu.common.mui.widgets.PopupPanel;
import com.gregtechceu.gtceu.integration.ae2.machine.MEBusPartMachine;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import appeng.api.crafting.IPatternDetails;
import appeng.api.implementations.blockentities.PatternContainerGroup;
import appeng.api.inventories.InternalInventory;
import appeng.api.networking.IGrid;
import appeng.api.networking.IGridNodeListener;
import appeng.api.networking.crafting.ICraftingProvider;
import appeng.api.stacks.*;
import appeng.api.storage.StorageHelper;
import appeng.helpers.patternprovider.PatternContainer;
import brachy.modularui.api.drawable.Text;
import brachy.modularui.drawable.DynamicDrawable;
import brachy.modularui.drawable.ItemDrawable;
import brachy.modularui.factory.PosGuiData;
import brachy.modularui.screen.RichTooltip;
import brachy.modularui.screen.UISettings;
import brachy.modularui.value.sync.BooleanSyncValue;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.value.sync.SyncHandlers;
import brachy.modularui.widget.ParentWidget;
import brachy.modularui.widgets.ButtonWidget;
import brachy.modularui.widgets.layout.Flow;
import brachy.modularui.widgets.layout.Grid;
import brachy.modularui.widgets.slot.ItemSlot;
import brachy.modularui.widgets.slot.SlotGroup;
import com.mojang.blaze3d.platform.InputConstants;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import lombok.Getter;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

import javax.annotation.ParametersAreNonnullByDefault;

/**
 * Wildcard version for {@link com.gregtechceu.gtceu.integration.ae2.machine.MEPatternBufferPartMachine},
 * as mixin the pattern buffer with wildcard pattern is too tricky and hard to maintain and optimize
 */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class WildcardMEPatternBufferPartMachine extends MEBusPartMachine
    implements ICraftingProvider, PatternContainer, IDataStickInteractable, IMEPatternBufferCache {

    private final InternalInventory internalPatternInventory = new InternalInventory() {

        @Override
        public int size() {
            return 1;
        }

        @Override
        public ItemStack getStackInSlot(int slotIndex) {
            return patternInventory.getStackInSlot(slotIndex);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return patternInventory.isItemValid(slot, stack);
        }

        @Override
        public void setItemDirect(int slotIndex, ItemStack stack) {
            patternInventory.setStackInSlot(slotIndex, stack);
            patternInventory.onContentsChanged(slotIndex);
            onPatternChange(slotIndex);
        }
    };

    @Getter
    @SaveField
    @SyncToClient
    private final CustomItemStackHandler patternInventory = new CustomItemStackHandler(1);

    @Getter
    @SaveField
    protected final NotifiableItemStackHandler shareInventory;

    @Getter
    @SaveField
    protected final NotifiableFluidTank shareTank;

    /**
     * One internal slot per generated pattern.
     */
    @SaveField
    private final PatternBufferInventory internalInventory = new PatternBufferInventory(this::onSlotChanged);

    /**
     * Stable ordered generated pattern list.
     */
    private volatile List<IPatternDetails> wildcardDetails = List.of();

    /**
     * Generated pattern -> internal slot index.
     */
    private final Map<IPatternDetails, Integer> wildcardDetailsSlotMap = new ConcurrentHashMap<>();

    private final List<Worker> workers = new ArrayList<>();

    @Getter
    private final AggregateItemHandler aggregateItemHandler;

    @Getter
    private final AggregateFluidHandler aggregateFluidHandler;

    @Getter
    protected final RecipeHandlerList bufferRecipeHandler;

    private final List<RecipeHandlerList> bufferHandlers;

    private final List<RecipeHandlerList> cacheSlotHandlers = new ArrayList<>();

    @Nullable
    protected TickableSubscription updateSubs;

    private boolean needPatternSync;

    @SaveField
    private final PatternRecipeCache recipeCache = new PatternRecipeCache();

    public WildcardMEPatternBufferPartMachine(BlockEntityCreationInfo info) {
        super(info, IO.IN, new NotifiableItemStackHandler(9, IO.IN, IO.NONE));

        patternInventory.setOnContentsChanged(
            () -> getSyncDataHolder().markClientSyncFieldDirty("patternInventory")
        );

        patternInventory.setFilter(WildcardPatternDecoder.INSTANCE::isEncodedPattern);

        getMainNode().addService(ICraftingProvider.class, this);

        this.shareInventory = attachTrait(new NotifiableItemStackHandler(9, IO.IN, IO.NONE));
        this.shareTank = attachTrait(new NotifiableFluidTank(9, 8 * FluidType.BUCKET_VOLUME, IO.IN, IO.NONE));
        this.aggregateItemHandler = attachTrait(new AggregateItemHandler());
        this.aggregateFluidHandler = attachTrait(new AggregateFluidHandler());
        this.bufferRecipeHandler = new BufferRecipeHandlerList();
        this.bufferHandlers = List.of(bufferRecipeHandler);
        // The inherited inventory is unused and has no UI for retrieving inserted items.
        getInventory().setFilter(stack -> false);
    }

    @Override
    public void onLoad() {
        super.onLoad();

        if (!isRemote()) {
            installGeneratedPatterns(collectWildcardPatterns(), true);
            needPatternSync = true;
        }
    }

    public void onPatternChange(int index) {
        if (isRemote() || index != 0) {
            return;
        }
        refundAllInternalSlots();

        installGeneratedPatterns(collectWildcardPatterns(), false);

        needPatternSync = true;
        setChanged();
    }

    private List<IPatternDetails> collectWildcardPatterns() {
        var stack = patternInventory.getStackInSlot(0);
        if (stack.isEmpty() || !WildcardPatternDecoder.INSTANCE.isEncodedPattern(stack)) {
            return List.of();
        }

        return WildcardPatternLogic.on(stack)
            .generateAllPatterns(getLevel(), true)
            .toList();
    }

    private void installGeneratedPatterns(List<IPatternDetails> generatedPatterns, boolean preserveInternalContents) {
        int size = generatedPatterns.size();

        internalInventory.resize(size, preserveInternalContents);
        if (preserveInternalContents) {
            recipeCache.restore(getLevel().getRecipeManager(), size);
        } else {
            recipeCache.clear(size);
        }
        cacheSlotHandlers.clear();
        workers.clear();

        wildcardDetailsSlotMap.clear();

        for (int i = 0; i < generatedPatterns.size(); i++) {
            workers.add(new Worker(internalInventory.get(i)));
            wildcardDetailsSlotMap.put(generatedPatterns.get(i), i);
        }

        wildcardDetails = List.copyOf(generatedPatterns);
    }

    private void onSlotChanged() {
        aggregateItemHandler.notifyListeners();
        aggregateFluidHandler.notifyListeners();
        setChanged();
    }

    private void refundAllInternalSlots() {
        var grid = getGrid();
        if (grid == null || !internalInventory.canRefund()) {
            return;
        }
        var storage = grid.getStorageService().getInventory();
        var energy = grid.getEnergyService();
        internalInventory
            .refund((key, amount) -> StorageHelper.poweredInsert(energy, storage, key, amount, actionSource));
    }

    private boolean couldSlotMatchContents(
        PatternSlot slot,
        Map<RecipeCapability<?>, List<Object>> contents
    ) {
        var itemContents = contents.get(ItemRecipeCapability.CAP);
        if (itemContents != null && !slot.isItemEmpty()) {
            var itemTypes = slot.getItemTypes();
            for (var obj : itemContents) {
                if (!(obj instanceof SizedIngredient ingredient) || ingredient.ingredient().hasNoItems()) {
                    continue;
                }
                for (var stack : ingredient.getItems()) {
                    if (itemTypes.contains(stack.getItem())) {
                        return true;
                    }
                }
            }
        }

        var fluidContents = contents.get(FluidRecipeCapability.CAP);
        if (fluidContents != null && !slot.isFluidEmpty()) {
            var fluidTypes = slot.getFluidTypes();
            for (var obj : fluidContents) {
                if (!(obj instanceof SizedFluidIngredient ingredient) || ingredient.ingredient().hasNoFluids()) {
                    continue;
                }
                for (var stack : ingredient.getFluids()) {
                    if (fluidTypes.contains(stack.getFluid())) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    private <T> void recordConsumedInput(@Nullable GTRecipe recipe, RecipeCapability<T> capability, T content) {
        for (var controller : getControllers()) {
            var logic = controller.getTrait(RecipeLogic.class);
            if (logic != null && logic.getStartingRecipe() == recipe) {
                logic.getConsumedInputs().addConsumedInput(capability, content);
            }
        }
    }

    private class Worker {

        final PatternSlot slot;
        final SlotItemHandler itemHandler;
        final SlotFluidHandler fluidHandler;

        Worker(PatternSlot slot) {
            this.slot = slot;
            this.itemHandler = new SlotItemHandler(slot);
            this.fluidHandler = new SlotFluidHandler(slot);
        }
    }

    private class SlotItemHandler implements IRecipeHandler<SizedIngredient> {

        private final PatternSlot slot;

        SlotItemHandler(PatternSlot slot) {
            this.slot = slot;
        }

        @Override
        public List<SizedIngredient> handleRecipeInner(
            IO io, @Nullable GTRecipe recipe, List<SizedIngredient> left, boolean simulate
        ) {
            if (io != IO.IN || slot.isItemEmpty()) {
                return left;
            }
            return slot
                .handleItems(left, simulate, input -> recordConsumedInput(recipe, ItemRecipeCapability.CAP, input));
        }

        @Override
        public List<Object> getContents() {
            return new ArrayList<>(slot.getItems());
        }

        @Override
        public double getTotalContentAmount() {
            return slot.itemCount();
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

    private class SlotFluidHandler implements IRecipeHandler<SizedFluidIngredient> {

        private final PatternSlot slot;

        SlotFluidHandler(PatternSlot slot) {
            this.slot = slot;
        }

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
            return slot
                .handleFluids(left, simulate, input -> recordConsumedInput(recipe, FluidRecipeCapability.CAP, input));
        }

        @Override
        public List<Object> getContents() {
            return new ArrayList<>(slot.getFluids());
        }

        @Override
        public double getTotalContentAmount() {
            return slot.fluidAmount();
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

    @Getter
    private class AggregateItemHandler extends NotifiableRecipeHandlerTrait<SizedIngredient> {

        private final RecipeCapability<SizedIngredient> capability = ItemRecipeCapability.CAP;
        private final IO handlerIO = IO.IN;
        private final boolean isDistinct = true;

        @Override
        public List<SizedIngredient> handleRecipeInner(
            IO io, @Nullable GTRecipe recipe, List<SizedIngredient> left, boolean simulate
        ) {
            return left;
        }

        @Override
        public List<Object> getContents() {
            var contents = new ArrayList<>();
            for (var worker : workers) {
                contents.addAll(worker.slot.getItems());
            }
            return contents;
        }

        @Override
        public double getTotalContentAmount() {
            double sum = 0;
            for (var worker : workers) {
                sum += worker.slot.itemCount();
            }
            return sum;
        }

        @Override
        public int getPriority() {
            return IFilteredHandler.HIGH;
        }
    }

    @Getter
    private class AggregateFluidHandler extends NotifiableRecipeHandlerTrait<SizedFluidIngredient> {

        private final RecipeCapability<SizedFluidIngredient> capability = FluidRecipeCapability.CAP;
        private final IO handlerIO = IO.IN;
        private final boolean isDistinct = true;

        @Override
        public List<SizedFluidIngredient> handleRecipeInner(
            IO io,
            @Nullable GTRecipe recipe,
            List<SizedFluidIngredient> left,
            boolean simulate
        ) {
            return left;
        }

        @Override
        public List<Object> getContents() {
            var contents = new ArrayList<>();
            for (var worker : workers) {
                contents.addAll(worker.slot.getFluids());
            }
            return contents;
        }

        @Override
        public double getTotalContentAmount() {
            double sum = 0;
            for (var worker : workers) {
                sum += worker.slot.fluidAmount();
            }
            return sum;
        }

        @Override
        public int getPriority() {
            return IFilteredHandler.HIGH;
        }
    }

    private class BufferRecipeHandlerList extends RecipeHandlerList {

        BufferRecipeHandlerList() {
            super(IO.IN);
            addHandlers(
                getCircuitSlot(), getShareInventory(), getShareTank(), aggregateItemHandler, aggregateFluidHandler
            );
            setGroup(RecipeHandlerGroupDistinctness.BUS_DISTINCT);
        }

        @Override
        public Map<RecipeCapability<?>, List<Object>> handleRecipe(
            IO io,
            GTRecipe recipe,
            Map<RecipeCapability<?>, List<Object>> contents,
            boolean simulate
        ) {
            if (io != IO.IN || contents.isEmpty()) {
                return contents;
            }

            for (var worker : workers) {
                var slot = worker.slot;
                if (slot.isEmpty() || !couldSlotMatchContents(slot, contents)) {
                    continue;
                }

                var left = consumeWorker(worker, io, recipe, contents, true);
                if (!left.isEmpty()) {
                    continue;
                }

                return simulate ? left : consumeWorker(worker, io, recipe, contents, false);
            }

            return contents;
        }

        private Map<RecipeCapability<?>, List<Object>> consumeWorker(
            Worker worker,
            IO io,
            GTRecipe recipe,
            Map<RecipeCapability<?>, List<Object>> contents,
            boolean simulate
        ) {
            var copy = new Reference2ObjectOpenHashMap<>(contents);
            for (var it = copy.reference2ObjectEntrySet().fastIterator(); it.hasNext();) {
                var entry = it.next();
                var handlers = handlersFor(entry.getKey(), worker);
                for (var handler : handlers) {
                    if (
                        io == IO.IN && handler.getTotalContentAmount() == 0 &&
                            !handler.getCapability().skipEmptyContentCheck()
                    ) {
                        continue;
                    }

                    var handlerLeft = handler.handleRecipe(io, recipe, entry.getValue(), simulate);
                    if (handlerLeft.isEmpty()) {
                        it.remove();
                        break;
                    }
                    entry.setValue(new ArrayList<>(handlerLeft));
                }
            }
            return copy;
        }

        private List<IRecipeHandler<?>> handlersFor(RecipeCapability<?> capability, Worker worker) {
            if (capability == ItemRecipeCapability.CAP) {
                return List.of(getCircuitSlot(), getShareInventory(), worker.itemHandler);
            }
            if (capability == FluidRecipeCapability.CAP) {
                return List.of(getShareTank(), worker.fluidHandler);
            }
            return List.of();
        }

        @Override
        public boolean isDistinct() {
            return true;
        }

        @Override
        public void setDistinct(boolean ignored, boolean notify) {}
    }

    @Override
    public List<RecipeHandlerList> getRecipeHandlers() {
        return bufferHandlers;
    }

    @Override
    public boolean isWorkingEnabled() {
        return true;
    }

    @Override
    public void setWorkingEnabled(boolean ignored) {}

    @Override
    public boolean isDistinct() {
        return true;
    }

    @Override
    public void setDistinct(boolean ignored) {}

    @Override
    public void onMainNodeStateChanged(IGridNodeListener.State reason) {
        super.onMainNodeStateChanged(reason);
        updateSubscription();
    }

    protected void updateSubscription() {
        if (getMainNode().isOnline()) {
            updateSubs = subscribeServerTick(updateSubs, this::update);
        } else if (updateSubs != null) {
            updateSubs.unsubscribe();
            updateSubs = null;
        }
    }

    protected void update() {
        if (needPatternSync) {
            ICraftingProvider.requestUpdate(getMainNode());
            needPatternSync = false;
        }
    }

    private void refundAll() {
        refundAllInternalSlots();
        recipeCache.clear(internalInventory.size());
        setChanged();
    }

    @Override
    public MachineUIPanelBuilder getPanelBuilder(PosGuiData data, PanelSyncManager syncManager, UISettings settings) {
        var sharedItemsPanelHandler = syncManager.syncedPanel(
            "wildcard_shared_items", true,
            (panelSyncManager, handler) -> {
                var sharedItemSlotGroup = new SlotGroup("wildcard_shared_item_slots", 3, false);
                return PopupPanel.createPopupPanel("wildcard_shared_items_panel", 80, 86)
                    .child(Text.lang("gui.gtceu.share_inventory.title").asWidget().margin(4))
                    .child(
                        new Grid()
                            .name("wildcard_shared_item_grid")
                            .top(26)
                            .height(18 * 3)
                            .minElementMargin(0, 0)
                            .minColWidth(18)
                            .minRowHeight(18)
                            .leftRel(0.5f)
                            .gridOfSizeWidth(
                                9, 3, (x, y, index) -> new ItemSlot()
                                    .slot(
                                        SyncHandlers.itemSlot(shareInventory.storage, index)
                                            .slotGroup(sharedItemSlotGroup)
                                            .accessibility(true, true)
                                    )
                            )
                    );
            }
        );

        var sharedFluidsPanelHandler = syncManager.syncedPanel(
            "wildcard_shared_fluids", true,
            (panelSyncManager, handler) -> PopupPanel.createPopupPanel("wildcard_shared_fluids_panel", 85, 86)
                .child(Text.lang("gui.gtceu.share_tank.title").asWidget().margin(4))
                .child(
                    GTMuiMachineUtil.createSlotGroupFromInventory(
                        panelSyncManager,
                        shareTank,
                        "wildcard_shared_fluid_slots",
                        9,
                        'F',
                        GTMuiMachineUtil.createSquareMatrix(9, 'F')
                    )
                        .top(26)
                        .leftRel(0.5f)
                )
        );

        var canRefundValue = new BooleanSyncValue(this::canRefund, b -> {});
        syncManager.syncValue("wildcard_can_refund", canRefundValue);
        syncManager.registerServerSyncedAction("wildcard_refund_all", packet -> refundAll());

        return MachineUIPanelBuilder.panelBuilder(this).leftConfigurators(configurators -> {
            configurators.child(
                new ButtonWidget<>()
                    .size(18)
                    .onMousePressed((context, button) -> {
                        if (button == InputConstants.MOUSE_BUTTON_LEFT) {
                            sharedItemsPanelHandler.openPanel();
                            return true;
                        }
                        return false;
                    })
                    .overlay(GTGuiTextures.BUTTON_ITEM_OUTPUT)
                    .tooltip(
                        new RichTooltip()
                            .addLine(Text.lang("gui.gtceu.share_inventory.desc.0"))
                            .addLine(Text.lang("gui.gtceu.share_inventory.desc.1"))
                    )
            );
            configurators.child(
                new ButtonWidget<>()
                    .size(18)
                    .onMousePressed((context, button) -> {
                        if (button == InputConstants.MOUSE_BUTTON_LEFT) {
                            sharedFluidsPanelHandler.openPanel();
                            return true;
                        }
                        return false;
                    })
                    .overlay(GTGuiTextures.BUTTON_FLUID_OUTPUT)
                    .tooltip(
                        new RichTooltip()
                            .addLine(Text.lang("gui.gtceu.share_tank.desc.0"))
                            .addLine(Text.lang("gui.gtceu.share_inventory.desc.1"))
                    )
            );
            configurators.child(
                new ButtonWidget<>()
                    .size(18)
                    .onMousePressed((context, button) -> {
                        if (canRefundValue.getBoolValue() && button == InputConstants.MOUSE_BUTTON_LEFT) {
                            syncManager.callSyncedAction("wildcard_refund_all");
                            return true;
                        }
                        return false;
                    })
                    .overlay(
                        new DynamicDrawable(
                            () -> canRefundValue.getBoolValue() ?
                                GTGuiTextures.REFUND_OVERLAY.asIcon().size(16) :
                                new ItemDrawable(ItemStack.EMPTY).asIcon().size(16)
                        )
                    )
                    .tooltip(new RichTooltip().addLine(Text.lang("gui.gtceu.refund_all.desc")))
            );
        });
    }

    @Override
    public void buildMainUI(
        ParentWidget<?> mainWidget, PosGuiData guiData, PanelSyncManager syncManager,
        UISettings settings
    ) {
        var patternSlotGroup = new SlotGroup("wildcard_pattern_slots", 1, 0, true);

        var isOnlineValue = new BooleanSyncValue(this::isOnline, this::setOnline);
        syncManager.syncValue("wildcard_is_online", isOnlineValue);

        var flow = Flow.col().coverChildren();
        flow.child(
            Text.dynamic(
                () -> isOnlineValue.getBoolValue() ?
                    Component.translatable("gtceu.gui.me_network.online") :
                    Component.translatable("gtceu.gui.me_network.offline")
            )
                .asWidget().marginTop(2).marginBottom(4)
        );
        flow.child(
            new ItemSlot()
                .slot(
                    SyncHandlers.itemSlot(patternInventory, 0)
                        .slotGroup(patternSlotGroup)
                        .accessibility(true, true)
                        .filter(WildcardPatternDecoder.INSTANCE::isEncodedPattern)
                        .changeListener((index, oldStack, newStack, init) -> onPatternChange(0))
                )
                .background(GTGuiTextures.SLOT, GTGuiTextures.PATTERN_OVERLAY)
        );

        mainWidget.child(flow.center());
    }

    public boolean canRefund() {
        return internalInventory.canRefund();
    }

    @Override
    public List<IPatternDetails> getAvailablePatterns() {
        return new ArrayList<>(wildcardDetails);
    }

    @Override
    public boolean pushPattern(IPatternDetails patternDetails, KeyCounter[] inputHolder) {
        if (!isFormed() || !getMainNode().isActive() || !checkInput(inputHolder)) {
            return false;
        }

        int slotIndex = getSlotIndexForPattern(patternDetails);
        if (slotInvalid(slotIndex)) {
            return false;
        }

        workers.get(slotIndex).slot.pushPattern(patternDetails, inputHolder);
        return true;
    }

    private int getSlotIndexForPattern(IPatternDetails patternDetails) {
        return wildcardDetailsSlotMap.getOrDefault(patternDetails, -1);
    }

    private boolean slotInvalid(int slot) {
        return slot < 0 || slot >= internalInventory.size();
    }

    @Override
    public boolean isBusy() {
        return false;
    }

    private static boolean checkInput(KeyCounter[] inputHolder) {
        for (var input : inputHolder) {
            for (var key : input.keySet()) {
                if (!(key instanceof AEItemKey || key instanceof AEFluidKey)) {
                    return false;
                }
            }
        }
        return true;
    }

    @Override
    public @Nullable IGrid getGrid() {
        return getMainNode().getGrid();
    }

    @Override
    public InternalInventory getTerminalPatternInventory() {
        return internalPatternInventory;
    }

    @Override
    public PatternContainerGroup getTerminalGroup() {
        return GTMachineTarget.of(this).terminalGroup();
    }

    @Override
    public void onMachineDestroyed() {
        patternInventory.dropInventoryInWorld(getLevel(), getBlockPos());
        shareInventory.dropInventoryInWorld();
    }

    @Override
    public InteractionResult onDataStickShiftUse(Player player, ItemStack dataStick) {
        dataStick.set(GTDataComponents.DATA_COPY_POS, getBlockPos());
        return InteractionResult.SUCCESS;
    }

    @Override
    public int sftcore$getSlotCount() {
        return internalInventory.size();
    }

    @Override
    public boolean sftcore$isSlotEmpty(int slot) {
        return slotInvalid(slot) || internalInventory.get(slot).isEmpty();
    }

    @Override
    public @Nullable GTRecipe sftcore$getCachedRecipe(int slot) {
        return recipeCache.get(slot, getLevel().getRecipeManager());
    }

    @Override
    public void sftcore$setCachedRecipe(int slot, GTRecipe recipe) {
        if (recipeCache.put(slot, recipe)) {
            setChanged();
        }
    }

    @Override
    public @Nullable RecipeHandlerList sftcore$getSlotHandler(int slot) {
        if (slotInvalid(slot)) {
            return null;
        }

        while (cacheSlotHandlers.size() <= slot) {
            cacheSlotHandlers.add(null);
        }

        var handler = cacheSlotHandlers.get(slot);
        if (handler == null) {
            handler = new CacheSlotRecipeHandlerList(internalInventory.get(slot));
            cacheSlotHandlers.set(slot, handler);
        }

        return handler;
    }

    private class CacheSlotRecipeHandlerList extends RecipeHandlerList {

        CacheSlotRecipeHandlerList(PatternSlot slot) {
            super(IO.IN);
            addHandlers(
                getCircuitSlot(),
                getShareInventory(),
                getShareTank(),
                new SlotItemHandler(slot),
                new SlotFluidHandler(slot)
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
}
