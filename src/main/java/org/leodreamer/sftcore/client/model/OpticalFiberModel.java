package org.leodreamer.sftcore.client.model;

import org.leodreamer.sftcore.common.block.OpticalFiberBlock;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import com.tterrag.registrate.providers.DataGenContext;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;

import javax.annotation.ParametersAreNonnullByDefault;

import static org.leodreamer.sftcore.common.block.OpticalFiberBlock.*;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class OpticalFiberModel {

    private OpticalFiberModel() {}

    public static void generate(DataGenContext<Block, OpticalFiberBlock> ctx, BlockStateProvider provider) {
        var base = ctx.getId().withPrefix("block/optical/");
        var item = ctx.getEntry().defaultBlockState().setValue(AXIS, Direction.Axis.X);
        provider.models().getBuilder(ctx.getName())
            .parent(provider.models().getExistingFile(base.withSuffix(suffix(item))));
        provider.getVariantBuilder(ctx.getEntry()).forAllStates(
            state -> ConfiguredModel.builder()
                .modelFile(provider.models().getExistingFile(base.withSuffix(suffix(state)))).build()
        );
    }

    private static String suffix(BlockState state) {
        var axis = state.getValue(AXIS);
        boolean slim = state.getValue(SLIM);
        boolean window = state.getValue(WINDOWED);
        String name = (slim ? "_slim" : "") + (window ? "_glass" : "") +
            (axis == Direction.Axis.X ? "" : "_" + axis.getSerializedName());
        if (!slim || window) {
            return name;
        }
        // Only exposed ends of an opaque thin pipe carry a ferrule.
        if (state.getValue(CONNECT_NEG)) {
            return name + (state.getValue(CONNECT_POS) ? "_none" : "_positive");
        }
        return name + (state.getValue(CONNECT_POS) ? "_negative" : "");
    }
}
