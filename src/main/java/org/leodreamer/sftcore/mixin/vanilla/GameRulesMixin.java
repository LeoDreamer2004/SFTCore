package org.leodreamer.sftcore.mixin.vanilla;

import net.minecraft.world.level.GameRules;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(GameRules.class)
public abstract class GameRulesMixin {

    @ModifyArg(
        method = "<clinit>",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/level/GameRules$IntegerValue;create(IIILjava/util/function/BiConsumer;)Lnet/minecraft/world/level/GameRules$Type;"
        ),
        index = 0
    )
    private static int sftcore$disableSpawnChunksByDefault(int radius) {
        return 0;
    }
}
