package org.leodreamer.sftcore.mixin.ftbquests;

import org.leodreamer.sftcore.common.stage.PlayerStages;
import org.leodreamer.sftcore.integration.ftbquests.QuestScanner;

import net.minecraft.MethodsReturnNonnullByDefault;

import dev.ftb.mods.ftbquests.quest.BaseQuestFile;
import dev.ftb.mods.ftbquests.quest.TeamData;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Date;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(value = TeamData.class, remap = false)
public abstract class TeamDataMixin implements QuestScanner.Holder {

    @Unique
    @Nullable
    private QuestScanner sftcore$scanner;

    @Override
    public QuestScanner sftcore$questScanner() {
        if (sftcore$scanner == null) {
            sftcore$scanner = new QuestScanner();
        }
        return sftcore$scanner;
    }

    @Inject(method = "clearCachedProgress", at = @At("HEAD"))
    private void sftcore$invalidateQuestScanner(CallbackInfo ci) {
        sftcore$scanner = null;
    }

    @Shadow
    public abstract BaseQuestFile getFile();

    // Forced completions and resets bypass ObjectCompletedEvent.QUEST.
    @Inject(method = "setCompleted", at = @At("RETURN"))
    private void sftcore$onCompletionChanged(long questId, @Nullable Date time, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ() && getFile().isServerSide()) {
            sftcore$scanner = null;
            PlayerStages.onQuestProgressChanged(questId);
        }
    }
}
