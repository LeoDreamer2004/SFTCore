package org.leodreamer.sftcore.mixin.ftbultimine;

import org.leodreamer.sftcore.integration.ftbultimine.VeinSearch;

import net.minecraft.core.BlockPos;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.ftb.mods.ftbultimine.BlockSelectionRegistry;
import dev.ftb.mods.ftbultimine.FTBUltiminePlayerData;
import dev.ftb.mods.ftbultimine.api.shape.Shape;
import dev.ftb.mods.ftbultimine.api.shape.ShapeContext;
import dev.ftb.mods.ftbultimine.shape.BlockMatchers;
import dev.ftb.mods.ftbultimine.shape.ShapelessShape;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(value = FTBUltiminePlayerData.class, remap = false)
public abstract class FTBUltiminePlayerDataMixin {

    @Unique
    @Nullable
    private VeinSearch sftcore$preview;

    @Inject(method = { "setPressed", "cycleShape" }, at = @At("HEAD"))
    private void sftcore$releasePreview(CallbackInfo ci) {
        sftcore$preview = null;
    }

    @WrapOperation(
        method = "updateBlocks", at = @At(
            value = "INVOKE",
            target = "Ldev/ftb/mods/ftbultimine/api/shape/Shape;getBlocks(Ldev/ftb/mods/ftbultimine/api/shape/ShapeContext;)Ljava/util/List;"
        )
    )
    private List<BlockPos> sftcore$select(
        Shape shape, ShapeContext context, Operation<List<BlockPos>> original,
        @Local(argsOnly = true) boolean preview
    ) {
        var previous = sftcore$preview;
        sftcore$preview = null;
        if (
            shape.getClass() != ShapelessShape.class ||
                (context.matcher() != BlockMatchers.MATCH_BY_BLOCK &&
                    context.matcher() != BlockMatchers.MATCH_BY_TAGS_SHAPELESS) ||
                !BlockSelectionRegistry.INSTANCE.getHandlers().isEmpty()
        ) {
            return original.call(shape, context);
        }
        if (!preview && previous != null && previous.validFor(context)) {
            return previous.getBlocks();
        }
        var search = new VeinSearch(context);
        if (preview && context.maxBlocks() <= 4096) {
            sftcore$preview = search;
        }
        return search.getBlocks();
    }
}
