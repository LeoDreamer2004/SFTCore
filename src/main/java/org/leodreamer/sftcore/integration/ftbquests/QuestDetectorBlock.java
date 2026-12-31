package org.leodreamer.sftcore.integration.ftbquests;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.common.data.SFTBlockEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;

import org.jetbrains.annotations.Nullable;

@DataGenScanned
public final class QuestDetectorBlock extends Block implements EntityBlock {

    private static final String PREFIX = "block.sftcore.me_quest_detector";

    @RegisterLanguage("Only one quest detector is allowed per ME network.")
    static final String CONFLICT = PREFIX + ".conflict";
    @RegisterLanguage("Bound team: %s")
    static final String TEAM = PREFIX + ".team";
    @RegisterLanguage("Team unavailable. Place the detector again to bind it.")
    static final String UNBOUND = PREFIX + ".unbound";

    public QuestDetectorBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(BlockStateProperties.LIT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(BlockStateProperties.LIT);
    }

    @Override
    public QuestDetectorBlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new QuestDetectorBlockEntity(SFTBlockEntities.ME_QUEST_DETECTOR.get(), pos, state);
    }

    @Override
    @Nullable
    public <
        T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide || type != SFTBlockEntities.ME_QUEST_DETECTOR.get()) {
            return null;
        }
        return (world, pos, block, entity) -> ((QuestDetectorBlockEntity) entity).tick(world, pos, block);
    }

    @Override
    public void setPlacedBy(
        Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack
    ) {
        if (
            !level.isClientSide && placer instanceof Player player &&
                level.getBlockEntity(pos) instanceof QuestDetectorBlockEntity detector
        ) {
            detector.setOwner(player);
        }
    }

    @Override
    protected InteractionResult useWithoutItem(
        BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit
    ) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof QuestDetectorBlockEntity detector) {
            player.displayClientMessage(detector.status(), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
