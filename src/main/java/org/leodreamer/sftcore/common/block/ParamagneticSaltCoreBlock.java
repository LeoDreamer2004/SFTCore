package org.leodreamer.sftcore.common.block;

import com.gregtechceu.gtceu.api.multiblock.pattern.IStructureChangeIgnored;

import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;

import java.util.Locale;

public final class ParamagneticSaltCoreBlock extends TransparentBlock implements IStructureChangeIgnored {

    public static final EnumProperty<Phase> PHASE = EnumProperty.create("phase", Phase.class);

    public ParamagneticSaltCoreBlock(Properties properties) {
        super(properties.noOcclusion());
        registerDefaultState(defaultBlockState().setValue(PHASE, Phase.IDLE));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(PHASE);
    }

    public enum Phase implements StringRepresentable {

        IDLE,
        MAGNETIZING,
        DEMAGNETIZING;

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }
}
