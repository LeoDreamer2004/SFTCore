package org.leodreamer.sftcore.api.pattern;

import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;

import net.minecraft.world.level.block.Block;

import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;

import java.lang.reflect.Modifier;

public final class Hatch {

    private Hatch() {}

    public static ObjectOpenHashSet<Block> getBlockSet() {
        return BlocksHolder.BLOCKS;
    }

    private static class BlocksHolder {

        private static final ObjectOpenHashSet<Block> BLOCKS = collect();

        private static ObjectOpenHashSet<Block> collect() {
            var blocks = new ObjectOpenHashSet<Block>();
            try {
                for (var field : PartAbility.class.getDeclaredFields()) {
                    if (Modifier.isStatic(field.getModifiers()) && field.getType() == PartAbility.class) {
                        var ability = (PartAbility) field.get(null);
                        if (ability != null) {
                            blocks.addAll(ability.getAllBlocks());
                        }
                    }
                }
            } catch (IllegalAccessException exception) {
                throw new IllegalStateException("Cannot collect hatch blocks", exception);
            }
            return blocks;
        }
    }
}
