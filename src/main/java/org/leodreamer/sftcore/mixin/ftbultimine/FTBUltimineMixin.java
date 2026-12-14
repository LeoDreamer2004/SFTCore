package org.leodreamer.sftcore.mixin.ftbultimine;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import dev.ftb.mods.ftbultimine.FTBUltimine;
import dev.ftb.mods.ftbultimine.FTBUltiminePlayerData;
import dev.ftb.mods.ftbultimine.api.util.CanUltimineResult;
import dev.ftb.mods.ftbultimine.config.FTBUltimineServerConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;
import java.util.UUID;

@Mixin(value = FTBUltimine.class, remap = false)
public abstract class FTBUltimineMixin {

    @Shadow
    private Map<UUID, FTBUltiminePlayerData> cachedDataMap;

    @WrapOperation(
        method = "blockBroken", at = @At(
            value = "INVOKE",
            target = "Ldev/ftb/mods/ftbultimine/FTBUltimine;canUltimine(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Ldev/ftb/mods/ftbultimine/api/util/CanUltimineResult;"
        )
    )
    private CanUltimineResult sftcore$checkPressed(
        FTBUltimine instance, Player player, BlockPos pos, BlockState state,
        Operation<CanUltimineResult> original
    ) {
        var data = cachedDataMap.get(player.getUUID());
        return data != null && data.isPressed() ? original.call(instance, player, pos, state) :
            CanUltimineResult.OTHER_RESTRICTION;
    }

    @Inject(method = "breakBlocksInShape", at = @At("HEAD"))
    private static void sftcore$readToolRules(CallbackInfo ci, @Share("checkTool") LocalBooleanRef checkTool) {
        checkTool.set(
            FTBUltimineServerConfig.REQUIRE_TOOL.get() ||
                FTBUltimineServerConfig.REQUIRE_VALID_TOOL_FOR_BLOCK.get()
        );
    }

    @WrapOperation(
        method = "breakBlocksInShape", at = @At(
            value = "INVOKE",
            target = "Ldev/ftb/mods/ftbultimine/FTBUltimine;isValidTool(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Z"
        )
    )
    private static boolean sftcore$checkTool(
        Player player, BlockPos pos, BlockState state, Operation<Boolean> original,
        @Share("checkTool") LocalBooleanRef checkTool
    ) {
        return !checkTool.get() || original.call(player, pos, state);
    }
}
