package org.leodreamer.sftcore.mixin.vanilla;

import net.minecraft.resources.ResourceLocation;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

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
