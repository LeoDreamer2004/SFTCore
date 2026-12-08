package org.leodreamer.sftcore.common.advancement.trigger;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.common.advancement.SFTCriteriaTriggers;

import com.gregtechceu.gtceu.common.blockentity.CableBlockEntity;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.Optional;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class WireBurnedTrigger extends SimpleCriterionTrigger<WireBurnedTrigger.Instance> {

    public static final ResourceLocation ID = SFTCore.id("wire_burned");

    @Override
    public Codec<Instance> codec() {
        return Instance.CODEC;
    }

    public void trigger(ServerPlayer player) {
        this.trigger(player, instance -> true);
    }

    /**
     * Helper function to trigger the advancement for the player nearest to the burned cable.
     *
     * @param cable The cable that was burned
     */
    public void trigger(CableBlockEntity cable) {
        if (!(cable.getLevel() instanceof ServerLevel level)) {
            return;
        }
        var pos = cable.getBlockPos();
        var player = TriggerUtils.findNearestPlayer(level, pos);
        if (player instanceof ServerPlayer serverPlayer) {
            trigger(serverPlayer);
        }
    }

    public record Instance(Optional<ContextAwarePredicate> player) implements SimpleInstance {

        public static final Codec<Instance> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(Instance::player)
            ).apply(instance, Instance::new)
        );

        public static Criterion<Instance> burned() {
            return SFTCriteriaTriggers.WIRE_BURNED.createCriterion(new Instance(Optional.empty()));
        }
    }
}
