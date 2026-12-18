package org.leodreamer.sftcore.mixin.vanilla;

import net.minecraft.resources.ResourceLocation;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ResourceLocation.class)
public class ResourceLocationMixin {

    @Shadow
    @Final
    private String namespace;

    @Shadow
    @Final
    private String path;

    @Unique
    private String sftcore$string;

    @Unique
    private int sftcore$hash;

    // Avoid Iris's cancellable callback per vanilla character. Other characters still use the modded rules.
    @WrapOperation(
        method = "isValidPath",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/resources/ResourceLocation;validPathChar(C)Z")
    )
    private static boolean sftcore$validatePathChar(char c, Operation<Boolean> original) {
        return c >= 'a' && c <= 'z' || c >= '0' && c <= '9' || c == '/' || c == '_' || c == '-' || c == '.' ||
            original.call(c);
    }

    /**
     * @author LeoDreamer
     * @reason Avoid repeated allocation for immutable resource identifiers.
     */
    @Override
    @Overwrite
    public String toString() {
        var result = sftcore$string;
        if (result == null) {
            sftcore$string = result = namespace + ":" + path;
        }
        return result;
    }

    /**
     * @author LeoDreamer
     * @reason Reuse the vanilla hash without changing identifier validation or equality.
     */
    @Override
    @Overwrite(remap = false)
    public int hashCode() {
        int result = sftcore$hash;
        if (result == 0) {
            sftcore$hash = result = 31 * namespace.hashCode() + path.hashCode();
        }
        return result;
    }
}
