package org.leodreamer.sftcore.common.config;

import lombok.Getter;
import org.leodreamer.sftcore.SFTCore;

import net.minecraft.MethodsReturnNonnullByDefault;

import net.neoforged.neoforge.common.ModConfigSpec;
import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;

import java.util.LinkedHashMap;
import java.util.Map;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
final class SFTConfigBuilder extends ModConfigSpec.Builder {

    static final String PREFIX = SFTCore.MOD_ID + ".configuration.";

    @RegisterLanguage("SFTCore Settings")
    private static final String TITLE = PREFIX + "title";

    @Getter
    private final Map<String, String> language = new LinkedHashMap<>();

    // Capture the description before NeoForge appends range or enum metadata to the TOML comment.
    private ModConfigSpec.Builder describe(String name, String label, String description) {
        String key = PREFIX + name;
        if (language.putIfAbsent(key, label) != null) {
            throw new IllegalArgumentException("Duplicate configuration key " + key);
        }
        language.put(key + ".tooltip", description);
        return comment(description);
    }

    void push(String name, String label, String description) {
        describe(name, label, description).push(name);
    }

    ModConfigSpec.BooleanValue define(String name, boolean value, String label, String description) {
        return describe(name, label, description).define(name, value);
    }

    <T extends Enum<T>> ModConfigSpec.EnumValue<T> defineEnum(String name, T value, String label, String description) {
        return describe(name, label, description).defineEnum(name, value);
    }

    ModConfigSpec.IntValue defineInRange(String name, int value, int min, int max, String label, String description) {
        return describe(name, label, description).defineInRange(name, value, min, max);
    }

    ModConfigSpec.DoubleValue defineInRange(
        String name, double value, double min, double max, String label, String description
    ) {
        return describe(name, label, description).defineInRange(name, value, min, max);
    }
}
