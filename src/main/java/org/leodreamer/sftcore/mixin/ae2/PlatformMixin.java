package org.leodreamer.sftcore.mixin.ae2;

import appeng.util.Platform;
import net.createmod.ponder.api.level.PonderLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(value = Platform.class, remap = false)
public class PlatformMixin {

    // AE2 still looks up the Ponder world class from before Ponder became a standalone mod.
    @ModifyConstant(
        method = "<clinit>",
        constant = @Constant(stringValue = "com.simibubi.create.foundation.ponder.PonderWorld")
    )
    private static String sftcore$useCurrentPonderLevel(String className) {
        return PonderLevel.class.getName();
    }
}
