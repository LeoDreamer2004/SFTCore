package org.leodreamer.sftcore.mixin.vanilla;

import org.leodreamer.sftcore.common.stage.ClientStages;

import net.minecraft.client.gui.components.PlayerTabOverlay;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(PlayerTabOverlay.class)
public abstract class PlayerTabOverlayMixin {

    @ModifyReturnValue(method = "getNameForDisplay", at = @At("RETURN"))
    private Component sftcore$addStage(Component name, PlayerInfo info) {
        return ClientStages.get(info.getProfile().getName()).decorate(name);
    }
}
