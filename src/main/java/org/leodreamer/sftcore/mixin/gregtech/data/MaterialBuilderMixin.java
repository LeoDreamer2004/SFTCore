package org.leodreamer.sftcore.mixin.gregtech.data;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.common.data.SFTTools;

import com.gregtechceu.gtceu.api.data.chemical.material.MaterialBuilder;
import com.gregtechceu.gtceu.api.data.chemical.material.properties.ToolProperty;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.resources.ResourceLocation;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(value = MaterialBuilder.class, remap = false)
public class MaterialBuilderMixin {

    @Shadow
    @Final
    private ResourceLocation resourceLocation;

    @Inject(method = "toolStats", at = @At("HEAD"), remap = false)
    private void allowNeutroniumForVajra(ToolProperty toolProperty, CallbackInfoReturnable<MaterialBuilder> cir) {
        if (resourceLocation.getPath().contains("neutronium")) {
            SFTCore.LOGGER.info("Adding Vajra tool type to Neutronium material");
            toolProperty.addTypes(SFTTools.VAJRA);
        }
    }
}
