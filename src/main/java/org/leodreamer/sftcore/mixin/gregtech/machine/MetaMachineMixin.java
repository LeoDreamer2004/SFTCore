package org.leodreamer.sftcore.mixin.gregtech.machine;

import org.leodreamer.sftcore.integration.gregtech.MachineTickTime;

import com.gregtechceu.gtceu.api.item.spoilage.SpoilUtils;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.trait.MachineTrait;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableItemStackHandler;

import net.minecraft.MethodsReturnNonnullByDefault;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(value = MetaMachine.class, remap = false)
public abstract class MetaMachineMixin implements MachineTickTime.Source {

    @Unique
    private static final boolean sftcore$spoilageEnabled = SpoilUtils.spoilageEnabled();

    @Shadow
    public abstract long getOffsetTimer();

    @Unique
    @Nullable
    private MachineTickTime sftcore$tickTime;

    @Override
    public double sftcore$observeTickMicros() {
        long tick = getOffsetTimer();
        if (sftcore$tickTime == null || sftcore$tickTime.expired(tick)) {
            sftcore$tickTime = new MachineTickTime();
        }
        return sftcore$tickTime.observe(tick);
    }

    @WrapMethod(method = "serverTick")
    private void sftcore$measureTick(Operation<Void> original) {
        var timing = sftcore$tickTime;
        if (timing != null) {
            long tick = getOffsetTimer();
            if (!timing.expired(tick)) {
                long start = System.nanoTime();
                original.call();
                timing.record(tick, System.nanoTime() - start);
                return;
            }
            sftcore$tickTime = null;
        }
        original.call();
    }

    // GTM scans these inventories independently of its spoilage event listeners.
    @WrapOperation(
        method = "executeTick",
        at = @At(
            value = "INVOKE",
            target = "Lcom/gregtechceu/gtceu/api/machine/MetaMachine;getTraits(Ljava/lang/Class;)Ljava/util/List;"
        )
    )
    private <T extends MachineTrait> List<T> sftcore$getSpoilageHandlers(
        MetaMachine machine, Class<T> type, Operation<List<T>> original
    ) {
        if (!sftcore$spoilageEnabled && type == NotifiableItemStackHandler.class) {
            return List.of();
        }
        return original.call(machine, type);
    }
}
