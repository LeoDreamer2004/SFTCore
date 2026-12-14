package org.leodreamer.sftcore.api.gui.monitor;

import net.minecraft.MethodsReturnNonnullByDefault;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import lombok.With;

import java.util.Arrays;
import java.util.function.Function;
import java.util.stream.Collectors;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@With
public record WirelessMonitorSettings(Statistics statistics, Format format, Status status, Sorting sorting) {

    public static final WirelessMonitorSettings DEFAULT = new WirelessMonitorSettings(
        Statistics.TEAM, Format.UNIT, Status.ALL, Sorting.ASCENDING
    );

    public static final Codec<WirelessMonitorSettings> CODEC = RecordCodecBuilder.create(
        instance -> instance.group(
            names(Statistics.values()).fieldOf("statistics").forGetter(WirelessMonitorSettings::statistics),
            names(Format.values()).fieldOf("format").forGetter(WirelessMonitorSettings::format),
            names(Status.values()).fieldOf("status").forGetter(WirelessMonitorSettings::status),
            names(Sorting.values()).fieldOf("sorting").forGetter(WirelessMonitorSettings::sorting)
        ).apply(instance, WirelessMonitorSettings::new)
    );

    private static <E extends Enum<E>> Codec<E> names(E[] values) {
        var byName = Arrays.stream(values).collect(Collectors.toUnmodifiableMap(Enum::name, Function.identity()));
        return Codec.stringResolver(Enum::name, byName::get);
    }
}
