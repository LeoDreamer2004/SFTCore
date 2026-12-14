package org.leodreamer.sftcore.common.item.mekterminal;

import org.leodreamer.sftcore.common.data.SFTDataComponents;
import org.leodreamer.sftcore.common.item.mekterminal.config.BuilderBaseConfig;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.world.item.ItemStack;

import com.mojang.serialization.Codec;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import javax.annotation.ParametersAreNonnullByDefault;

/** Resolves each machine's editable configuration once per build, preview or UI session. */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class MekTerminalData {

    public record Settings(Map<String, Map<String, Integer>> machines) {

        private static final Settings EMPTY = new Settings(Map.of());
        public static final Codec<Settings> CODEC = Codec.unboundedMap(
            Codec.STRING, Codec.unboundedMap(Codec.STRING, Codec.INT)
        ).xmap(Settings::new, Settings::machines);

        public Settings {
            machines = machines.entrySet().stream()
                .collect(Collectors.toUnmodifiableMap(Map.Entry::getKey, entry -> Map.copyOf(entry.getValue())));
        }

        private Settings withMachine(String machine, Map<String, Integer> values) {
            var updated = new HashMap<>(machines);
            updated.put(machine, values);
            return new Settings(updated);
        }
    }

    private final Settings settings;
    private final Map<Class<? extends BuilderBaseConfig>, BuilderBaseConfig> resolved = new HashMap<>();

    private MekTerminalData(ItemStack terminal) {
        settings = terminal.getOrDefault(SFTDataComponents.MEK_TERMINAL_CONFIG, Settings.EMPTY);
    }

    public static MekTerminalData read(ItemStack terminal) {
        return new MekTerminalData(terminal);
    }

    public <C extends BuilderBaseConfig> C resolve(Class<C> type, Function<MekTerminalData, C> factory) {
        return type.cast(resolved.computeIfAbsent(type, ignored -> factory.apply(this)));
    }

    public Map<String, Integer> settings(String machine) {
        return settings.machines().getOrDefault(machine, Map.of());
    }

    public static void saveConfig(ItemStack terminal, String machine, Map<String, Integer> settings) {
        // Other tabs may have saved since this one opened. Merge into the latest component.
        terminal.update(
            SFTDataComponents.MEK_TERMINAL_CONFIG.get(), Settings.EMPTY,
            current -> current.withMachine(machine, settings)
        );
    }
}
