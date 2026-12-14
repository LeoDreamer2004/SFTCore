package org.leodreamer.sftcore.mixin.vanilla;

import org.leodreamer.sftcore.common.stage.ClientStages;

import net.minecraft.network.chat.Component;
import net.minecraft.world.scores.PlayerScoreEntry;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(PlayerScoreEntry.class)
public abstract class PlayerScoreEntryMixin {

    @ModifyReturnValue(method = "ownerName", at = @At("RETURN"))
    private Component sftcore$addStage(Component name) {
        var entry = (PlayerScoreEntry) (Object) this;
        return entry.display() == null ? ClientStages.decorateScore(entry.owner(), name) : name;
    }
}
