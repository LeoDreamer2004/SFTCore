package org.leodreamer.sftcore.mixin.worldedit;

import com.google.common.collect.Table;
import com.sk89q.worldedit.registry.state.Property;
import com.sk89q.worldedit.world.block.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

@Pseudo
@Mixin(value = BlockState.class, remap = false)
public interface BlockStateAccessor {

    @Accessor("states")
    void sftcore$setTransitions(Table<Property<?>, Object, BlockState> states);
}
