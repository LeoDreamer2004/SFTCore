package org.leodreamer.sftcore.mixin.fusion;

import org.leodreamer.sftcore.common.config.SFTStartupConfig;
import org.leodreamer.sftcore.integration.IntegrateMods;
import org.leodreamer.sftcore.integration.rechiseled.RechiseledPackResources;

import com.google.gson.JsonObject;
import com.supermartijn642.fusion.api.texture.types.connecting.predicates.ConnectionPredicate;
import com.supermartijn642.fusion.api.texture.types.connecting.predicates.DefaultConnectionPredicates;
import com.supermartijn642.fusion.texture.types.connecting.predicates.ConnectionPredicateRegistryImpl;
import net.neoforged.fml.ModList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(value = ConnectionPredicateRegistryImpl.class, remap = false)
public abstract class ConnectionPredicateRegistryMixin {

    // Full blocks also test for neighbouring stairs and slabs. Resolve only those leaves to false.
    @Inject(method = "deserializePredicate", at = @At("HEAD"), cancellable = true)
    private static void sftcore$skipDisabledShapes(JsonObject json, CallbackInfoReturnable<ConnectionPredicate> cir) {
        if (!sftcore$matchesOnlyDisabledShapes(json)) {
            return;
        }
        var type = json.get("type");
        if (
            type != null && type.isJsonPrimitive() &&
                ("fusion:match_block".equals(type.getAsString()) || "fusion:match_state".equals(type.getAsString())) &&
                ModList.get().isLoaded(IntegrateMods.RECHISELED) &&
                !SFTStartupConfig.ENABLE_RECHISELED_STAIRS_AND_SLABS.getAsBoolean()
        ) {
            cir.setReturnValue(DefaultConnectionPredicates.never());
        }
    }

    @Unique
    private static boolean sftcore$matchesOnlyDisabledShapes(JsonObject json) {
        if (json.has("block")) {
            return RechiseledPackResources.isShape(json.get("block"));
        }
        // Copper models group all eight weathering and waxing variants in one predicate.
        var blocks = json.get("blocks");
        if (blocks == null || !blocks.isJsonArray() || blocks.getAsJsonArray().isEmpty()) {
            return false;
        }
        for (var block : blocks.getAsJsonArray()) {
            if (!RechiseledPackResources.isShape(block)) {
                return false;
            }
        }
        return true;
    }
}
