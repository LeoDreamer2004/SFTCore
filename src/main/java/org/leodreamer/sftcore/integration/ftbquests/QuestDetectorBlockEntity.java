package org.leodreamer.sftcore.integration.ftbquests;

import net.minecraft.ChatFormatting;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import appeng.api.networking.IGrid;
import appeng.api.stacks.AEKey;
import appeng.blockentity.grid.AENetworkedBlockEntity;
import dev.ftb.mods.ftbquests.quest.ServerQuestFile;
import dev.ftb.mods.ftbteams.api.FTBTeamsAPI;
import dev.ftb.mods.ftbteams.api.Team;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class QuestDetectorBlockEntity extends AENetworkedBlockEntity {

    private static final String TEAM_ID = "TeamId";
    private static final int INTERVAL = 40;

    @Nullable
    private UUID teamId;
    @Nullable
    private IGrid lastGrid;
    private CraftingReceipts receipts = new CraftingReceipts();

    public QuestDetectorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        getMainNode().setIdlePowerUsage(4);
    }

    @Override
    protected Item getItemFromBlockEntity() {
        return getBlockState().getBlock().asItem();
    }

    @Override
    public void setOwner(Player owner) {
        super.setOwner(owner);
        var api = FTBTeamsAPI.api();
        teamId = api.isManagerLoaded() ?
            api.getManager().getTeamForPlayerID(owner.getUUID()).map(Team::getId).orElse(null) : null;
        reset();
        setChanged();
    }

    @Override
    public void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (teamId != null) {
            tag.putUUID(TEAM_ID, teamId);
        }
    }

    @Override
    public void loadTag(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadTag(tag, registries);
        teamId = tag.hasUUID(TEAM_ID) ? tag.getUUID(TEAM_ID) : null;
        reset();
    }

    @Nullable
    private Team team() {
        var api = FTBTeamsAPI.api();
        if (teamId == null || !api.isManagerLoaded()) {
            return null;
        }
        var manager = api.getManager();
        var team = manager.getTeamByID(teamId).orElse(null);
        if (team == null || !team.isValid()) {
            return null;
        }
        if (team.isPlayerTeam()) {
            return manager.getTeamForPlayerID(teamId).filter(current -> teamId.equals(current.getId())).orElse(null);
        }
        return team.getMembers().isEmpty() ? null : team;
    }

    Component status() {
        var grid = getMainNode().getGrid();
        if (grid != null && grid.getMachines(QuestDetectorBlockEntity.class).size() > 1) {
            return Component.translatable(QuestDetectorBlock.CONFLICT).withStyle(ChatFormatting.RED);
        }
        var owner = team();
        return owner == null ? Component.translatable(QuestDetectorBlock.UNBOUND).withStyle(ChatFormatting.RED) :
            Component.translatable(QuestDetectorBlock.TEAM, owner.getName());
    }

    public void record(AEKey key, long amount) {
        if (level != null && teamId != null) {
            selectGrid(getMainNode().getGrid());
            receipts.record(key, amount, level.getGameTime());
        }
    }

    void tick(Level world, BlockPos pos, BlockState state) {
        long now = world.getGameTime();
        if ((now + pos.hashCode()) % INTERVAL != 0) {
            return;
        }
        var grid = getMainNode().getGrid();
        var file = ServerQuestFile.INSTANCE;
        var online = grid != null && CraftingReceipts.find(grid) == this && team() != null && file != null &&
            !file.isLoading();
        var data = online ? file.getNullableTeamData(teamId) : null;
        boolean active = data != null && !data.isLocked();
        if (state.getValue(BlockStateProperties.LIT) != active) {
            world.setBlock(pos, state.setValue(BlockStateProperties.LIT, active), Block.UPDATE_CLIENTS);
        }
        if (active) {
            selectGrid(grid);
            ((QuestScanner.Holder) data).sftcore$questScanner()
                .scan(data, file.getSubmitTasks(), grid, receipts.recent(now));
        } else {
            reset();
        }
    }

    private void selectGrid(@Nullable IGrid grid) {
        if (lastGrid != grid) {
            reset();
            lastGrid = grid;
        }
    }

    private void reset() {
        if (lastGrid != null) {
            lastGrid = null;
            receipts = new CraftingReceipts();
        }
    }

    @Override
    public void onChunkUnloaded() {
        reset();
        super.onChunkUnloaded();
    }

    @Override
    public void setRemoved() {
        reset();
        super.setRemoved();
    }
}
