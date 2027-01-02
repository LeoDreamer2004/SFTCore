package org.leodreamer.sftcore.common.block;

import org.leodreamer.sftcore.common.data.SFTBlockEntities;
import org.leodreamer.sftcore.common.dimension.personal.PortalTravel;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.BlockHitResult;

import org.jetbrains.annotations.Nullable;

import java.util.List;

public class VoidPortalBlock extends Block implements EntityBlock {

    public static final BooleanProperty EMERGENCY = BooleanProperty.create("emergency");

    public VoidPortalBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(EMERGENCY, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(EMERGENCY);
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        return state.getValue(EMERGENCY) ? List.of() : super.getDrops(state, params);
    }

    @Override
    public VoidPortalBlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new VoidPortalBlockEntity(SFTBlockEntities.VOID_PORTAL.get(), pos, state);
    }

    @Override
    public void setPlacedBy(
        Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack
    ) {
        if (
            placer instanceof ServerPlayer player && level.getBlockEntity(pos) instanceof VoidPortalBlockEntity portal
        ) {
            portal.setOwner(player.getUUID());
        }
    }

    @Override
    public InteractionResult useWithoutItem(
        BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit
    ) {
        if (
            player instanceof ServerPlayer serverPlayer &&
                level.getBlockEntity(pos) instanceof VoidPortalBlockEntity portal
        ) {
            PortalTravel.use(serverPlayer, portal);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
