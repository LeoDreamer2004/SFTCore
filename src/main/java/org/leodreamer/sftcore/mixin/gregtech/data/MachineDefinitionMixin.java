package org.leodreamer.sftcore.mixin.gregtech.data;

import org.leodreamer.sftcore.common.data.machine.GTMultimachineTweaks;

import com.gregtechceu.gtceu.api.machine.MachineDefinition;

import net.minecraft.resources.ResourceLocation;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(value = MachineDefinition.class, remap = false)
public class MachineDefinitionMixin {

    @ModifyVariable(method = "<init>", at = @At("HEAD"), argsOnly = true)
    private static MachineDefinition.Properties sftcore$configureMachine(
        MachineDefinition.Properties properties, ResourceLocation id, MachineDefinition.Properties original
    ) {
        GTMultimachineTweaks.apply(id, properties);
        return properties;
    }
}
