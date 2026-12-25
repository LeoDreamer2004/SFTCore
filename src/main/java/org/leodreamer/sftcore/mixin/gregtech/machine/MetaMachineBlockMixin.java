package org.leodreamer.sftcore.mixin.gregtech.machine;

import org.leodreamer.sftcore.integration.ae2.feature.IMemoryCardInteraction;
import org.leodreamer.sftcore.integration.ae2.item.MemoryCardUtils;

import com.gregtechceu.gtceu.api.block.MetaMachineBlock;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.recipe.modifier.RecipeModifierList;
import com.gregtechceu.gtceu.common.data.GTRecipeModifiers;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import appeng.api.ids.AEComponents;
import appeng.api.implementations.items.MemoryCardMessages;
import appeng.items.tools.MemoryCardItem;
import appeng.util.InteractionUtil;
import org.apache.commons.lang3.ArrayUtils;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(MetaMachineBlock.class)
public abstract class MetaMachineBlockMixin {

    @Inject(method = "setPlacedBy", at = @At("TAIL"))
    private void sftcore$enableBatchOnPlacement(
        Level pLevel, BlockPos pPos, BlockState pState, @Nullable LivingEntity player, ItemStack pStack, CallbackInfo ci
    ) {
        if (
            !pLevel.isClientSide && pLevel.getBlockEntity(pPos) instanceof WorkableElectricMultiblockMachine machine &&
                machine.getDefinition().getRecipeModifier() instanceof RecipeModifierList list &&
                ArrayUtils.contains(list.getModifiers(), GTRecipeModifiers.BATCH_MODE)
        ) {
            machine.setBatchEnabled(true);
        }
    }

    @Inject(method = "useItemOn", at = @At("HEAD"), cancellable = true)
    private void allowAEMemoryCard(
        ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand,
        BlockHitResult hit,
        CallbackInfoReturnable<ItemInteractionResult> cir
    ) {
        if (MemoryCardUtils.isCutting(player) == MemoryCardUtils.CuttingResult.DANGER) {
            MemoryCardUtils.sendDangerousWarning(player);
            cir.setReturnValue(ItemInteractionResult.FAIL);
            return;
        }

        var machine = MetaMachine.getMachine(level, pos);
        if (machine instanceof IMemoryCardInteraction interaction) {
            if (stack.getItem() instanceof MemoryCardItem card) {
                if (level.isClientSide) {
                    cir.setReturnValue(ItemInteractionResult.SUCCESS);
                    return;
                }
                if (InteractionUtil.isInAlternateUseMode(player)) {
                    var data = DataComponentMap.builder();
                    interaction.sftcore$exportSettings(data, player);
                    data.set(
                        AEComponents.EXPORTED_SETTINGS_SOURCE, Component.translatable(interaction.sftcore$memoryId())
                    );
                    MemoryCardItem.clearCard(stack);
                    stack.applyComponents(data.build());
                    card.notifyUser(player, MemoryCardMessages.SETTINGS_SAVED);
                } else {
                    interaction.sftcore$importSettings(stack.getComponents(), player);
                    card.notifyUser(player, MemoryCardMessages.SETTINGS_LOADED);
                }
                cir.setReturnValue(ItemInteractionResult.CONSUME);
            }
        }
    }
}
