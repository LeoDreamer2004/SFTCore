package org.leodreamer.sftcore.mixin.vanilla;

import org.leodreamer.sftcore.client.gui.dimension.PersonalDimensionNames;
import org.leodreamer.sftcore.common.data.lang.TooltipEntry;

import net.minecraft.client.resources.language.ClientLanguage;
import net.minecraft.network.chat.Component;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.Map;
import java.util.Objects;

@Mixin(ClientLanguage.class)
public abstract class ClientLanguageMixin {

    @ModifyReturnValue(method = "has", at = @At("RETURN"))
    private boolean sftcore$hasPersonalDimension(boolean found, String key) {
        return found || PersonalDimensionNames.owner(key) != null;
    }

    @ModifyReturnValue(method = "getOrDefault", at = @At("RETURN"))
    private String sftcore$personalDimension(String value, String key, String fallback) {
        var owner = PersonalDimensionNames.owner(key);
        return owner != null && Objects.equals(value, fallback) ? PersonalDimensionNames.translate(owner) : value;
    }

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
