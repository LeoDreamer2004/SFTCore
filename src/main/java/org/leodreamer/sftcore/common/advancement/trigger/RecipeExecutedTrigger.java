package org.leodreamer.sftcore.common.advancement.trigger;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.common.advancement.SFTCriteriaTriggers;

import com.gregtechceu.gtceu.api.machine.MetaMachine;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class RecipeExecutedTrigger extends SimpleCriterionTrigger<RecipeExecutedTrigger.Instance> {

    public static final ResourceLocation ID = SFTCore.id("recipe_executed");
    // Cache of recipe IDs that are currently being watched by any instance of this trigger,
    // used to quickly skip triggering when a recipe is executed that no instance cares about
    private static final Set<ResourceLocation> WATCHED_RECIPES = ConcurrentHashMap.newKeySet();

    @Override
    public Codec<Instance> codec() {
        return Instance.CODEC;
    }

    public void trigger(ServerPlayer player, ResourceLocation recipeId) {
        this.trigger(player, instance -> instance.matches(recipeId));
    }

    public void trigger(MetaMachine machine, ResourceLocation recipeId) {
        if (!WATCHED_RECIPES.contains(recipeId)) {
            return; // cheap check first
        }

        var player = TriggerUtils.findOwnerOrNearestPlayer(machine);

        if (player != null) {
            trigger(player, recipeId);
        }
    }

    public record Instance(Optional<ContextAwarePredicate> player, Set<ResourceLocation> recipes)
        implements SimpleInstance {

        private static final Codec<Set<ResourceLocation>> RECIPE_SET = ResourceLocation.CODEC.listOf()
            .xmap(Set::copyOf, List::copyOf)
            .validate(
                recipes -> recipes.isEmpty() ? DataResult.error(() -> "Expected at least one recipe id") :
                    DataResult.success(recipes)
            );
        private static final Codec<Instance> MULTIPLE = RecordCodecBuilder.create(
            instance -> instance.group(
                EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(Instance::player),
                RECIPE_SET.fieldOf("recipes").forGetter(Instance::recipes)
            ).apply(instance, Instance::new)
        );
        private static final Codec<Instance> SINGLE = RecordCodecBuilder.create(
            instance -> instance.group(
                EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(Instance::player),
                ResourceLocation.CODEC.xmap(Set::of, recipes -> recipes.iterator().next())
                    .fieldOf("recipe").forGetter(Instance::recipes)
            ).apply(instance, Instance::new)
        );
        public static final Codec<Instance> CODEC = Codec.withAlternative(MULTIPLE, SINGLE);

        public Instance {
            if (recipes.isEmpty()) {
                throw new IllegalArgumentException("RecipeExecutedTrigger requires at least one recipe id");
            }

            recipes = Set.copyOf(recipes);
            WATCHED_RECIPES.addAll(recipes);
        }

        public static Criterion<Instance> recipes(ResourceLocation... recipes) {
            return SFTCriteriaTriggers.RECIPE_EXECUTED.createCriterion(
                new Instance(Optional.empty(), Set.copyOf(Arrays.asList(recipes)))
            );
        }

        public boolean matches(ResourceLocation recipeId) {
            return recipes.contains(recipeId);
        }
    }
}
