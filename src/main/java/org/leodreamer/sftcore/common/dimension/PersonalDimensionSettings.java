package org.leodreamer.sftcore.common.dimension;

import org.leodreamer.sftcore.common.dimension.platform.PlatformPreset;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record PersonalDimensionSettings(SkySettings sky, PlatformPreset platform) {

    public static final PersonalDimensionSettings DEFAULT = new PersonalDimensionSettings(
        SkySettings.DEFAULT, PlatformPreset.VOID
    );
    public static final Codec<PersonalDimensionSettings> CODEC = RecordCodecBuilder.create(
        instance -> instance.group(
            SkySettings.CODEC.forGetter(PersonalDimensionSettings::sky),
            PlatformPreset.CODEC.optionalFieldOf("platform", PlatformPreset.VOID)
                .forGetter(PersonalDimensionSettings::platform)
        ).apply(instance, PersonalDimensionSettings::new)
    );
}
