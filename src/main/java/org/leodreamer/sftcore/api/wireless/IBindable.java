package org.leodreamer.sftcore.api.wireless;

import net.minecraft.MethodsReturnNonnullByDefault;

import org.jetbrains.annotations.Nullable;

import java.util.UUID;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public interface IBindable {

    @Nullable
    UUID getUUID();

    default boolean cover() {
        return false;
    }

    default boolean display() {
        return true;
    }
}
