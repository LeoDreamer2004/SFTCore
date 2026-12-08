package org.leodreamer.sftcore.mixin.vanilla;

import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.network.chat.Component;

import com.mojang.serialization.Codec;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Options.class)
public abstract class OptionsGammaMixin {

    @Shadow
    @Final
    @Mutable
    private OptionInstance<Double> gamma;

    @Inject(
        method = "<init>",
        at = @At(
            value = "FIELD",
            target = "Lnet/minecraft/client/Options;gamma:Lnet/minecraft/client/OptionInstance;",
            opcode = Opcodes.PUTFIELD,
            shift = At.Shift.AFTER
        )
    )
    private void sftcore$extendGamma(CallbackInfo ci) {
        // Reuse the vanilla slider, mapping its unit interval to -1..12 in steps of 0.05.
        var values = OptionInstance.UnitDouble.INSTANCE.xmap(
            value -> Math.round(value * 260) / 20.0 - 1.0,
            value -> (value + 1.0) / 13.0
        );
        gamma = new OptionInstance<>(
            "options.gamma", OptionInstance.noTooltip(),
            (caption, value) -> Component.translatable("options.percent_value", caption, Math.round(value * 100)),
            values, Codec.doubleRange(-1, 12), 0.5, value -> {}
        );
    }
}
