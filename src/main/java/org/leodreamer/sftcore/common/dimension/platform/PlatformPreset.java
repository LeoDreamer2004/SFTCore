package org.leodreamer.sftcore.common.dimension.platform;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.util.StringRepresentable;

import com.google.common.base.Suppliers;
import com.mojang.serialization.Codec;

import java.util.Locale;
import java.util.function.Supplier;

@MethodsReturnNonnullByDefault
public enum PlatformPreset implements StringRepresentable {

    VOID,
    GRID,
    UTILITY,
    GARDEN,
    FACTORY,
    DOCKS;

    public static final Codec<PlatformPreset> CODEC = StringRepresentable.fromEnum(PlatformPreset::values);

    private final Supplier<PlatformTile> tile = Suppliers.memoize(() -> PlatformTile.load(this));

    @Override
    public String getSerializedName() {
        return name().toLowerCase(Locale.ROOT);
    }

    public PlatformTile tile() {
        return tile.get();
    }
}
