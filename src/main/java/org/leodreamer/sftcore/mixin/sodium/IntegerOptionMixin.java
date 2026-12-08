package org.leodreamer.sftcore.mixin.sodium;

import net.minecraft.network.chat.contents.TranslatableContents;

import net.caffeinemc.mods.sodium.api.config.option.Range;
import net.caffeinemc.mods.sodium.api.config.option.SteppedValidator;
import net.caffeinemc.mods.sodium.client.config.structure.IntegerOption;
import net.caffeinemc.mods.sodium.client.config.value.DependentValue;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(value = IntegerOption.class, remap = false)
public abstract class IntegerOptionMixin {

    @Shadow
    @Final
    @Mutable
    private DependentValue<? extends SteppedValidator> validator;

    /**
     * Self implementation for the mod Better Brightness Slidebar
     */
    @Inject(method = "<init>", at = @At("RETURN"))
    private void sftcore$extendGammaRange(CallbackInfo ci) {
        var option = (IntegerOption) (Object) this;
        if (
            option.getName().getContents() instanceof TranslatableContents caption &&
                "options.gamma".equals(caption.getKey())
        ) {
            var range = new Range(-100, 1200, 5);
            validator = config -> range;
        }
    }
}
