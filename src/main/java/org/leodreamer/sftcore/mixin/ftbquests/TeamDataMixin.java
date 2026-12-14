package org.leodreamer.sftcore.mixin.ftbquests;

import org.leodreamer.sftcore.common.stage.PlayerStages;

import dev.ftb.mods.ftbquests.quest.BaseQuestFile;
import dev.ftb.mods.ftbquests.quest.TeamData;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Date;

@Mixin(value = TeamData.class, remap = false)
public abstract class TeamDataMixin {

    @Shadow
    public abstract BaseQuestFile getFile();

    // Forced completions and resets bypass ObjectCompletedEvent.QUEST.
    @Inject(method = "setCompleted", at = @At("RETURN"))
    private void sftcore$onCompletionChanged(long questId, @Nullable Date time, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ() && getFile().isServerSide()) {
            PlayerStages.onQuestProgressChanged(questId);
        }
    }
}
