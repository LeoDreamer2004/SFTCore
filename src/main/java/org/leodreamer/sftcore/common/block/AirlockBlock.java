package org.leodreamer.sftcore.common.block;

import com.gregtechceu.gtceu.api.multiblock.pattern.IStructureChangeIgnored;

import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.properties.BlockSetType;

/** A hand-operated metal door. Habitats track pressure without rechecking the whole structure on each swing. */
public final class AirlockBlock extends DoorBlock implements IStructureChangeIgnored {

    public AirlockBlock(Properties properties) {
        super(BlockSetType.COPPER, properties);
    }
}
