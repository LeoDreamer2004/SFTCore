package org.leodreamer.sftcore.mixin.vanilla;

import org.leodreamer.sftcore.common.stage.PlayerStages;

import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.player.Player;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(Player.class)
public abstract class PlayerMixin {

    @ModifyArg(
        method = "getDisplayName",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/player/Player;decorateDisplayNameComponent(Lnet/minecraft/network/chat/MutableComponent;)Lnet/minecraft/network/chat/MutableComponent;"
        )
    )
    private MutableComponent sftcore$addStage(MutableComponent name) {
        return PlayerStages.get((Player) (Object) this).decorate(name);
    }
}
