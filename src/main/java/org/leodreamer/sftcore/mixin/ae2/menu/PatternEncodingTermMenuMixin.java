package org.leodreamer.sftcore.mixin.ae2.menu;

import org.leodreamer.sftcore.common.data.lang.MixinTooltips;
import org.leodreamer.sftcore.common.item.wildcard.WildcardPatternDecoder;
import org.leodreamer.sftcore.integration.ae2.feature.*;
import org.leodreamer.sftcore.integration.ae2.logic.GTTransferLogic;
import org.leodreamer.sftcore.integration.ae2.sync.AvailableGTMachinesPacket;
import org.leodreamer.sftcore.integration.ae2.sync.RecipeInfoPack;
import org.leodreamer.sftcore.integration.ae2.sync.SFTPacketHandler;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;

import appeng.api.config.Actionable;
import appeng.api.crafting.PatternDetailsHelper;
import appeng.api.inventories.InternalInventory;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.GenericStack;
import appeng.api.storage.ITerminalHost;
import appeng.core.definitions.AEItems;
import appeng.helpers.IPatternTerminalMenuHost;
import appeng.helpers.patternprovider.PatternContainer;
import appeng.menu.guisync.GuiSync;
import appeng.menu.me.common.MEStorageMenu;
import appeng.menu.me.items.PatternEncodingTermMenu;
import appeng.menu.slot.FakeSlot;
import appeng.menu.slot.RestrictedInputSlot;
import appeng.parts.encoding.PatternEncodingLogic;
import appeng.util.ConfigInventory;
import appeng.util.inv.AppEngInternalInventory;
import com.glodblock.github.extendedae.common.tileentities.matrix.TileAssemblerMatrixPattern;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

@Mixin(PatternEncodingTermMenu.class)
public abstract class PatternEncodingTermMenuMixin extends MEStorageMenu
    implements ISendToGTMachine, ISendToAssemblyMatrix, IPatternMultiply, IVirtualCatalystEncoding {

    @Unique
    private static final AEItemKey sftcore$key = AEItemKey.of(AEItems.BLANK_PATTERN);

    @Shadow(remap = false)
    @Final
    private RestrictedInputSlot blankPatternSlot;

    @Unique
    private List<PatternContainer> sftcore$gtContainerTargets = List.of();

    @Unique
    @GuiSync(150)
    public boolean sftcore$transferToMatrix = true;

    @Unique
    @Nullable
    private RecipeInfo sftcore$curRecipe = null;

    // JEI transfers and filter edits both run on the client.
    @Unique
    private boolean sftcore$virtualCatalysts;

    @Unique
    private List<GenericStack> sftcore$virtualCatalystItems = List.of();

    @Shadow(remap = false)
    public abstract FakeSlot[] getProcessingInputSlots();

    @Shadow(remap = false)
    @Final
    private RestrictedInputSlot encodedPatternSlot;

    @Shadow(remap = false)
    @Final
    private ConfigInventory encodedInputsInv;

    @Shadow(remap = false)
    @Final
    private ConfigInventory encodedOutputsInv;

    @Unique
    private static final String TRANSFER_TO_MATRIX = "transferToMatrix";

    @Unique
    private static final String SET_GT_RECIPE_INFO = "setGTRecipeInfo";

    @Unique
    private static final String SEND_TO_GT_MACHINE = "sendToGTMachine";

    @Unique
    private static final String MULTIPLY_PATTERN = "multiplyPattern";

    public PatternEncodingTermMenuMixin(MenuType<?> menuType, int id, Inventory ip, ITerminalHost host) {
        super(menuType, id, ip, host);
    }

    // The network count belongs to the menu. Saving it as a real stack can invalidate the entire cable bus.
    @Redirect(
        method = "<init>(Lnet/minecraft/world/inventory/MenuType;ILnet/minecraft/world/entity/player/Inventory;Lappeng/helpers/IPatternTerminalMenuHost;Z)V",
        at = @At(
            value = "INVOKE",
            target = "Lappeng/parts/encoding/PatternEncodingLogic;getBlankPatternInv()Lappeng/api/inventories/InternalInventory;"
        ), remap = false
    )
    private InternalInventory sftcore$createBlankPatternDisplay(PatternEncodingLogic logic) {
        return new AppEngInternalInventory(1);
    }

    @Inject(
        method = "<init>(Lnet/minecraft/world/inventory/MenuType;ILnet/minecraft/world/entity/player/Inventory;Lappeng/helpers/IPatternTerminalMenuHost;Z)V",
        at = @At("TAIL"), remap = false
    )
    private void initPattern(
        MenuType<?> menuType, int id, Inventory ip, IPatternTerminalMenuHost host, boolean bindInventory,
        CallbackInfo ci
    ) {
        blankPatternSlot.setAllowEdit(false);
        blankPatternSlot.setStackLimit(Integer.MAX_VALUE);
        registerClientAction(TRANSFER_TO_MATRIX, Boolean.class, this::sftcore$setTransferToMatrix);
        registerClientAction(
            SET_GT_RECIPE_INFO, RecipeInfoPack.class, (pack) -> sftcore$setGTRecipeInfo(pack.unpack())
        );
        registerClientAction(SEND_TO_GT_MACHINE, Integer.class, this::sftcore$sendToGTMachine);
        registerClientAction(MULTIPLY_PATTERN, Integer.class, this::sftcore$multiplyPattern);
    }

    @Override
    @Unique
    public boolean sftcore$getTransferToMatrix() {
        return sftcore$transferToMatrix;
    }

    @Override
    @Unique
    public void sftcore$setTransferToMatrix(boolean transferToMatrix) {
        if (isClientSide()) {
            sendClientAction(TRANSFER_TO_MATRIX, transferToMatrix);
        } else {
            sftcore$transferToMatrix = transferToMatrix;
        }
    }

    @Override
    @Unique
    public void sftcore$setGTRecipeInfo(@Nullable RecipeInfo info) {
        if (isClientSide()) {
            sendClientAction(SET_GT_RECIPE_INFO, RecipeInfoPack.pack(info));
        } else {
            sftcore$curRecipe = info;
            sftcore$gtContainerTargets = List.of();
        }
    }

    @Override
    @Unique
    public boolean sftcore$getVirtualCatalystsEnabled() {
        return sftcore$virtualCatalysts;
    }

    @Override
    @Unique
    public void sftcore$setVirtualCatalystsEnabled(boolean enabled) {
        if (sftcore$virtualCatalysts == enabled) {
            return;
        }
        if (sftcore$virtualCatalystItems.isEmpty()) {
            sftcore$virtualCatalysts = enabled;
            return;
        }

        // Only edit catalyst filters; preserve the player's other slot and quantity changes.
        var missing = new ArrayList<>(sftcore$virtualCatalystItems);
        var empty = new ArrayList<FakeSlot>();
        var slots = getProcessingInputSlots();
        for (int i = 0; i < slots.length; i++) {
            var key = encodedInputsInv.getKey(i);
            if (key == null) {
                empty.add(slots[i]);
            } else if (enabled) {
                missing.removeIf(stack -> stack.what().equals(key));
            } else if (sftcore$virtualCatalystItems.stream().anyMatch(stack -> stack.what().equals(key))) {
                slots[i].setFilterTo(ItemStack.EMPTY);
            }
        }
        if (enabled) {
            if (empty.size() < missing.size()) {
                return;
            }
            for (int i = 0; i < missing.size(); i++) {
                empty.get(i).setFilterTo(GenericStack.wrapInItemStack(missing.get(i)));
            }
        }
        sftcore$virtualCatalysts = enabled;
    }

    @Override
    @Unique
    public void sftcore$setVirtualCatalysts(List<GenericStack> catalysts) {
        sftcore$virtualCatalystItems = List.copyOf(catalysts);
    }

    @Override
    public void sftcore$sendToGTMachine(int chooseIndex) {
        if (isClientSide()) {
            sendClientAction(SEND_TO_GT_MACHINE, chooseIndex);
            return;
        }
        if (chooseIndex < 0 || chooseIndex >= sftcore$gtContainerTargets.size() || !canInteractWithGrid()) {
            return;
        }
        var pattern = encodedPatternSlot.getItem();
        if (AEItems.PROCESSING_PATTERN.is(pattern)) {
            var container = sftcore$gtContainerTargets.get(chooseIndex);
            encodedPatternSlot.set(container.getTerminalPatternInventory().addItems(pattern));
        }
    }

    @Override
    @Unique
    public void sftcore$multiplyPattern(int multiplier) {
        if (isClientSide()) {
            sendClientAction(MULTIPLY_PATTERN, multiplier);
            return;
        }
        sftcore$multiplySlotStack(encodedOutputsInv, multiplier);
        sftcore$multiplySlotStack(encodedInputsInv, multiplier);
    }

    @Inject(method = "broadcastChanges", at = @At("TAIL"))
    private void sftcore$syncBlankPatternCount(CallbackInfo ci) {
        if (isServerSide()) {
            int count = Math.clamp(getPreviousAvailableStacks().get(sftcore$key), 0, Integer.MAX_VALUE);
            if (blankPatternSlot.getItem().getCount() != count) {
                blankPatternSlot.set(count == 0 ? ItemStack.EMPTY : AEItems.BLANK_PATTERN.stack(count));
            }
        }
    }

    @Inject(method = "clear", at = @At("HEAD"), remap = false)
    private void sftcore$clearGTRecipe(CallbackInfo ci) {
        sftcore$curRecipe = null;
        sftcore$gtContainerTargets = List.of();
        sftcore$virtualCatalystItems = List.of();
    }

    @Inject(method = "setItem", at = @At("HEAD"))
    private void sftcore$forgetCatalystsOnPatternLoad(int slotID, int stateId, ItemStack stack, CallbackInfo ci) {
        if (slotID == encodedPatternSlot.index && !stack.isEmpty()) {
            sftcore$virtualCatalystItems = List.of();
        }
    }

    // AE2 normally pulls a spare blank into the terminal before and after encoding.
    @Inject(method = "refillBlank", at = @At("HEAD"), cancellable = true, remap = false)
    private void sftcore$skipBlankPatternRefill(CallbackInfo ci) {
        ci.cancel();
    }

    @Inject(method = "encode", at = @At("HEAD"), remap = false, cancellable = true)
    private void preventEncodingWhenDisconnected(CallbackInfo ci) {
        if (!canInteractWithGrid()) {
            ci.cancel();
        }
    }

    @Inject(method = "encode", at = @At("TAIL"), remap = false)
    private void autoTransferAfterEncoding(CallbackInfo ci) {
        if (isClientSide()) {
            return;
        }
        // clear former target
        sftcore$gtContainerTargets = List.of();
        boolean checkGT = false;
        if (sftcore$checkIsAlreadyCraftable()) {
            getPlayer().sendSystemMessage(Component.translatable(MixinTooltips.ALREADY_CRAFTABLE));
        } else {
            checkGT = !sftcore$tryTransferToMatrix();
        }
        var packet = checkGT ? sftcore$checkAvailableGTMachine() : AvailableGTMachinesPacket.empty(containerId);
        SFTPacketHandler.sendToPlayer(getPlayer(), packet);
    }

    @Unique
    private boolean sftcore$checkIsAlreadyCraftable() {
        var pattern = encodedPatternSlot.getItem();
        if (pattern.isEmpty()) {
            return false;
        }
        var player = getPlayer();
        var detail = PatternDetailsHelper.decodePattern(pattern, player.level());
        if (detail == null) {
            return false;
        }
        var output = detail.getPrimaryOutput();
        return ((IGetCraftables) this).sftcore$getCraftables().contains(output.what());
    }

    @Unique
    private boolean sftcore$tryTransferToMatrix() {
        var node = getGridNode();
        if (node == null) {
            return false;
        }
        if (!sftcore$transferToMatrix) {
            return false;
        }
        var pattern = encodedPatternSlot.getItem();
        if (pattern.isEmpty()) {
            return false;
        }
        // check pattern type
        if (
            !AEItems.CRAFTING_PATTERN.is(pattern) && !AEItems.STONECUTTING_PATTERN.is(pattern) &&
                !AEItems.SMITHING_TABLE_PATTERN.is(pattern)
        ) {
            return false;
        }
        for (var mat : node.getGrid().getActiveMachines(TileAssemblerMatrixPattern.class)) {
            var inv = mat.getPatternInventory();
            if (!pattern.isEmpty()) {
                // overflow, try on
                pattern = inv.addItems(pattern);
            }
            if (pattern.isEmpty()) {
                encodedPatternSlot.set(ItemStack.EMPTY);
                return true;
            }
        }
        return false;
    }

    @Unique
    private AvailableGTMachinesPacket sftcore$checkAvailableGTMachine() {
        var thisNode = getGridNode();
        if (thisNode == null) {
            return AvailableGTMachinesPacket.empty(containerId);
        }
        var pattern = encodedPatternSlot.getItem();
        if (pattern.isEmpty() || !AEItems.PROCESSING_PATTERN.is(pattern) || sftcore$curRecipe == null) {
            return AvailableGTMachinesPacket.empty(containerId);
        }
        var targets = GTTransferLogic.findTargets(thisNode.getGrid(), sftcore$curRecipe);
        sftcore$gtContainerTargets = targets.stream().map(GTTransferLogic.Target::container).toList();
        return new AvailableGTMachinesPacket(containerId, targets.stream().map(GTTransferLogic.Target::row).toList());
    }

    @Inject(
        method = "encode",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;shrink(I)V"),
        cancellable = true
    )
    private void sftcore$consumeBlankPattern(CallbackInfo ci) {
        if (storage.extract(sftcore$key, 1, Actionable.MODULATE, getActionSource()) != 1) {
            ci.cancel();
        }
    }

    @Redirect(
        method = "transferStackToMenu",
        at = @At(
            value = "INVOKE",
            target = "Lappeng/menu/slot/RestrictedInputSlot;mayPlace(Lnet/minecraft/world/item/ItemStack;)Z",
            ordinal = 0, remap = true
        ), remap = false
    )
    private boolean transferStack$skipBlankAndWildcardPattern(RestrictedInputSlot instance, ItemStack stack) {
        return instance.mayPlace(stack) && !stack.is(AEItems.BLANK_PATTERN.asItem()) &&
            !WildcardPatternDecoder.INSTANCE.isEncodedPattern(stack);
    }

    @Unique
    private void sftcore$multiplySlotStack(ConfigInventory inv, int multiplier) {
        for (int i = 0; i < inv.size(); i++) {
            var stack = inv.getStack(i);
            if (stack == null) {
                continue;
            }
            var amount = stack.amount();
            if (multiplier >= 0) {
                amount *= multiplier;
            } else {
                amount /= -multiplier;
                if (amount == 0) {
                    amount = 1;
                }
            }
            if (amount > Integer.MAX_VALUE) {
                amount = Integer.MAX_VALUE;
            }
            inv.setStack(i, new GenericStack(stack.what(), amount));
        }
    }
}
