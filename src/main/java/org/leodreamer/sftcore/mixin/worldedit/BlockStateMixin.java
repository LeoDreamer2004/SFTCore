package org.leodreamer.sftcore.mixin.worldedit;

import org.leodreamer.sftcore.integration.worldedit.PropertyStateIndex;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.sk89q.worldedit.registry.state.Property;
import com.sk89q.worldedit.world.block.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Pseudo
@Mixin(value = BlockState.class, remap = false)
public class BlockStateMixin {

    @WrapOperation(
        method = "generateStateMap",
        at = @At(
            value = "INVOKE",
            target = "Lcom/sk89q/worldedit/world/block/BlockState;populate(Ljava/util/Map;)V"
        )
    )
    private static void sftcore$indexStateTransitions(
        BlockState state, Map<Map<Property<?>, Object>, BlockState> stateMap, Operation<Void> original,
        @Share("stateIndex") LocalRef<PropertyStateIndex<Property<?>, BlockState>> sharedIndex,
        @Share("stateIndexInitialized") LocalBooleanRef initialized
    ) {
        if (!initialized.get()) {
            var properties = new ArrayList<>(state.getStates().keySet());
            var choices = new ArrayList<List<?>>();
            for (var property : properties) {
                choices.add(property.getValues());
            }
            sharedIndex.set(PropertyStateIndex.create(properties, choices, stateMap));
            initialized.set(true);
        }
        var index = sharedIndex.get();
        if (index == null) {
            // Keep the original path for a non-Cartesian state map supplied by another mod.
            original.call(state, stateMap);
            return;
        }
        ((BlockStateAccessor) state).sftcore$setTransitions(index.transitions(state.getStates()));
    }
}
