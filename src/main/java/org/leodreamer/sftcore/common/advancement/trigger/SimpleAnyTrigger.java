package org.leodreamer.sftcore.common.advancement.trigger;

import lombok.Getter;
import org.leodreamer.sftcore.SFTCore;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.critereon.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.Optional;

import javax.annotation.ParametersAreNonnullByDefault;

@Getter
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class SimpleAnyTrigger extends SimpleCriterionTrigger<SimpleAnyTrigger.Instance> {

    protected final ResourceLocation id;

    public SimpleAnyTrigger(ResourceLocation id) {
        this.id = id;
    }

    public SimpleAnyTrigger(String id) {
        this(SFTCore.id(id));
    }

    @Override
    public Codec<Instance> codec() {
        return Instance.CODEC;
    }

    public Criterion<Instance> instance() {
        return createCriterion(new Instance(Optional.empty()));
    }

    public void trigger(ServerPlayer player) {
        this.trigger(player, instance -> true);
    }

    public record Instance(Optional<ContextAwarePredicate> player) implements SimpleInstance {

        public static final Codec<Instance> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(Instance::player)
            ).apply(instance, Instance::new)
        );
    }
}
