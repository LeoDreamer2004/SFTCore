package org.leodreamer.sftcore.common.block;

import com.gregtechceu.gtceu.api.multiblock.MultiPredicate;
import com.gregtechceu.gtceu.api.multiblock.Predicates;
import com.gregtechceu.gtceu.api.multiblock.pattern.IStructureChangeIgnored;
import com.gregtechceu.gtceu.api.multiblock.util.BlockInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;

import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Locale;

import static com.gregtechceu.gtceu.api.block.property.GTBlockStateProperties.ACTIVE;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING;
import static org.leodreamer.sftcore.common.data.SFTBlocks.WAFER_STAGE;

/** One inventory item per component. The pattern selects its installed profile. */
public abstract class OpticalComponentBlock extends Block implements IStructureChangeIgnored {

    public enum Profile implements StringRepresentable {

        PLAIN,
        FLOW,
        X,
        Y,
        Z,
        XY_POS,
        XY_NEG,
        XZ_POS,
        XZ_NEG,
        YZ_POS,
        YZ_NEG,
        IR,
        GREEN,
        FRONT,
        BACK,
        LEFT,
        RIGHT,
        TILE_0,
        TILE_1,
        TILE_2,
        TILE_3,
        TILE_4,
        TILE_5,
        TILE_6,
        TILE_7,
        TILE_8;

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    private OpticalComponentBlock(Properties properties) {
        super(properties);
        var state = defaultBlockState().setValue(FACING, Direction.NORTH);
        if (state.hasProperty(ACTIVE)) {
            state = state.setValue(ACTIVE, false);
        }
        if (state.hasProperty(profile())) {
            state = state.setValue(profile(), profile().getPossibleValues().iterator().next());
        }
        registerDefaultState(state);
    }

    public static Block create(Properties properties, boolean animated, Profile... profiles) {
        var property = EnumProperty.create("profile", Profile.class, List.of(profiles));
        return new OpticalComponentBlock(properties) {

            @Override
            protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
                super.createBlockStateDefinition(builder);
                if (animated) {
                    builder.add(ACTIVE);
                }
            }

            @Override
            public EnumProperty<Profile> profile() {
                return property;
            }
        };
    }

    // Block builds its state definition during super construction.
    public abstract EnumProperty<Profile> profile();

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(FACING);
        if (profile().getPossibleValues().size() > 1) {
            builder.add(profile());
        }
    }

    public static MultiPredicate component(Block block, Profile profile) {
        var part = (OpticalComponentBlock) block;
        if (!part.profile().getPossibleValues().contains(profile)) {
            throw new IllegalArgumentException("Unsupported profile " + profile + " on " + block);
        }
        var preview = block.defaultBlockState();
        if (preview.hasProperty(part.profile())) {
            preview = preview.setValue(part.profile(), profile);
        }
        return Predicates.builder("OpticalComponent")
            .predicate(context -> context.state().is(block))
            .candidates(new BlockInfo(preview)).toMultiPredicate();
    }

    public boolean lightsUp(BlockState state) {
        return state.hasProperty(ACTIVE) && state.getOptionalValue(profile()).orElse(null) != Profile.PLAIN;
    }

    @Override
    public BlockState getAppearance(
        BlockState state, BlockAndTintGetter level, BlockPos pos, Direction side,
        @Nullable BlockState queryState, @Nullable BlockPos queryPos
    ) {
        // The wafer stage tile selects only the top artwork. CTM should still distinguish facing.
        return this == WAFER_STAGE.get() ? state.setValue(profile(), Profile.TILE_0) : state;
    }

    @Override
    protected boolean skipRendering(BlockState state, BlockState neighbor, Direction side) {
        if (neighbor.is(this) && state.getOptionalValue(profile()).orElse(null) == Profile.PLAIN) {
            return neighbor.getValue(profile()) == Profile.PLAIN;
        }
        return super.skipRendering(state, neighbor, side);
    }
}
