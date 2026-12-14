package org.leodreamer.sftcore.mixin.gregtech.machine;

import org.leodreamer.sftcore.common.machine.trait.WirelessGridHolder;
import org.leodreamer.sftcore.integration.ae2.feature.IWirelessAEMachine;
import org.leodreamer.sftcore.integration.ae2.logic.WirelessGrid;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableItemStackHandler;
import com.gregtechceu.gtceu.common.machine.multiblock.part.ItemBusPartMachine;
import com.gregtechceu.gtceu.integration.ae2.machine.MEBusPartMachine;

import net.minecraft.MethodsReturnNonnullByDefault;

import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(value = MEBusPartMachine.class, remap = false)
public abstract class MEBusPartMachineMixin extends ItemBusPartMachine implements IWirelessAEMachine {

    @Unique
    private WirelessGridHolder sftcore$wirelessHolder;

    public MEBusPartMachineMixin(BlockEntityCreationInfo info, IO io, NotifiableItemStackHandler inventory) {
        super(info, 6, io, inventory);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void addWirelessHolder(
        BlockEntityCreationInfo info, IO io, NotifiableItemStackHandler inventory, CallbackInfo ci
    ) {
        sftcore$wirelessHolder = attachTrait(new WirelessGridHolder());
    }

    @Override
    public void sftcore$setWirelessGrid(@Nullable WirelessGrid grid) {
        sftcore$wirelessHolder.setGrid(grid);
    }
}
