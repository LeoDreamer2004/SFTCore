package org.leodreamer.sftcore.common.advancement.trigger;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.common.advancement.SFTCriteriaTriggers;

import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.critereon.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.Optional;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class FormedGTMultiblockTrigger extends SimpleCriterionTrigger<FormedGTMultiblockTrigger.Instance> {

    public static final ResourceLocation ID = SFTCore.id("formed_gt_multiblock");

    @Override
    public Codec<Instance> codec() {
        return Instance.CODEC;
    }

    public void trigger(ServerPlayer player, ResourceLocation machineId) {
        this.trigger(player, instance -> instance.matches(machineId));
    }

    /**
     * Helper function to trigger the advancement for the player when a GTM multiblock is formed.
     *
     * @param machine The multiblock controller that was formed
     */
    public void trigger(MultiblockControllerMachine machine) {
        var player = TriggerUtils.findOwnerOrNearestPlayer(machine);
        if (player != null) {
            trigger(player, machine.getDefinition().getId());
        }
    }

    public record Instance(Optional<ContextAwarePredicate> player, ResourceLocation machine) implements SimpleInstance {

        public static final Codec<Instance> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(Instance::player),
                ResourceLocation.CODEC.fieldOf("machine").forGetter(Instance::machine)
            ).apply(instance, Instance::new)
        );

        public static Criterion<Instance> machine(ResourceLocation machine) {
            return SFTCriteriaTriggers.FORMED_GT_MULTIBLOCK.createCriterion(new Instance(Optional.empty(), machine));
        }

        public boolean matches(ResourceLocation machineId) {
            return machine.equals(machineId);
        }
    }
}
