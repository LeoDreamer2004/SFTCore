package org.leodreamer.sftcore.mixin.gregtech.machine;

import org.leodreamer.sftcore.common.machine.simple.me.PatternBufferCatalysts;

import com.gregtechceu.gtceu.integration.ae2.machine.MEPatternBufferPartMachine;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.world.item.ItemStack;

import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import com.llamalad7.mixinextras.injector.ModifyReceiver;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.stream.Stream;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(value = MEPatternBufferPartMachine.InternalSlot.class, remap = false)
public abstract class MEPatternBufferInternalSlotMixin implements PatternBufferCatalysts.Slot {

    @Unique
    private final PatternBufferCatalysts sftcore$catalysts = new PatternBufferCatalysts();

    @Shadow
    public abstract boolean isEmpty();

    @Override
    public PatternBufferCatalysts sftcore$getCatalysts() {
        return sftcore$catalysts;
    }

    @Inject(method = "pushPattern", at = @At("HEAD"))
    private void sftcore$beginBatch(CallbackInfo ci) {
        sftcore$catalysts.clear();
    }

    @Inject(method = "add", at = @At("HEAD"), cancellable = true)
    private void sftcore$acceptCatalyst(AEKey what, long amount, CallbackInfo ci) {
        if (sftcore$catalysts.accept(what, amount)) {
            ci.cancel();
        }
    }

    @Inject(method = "onContentsChanged", at = @At("HEAD"))
    private void sftcore$clearIdleSlot(CallbackInfo ci) {
        if (isEmpty()) {
            sftcore$catalysts.clear();
        }
    }

    @ModifyReceiver(
        method = "getItems", at = @At(value = "INVOKE", target = "Ljava/util/stream/Stream;toList()Ljava/util/List;")
    )
    private Stream<ItemStack> sftcore$includeCatalystsInLookup(Stream<ItemStack> stacks) {
        var catalysts = sftcore$catalysts.items();
        return catalysts.isEmpty() ? stacks : Stream.concat(catalysts.stream(), stacks);
    }

    @Inject(
        method = "serializeNBT(Lnet/minecraft/core/HolderLookup$Provider;)Lnet/minecraft/nbt/CompoundTag;",
        at = @At("RETURN")
    )
    private void sftcore$saveCatalysts(HolderLookup.Provider provider, CallbackInfoReturnable<CompoundTag> cir) {
        if (!sftcore$catalysts.providers().isEmpty()) {
            var ops = provider.createSerializationContext(NbtOps.INSTANCE);
            cir.getReturnValue().put(
                "sftcore_catalysts", GenericStack.FAULT_TOLERANT_LIST_CODEC
                    .encodeStart(ops, sftcore$catalysts.providers()).getOrThrow()
            );
        }
    }

    @Inject(
        method = "deserializeNBT(Lnet/minecraft/core/HolderLookup$Provider;Lnet/minecraft/nbt/CompoundTag;)V",
        at = @At("TAIL")
    )
    private void sftcore$loadCatalysts(HolderLookup.Provider provider, CompoundTag tag, CallbackInfo ci) {
        sftcore$catalysts.clear();
        var saved = tag.get("sftcore_catalysts");
        if (saved != null && !isEmpty()) {
            var ops = provider.createSerializationContext(NbtOps.INSTANCE);
            GenericStack.FAULT_TOLERANT_LIST_CODEC.parse(ops, saved).getOrThrow()
                .forEach(stack -> sftcore$catalysts.accept(stack.what(), stack.amount()));
        }
    }
}
