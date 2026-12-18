package org.leodreamer.sftcore.mixin.gregtech.recipe;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.utils.codec.DispatchedMapCodec;

import net.minecraft.MethodsReturnNonnullByDefault;

import com.mojang.datafixers.util.Pair;
import com.mojang.datafixers.util.Unit;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.Lifecycle;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

import java.util.Map;
import java.util.function.Function;
import java.util.stream.Stream;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(value = DispatchedMapCodec.class, remap = false)
public abstract class DispatchedMapCodecMixin<K, V> {

    @Shadow
    public abstract Codec<K> keyCodec();

    @Shadow
    public abstract Function<K, Codec<? extends V>> valueCodecFunction();

    /**
     * @author LeoDreamer
     * @reason Return the decoded map directly and collect missed input only when an entry fails.
     */
    @Overwrite
    public <T> DataResult<Pair<Map<K, V>, T>> decode(DynamicOps<T> ops, T input) {
        return ops.getMap(input).flatMap(map -> {
            var entries = new Object2ObjectArrayMap<K, V>();
            var result = DataResult.success(Unit.INSTANCE, Lifecycle.stable());
            Stream.Builder<Pair<T, T>> failed = null;
            var iterator = map.entries().iterator();
            while (iterator.hasNext()) {
                var raw = iterator.next();
                var key = keyCodec().parse(ops, raw.getFirst());
                var value = key.flatMap(k -> valueCodecFunction().apply(k).parse(ops, raw.getSecond()));
                var entry = key.apply2stable(Pair::of, value);
                var parsed = entry.resultOrPartial(GTCEu.LOGGER::error);
                if (parsed.isPresent()) {
                    var pair = parsed.get();
                    if (entries.putIfAbsent(pair.getFirst(), pair.getSecond()) != null) {
                        entry = DataResult.error(() -> "Duplicate entry for key: '" + pair.getFirst() + "'");
                    }
                }
                if (entry.error().isPresent()) {
                    if (failed == null) {
                        failed = Stream.builder();
                    }
                    failed.add(raw);
                }
                result = result.apply2stable((unit, ignored) -> unit, entry);
            }

            var pair = Pair.<Map<K, V>, T>of(entries, input);
            if (failed == null) {
                return DataResult.success(pair, result.lifecycle());
            }
            var errors = ops.createMap(failed.build());
            return result.map(ignored -> pair).setPartial(pair).mapError(error -> error + " missed input: " + errors);
        });
    }
}
