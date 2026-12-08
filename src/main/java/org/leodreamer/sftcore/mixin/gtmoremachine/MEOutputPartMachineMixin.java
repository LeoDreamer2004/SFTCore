package org.leodreamer.sftcore.mixin.gtmoremachine;

import org.leodreamer.sftcore.api.feature.IWirelessAEMachine;
import org.leodreamer.sftcore.common.machine.trait.WirelessGridHolder;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.common.machine.multiblock.part.ItemBusPartMachine;
import com.gregtechceu.gtceu.integration.ae2.utils.KeyStorage;

import cn.qiuye.gtmoremachine.integration.ae.machine.multiblock.part.MEOutputPartMachine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MEOutputPartMachine.class)
public abstract class MEOutputPartMachineMixin extends ItemBusPartMachine implements IWirelessAEMachine {

    @Unique
    private WirelessGridHolder sftcore$wirelessHolder;

    public MEOutputPartMachineMixin(BlockEntityCreationInfo info, int tier, IO io) {
        super(info, tier, io);
    }

    @Inject(
        method = "<init>(Lcom/gregtechceu/gtceu/api/blockentity/BlockEntityCreationInfo;Lcom/gregtechceu/gtceu/integration/ae2/utils/KeyStorage;Lcom/gregtechceu/gtceu/integration/ae2/utils/KeyStorage;)V",
        at = @At("TAIL"), remap = false
    )
    private void addWirelessHolder(
        BlockEntityCreationInfo holder, KeyStorage internalBuffer, KeyStorage internalTankBuffer, CallbackInfo ci
    ) {
        sftcore$wirelessHolder = attachTrait(new WirelessGridHolder());
    }

    @Override
    public WirelessGridHolder sftcore$getWirelessHolder() {
        return sftcore$wirelessHolder;
    }
}
