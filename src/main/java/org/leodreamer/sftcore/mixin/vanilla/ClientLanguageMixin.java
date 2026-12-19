package org.leodreamer.sftcore.mixin.vanilla;

import org.leodreamer.sftcore.common.data.lang.TooltipEntry;

import net.minecraft.client.resources.language.ClientLanguage;
import net.minecraft.network.chat.Component;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.Map;

@Mixin(ClientLanguage.class)
public abstract class ClientLanguageMixin {

    @ModifyArg(
        method = "loadFrom",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/resources/language/ClientLanguage;<init>(Ljava/util/Map;ZLjava/util/Map;)V"
        ),
        index = 2
    )
    private static Map<String, Component> sftcore$tooltipEntries(
        Map<String, String> storage, boolean defaultRightToLeft, Map<String, Component> componentStorage
    ) {
        return TooltipEntry.translations(storage, componentStorage);
    }
}
